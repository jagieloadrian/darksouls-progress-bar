package com.github.jagieloadrian.darksoulsprogressbar.ui

import com.github.jagieloadrian.darksoulsprogressbar.service.StubMessageBusConnection
import com.github.jagieloadrian.darksoulsprogressbar.settings.DSPersistentState
import com.github.jagieloadrian.darksoulsprogressbar.settings.DSSettingsListener
import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import javax.swing.JProgressBar

class DSProgressBarUITest {
    private val state = DSPersistentState()
    private val connection = StubMessageBusConnection()

    @BeforeEach
    fun setUp() {
        val application = mockk<Application>(relaxed = true)
        every { application.messageBus.connect() } returns connection
        every { application.getService(DSPersistentState::class.java) } returns state
        mockkStatic(ApplicationManager::class)
        every { ApplicationManager.getApplication() } returns application
    }

    @AfterEach
    fun tearDown() = unmockkStatic(ApplicationManager::class)

    @Test
    fun `should create UI when icon selection is empty`() {
        // given
        state.iconPaths = mutableSetOf()

        // when & then
        shouldNotThrowAny { DSProgressBarUI() }
    }

    @Test
    fun `should accept settings change when new icon selection is empty`() {
        // given
        DSProgressBarUI()
        val listener =
            connection.subs
                .single()
                .second
                .shouldBeInstanceOf<DSSettingsListener>()
        val input = DSPersistentState().apply { iconPaths = mutableSetOf() }

        // when & then
        shouldNotThrowAny { listener.settingsChanged(input) }
    }

    @Test
    fun `should disconnect message bus when UI is uninstalled`() {
        // given
        val ui = DSProgressBarUI()
        val bar = JProgressBar()
        ui.installUI(bar)

        // when
        ui.uninstallUI(bar)

        // then
        connection.disconnected shouldBe true
    }
}
