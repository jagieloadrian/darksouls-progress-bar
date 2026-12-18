package com.github.jagieloadrian.darksoulsprogressbar.integration

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch

@Tag("ui")
class ThreadLeakToleranceTest {
    @Test
    fun `should pass when background thread outlives test`() {
        // given
        val blocker = CountDownLatch(1)

        // when
        val worker =
            Thread { blocker.await() }.apply {
                isDaemon = true
                start()
            }

        // then
        worker.isAlive shouldBe true
    }
}
