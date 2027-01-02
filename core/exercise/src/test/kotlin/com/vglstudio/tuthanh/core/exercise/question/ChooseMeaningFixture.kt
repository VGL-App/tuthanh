package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.TextLayoutResult
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertTrue

internal val chooseMeaningTypes = ExerciseTypeRegistry(setOf(ChooseMeaning()))

internal val thanks = Word(
    id = "w_xiexie",
    hanzi = "谢谢",
    syllables = listOf(Syllable("谢", "xiè", "x", "ie", 4), Syllable("谢", "xie", "x", "ie", 5)),
    meaning = "cảm ơn",
    sinoVietnamese = null,
    audio = audioOf("xiexie"),
    hskLevel = 1,
)

internal val student = Word(
    id = "w_xuesheng",
    hanzi = "学生",
    syllables = listOf(Syllable("学", "xué", "x", "üe", 2), Syllable("生", "sheng", "sh", "eng", 5)),
    meaning = "học sinh",
    sinoVietnamese = null,
    audio = audioOf("xuesheng"),
    hskLevel = 1,
)

internal val lessonWords = listOf(thing, teacher.copy(audio = audioOf("laoshi")), thanks, student)

/** The second kind of question: only heard. */
internal fun meaningOfSound(id: String = "q6") =
    meaningOfThing(id).copy(prompt = MeaningPrompt.Listen(audioOf("dongxi"), thing.hanzi))

/** The third kind: the options are Chinese. */
internal fun wordForMeaning(meaning: String = "học sinh", wordIds: List<String> = listOf(student.id)) =
    ChooseMeaningExercise(
        id = "q6",
        wordIds = wordIds,
        explanation = "学生 là học sinh.",
        prompt = MeaningPrompt.Text(meaning),
        options = listOf(
            MeaningOption(RIGHT, OptionLabel.Hanzi("学生", "xuésheng"), whyWrong = null),
            MeaningOption(WRONG, OptionLabel.Hanzi("老师", "lǎoshī"), whyWrong = "老师 là thầy cô giáo."),
            MeaningOption(OTHER, OptionLabel.Hanzi("书", "shū"), whyWrong = null),
        ),
        answerId = RIGHT,
    )

internal fun meaningOfPhrase(hanzi: String, vararg words: Word) =
    meaningOfThing().copy(wordIds = words.map { it.id }, prompt = MeaningPrompt.Hanzi(hanzi, audioOf("phrase")))

/** One moment of a question of the real type. */
@Composable
internal fun ChoiceFrame(
    stage: LessonStage.Asking,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
    words: List<Word> = lessonWords,
    audio: QuestionAudio = ReadyAudio,
    pinyinShown: Boolean = true,
) = StillFrame(
    stage = stage,
    fontScale = fontScale,
    darkTheme = darkTheme,
    words = words,
    types = chooseMeaningTypes,
    audio = audio,
    pinyinShown = pinyinShown,
)

/** Everything a screen reader could say on this screen, in any part of any node. */
internal fun ComposeTestRule.everythingSaid(): String {
    fun SemanticsNode.said(): List<String> = listOfNotNull(
        config.getOrNull(SemanticsProperties.Text)?.joinToString(),
        config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(),
        config.getOrNull(SemanticsProperties.StateDescription),
        config.getOrNull(SemanticsProperties.PaneTitle),
        config.getOrNull(SemanticsProperties.TestTag),
    ) + children.flatMap { it.said() }
    return onAllNodes(SemanticsMatcher("is a root") { it.isRoot }, useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.said() }.joinToString("\n")
}

/** A word that is too wide for its line goes on the next one in the middle of its letters. */
internal fun ComposeTestRule.assertNoWordIsBroken() {
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .forEach { node ->
            val results = mutableListOf<TextLayoutResult>()
            runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
            val layout = results.single()
            val text = layout.layoutInput.text.text
            for (line in 0 until layout.lineCount - 1) {
                val end = layout.getLineEnd(line)
                val broken = text[end - 1].isPartOfAWord() && text[end].isPartOfAWord()
                assertTrue("\"$text\" is broken before \"${text.substring(end)}\"", !broken)
            }
        }
}

private fun Char.isPartOfAWord() = isLetterOrDigit() && !Character.isIdeographic(code)
