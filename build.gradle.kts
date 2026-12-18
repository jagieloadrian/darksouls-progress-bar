import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import org.jetbrains.changelog.Changelog
import org.jetbrains.changelog.markdownToHTML
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.intelliJPlatform)
    alias(libs.plugins.changelog)
    alias(libs.plugins.qodana)
    alias(libs.plugins.kover)
    alias(libs.plugins.ktlint)
    idea
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors = true
    }
}

repositories {
    mavenCentral()

    intellijPlatform {
        defaultRepositories()
    }
}

sourceSets {
    create("uiTest") {
        compileClasspath += sourceSets["main"].output + sourceSets["test"].output
        runtimeClasspath += sourceSets["main"].output + sourceSets["test"].output
    }
}

idea {
    module {
        testSources.from(sourceSets["uiTest"].kotlin.srcDirs)
        testResources.from(sourceSets["uiTest"].resources.srcDirs)
    }
}

val uiTestImplementation: Configuration by configurations.getting {
    extendsFrom(configurations.testImplementation.get())
}

val uiTestRuntimeOnly: Configuration by configurations.getting {
    extendsFrom(configurations.testRuntimeOnly.get())
}

dependencies {
    implementation(libs.snakeyaml)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter.core)
    testImplementation(libs.junit.jupiter.params)
    testImplementation(libs.junit.jupiter.engine)
    testImplementation(libs.junit.platform.launcher)
    testImplementation(libs.junit.platform.suite.engine)
    testImplementation(libs.mocking.mockk)
    testImplementation(libs.opentest4j)
    testImplementation(libs.kotest.assertion)
    testRuntimeOnly(libs.junit4)

    uiTestImplementation(libs.kotest.assertion)
    uiTestImplementation(libs.coroutines)
    uiTestImplementation(libs.junit.jupiter.core)
    uiTestRuntimeOnly(libs.junit.platform.launcher)

    intellijPlatform {
        val platformVersion = providers.gradleProperty("platformVersion")
        intellijIdea(platformVersion) {
            useInstaller = false
        }

        bundledPlugins(providers.gradleProperty("platformBundledPlugins").map { it.split(',') })

        plugins(providers.gradleProperty("platformPlugins").map { it.split(',') })

        bundledModules(providers.gradleProperty("platformBundledModules").map { it.split(',') })

        testFramework(TestFrameworkType.Platform)
        testFramework(
            TestFrameworkType.Starter,
            configurationName = "uiTestImplementation",
        )
        testFramework(
            TestFrameworkType.JUnit5,
            configurationName = "uiTestImplementation",
        )
    }
}

intellijPlatform {
    pluginConfiguration {
        name = providers.gradleProperty("pluginName")
        version = providers.gradleProperty("pluginVersion")

        description =
            providers.fileContents(layout.projectDirectory.file("README.md")).asText.map {
                val start = "<!-- Plugin description -->"
                val end = "<!-- Plugin description end -->"

                with(it.lines()) {
                    if (!containsAll(listOf(start, end))) {
                        throw GradleException("Plugin description section not found in README.md:\n$start ... $end")
                    }
                    subList(indexOf(start) + 1, indexOf(end)).joinToString("\n").let(::markdownToHTML)
                }
            }

        val changelog = project.changelog
        changeNotes =
            providers.gradleProperty("pluginVersion").map { pluginVersion ->
                with(changelog) {
                    renderItem(
                        (getOrNull(pluginVersion) ?: getUnreleased())
                            .withHeader(false)
                            .withEmptySections(false),
                        Changelog.OutputType.HTML,
                    )
                }
            }

        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild")
            untilBuild = provider { null }
        }
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
        channels =
            providers
                .gradleProperty("pluginVersion")
                .map { listOf(it.substringAfter('-', "").substringBefore('.').ifEmpty { "default" }) }
    }

    pluginVerification {
        ides {
            current()
        }
    }
}

changelog {
    repositoryUrl = providers.gradleProperty("pluginRepositoryUrl")
}

kover {
    currentProject {
        sources {
            excludedSourceSets.add("uiTest")
        }
        instrumentation {
            disabledForTestTasks.add("uiTest")
            includedClasses.add("${project.group}.*")
        }
    }
    reports {
        total {
            xml {
                onCheck = true
            }
        }
        verify {
            rule {
                minBound(80)
                minBound(75, CoverageUnit.BRANCH)
            }
        }
    }
}

tasks {
    wrapper {
        gradleVersion = providers.gradleProperty("gradleVersion").get()
    }

    publishPlugin {
        dependsOn(patchChangelog)
    }

    runIde {
        systemProperties(
            "ide.native.launcher" to true,
            "ide.show.tips.on.startup.default.value" to false,
            "jb.consents.confirmation.enabled" to false,
        )
        maxHeapSize = "2g"
    }

    test {
        useJUnitPlatform()
    }

    register<Test>("uiTest") {
        description = "Runs only the UI tests that start the IDE"
        group = "verification"
        testClassesDirs = sourceSets["uiTest"].output.classesDirs
        classpath = sourceSets["uiTest"].runtimeClasspath

        useJUnitPlatform {
            includeTags("ui")
        }

        testLogging {
            events("failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showCauses = true
            showStackTraces = true
        }

        maxParallelForks = 1

        minHeapSize = "1g"
        maxHeapSize = "4g"

        systemProperties(
            "path.to.build.plugin" to
                buildPlugin
                    .get()
                    .archiveFile
                    .get()
                    .asFile.absolutePath,
            "idea.home.path" to
                prepareTestSandbox
                    .get()
                    .getDestinationDir()
                    .parentFile.absolutePath,
            "allure.results.directory" to project.layout.buildDirectory
                .get()
                .asFile.absolutePath + "/allure-results",
            "uiPlatformBuildVersion" to providers.gradleProperty("uiPlatformBuildVersion").get(),
            "idea.test.cyclic.buffer.size" to "0",
            "junit.jupiter.extensions.autodetection.exclude" to "com.intellij.testFramework.junit5.impl.ThreadLeakTrackerExtension",
        )

        jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED", "--add-opens=java.desktop/javax.swing=ALL-UNNAMED")

        dependsOn(buildPlugin)
    }

    register<Exec>("uiTestLocal") {
        description = "Runs uiTest inside an isolated Xvfb display, same as CI, so it can't crash your real desktop session"
        group = "verification"
        onlyIf { System.getProperty("os.name").lowercase().contains("linux") }
        commandLine(
            "xvfb-run",
            "--auto-servernum",
            "./gradlew",
            "uiTest",
            "--console=plain",
        )
    }
}
