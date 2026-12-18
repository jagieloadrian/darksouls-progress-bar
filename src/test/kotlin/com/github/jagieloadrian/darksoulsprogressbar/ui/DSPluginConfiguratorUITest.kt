package com.github.jagieloadrian.darksoulsprogressbar.ui

import com.github.jagieloadrian.darksoulsprogressbar.model.Icons
import com.github.jagieloadrian.darksoulsprogressbar.settings.DSPersistentState
import com.github.jagieloadrian.darksoulsprogressbar.utils.Names.DS_PLUGIN_CONFIGURABLE_NAME
import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkClass
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import javax.swing.JCheckBox

class DSPluginConfiguratorUITest {
    private val selected = Icons.entries.first().path
    private val settings = DSPersistentState().apply { iconPaths = mutableSetOf(selected) }
    private val checkBoxes = linkedMapOf<String, JCheckBox>()

    @BeforeEach
    fun setUp() {
        mockkStatic(ApplicationManager::class)
        val application = mockk<Application>(relaxed = true)
        every { application.getService(any<Class<Any>>()) } answers { mockkClass(firstArg<Class<Any>>().kotlin, relaxed = true) }
        every { ApplicationManager.getApplication() } returns application
    }

    @AfterEach
    fun tearDown() = unmockkStatic(ApplicationManager::class)

    @Test
    fun `should create checkbox for every icon when panel is built`() {
        // when
        DSPluginConfiguratorUI.getPanel(true, settings) { path, box -> checkBoxes[path] = box }

        // then
        checkBoxes.keys.toList() shouldContainExactly Icons.entries.map { it.path }
        checkBoxes.filterValues { it.isSelected }.keys shouldBe setOf(selected)
    }

    @Test
    fun `should reflect animation setting when panel is built`() {
        // when
        val result = DSPluginConfiguratorUI.getPanel(false, settings) { _, _ -> }

        // then
        result.animationCheckBox.isSelected shouldBe false
        result.panel.accessibleContext.accessibleName shouldBe DS_PLUGIN_CONFIGURABLE_NAME
    }
}
