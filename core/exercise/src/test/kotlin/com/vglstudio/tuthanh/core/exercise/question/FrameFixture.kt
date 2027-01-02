package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/** The word, options and texts of the design, `LessonScreen_wrong-first_light.md` and its neighbours. */
internal val thing = Word(
    id = "w_dongxi",
    hanzi = "东西",
    syllables = listOf(Syllable("东", "dōng", "d", "ong", 1), Syllable("西", "xi", "x", "i", 5)),
    meaning = "đồ vật",
    sinoVietnamese = SinoVietnamese("đông tây", note = null, sameMeaning = false),
    audio = audioOf("dongxi"),
    hskLevel = 1,
)

internal val teacher = Word(
    id = "w_laoshi",
    hanzi = "老师",
    syllables = listOf(Syllable("老", "lǎo", "l", "ao", 3), Syllable("师", "shī", "sh", "i", 1)),
    meaning = "thầy cô giáo",
    sinoVietnamese = SinoVietnamese("lão sư", note = null, sameMeaning = true),
    audio = null,
    hskLevel = 1,
)

internal const val RIGHT = "right"
internal const val WRONG = "wrong"
internal const val OTHER = "other"
internal const val WHY_WRONG = "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác."
internal const val EXPLANATION = "Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật."

/** [OTHER] is wrong and the lesson does not say why. */
internal fun meaningOfThing(id: String = "q6", explanation: String? = EXPLANATION) = ChooseMeaningExercise(
    id = id,
    wordIds = listOf(thing.id),
    explanation = explanation,
    prompt = MeaningPrompt.Hanzi(thing.hanzi, audioOf("dongxi")),
    options = listOf(
        MeaningOption(RIGHT, OptionLabel.Meaning("đồ vật"), whyWrong = null),
        MeaningOption(WRONG, OptionLabel.Meaning("đông và tây"), whyWrong = WHY_WRONG),
        MeaningOption(OTHER, OptionLabel.Meaning("phía đông"), whyWrong = null),
    ),
    answerId = RIGHT,
)

/** A type for the tests of the frame, which must not depend on how a real type looks. */
internal open class FakeChoice : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) {
        (question.exercise.prompt as? MeaningPrompt.Listen)?.let { return Listening(question, it) }
        QuestionTitle("Từ này nghĩa là gì?")
        question.exercise.wordIds.mapNotNull { question.words[it] }.forEach { word ->
            SoundsWithNotice(question.audio, listOfNotNull(word.audio?.let { Sound(it) })) {
                ToneWordHeadline(
                    syllables = word.toneSyllables,
                    showPinyin = question.showPinyin,
                    feedbackOpen = question.feedback != null,
                    trailing = { word.audio?.let { SoundButton(question.audio, Sound(it), name = "Nghe") } },
                )
            }
        }
        AnswerOptions(question) { Text(question.exercise.labelOf(it)) }
    }

    /** Both buttons a question can have for one file. */
    @Composable
    private fun Listening(question: Question<ChooseMeaningExercise>, prompt: MeaningPrompt.Listen) {
        QuestionTitle("Nghe rồi chọn nghĩa")
        val sounds = listOf(Sound(prompt.audio), Sound(prompt.audio, slow = true))
        SoundsWithNotice(question.audio, sounds) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                SoundButton(question.audio, sounds.first())
                SoundTextButton(question.audio, sounds.last())
            }
        }
        AnswerOptions(question) { Text(question.exercise.labelOf(it)) }
    }

    @Composable
    override fun rightAnswer(exercise: ChooseMeaningExercise): String? = exercise.labelOf(exercise.answerId)

    override fun whyWrong(exercise: ChooseMeaningExercise, answer: List<String>): String? =
        exercise.options.firstOrNull { it.id in answer }?.whyWrong
}

private fun ChooseMeaningExercise.labelOf(optionId: String): String =
    when (val label = options.first { it.id == optionId }.label) {
        is OptionLabel.Meaning -> label.text
        is OptionLabel.Hanzi -> label.hanzi
    }

internal class FakeCard : ExerciseType<IntroExercise> {
    override val type = ExerciseTypes.INTRO

    @Composable
    override fun Content(question: Question<IntroExercise>) {
        QuestionTitle("Thẻ ${question.exercise.id}")
        question.exercise.blocks.filterIsInstance<IntroBlock.WordCard>().forEach { card ->
            card.image?.let { question.imageOf(it) }?.let { Text("Hình ${it.name}") }
        }
    }
}

