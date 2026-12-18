package com.github.jagieloadrian.darksoulsprogressbar.listeners

import com.github.jagieloadrian.darksoulsprogressbar.ui.DSProgressBarFactory
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import javax.swing.UIManager

private const val UI_KEY = "ProgressBarUI"
private val FACTORY_NAME: String = DSProgressBarFactory::class.java.name

class DSProgressBarComponentTest {
    private val component = DSProgressBarComponent()

    @BeforeEach
    fun setUp() {
        UIManager.getDefaults().remove(UI_KEY)
        UIManager.getDefaults().remove(FACTORY_NAME)
    }

    @Test
    fun `should register progress bar factory when look and feel changed`() {
        // when
        component.lookAndFeelChanged(mockk())

        // then
        shouldHaveFactoryRegistered()
    }

    @Test
    fun `should register progress bar factory when application activated`() {
        // when
        component.applicationActivated(mockk())

        // then
        shouldHaveFactoryRegistered()
    }

    @Test
    fun `should register progress bar factory when app frame created`() {
        // when
        component.appFrameCreated(emptyList())

        // then
        shouldHaveFactoryRegistered()
    }

    @Test
    fun `should keep factory registered when updated many times`() {
        // when
        repeat(3) { component.lookAndFeelChanged(mockk()) }

        // then
        shouldHaveFactoryRegistered()
    }

    private fun shouldHaveFactoryRegistered() {
        UIManager.get(UI_KEY) shouldBe FACTORY_NAME
        UIManager.getDefaults()[FACTORY_NAME] shouldBe DSProgressBarFactory::class.java
    }
}
