package com.github.jagieloadrian.darksoulsprogressbar.utils

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class YamlConfigTest {
    @Test
    fun `should read map when resource exists`() {
        // when
        val result = loadYamlResource("/config/names.yaml")

        // then
        result["settingsName"] shouldBe "DarkSouls Progress Bar"
    }

    @Test
    fun `should fail with resource path when resource is missing`() {
        // when & then
        shouldThrow<IllegalStateException> { loadYamlResource("/config/missing.yaml") }
            .message shouldBe "Missing config resource: /config/missing.yaml"
    }
}
