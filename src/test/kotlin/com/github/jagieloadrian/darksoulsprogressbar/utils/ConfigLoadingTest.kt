package com.github.jagieloadrian.darksoulsprogressbar.utils

import com.github.jagieloadrian.darksoulsprogressbar.model.Icon
import com.github.jagieloadrian.darksoulsprogressbar.model.Icons
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import org.junit.jupiter.api.Test

class ConfigLoadingTest {
    @Test
    fun `should load all icons when icons yaml is read`() {
        // when
        val result = Icons.entries

        // then
        result shouldHaveSize 22
        result.first() shouldBe Icon("Bonfire", "/gif/bonfire_darksouls.gif")
    }

    @Test
    fun `should load all items when items yaml is read`() {
        // when
        val result = Items

        // then
        result.SMALL_BONFIRE_GIF shouldBe "/gif/bonfire_darksouls_small.gif"
        result.DEATHS shouldHaveSize 2
        result.ELDEN_RING_SOUNDTRACK shouldStartWith "https://"
    }

    @Test
    fun `should load all names when names yaml is read`() {
        // when
        val result = Names

        // then
        result.SETTINGS_NAME shouldBe "DarkSouls Progress Bar"
        result.DS_PERSISTENT_TOPIC_NAME shouldBe "DSPersistentStateChanged"
        result.TEST_FAILURE_WINDOW_NAME shouldBe "TestFailureWindow"
        result.DS_PLUGIN_CONFIGURABLE_NAME shouldBe "DSPluginConfigurable"
    }
}
