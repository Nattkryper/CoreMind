package dev.coremind.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
