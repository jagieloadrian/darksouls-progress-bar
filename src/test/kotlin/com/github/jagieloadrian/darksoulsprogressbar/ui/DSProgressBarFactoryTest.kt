package com.github.jagieloadrian.darksoulsprogressbar.ui

import com.github.jagieloadrian.darksoulsprogressbar.settings.DSPersistentState
import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldNotBeSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import javax.swing.JPanel
import javax.swing.plaf.UIResource

class DSProgressBarFactoryTest {
    @BeforeEach
    fun setUp() {
        val application = mockk<Application>(relaxed = true)
        every { application.getService(DSPersistentState::class.java) } returns DSPersistentState()
        mockkStatic(ApplicationManager::class)
        every { ApplicationManager.getApplication() } returns application
    }

    @AfterEach
    fun tearDown() = unmockkStatic(ApplicationManager::class)

    @Test
    fun `should return DSProgressBarUI with empty border when createUI called`() {
        // given
        val input = JPanel()

        // when
        val result = DSProgressBarFactory.createUI(input)

        // then
        result.shouldBeInstanceOf<DSProgressBarUI>()
        input.border.shouldBeInstanceOf<UIResource>()
    }

    @Test
    fun `should return new instance when createUI called twice`() {
        // given
        val input = JPanel()

        // when
        val first = DSProgressBarFactory.createUI(input)
        val second = DSProgressBarFactory.createUI(input)

        // then
        first shouldNotBeSameInstanceAs second
    }
}
