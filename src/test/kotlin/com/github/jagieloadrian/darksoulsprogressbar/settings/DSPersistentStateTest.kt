package com.github.jagieloadrian.darksoulsprogressbar.settings

import com.github.jagieloadrian.darksoulsprogressbar.model.Icons
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.jupiter.api.Test

private const val REMOVED_ICON = "/gif/removed.gif"

class DSPersistentStateTest {
    @Test
    fun `should return itself when state is requested`() {
        // given
        val input = DSPersistentState()

        // when
        val result = input.state

        // then
        result shouldBeSameInstanceAs input
    }

    @Test
    fun `should select all icons when state is created`() {
        // when
        val result = DSPersistentState()

        // then
        result.iconPaths shouldContainExactlyInAnyOrder Icons.entries.map { it.path }
        result.animateOnFailedBuild shouldBe true
    }

    @Test
    fun `should copy values when state is loaded`() {
        // given
        val input =
            DSPersistentState().apply {
                iconPaths = mutableSetOf(Icons.entries.first().path)
                animateOnFailedBuild = false
            }
        val result = DSPersistentState()

        // when
        result.loadState(input)

        // then
        result.iconPaths shouldContain Icons.entries.first().path
        result.animateOnFailedBuild shouldBe false
    }

    @Test
    fun `should drop removed icons and select new ones when state is loaded`() {
        // given
        val first = Icons.entries.first().path
        val input =
            DSPersistentState().apply {
                iconPaths = mutableSetOf(first, REMOVED_ICON)
                knownIconPaths = mutableSetOf(first, REMOVED_ICON)
            }
        val result = DSPersistentState()

        // when
        result.loadState(input)

        // then
        result.iconPaths shouldNotContain REMOVED_ICON
        result.iconPaths shouldContain Icons.entries.last().path
    }
}
