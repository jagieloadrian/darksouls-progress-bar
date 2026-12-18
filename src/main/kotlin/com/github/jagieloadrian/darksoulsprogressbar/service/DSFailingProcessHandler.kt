package com.github.jagieloadrian.darksoulsprogressbar.service

import com.github.jagieloadrian.darksoulsprogressbar.ui.TestFailureWindowUI
import com.intellij.execution.ExecutionListener
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.service

class DSFailingProcessHandler(
    private val showFailureWindow: () -> Unit = {
        ApplicationManager.getApplication().invokeLater { service<TestFailureWindowUI>().show() }
    },
) : ExecutionListener {
    override fun processTerminated(
        executorId: String,
        env: ExecutionEnvironment,
        handler: ProcessHandler,
        exitCode: Int,
    ) {
        if (exitCode != 0 && executorId == DefaultRunExecutor.EXECUTOR_ID) {
            showFailureWindow()
        }
    }
}
