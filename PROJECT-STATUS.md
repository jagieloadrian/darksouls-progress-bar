# Project status

## Done
- 2026-12-18, `feature-8/apply-coding-standards`: aligned with the coding standards (MCP `standards`)
  - ktlint (`ktlint_official`) + `.editorconfig`, `allWarningsAsErrors`, `-Xjvm-default` dropped
  - `DSProgressBarComponent` and Java tests converted to Kotlin; Mockito and AssertJ replaced by MockK and Kotest
  - `TestFailureWindowUI` is an app service (no mutable `object` state, no `TestFailureWindowApi`)
  - One class per file, data classes in `model/`, named constants (`DefaultRunExecutor.EXECUTOR_ID`), dead YOU_DIED keys removed
  - Tests named `should ... when ...` with given/when/then; comments removed from code, build scripts and config
  - `.claude/settings.json` turns agent attribution off
  - 2026-12-18: CI `uiTest` failure fixed; all 6 UI tests green under Xvfb locally
  - Coverage 42 % to 98.6 % lines, 15 % to 78.4 % branches; `check` fails below 80 % lines / 75 % branches (Kover `verify`)
- New icons (Blood Moon, Malenia, Manjar, Praise the Sun, Radahn, Solaire) and Sekiro death popup + sound (`items.yaml` -> `deaths`)
- Build: `intellijIdea(...)` instead of removed `IC` platform type
- UI fixes: listener leaks, empty icon set, missing assets, logger, persisted icon sync, double widget dispose
- Resources: wav compressed to mono 22 kHz, gif/sound names use `_`
- Changelog updated; UI test sample project trimmed of IDE-only files

## Decisions
- `uiTest` excludes JUnit auto-registered `ThreadLeakTrackerExtension`: in the Starter runner JVM (no IDE) it fails with "Must be precomputed" whenever a thread outlives a test (seen on CI only, timing); guarded by `ThreadLeakToleranceTest`
- `DSProgressBarFactory` stays Java: Kotlin reports accidental override for a static `createUI` in a `ComponentUI` subclass
- `DSPluginConfiguratorApi` kept as the test seam: MockK inline mocks of Kover-instrumented classes fail with "class redefinition failed"
- Kover instruments only `com.github.jagieloadrian.darksoulsprogressbar.*`: instrumented JDK classes break MockK matchers
- Unit tests whitelist the JDK "Image Animator" thread in `ThreadLeakTracker` (needs `TestFrameworkType.Platform`)
- Logging stays on the IntelliJ `Logger` (`thisLogger()`), not kotlin-logging: no extra dependency in the plugin
- Deprecation report (StatusBarWidget.getPresentation, PlatformType, Instant) not reproducible: verifyPlugin clean on IDE 253/261/262/263
- mp3 not playable by JDK -> death sounds are wav
- Death popup fires only for "Run", not "Debug" (debug stops are often intentional)
- `applicationActivated` keeps reinstalling ProgressBarUI (needed at startup, cheap)
- plugin.xml description / change-notes / idea-version are injected by `patchPluginXml` (README, CHANGELOG, gradle.properties)

## Next
- Optimize gifs: sekiro_dead.gif 480x480 / 466 KB, you_died.gif 269 KB (pt 11)
- Drop duplicate/unused gifs: bonfire_darksouls_small vs bonfire_darksouls, fire_ds3 (pt 14)
- Optional: block deselecting all icons in settings
- Release deploy configuration
