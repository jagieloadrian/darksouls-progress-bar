package com.github.jagieloadrian.darksoulsprogressbar.settings

import com.github.jagieloadrian.darksoulsprogressbar.model.ConfigPanelResult
import com.github.jagieloadrian.darksoulsprogressbar.ui.DSPluginConfiguratorApi
import com.github.jagieloadrian.darksoulsprogressbar.utils.Names.SETTINGS_NAME
import com.intellij.openapi.application.Application
import com.intellij.openapi.application.ApplicationManager
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.spyk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import javax.swing.JCheckBox
import javax.swing.JPanel

class DSPluginConfigurableTest {
    private val persistence = mockk<DSPersistentState>(relaxed = true)
    private val configPanel = mockk<DSPluginConfiguratorApi>()
    private val published = mutableListOf<DSPersistentState>()
    private val publisher =
        object : DSSettingsListener {
            override fun settingsChanged(newState: DSPersistentState) {
                published += newState
            }
        }
    private val application = mockk<Application>(relaxed = true)

    private lateinit var panelCheckBox1: JCheckBox
    private lateinit var panelCheckBox2: JCheckBox
    private lateinit var animationCheckBox: JCheckBox

    @BeforeEach
    fun setup() {
        mockkStatic(ApplicationManager::class)
        every { ApplicationManager.getApplication() } returns application
        every { application.messageBus.syncPublisher(DSSettingsListener.TOPIC) } returns publisher

        panelCheckBox1 = JCheckBox("Red circle")
        panelCheckBox2 = JCheckBox("Blue square")
        animationCheckBox = spyk(JCheckBox("Animate on failed build"))

        every {
            configPanel.getPanel(any(), persistence, any())
        } answers {
            val assignLambda = arg<(String, JCheckBox) -> Unit>(2)
            assignLambda("/icons/red.svg", panelCheckBox1)
            assignLambda("/icons/blue.svg", panelCheckBox2)

            ConfigPanelResult(panel = mockk<JPanel>(), animationCheckBox = animationCheckBox)
        }

        every { persistence.iconPaths } returns mutableSetOf()
        every { persistence.animateOnFailedBuild } returns false
    }

    @Test
    fun `should return settings name when display name is requested`() {
        // given
        val configurable = DSPluginConfigurable(configPanel, persistence)

        // when
        val result = configurable.displayName

        // then
        result shouldBe SETTINGS_NAME
    }

    @Test
    fun `should build panel and listen to animation checkbox when component is created`() {
        // given
        val configurable = DSPluginConfigurable(configPanel, persistence)

        // when
        configurable.createComponent()

        // then
        verify(exactly = 1) { configPanel.getPanel(any(), persistence, any()) }
        animationCheckBox.actionListeners shouldHaveSize 1
    }

    @Test
    fun `should be modified when icon checkbox is toggled`() {
        // given
        val configurable = DSPluginConfigurable(configPanel, persistence)
        configurable.createComponent()

        // when
        panelCheckBox1.isSelected = true

        // then
        configurable.isModified() shouldBe true
    }

    @Test
    fun `should restore checkboxes from persistence when reset`() {
        // given
        val configurable = DSPluginConfigurable(configPanel, persistence)
        configurable.createComponent()
        panelCheckBox1.isSelected = true
        panelCheckBox2.isSelected = false
        animationCheckBox.isSelected = false
        every { persistence.iconPaths } returns mutableSetOf("/icons/blue.svg")
        every { persistence.animateOnFailedBuild } returns true

        // when
        configurable.reset()

        // then
        panelCheckBox1.isSelected shouldBe false
        panelCheckBox2.isSelected shouldBe true
        animationCheckBox.isSelected shouldBe true
    }

    @Test
    fun `should be modified when animation checkbox is clicked`() {
        // given
        val configurable = DSPluginConfigurable(configPanel, persistence)
        configurable.createComponent()

        // when
        animationCheckBox.doClick()

        // then
        configurable.isModified() shouldBe true
    }

    @Test
    fun `should save selection and notify listeners when applied`() {
        // given
        val configurable = DSPluginConfigurable(configPanel, persistence)
        configurable.createComponent()
        panelCheckBox1.isSelected = true

        // when
        configurable.apply()

        // then
        verify { persistence.iconPaths = mutableSetOf("/icons/red.svg") }
        verify { persistence.animateOnFailedBuild = false }
        published.single() shouldBeSameInstanceAs persistence
    }

    @Test
    fun `should reload animation setting when reset before component is created`() {
        // given
        val configurable = DSPluginConfigurable(configPanel, persistence)
        every { persistence.animateOnFailedBuild } returns true

        // when
        configurable.reset()

        // then
        configurable.isModified() shouldBe false
    }
}
