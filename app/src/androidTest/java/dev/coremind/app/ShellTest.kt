package dev.coremind.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.lifecycle.ViewModelProvider
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class ShellTest {
    @get:Rule
    val ui = createAndroidComposeRule<MainActivity>()

    private fun label(id: Int) = ui.activity.getString(id)

    private fun awaitShell() {
        val text = label(R.string.local)
        ui.waitUntil(timeoutMillis = 10_000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun navigate(id: Int) {
        val tab = (hasText(label(id)) or hasContentDescription(label(id))) and hasClickAction()
        ui.onNode(tab).performClick()
        ui.onNode(tab).assertIsSelected()
        ui.onNodeWithText(label(R.string.local)).assertExists()
    }

    @Test
    fun landscapeAndPortraitKeepNavigation() {
        awaitShell()
        val original = ui.activity.requestedOrientation
        try {
            for ((orientation, expected) in listOf(
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE to Configuration.ORIENTATION_LANDSCAPE,
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT to Configuration.ORIENTATION_PORTRAIT
            )) {
                ui.activityRule.scenario.onActivity { it.requestedOrientation = orientation }
                ui.waitUntil(10_000) {
                    ui.activity.resources.configuration.orientation == expected
                }
                awaitShell()
                listOf(R.string.models, R.string.assistants, R.string.performance,
                    R.string.settings, R.string.chat).forEach(::navigate)
            }
        } finally {
            ui.activityRule.scenario.onActivity { it.requestedOrientation = original }
        }
    }

    @Test
    fun chatWithProvisionedQwen() {
        awaitShell()
        val session = ui.runOnIdle { ViewModelProvider(ui.activity)[LocalSession::class.java] }
        assumeTrue(session.selected?.name?.endsWith("-74a4da8c9fdbcd15bd1f6d01.gguf") == true)
        ui.onNode(hasSetTextAction()).performTextReplacement("What is two plus two? Answer briefly.")
        ui.onNodeWithText(label(R.string.send)).performScrollTo().performClick()
        ui.waitUntil(60_000) { !session.busy && session.response.isNotBlank() }
        ui.onNodeWithText(label(R.string.reply)).performScrollTo().assertIsDisplayed()
        ui.onNodeWithText(session.response).assertExists()
    }

    @Test
    fun malformedChecksumBlocksPickerAcrossRotation() {
        awaitShell()
        navigate(R.string.models)
        ui.onNode(hasSetTextAction()).performTextReplacement("abc")
        ui.activityRule.scenario.recreate()
        awaitShell()
        ui.onNodeWithText(label(R.string.import_file)).assertIsNotEnabled()
        ui.onNode(hasSetTextAction()).performTextReplacement("ab".repeat(32))
        ui.onNodeWithText(label(R.string.import_file)).assertIsEnabled()
    }

    @Test
    fun navigateAllTabs() {
        awaitShell()
        navigate(R.string.models)
        ui.onNodeWithText(label(R.string.import_file)).assertHasClickAction()
        navigate(R.string.assistants)
        ui.onNodeWithText(label(R.string.save)).assertIsNotEnabled()
        navigate(R.string.performance)
        ui.onNodeWithText(label(R.string.refresh)).performScrollTo().performClick()
        navigate(R.string.settings)
        ui.onNodeWithText(label(R.string.black)).assertExists()
        navigate(R.string.chat)
    }

    @Test
    fun unsavedInstructionsSurviveRotationWithoutCommitting() {
        awaitShell()
        navigate(R.string.assistants)
        val text = "Keep replies concise. 123456"
        ui.onNode(hasSetTextAction()).performTextReplacement(text)
        ui.activityRule.scenario.recreate()
        awaitShell()
        ui.onNodeWithText(text).assertExists()
        ui.onNodeWithText(label(R.string.save)).assertIsEnabled()
    }

    @Test
    fun themeSurvivesRecreation() {
        awaitShell()
        navigate(R.string.settings)
        val original = Appearance.entries.first {
            ui.onNodeWithText(label(it.label)).fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Selected]
        }
        val target = if (original == Appearance.BLACK) Appearance.LIGHT else Appearance.BLACK
        try {
            choose(target)
            ui.activityRule.scenario.recreate()
            awaitShell()
            ui.onNodeWithText(label(target.label)).assertIsSelected()
        } finally {
            choose(original)
        }
    }

    private fun choose(mode: Appearance) {
        val text = label(mode.label)
        ui.onNodeWithText(text).performScrollTo().performClick()
        ui.waitUntil(timeoutMillis = 10_000) {
            ui.onAllNodes(hasText(text) and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
