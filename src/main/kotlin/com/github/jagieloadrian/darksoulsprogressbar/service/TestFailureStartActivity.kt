package com.github.jagieloadrian.darksoulsprogressbar.service

import com.intellij.execution.ExecutionManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class TestFailureStartActivity(
    private val handler: DSFailingProcessHandler = DSFailingProcessHandler(),
) : ProjectActivity {
    override suspend fun execute(project: Project) {
        val connection = project.messageBus.connect()
        connection.subscribe(ExecutionManager.EXECUTION_TOPIC, handler)
    }
}
