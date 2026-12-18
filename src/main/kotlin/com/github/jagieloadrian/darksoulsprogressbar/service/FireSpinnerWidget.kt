package com.github.jagieloadrian.darksoulsprogressbar.service

import com.github.jagieloadrian.darksoulsprogressbar.utils.Items.DS_ONE_SOUNDTRACK
import com.github.jagieloadrian.darksoulsprogressbar.utils.Items.DS_THREE_SOUNDTRACK
import com.github.jagieloadrian.darksoulsprogressbar.utils.Items.DS_TWO_SOUNDTRACK
import com.github.jagieloadrian.darksoulsprogressbar.utils.Items.ELDEN_RING_SOUNDTRACK
import com.github.jagieloadrian.darksoulsprogressbar.utils.Items.SMALL_BONFIRE_GIF
import com.github.jagieloadrian.darksoulsprogressbar.utils.Names.CUSTOM_WIDGET_NAME
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.util.NlsContexts
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.util.Consumer
import org.jetbrains.annotations.NonNls
import java.awt.Desktop
import java.awt.event.MouseEvent
import java.net.URI
import javax.swing.Icon
import javax.swing.ImageIcon

class FireSpinnerWidget : StatusBarWidget.Multiframe, StatusBarWidget.IconPresentation {
    private val soundtracks = listOf(
        DS_ONE_SOUNDTRACK, DS_TWO_SOUNDTRACK,
        DS_THREE_SOUNDTRACK, ELDEN_RING_SOUNDTRACK
    )
    private val fireSpinner: ImageIcon = ImageIcon(javaClass.getResource(SMALL_BONFIRE_GIF))

    override fun ID(): @NonNls String {
        return CUSTOM_WIDGET_NAME
    }

    override fun getPresentation(): StatusBarWidget.WidgetPresentation {
        return this
    }

    override fun copy(): StatusBarWidget {
        return FireSpinnerWidget()
    }

    override fun getIcon(): Icon {
        return fireSpinner
    }

    override fun getTooltipText(): @NlsContexts.Tooltip String {
        return CUSTOM_WIDGET_NAME
    }

    override fun getClickConsumer(): Consumer<MouseEvent> {
        return Consumer {
            try {
                val url = URI(soundtracks.random())
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(url)
                }
            } catch (e: Exception) {
                thisLogger().warn("Cannot open soundtrack link", e)
            }
        }
    }
}
