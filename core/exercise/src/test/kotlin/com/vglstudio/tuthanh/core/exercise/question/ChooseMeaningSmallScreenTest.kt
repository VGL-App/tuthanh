package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.MAX_HANZI_SCALE
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every kind of question on the smallest screen, with the largest text of Android and the largest Chinese characters of
 * the app at once (spec lesson, KB-43).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class ChooseMeaningSmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun show(
        exercise: ChooseMeaningExercise,
        feedback: AnswerFeedback? = null,
        answer: String? = null,
        hanziScale: Float = MAX_HANZI_SCALE,
        pinyinShown: Boolean = true,
    ) = composeRule.setContent {
        CompositionLocalProvider(LocalHanziScale provides hanziScale) {
            ChoiceFrame(asking(feedback, answer, exercise), fontScale = 2f, pinyinShown = pinyinShown)
        }
    }

    private fun assertAllCanBeRead(vararg options: String, button: String) {
        composeRule.assertNoTextIsCut()
        composeRule.assertNoWordIsBroken()
        options.forEach { composeRule.onNode(hasText(it, substring = true)).performScrollTo().assertIsDisplayed() }
        val main = composeRule.onNodeWithText(button).assertIsDisplayed()
        assertEquals(main.getUnclippedBoundsInRoot(), main.getBoundsInRoot())
        assertTrue(main.getUnclippedBoundsInRoot().height.value >= 52f)
    }

    /** For the words among the options: [assertNoWordIsBroken] lets any two characters part, as a sentence may. */
    private fun assertOnOneLine(vararg words: String) = words.forEach { word ->
        val nodes = composeRule.onAllNodes(hasTextExactly(word), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("\"$word\" is there", nodes.isNotEmpty())
        nodes.forEach { node ->
            val results = mutableListOf<TextLayoutResult>()
            composeRule.runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
            assertEquals("lines of \"$word\"", 1, results.single().lineCount)
        }
    }

    private fun assertSoundCanBeReached(name: String) {
        val button = composeRule.onNodeWithContentDescription(name).performScrollTo().assertIsDisplayed()
        assertEquals(button.getUnclippedBoundsInRoot().height.value, button.getBoundsInRoot().height.value, 0.5f)
    }

    @Test
    fun hanzi() {
        show(meaningOfThing())
        assertAllCanBeRead("đồ vật", "đông và tây", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
    }

    @Test
    fun hanzi_wrongFinal() {
        show(meaningOfThing(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("Bạn chọn", "phía đông", button = "Tiếp tục")
    }

    @Test
    fun twoWords() {
        show(meaningOfPhrase("谢谢老师", thanks, teacher))
        assertAllCanBeRead("谢谢老师", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
    }

    @Test
    fun sentence() {
        show(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student))
        assertAllCanBeRead("谢谢老师，学生买东西。", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
    }

    @Test
    fun listen() {
        show(meaningOfSound())
        assertAllCanBeRead("đồ vật", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
        assertSoundCanBeReached("Nghe chậm")
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun listen_turned() {
        show(meaningOfSound())
        assertAllCanBeRead("đồ vật", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
        assertSoundCanBeReached("Nghe chậm")
    }

    @Test
    fun text() {
        show(wordForMeaning("đồ dùng học tập của học sinh"))
        assertAllCanBeRead("学生", "老师", "书", button = "Kiểm tra")
        assertOnOneLine("学生", "老师", "书")
    }

    @Test
    fun text_wrongFinal() {
        show(wordForMeaning(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("老师", "书", button = "Tiếp tục")
        assertOnOneLine("学生", "老师", "书")
        assertSoundCanBeReached("Nghe")
    }

    /** "Your answer" is the longest mark beside an option. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_wrongFinal() {
        show(meaningOfThing().withLongMeanings(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("đường nghiêng", "phía đông", button = "Continue")
        val answer = composeRule.onNodeWithText("đường nghiêng", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val mark = composeRule.onNodeWithText("Your answer", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("under the answer", mark.top >= answer.bottom)
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_text_wrongFinal() {
        show(wordForMeaning(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("老师", "书", button = "Continue")
        assertOnOneLine("学生", "老师", "书")
    }

    /**
     * At the usual size too: three characters and "Your answer" do not fit on one line with the largest text. Pinyin is
     * hidden because it cannot break, so it would move the mark by itself.
     */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_text_wordOfThreeCharacters() {
        show(taxiForStudent(), AnswerFeedback.WRONG_FINAL, WRONG, hanziScale = 1f, pinyinShown = false)
        assertAllCanBeRead("出租车", "书", button = "Continue")
        assertOnOneLine("学生", "出租车", "书")
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_text_wordOfThreeCharacters_largestHanzi() {
        show(taxiForStudent(), AnswerFeedback.WRONG_FINAL, WRONG, pinyinShown = false)
        assertAllCanBeRead("出租车", "书", button = "Continue")
        assertOnOneLine("学生", "出租车", "书")
    }

    /** The wrong option is a word of three characters. */
    private fun taxiForStudent() = wordForMeaning().let { question ->
        val taxi = MeaningOption(WRONG, OptionLabel.Hanzi("出租车", "chūzūchē"), whyWrong = "出租车 là xe taxi.")
        question.copy(options = question.options.map { if (it.id == WRONG) taxi else it })
    }

    /** "nghiêng" is as long as a syllable of Vietnamese gets. */
    private fun ChooseMeaningExercise.withLongMeanings() = copy(
        options = listOf(
            MeaningOption(RIGHT, OptionLabel.Meaning("nghiên cứu sinh ở trường đại học"), whyWrong = null),
            MeaningOption(WRONG, OptionLabel.Meaning("đường nghiêng"), whyWrong = WHY_WRONG),
            MeaningOption(OTHER, OptionLabel.Meaning("phía đông"), whyWrong = null),
        ),
    )
}
