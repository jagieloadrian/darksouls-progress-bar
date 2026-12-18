package com.github.jagieloadrian.darksoulsprogressbar.listeners

import com.github.jagieloadrian.darksoulsprogressbar.ui.DSProgressBarFactory
import com.intellij.ide.AppLifecycleListener
import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.application.ApplicationActivationListener
import com.intellij.openapi.wm.IdeFrame
import javax.swing.UIManager

private const val PROGRESS_BAR_UI_KEY = "ProgressBarUI"
private val DS_PROGRESS_BAR_UI_IMPLEMENTATION_NAME: String = DSProgressBarFactory::class.java.name

class DSProgressBarComponent :
    LafManagerListener,
    ApplicationActivationListener,
    AppLifecycleListener {
    override fun lookAndFeelChanged(source: LafManager) = updateProgressBarUI()

    override fun appFrameCreated(commandLineArgs: List<String>) = updateProgressBarUI()

    override fun applicationActivated(ideFrame: IdeFrame) = updateProgressBarUI()

    private fun updateProgressBarUI() {
        UIManager.put(PROGRESS_BAR_UI_KEY, DS_PROGRESS_BAR_UI_IMPLEMENTATION_NAME)
        UIManager.getDefaults()[DS_PROGRESS_BAR_UI_IMPLEMENTATION_NAME] = DSProgressBarFactory::class.java
    }
}
