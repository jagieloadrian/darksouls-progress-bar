package com.github.jagieloadrian.darksoulsprogressbar.ui

import com.github.jagieloadrian.darksoulsprogressbar.service.StubMessageBusConnection
import com.github.jagieloadrian.darksoulsprogressbar.settings.DSPersistentState
import com.github.jagieloadrian.darksoulsprogressbar.settings.DSSettingsListener
import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.util.ProgressBarUtil
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.common.ThreadLeakTracker
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.awt.image.BufferedImage
import javax.swing.JProgressBar

class DSProgressBarUITest {
    private val state = DSPersistentState()
    private val connection = StubMessageBusConnection()

    @BeforeEach
    fun setUp() {
        ThreadLeakTracker.longRunningThreadCreated(Disposer.newDisposable(), GIF_ANIMATION_THREAD)
        val application = mockk<Application>(relaxed = true)
        every { application.messageBus.connect() } returns connection
        every { application.getService(DSPersistentState::class.java) } returns state
        mockkStatic(ApplicationManager::class)
        every { ApplicationManager.getApplication() } returns application
    }

    @AfterEach
    fun tearDown() = unmockkStatic(ApplicationManager::class)

    @Test
    fun `should create UI when icon selection is empty`() {
        // given
        state.iconPaths = mutableSetOf()

        // when & then
        shouldNotThrowAny { DSProgressBarUI() }
    }

    @Test
    fun `should accept settings change when new icon selection is empty`() {
        // given
        DSProgressBarUI()
        val listener =
            connection.subs
                .single()
                .second
                .shouldBeInstanceOf<DSSettingsListener>()
        val input = DSPersistentState().apply { iconPaths = mutableSetOf() }

        // when & then
        shouldNotThrowAny { listener.settingsChanged(input) }
    }

    @Test
    fun `should disconnect message bus when UI is uninstalled`() {
        // given
        val ui = DSProgressBarUI()
        val bar = JProgressBar()
        ui.installUI(bar)

        // when
        ui.uninstallUI(bar)

        // then
        connection.disconnected shouldBe true
    }

    @Test
    fun `should use fixed height when preferred size is requested`() {
        // given
        val ui = DSProgressBarUI()
        val bar = installedBar(ui)

        // when
        val result = ui.getPreferredSize(bar)

        // then
        result.height shouldBe 20
    }

    @Test
    fun `should paint filled part differently from track when progress is half`() {
        // given
        val ui = DSProgressBarUI()
        val bar = installedBar(ui).apply { value = 50 }

        // when
        val result = render(ui, bar)

        // then
        result.getRGB(2, HEIGHT / 2) shouldNotBe result.getRGB(WIDTH - 3, HEIGHT / 2)
        bar.accessibleContext.accessibleName shouldBe "DSProgressBarUI"
    }

    @Test
    fun `should fill from the right when bar is flipped`() {
        // given
        val ui = DSProgressBarUI()
        val bar = installedBar(ui).apply { value = 50 }
        val expected = render(ui, bar)
        bar.putClientProperty("ProgressBar.flip", true)

        // when
        val result = render(ui, bar)

        // then
        result.getRGB(10, HEIGHT / 2) shouldBe expected.getRGB(WIDTH - 10, HEIGHT / 2)
    }

    @ParameterizedTest
    @ValueSource(strings = [ProgressBarUtil.FAILED_VALUE, ProgressBarUtil.WARNING_VALUE, ProgressBarUtil.PASSED_VALUE])
    fun `should tint filled part when status is set`(input: String) {
        // given
        val ui = DSProgressBarUI()
        val bar = installedBar(ui).apply { value = 100 }
        val expected = render(ui, bar)
        bar.putClientProperty(ProgressBarUtil.STATUS_KEY, input)

        // when
        val result = render(ui, bar)

        // then
        result.getRGB(WIDTH / 4, HEIGHT / 2) shouldNotBe expected.getRGB(WIDTH / 4, HEIGHT / 2)
    }

    @Test
    fun `should paint icon when progress is indeterminate`() {
        // given
        val ui = DSProgressBarUI()
        val bar = installedBar(ui).apply { isIndeterminate = true }
        val expected = render(ui, installedBar(DSProgressBarUI()).apply { value = 0 })

        // when
        val result = render(ui, bar)

        // then
        pixels(result) shouldNotBe pixels(expected)
        bar.accessibleContext.accessibleName shouldBe "DSProgressBarUI"
    }

    @Test
    fun `should skip painting when bar has no size`() {
        // given
        val ui = DSProgressBarUI()
        val bar = installedBar(ui).apply { setSize(0, 0) }
        val expected = pixels(BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB))

        // when
        val result = render(ui, bar)

        // then
        pixels(result) shouldBe expected
    }

    @ParameterizedTest
    @ValueSource(booleans = [false, true])
    fun `should not paint when graphics or component is missing`(indeterminate: Boolean) {
        // given
        val ui = DSProgressBarUI()
        val bar =
            installedBar(ui).apply {
                value = 50
                isIndeterminate = indeterminate
            }
        val result = BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB)
        val graphics = result.createGraphics()
        val expected = pixels(BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB))

        // when
        ui.paint(null, bar)
        ui.paint(graphics, null)
        graphics.dispose()

        // then
        pixels(result) shouldBe expected
    }

    private fun installedBar(ui: DSProgressBarUI) =
        JProgressBar(0, 100).apply {
            setUI(ui)
            setSize(WIDTH, HEIGHT)
        }

    private fun render(
        ui: DSProgressBarUI,
        bar: JProgressBar,
    ): BufferedImage {
        val image = BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            ui.paint(graphics, bar)
        } finally {
            graphics.dispose()
        }
        return image
    }

    private fun pixels(image: BufferedImage) = image.getRGB(0, 0, WIDTH, HEIGHT, null, 0, WIDTH).toList()
}

private const val WIDTH = 200
private const val HEIGHT = 20
private const val GIF_ANIMATION_THREAD = "Image Animator"
