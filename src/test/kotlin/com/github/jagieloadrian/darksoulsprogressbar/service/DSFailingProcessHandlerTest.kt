package com.github.jagieloadrian.darksoulsprogressbar.service

import com.intellij.execution.executors.DefaultDebugExecutor
import com.intellij.execution.executors.DefaultRunExecutor
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import org.junit.jupiter.api.Test

class DSFailingProcessHandlerTest {
    private var shownCount = 0
    private val handler = DSFailingProcessHandler { shownCount++ }

    @Test
    fun `should show failure window when run process exits with error`() {
        // when
        handler.processTerminated(DefaultRunExecutor.EXECUTOR_ID, mockk(), mockk(), exitCode = -1)

        // then
        shownCount shouldBe 1
    }

    @Test
    fun `should not show failure window when exit code is zero`() {
        // when
        handler.processTerminated(DefaultRunExecutor.EXECUTOR_ID, mockk(), mockk(), exitCode = 0)

        // then
        shownCount shouldBe 0
    }

    @Test
    fun `should not show failure window when executor is debug`() {
        // when
        handler.processTerminated(DefaultDebugExecutor.EXECUTOR_ID, mockk(), mockk(), exitCode = -1)

        // then
        shownCount shouldBe 0
    }
}
