package com.github.jagieloadrian.darksoulsprogressbar.service

import com.github.jagieloadrian.darksoulsprogressbar.utils.Names.CUSTOM_WIDGET_NAME
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldNotBeSameInstanceAs
import org.junit.jupiter.api.Test
import javax.swing.ImageIcon

class FireSpinnerWidgetTest {
    private val widget = FireSpinnerWidget()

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
    fun `should return click consumer when click handler is requested`() {
        // when
        val result = widget.getClickConsumer()

        // then
        result.shouldNotBeNull()
    }
}
