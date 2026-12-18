package com.github.jagieloadrian.darksoulsprogressbar.service

import com.github.jagieloadrian.darksoulsprogressbar.utils.Names.CUSTOM_WIDGET_NAME
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.NlsContexts
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import kotlinx.coroutines.CoroutineScope
import org.jetbrains.annotations.NonNls

class DSSpinnerStatusBarFactory : StatusBarWidgetFactory {
    override fun getId(): @NonNls String = CUSTOM_WIDGET_NAME
    override fun getDisplayName(): @NlsContexts.ConfigurableName String = CUSTOM_WIDGET_NAME

    override fun createWidget(
        project: Project,
        scope: CoroutineScope,
    ): StatusBarWidget {
        return FireSpinnerWidget()
    }

    override fun disposeWidget(widget: StatusBarWidget) {
        super.disposeWidget(widget)
    }

    override fun isEnabledByDefault(): Boolean = true

    override fun isAvailable(project: Project): Boolean = true
}
