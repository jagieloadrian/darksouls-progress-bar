package com.github.jagieloadrian.darksoulsprogressbar.service

import com.github.jagieloadrian.darksoulsprogressbar.utils.Names.CUSTOM_WIDGET_NAME
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.mockk
import org.junit.jupiter.api.Test

class DSSpinnerStatusBarFactoryTest {
    private val factory = DSSpinnerStatusBarFactory()

    @Test
    fun `should return widget name when id is requested`() {
        // when
        val result = factory.id

        // then
        result shouldBe CUSTOM_WIDGET_NAME
    }

    @Test
    fun `should return widget name when display name is requested`() {
        // when
        val result = factory.displayName

        // then
        result shouldBe CUSTOM_WIDGET_NAME
    }

    @Test
    fun `should create FireSpinnerWidget when widget is requested`() {
        // when
        val result = factory.createWidget(mockk(), mockk())

        // then
        result.shouldBeInstanceOf<FireSpinnerWidget>()
    }

    @Test
    fun `should be enabled when default state is requested`() {
        // when
        val result = factory.isEnabledByDefault

        // then
        result shouldBe true
    }

    @Test
    fun `should be available when project is given`() {
        // when
        val result = factory.isAvailable(mockk())

        // then
        result shouldBe true
    }
}
