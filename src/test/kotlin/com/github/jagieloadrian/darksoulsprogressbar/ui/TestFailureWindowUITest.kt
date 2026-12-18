package com.github.jagieloadrian.darksoulsprogressbar.ui

import com.github.jagieloadrian.darksoulsprogressbar.settings.DSPersistentState
import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.popup.JBPopupFactory
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TestFailureWindowUITest {
    private val state = DSPersistentState()
    private val application = mockk<Application>(relaxed = true)

    @BeforeEach
    fun setUp() {
        every { application.getService(DSPersistentState::class.java) } returns state
        mockkStatic(ApplicationManager::class)
        every { ApplicationManager.getApplication() } returns application
    }

    @AfterEach
    fun tearDown() = unmockkStatic(ApplicationManager::class)

    @Test
    fun `should not open popup when animation is disabled`() {
        // given
        state.animateOnFailedBuild = false

        // when
        TestFailureWindowUI().show()

        // then
        verify(exactly = 0) { application.getService(JBPopupFactory::class.java) }
    }
}
