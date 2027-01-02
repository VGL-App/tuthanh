package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class QuestionFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<QuestionAction>()

    /** Presses the main button the way a learner who has looked at it does. */
    private fun press(text: String) {
        composeRule.passTapGuard()
        composeRule.onNodeWithText(text).assertIsEnabled().performClick()
    }

    private fun choose(text: String) = composeRule.onNodeWithText(text).performClick()

    @Test
    fun question_goesFromChoosingToTheNextOne() {
        val run = runOf(lessonOf(meaningOfThing("q1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        composeRule.onNodeWithContentDescription("Câu 1 trên 2").assertIsDisplayed()
        choose("đông và tây")
        press("Kiểm tra")
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertIsDisplayed()
        press("Làm lại")
        choose("đồ vật")
        press("Kiểm tra")
        composeRule.onNode(hasText("đồ vật") and hasText("Đúng")).assertIsSelected()
        press("Tiếp tục")
        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Câu 2 trên 2").assertIsDisplayed()

        val expected = listOf(
            QuestionAction.Check("q1", listOf(WRONG)),
            QuestionAction.Retry("q1"),
            QuestionAction.Check("q1", listOf(RIGHT)),
            QuestionAction.Next("q1"),
        )
        assertEquals(expected, actions)
    }

    @Test
    fun check_waitsForAChoiceThatCanStillChange() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        composeRule.onNodeWithText("Kiểm tra").assertIsDisplayed().assertIsNotEnabled()
        listOf("đông và tây", "phía đông", "đồ vật").forEach { choose(it) }
        composeRule.onNodeWithText("đồ vật").assertIsSelected()
        composeRule.onNodeWithText("phía đông").assertIsNotSelected()
        assertTrue("choosing is not answering: $actions", actions.isEmpty())
        press("Kiểm tra")
        assertEquals(listOf(QuestionAction.Check("q1", listOf(RIGHT))), actions)
    }

    @Test
    fun retry_startsWithNothingChosen() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }

        choose("phía đông")
        press("Kiểm tra")
        press("Làm lại")

        composeRule.onNodeWithText("phía đông").assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertDoesNotExist()
    }

    @Test
    fun nextQuestion_startsWithNothingChosen() {
        val run = runOf(lessonOf(meaningOfThing("q1"), meaningOfThing("q2")))
        composeRule.setContent { RunningFrame(run) }

        choose("đồ vật")
        press("Kiểm tra")
        press("Tiếp tục")

        composeRule.onNodeWithText("đồ vật").assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
    }

    @Test
    fun card_goesOnWithoutAnAnswer() {
        val run = runOf(lessonOf(card("c1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        press("Tiếp tục")

        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        assertEquals(listOf(QuestionAction.Next("c1")), actions)
    }

    /** The file of a card can come while the card is on screen. */
    @Test
    fun picture_showsOnceItsFileIsHere() {
        val path = AssetPath("images/v1/c1.webp")
        val files = mutableStateOf(LessonFilesState())
        val stage = asking(exercise = card("c1"), optionIds = emptyList())
        composeRule.setContent { StillFrame(stage, files = files.value) }

        listOf(null, FileState.Loading, FileState.Missing(AssetFailureReason.NETWORK)).forEach { state ->
            files.value = LessonFilesState(listOfNotNull(state).associateBy { path })
            composeRule.onNodeWithText("Thẻ c1").assertIsDisplayed()
            composeRule.onNodeWithText("Hình c1.webp").assertDoesNotExist()
        }
        files.value = LessonFilesState(mapOf(path to FileState.Ready(File("c1.webp"))))
        composeRule.onNodeWithText("Hình c1.webp").assertIsDisplayed()
    }

    @Test
    fun firstWrongTry_marksOnlyTheChoice() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)) }

        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).assertIsNotEnabled()
        composeRule.onNodeWithText("đồ vật").assertIsNotEnabled()
        composeRule.onAllNodesWithText("Đáp án", substring = true).fetchSemanticsNodes().let {
            assertTrue("the answer is not told", it.isEmpty())
        }
    }

    @Test
    fun lastWrongTry_marksTheChoiceAndTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).assertIsNotEnabled()
        composeRule.onNode(hasText("đồ vật") and hasText("Đáp án")).assertIsNotEnabled()
        composeRule.onNodeWithText("phía đông").assertIsNotEnabled()
    }

    @Test
    fun bar_leavesAndSwitchesPinyin() {
        var exits = 0
        val switched = mutableListOf<Boolean>()
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                QuestionFrame(
                    stage = asking(),
                    progress = LessonProgress(6, 14),
                    words = mapOf(thing.id to thing),
                    types = fakeTypes,
                    onAction = {},
                    onExit = { exits++ },
                    pinyinShown = false,
                    onPinyinShownChange = { switched += it },
                    files = LessonFilesState(),
                    audio = QuestionAudio.None,
                )
            }
        }

        composeRule.onNodeWithContentDescription("Thoát bài").performClick()
        composeRule.onNodeWithText("Pinyin").performClick()

        assertEquals(1, exits)
        assertEquals(listOf(true), switched)
        composeRule.onNodeWithText("dōng", useUnmergedTree = true).assertDoesNotExist()
    }

    /** Numbers of the design: the button has the same place in every state, and the panel is 280 high. */
    @Test
    fun parts_areWhereTheDesignHasThem() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        assertBounds("Tiếp tục", left = 16f, top = 807f, right = 395f, bottom = 859f)
        assertEquals(84f, composeRule.onNodeWithText("Từ này nghĩa là gì?").getUnclippedBoundsInRoot().top.value, 0.5f)
        val title = composeRule.onNodeWithText("Chưa đúng. Đáp án: đồ vật").getUnclippedBoundsInRoot()
        assertEquals("panel title", 609f, title.top.value, 2f)
    }

    @Test
    fun checkButton_isWhereTheDesignHasIt() {
        composeRule.setContent { StillFrame(asking()) }

        assertBounds("Kiểm tra", left = 16f, top = 807f, right = 395f, bottom = 859f)
    }

    /** A phone turned on its side with the camera at the left. */
    @Test
    fun everyPart_staysOutOfTheSideInset() {
        val stage = mutableStateOf(asking())
        composeRule.setContent { StillFrame(stage.value, windowInsets = WindowInsets(left = 48.dp)) }
        fun leftOf(text: String) = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot().left.value

        val exit = composeRule.onNodeWithContentDescription("Thoát bài").getUnclippedBoundsInRoot().left.value
        assertTrue("exit at $exit", exit >= 48f)
        assertEquals(64f, leftOf("Từ này nghĩa là gì?"), 0.5f)
        assertEquals(64f, leftOf("Kiểm tra"), 0.5f)

        stage.value = asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)
        assertEquals(64f, leftOf(WHY_WRONG), 0.5f)
        assertEquals(64f, leftOf("Làm lại"), 0.5f)
    }

    private fun assertBounds(text: String, left: Float, top: Float, right: Float, bottom: Float) {
        val bounds = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot()
        assertEquals("left", left, bounds.left.value, 0.5f)
        assertEquals("top", top, bounds.top.value, 0.5f)
        assertEquals("right", right, bounds.right.value, 0.5f)
        assertEquals("bottom", bottom, bounds.bottom.value, 0.5f)
    }
}
