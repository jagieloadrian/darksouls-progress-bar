package com.github.jagieloadrian.darksoulsprogressbar.ui

import com.github.jagieloadrian.darksoulsprogressbar.settings.DSPersistentState
import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.popup.ComponentPopupBuilder
import com.intellij.openapi.ui.popup.JBPopup
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.JBPopupListener
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.awt.event.MouseEvent
import java.net.URL
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineEvent
import javax.sound.sampled.LineListener
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.SwingUtilities

class TestFailureWindowUITest {
    private val state = DSPersistentState()
    private val application = mockk<Application>(relaxed = true)
    private val popup = mockk<JBPopup>(relaxed = true)
    private val popupListener = slot<JBPopupListener>()
    private val content = slot<JComponent>()
    private val builder = mockk<ComponentPopupBuilder>(relaxed = true)
    private val popupFactory = mockk<JBPopupFactory>()
    private val clip = mockk<Clip>(relaxed = true)
    private val lineListener = slot<LineListener>()
    private val window = TestFailureWindowUI()

    @BeforeEach
    fun setUp() {
        every { builder.createPopup() } returns popup
        every { popup.addListener(capture(popupListener)) } just runs
        every { popupFactory.createComponentPopupBuilder(capture(content), any()) } returns builder
        every { clip.addLineListener(capture(lineListener)) } just runs
        every { application.getService(DSPersistentState::class.java) } returns state
        every { application.getService(JBPopupFactory::class.java) } returns popupFactory
        mockkStatic(ApplicationManager::class, AudioSystem::class)
        every { ApplicationManager.getApplication() } returns application
        every { AudioSystem.getClip() } returns clip
        every { AudioSystem.getAudioInputStream(any<URL>()) } returns mockk(relaxed = true)
    }

    @AfterEach
    fun tearDown() = unmockkStatic(ApplicationManager::class, AudioSystem::class)

    @Test
    fun `should not open popup when animation is disabled`() {
        // given
        state.animateOnFailedBuild = false

        // when
        window.show()

        // then
        verify(exactly = 0) { application.getService(JBPopupFactory::class.java) }
    }

    @Test
    fun `should show popup and play sound when animation is enabled`() {
        // when
        window.show()

        // then
        verify(exactly = 1) { popup.showInFocusCenter() }
        verify(exactly = 1) { clip.start() }
    }

    @Test
    fun `should not open second popup when popup is already shown`() {
        // given
        window.show()

        // when
        window.show()

        // then
        verify(exactly = 1) { popupFactory.createComponentPopupBuilder(any(), any()) }
    }

    @Test
    fun `should close popup and clip when popup is closed`() {
        // given
        window.show()

        // when
        popupListener.captured.onClosed(mockk())

        // then
        verify { popup.cancel() }
        verify { clip.close() }
    }

    @Test
    fun `should close popup when gif is clicked`() {
        // given
        window.show()
        val label = content.captured.components.single() as JLabel
        val click = MouseEvent(label, MouseEvent.MOUSE_CLICKED, 0, 0, 1, 1, 1, false)

        // when
        label.mouseListeners.forEach { it.mouseClicked(click) }

        // then
        verify { popup.cancel() }
    }

    @Test
    fun `should close popup when sound stops`() {
        // given
        window.show()

        // when
        lineListener.captured.update(LineEvent(clip, LineEvent.Type.STOP, 0))
        SwingUtilities.invokeAndWait {}

        // then
        verify { popup.cancel() }
    }

    @Test
    fun `should keep popup open when sound starts`() {
        // given
        window.show()

        // when
        lineListener.captured.update(LineEvent(clip, LineEvent.Type.START, 0))
        SwingUtilities.invokeAndWait {}

        // then
        verify(exactly = 0) { popup.cancel() }
    }

    @Test
    fun `should stop sound when popup is closed while playing`() {
        // given
        every { clip.isRunning } returns true
        window.show()

        // when
        popupListener.captured.onClosed(mockk())

        // then
        verify(exactly = 1) { clip.stop() }
    }
}
