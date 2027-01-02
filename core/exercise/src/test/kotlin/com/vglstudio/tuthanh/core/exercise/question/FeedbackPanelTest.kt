package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Everything the panel says, in order, in each state. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class FeedbackPanelTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val panel = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    private fun panelTexts() = composeRule.onNode(panel, useUnmergedTree = true).fetchSemanticsNode().texts()

    private fun assertPanelSays(vararg texts: String) = assertEquals(texts.toList(), panelTexts().map { it.text })

    private fun panelHeight() = composeRule.onNode(panel).getUnclippedBoundsInRoot().height.value

    @Test
    fun correct_explains() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT)) }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wrongFirst_saysWhyButNotTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)) }

        assertPanelSays("Chưa đúng, thử lại nhé", WHY_WRONG, "Làm lại")
        assertEquals(184f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun wrongFirst_withoutAReason_leavesNoGap() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = OTHER)) }

        assertPanelSays("Chưa đúng, thử lại nhé", "Làm lại")
        assertEquals(128f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun wrongFinal_tellsTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wrongFinal_withoutAnExplanation_saysWhyTheChoiceIsWrong() {
        val exercise = meaningOfThing(explanation = null)
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = exercise), words = emptyList())
        }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", WHY_WRONG, "Tiếp tục")
    }

    @Test
    fun wrongFinal_withABlankExplanation_saysWhyTheChoiceIsWrong() {
        val exercise = meaningOfThing(explanation = "")
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = exercise), words = emptyList())
        }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", WHY_WRONG, "Tiếp tục")
    }

    @Test
    fun sameMeaning_onlyShowsTheReading() {
        val teacher = thing.withReading(SinoVietnamese("lão sư", note = "老师 là thầy cô giáo.", sameMeaning = true))
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT), words = listOf(teacher))
        }

        assertPanelSays("Đúng", "Hán Việt", "lão sư", "老师 là thầy cô giáo.", EXPLANATION, "Tiếp tục")
        assertEquals(listOf("老师"), chineseIn("老师 là thầy cô giáo."))
    }

    @Test
    fun twoWordsWithAReading_eachSaysWhoseItIs() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher),
            )
        }

        val ofThing = "Hán Việt lệch nghĩa: 东西"
        val ofTeacher = "Hán Việt: 老师"
        assertPanelSays("Đúng", ofThing, MISMATCH, ofTeacher, "lão sư", EXPLANATION, "Tiếp tục")
        assertEquals(listOf("东西"), chineseIn(ofThing))
        assertEquals(listOf("老师"), chineseIn(ofTeacher))
    }

    @Test
    fun twoWordsOneReading_namesNoWord() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher.withReading(null)),
            )
        }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wordListedTwice_isExplainedOnce() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, thing.id))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise)) }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun withoutReadingAndExplanation_onlySaysRight() {
        val exercise = meaningOfThing(explanation = null)
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing.withReading(null)),
            )
        }

        assertPanelSays("Đúng", "Tiếp tục")
        assertEquals(128f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun chineseInTheTitleAndTheExplanation_isReadAsChinese() {
        val types = ExerciseTypeRegistry(setOf(ChineseAnswer()))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG), types = types) }

        assertEquals(listOf("老师"), chineseIn("Chưa đúng. Đáp án: 老师"))
        assertEquals(listOf("西"), chineseIn(EXPLANATION))
    }

    @Test
    fun typeWithoutOneAnswer_onlySaysWrong() {
        val types = ExerciseTypeRegistry(setOf(NoSingleAnswer()))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG), types = types) }

        assertEquals("Chưa đúng", panelTexts().first().text)
    }

    private fun chineseIn(text: String): List<String> {
        val shown = panelTexts().single { it.text == text }
        return shown.spanStyles
            .filter { it.item.localeList == LocaleList("zh-Hans") }
            .map { shown.text.substring(it.start, it.end) }
    }

    private class ChineseAnswer : FakeChoice() {
        @Composable
        override fun rightAnswer(exercise: ChooseMeaningExercise) = "老师"
    }

    private class NoSingleAnswer : FakeChoice() {
        @Composable
        override fun rightAnswer(exercise: ChooseMeaningExercise): String? = null
    }

    private companion object {
        const val MISMATCH = "Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”."
        const val NAVIGATION_BAR = 24f

        fun Word.withReading(reading: SinoVietnamese?) = copy(sinoVietnamese = reading)
    }
}