internal val fakeTypes = ExerciseTypeRegistry(setOf(FakeChoice(), FakeCard()))

internal object ReadyAudio : QuestionAudio {
    override fun stateOf(sound: Sound) = AudioButtonState.Idle

    override fun onTap(sound: Sound) = Unit
}

/** What the lesson screen does with a run. Every action is also kept in [actions]. */
@Composable
internal fun RunningFrame(
    run: LessonRun,
    words: Map<String, Word> = mapOf(thing.id to thing),
    actions: MutableList<QuestionAction> = mutableListOf(),
    fontScale: Float = 1f,
    files: LessonFilesState = LessonFilesState(),
    types: ExerciseTypeRegistry = fakeTypes,
    audioOf: @Composable (Exercise) -> QuestionAudio = { QuestionAudio.None },
) {
    val state by run.state.collectAsState()
    val stage = state.stage as? LessonStage.Asking ?: return
    var pinyinShown by remember { mutableStateOf(true) }
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
        AppTheme(darkTheme = false) {
            QuestionFrame(
                stage = stage,
                progress = state.progress,
                words = words,
                types = types,
                onAction = { action ->
                    actions += action
                    when (action) {
                        is QuestionAction.Check -> run.answer(action.exerciseId, action.answer)
                        is QuestionAction.Retry -> run.retry()
                        is QuestionAction.Next -> run.next(action.exerciseId)
                        is QuestionAction.Skip -> run.skipForMissingFile(action.exerciseId)
                    }
                },
                onExit = {},
                pinyinShown = pinyinShown,
                onPinyinShownChange = { pinyinShown = it },
                files = files,
                audio = audioOf(stage.exercise),
            )
        }
    }
}

internal fun asking(
    feedback: AnswerFeedback? = null,
    answer: String? = null,
    exercise: Exercise = meaningOfThing(),
    optionIds: List<String> = listOf(RIGHT, WRONG, OTHER),
) = LessonStage.Asking(
    exercise = exercise,
    tryNumber = if (feedback == AnswerFeedback.WRONG_FINAL) 2 else 1,
    optionIds = optionIds,
    answer = listOfNotNull(answer),
    feedback = feedback,
)

/** One moment of question 6 of 14, with the system bars of the design. */
@Composable
internal fun StillFrame(
    stage: LessonStage.Asking,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
    words: List<Word> = listOf(thing),
    types: ExerciseTypeRegistry = fakeTypes,
    files: LessonFilesState = LessonFilesState(),
    audio: QuestionAudio = ReadyAudio,
    windowInsets: WindowInsets = WindowInsets(top = 24.dp, bottom = 24.dp),
    pinyinShown: Boolean = true,
) {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = darkTheme) {
            QuestionFrame(
                stage = stage,
                progress = LessonProgress(current = 6, total = 14),
                words = words.associateBy { it.id },
                types = types,
                onAction = {},
                onExit = {},
                pinyinShown = pinyinShown,
                onPinyinShownChange = {},
                files = files,
                audio = audio,
                windowInsets = windowInsets,
            )
        }
    }
}

/** The live region of the answer. The other ones, under the buttons to listen, scroll with the question. */
internal val panelRegion =
    SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
        !hasAnyAncestor(hasScrollAction())

/** Waits until the main button takes taps again. */
internal fun ComposeTestRule.passTapGuard() = mainClock.advanceTimeBy(600)

/** Texts under this node, in the order a screen reader goes through them. */
internal fun SemanticsNode.texts(): List<AnnotatedString> =
    config.getOrNull(SemanticsProperties.Text).orEmpty() + children.flatMap { it.texts() }

/** Every drawn text has the room it needs, on as many lines as it takes. */
internal fun ComposeTestRule.assertNoTextIsCut() {
    val nodes = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
    assertTrue("there is text", nodes.isNotEmpty())
    nodes.forEach { node ->
        val name = node.texts().joinToString()
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("$name is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        repeat(layout.lineCount) { assertFalse("$name line $it has an ellipsis", layout.isLineEllipsized(it)) }
        if (layout.lineCount == 1) {
            val needed = layout.multiParagraph.intrinsics.maxIntrinsicWidth
            assertTrue("$name needs $needed px", needed <= node.size.width)
        }
    }
}
