package com.github.jagieloadrian.darksoulsprogressbar.service

import com.github.jagieloadrian.darksoulsprogressbar.utils.Names.CUSTOM_WIDGET_NAME
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldNotBeSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.awt.Desktop
import java.io.IOException
import javax.swing.ImageIcon

class FireSpinnerWidgetTest {
    private val widget = FireSpinnerWidget()
    private val desktop = mockk<Desktop>(relaxed = true)

    @BeforeEach
    fun setUp() {
        mockkStatic(Desktop::class)
        every { Desktop.isDesktopSupported() } returns true
        every { Desktop.getDesktop() } returns desktop
    }

    @AfterEach
    fun tearDown() = unmockkStatic(Desktop::class)

    @Test
    fun `should return widget name when ID is requested`() {
        // when
        val result = widget.ID()

        // then
        result shouldBe CUSTOM_WIDGET_NAME
    }

    @Test
    fun `should return itself when presentation is requested`() {
        // when
        val result = widget.getPresentation()

        // then
        result shouldBeSameInstanceAs widget
    }

    @Test
    fun `should return new instance when copied`() {
        // when
        val result = widget.copy()

        // then
        result shouldNotBeSameInstanceAs widget
    }

    @Test
    fun `should return widget name when tooltip is requested`() {
        // when
        val result = widget.getTooltipText()

        // then
        result shouldBe CUSTOM_WIDGET_NAME
    }

    @Test
    fun `should return gif icon when icon is requested`() {
        // when
        val result = widget.getIcon()

        // then
        result.shouldBeInstanceOf<ImageIcon>().description shouldContain "gif"
    }

    @Test
    fun `should open youtube soundtrack when widget is clicked`() {
        // when
        widget.getClickConsumer().consume(mockk())

        // then
        verify(exactly = 1) { desktop.browse(match { it.host == "www.youtube.com" }) }
    }

    @Test
    fun `should not throw when browser cannot be opened`() {
        // given
        every { desktop.browse(any()) } throws IOException("no browser")

        // when & then
        shouldNotThrowAny { widget.getClickConsumer().consume(mockk()) }
    }

    @Test
    fun `should not open browser when desktop is not supported`() {
        // given
        every { Desktop.isDesktopSupported() } returns false

        // when
        widget.getClickConsumer().consume(mockk())

        // then
        verify(exactly = 0) { desktop.browse(any()) }
    }
}
