package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ChooseMeaningTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val taps = mutableListOf<Sound>()
    private var soundState = AudioButtonState.Idle
    private val audio = object : QuestionAudio {
        override fun stateOf(sound: Sound) = soundState

        override fun onTap(sound: Sound) {
            taps += sound
        }
    }

    /** Shows [exercise] and gives the way to go on to another moment of it. */
    private fun show(exercise: ChooseMeaningExercise, pinyinShown: Boolean = true): (AnswerFeedback?, String?) -> Unit {
        val stage = mutableStateOf(asking(exercise = exercise))
        composeRule.setContent { ChoiceFrame(stage.value, audio = audio, pinyinShown = pinyinShown) }
        return { feedback, answer ->
            stage.value = asking(feedback, answer, exercise)
            composeRule.waitForIdle()
        }
    }

    private fun topOf(text: String) = boundsOf(text).top.value

    private fun boundsOf(text: String) =
        composeRule.onNode(hasText(text, substring = true) and isInTheQuestion).getUnclippedBoundsInRoot()

    private val isInTheQuestion = hasAnyAncestor(panelRegion).not()

    private val panelTop: Float get() = composeRule.onNode(panelRegion).getUnclippedBoundsInRoot().top.value

    /** The drawn characters [hanzi], in the order of the sentence, each with its place on screen. */
    private fun drawn(hanzi: String): List<Pair<Char, DpRect>> {
        fun SemanticsNode.all(): List<SemanticsNode> = listOf(this) + children.flatMap { it.all() }
        return composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode().all().mapNotNull { node ->
            val text = node.config.getOrNull(SemanticsProperties.Text)?.singleOrNull()?.text
            val character = text?.singleOrNull()?.takeIf { it in hanzi } ?: return@mapNotNull null
            val bounds = with(node.layoutInfo.density) {
                node.boundsInRoot.run { DpRect(left.toDp(), top.toDp(), right.toDp(), bottom.toDp()) }
            }
            character to bounds
        }
    }

    private fun assertOnOneLine(word: String) {
        val drawn = drawn(word)
        assertEquals(word, drawn.map { it.first }.joinToString(""))
        assertEquals("$word is on one line", 1, drawn.map { it.second.bottom }.distinct().size)
    }

    @Test
    fun hanzi_showsTheWordItsSoundAndTheMeanings() {
        show(meaningOfThing())

        composeRule.onNodeWithText("Từ này nghĩa là gì?").assertIsDisplayed()
        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        listOf("đồ vật", "đông và tây", "phía đông").forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
        composeRule.onNodeWithContentDescription("Nghe").performClick()

        assertEquals(listOf(Sound(audioOf("dongxi"))), taps)
    }

    @Test
    fun hanzi_pinyinFollowsTheSwitch() {
        show(meaningOfThing(), pinyinShown = false)

        composeRule.onNodeWithText("东西").assertIsDisplayed()
        assertFalse(composeRule.everythingSaid().contains("dōng"))
    }

    /** Only the prompt is asked about. The other words of the question are there for the panel. */
    @Test
    fun hanzi_otherWordsOfTheQuestionStayOut() {
        show(meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id)))

        assertFalse(composeRule.everythingSaid().contains("老师"))
    }

    /** A character the lesson has no word for still shows, without a reading. */
    @Test
    fun hanzi_withoutItsWord_stillShows() {
        show(meaningOfPhrase("买书", thing))

        composeRule.onNodeWithText("买书").assertIsDisplayed()
        assertTrue("large", boundsOf("买书").height > 100.dp)
    }

    /** "This word" over a sentence would be wrong, whether it is read or heard. */
    @Test
    fun title_tellsAWordFromASentence() {
        val stage = mutableStateOf(asking())
        composeRule.setContent { ChoiceFrame(stage.value, audio = audio) }
        fun assertTitles(read: String, heard: String, phrase: ChooseMeaningExercise) {
            val hanzi = (phrase.prompt as MeaningPrompt.Hanzi).hanzi
            stage.value = asking(exercise = phrase)
            composeRule.onNodeWithText(read).assertIsDisplayed()
            val listening = phrase.copy(prompt = MeaningPrompt.Listen(audioOf("phrase"), hanzi))
            stage.value = asking(exercise = listening)
            composeRule.onNodeWithText(heard).assertIsDisplayed()
            stage.value = asking(AnswerFeedback.CORRECT, RIGHT, listening)
            composeRule.onNodeWithText(heard).assertIsDisplayed()
        }

        listOf(
            meaningOfPhrase("谢谢老师", thanks, teacher),
            meaningOfPhrase("谢谢，老师！", thanks, teacher),
            // Only what is asked about has its word; 是 is a word of its own all the same.
            meaningOfPhrase("是老师", teacher),
        ).forEach { assertTitles("Câu này nghĩa là gì?", "Câu bạn nghe có nghĩa là gì?", it) }
        listOf(
            meaningOfPhrase("老师", teacher),
            meaningOfPhrase("老师！", teacher),
            meaningOfPhrase("老师", teacher, thing),
            // Without any word nothing tells how many there are.
            meaningOfPhrase("买书", thing),
            meaningOfPhrase("买书，买书！", thing),
        ).forEach { assertTitles("Từ này nghĩa là gì?", "Từ bạn nghe có nghĩa là gì?", it) }
    }

    @Test
    fun listen_keepsTheWordBackUntilTheQuestionIsOver() {
        val goOn = show(meaningOfSound())
        fun wordIsSaid() = listOf("东", "西", "dōng").any { it in composeRule.everythingSaid() }

        composeRule.onNodeWithText("Từ bạn nghe có nghĩa là gì?").assertIsDisplayed()
        listOf("đồ vật", "đông và tây", "phía đông").forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
        assertFalse("while choosing", wordIsSaid())
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        assertFalse("after a first wrong try", wordIsSaid())
        goOn(AnswerFeedback.WRONG_FINAL, WRONG)
        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        goOn(null, null)
        assertFalse("at the next try", wordIsSaid())
        goOn(AnswerFeedback.CORRECT, RIGHT)
        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nghe").assertIsDisplayed()
    }

    @Test
    fun listen_hasTheSoundAtTwoSpeeds() {
        show(meaningOfSound())

        composeRule.onNodeWithContentDescription("Nghe").performClick()
        composeRule.onNodeWithContentDescription("Nghe chậm").performClick()

        assertEquals(listOf(Sound(audioOf("dongxi")), Sound(audioOf("dongxi"), slow = true)), taps)
    }

    /** Numbers of `ListenPrompt` in the design, `LessonScreen_tone-contrast_light.md`. */
    @Test
    fun listen_hasALargeButtonInTheMiddle() {
        show(meaningOfSound())

        val large = composeRule.onNodeWithContentDescription("Nghe").getUnclippedBoundsInRoot()
        val slow = composeRule.onNodeWithContentDescription("Nghe chậm").getUnclippedBoundsInRoot()
        assertEquals(140f, large.width.value, 0.5f)
        assertEquals(140f, large.height.value, 0.5f)
        assertEquals(205.5f, (large.left + large.right).value / 2, 0.5f)
        assertEquals(205.5f, (slow.left + slow.right).value / 2, 0.5f)
        assertEquals(16f, (slow.top - large.bottom).value, 0.5f)
    }

    @Test
    fun text_offersWordsWithTheirReading() {
        show(wordForMeaning())

        composeRule.onNodeWithText("Từ nào có nghĩa này?").assertIsDisplayed()
        composeRule.onNodeWithText("học sinh").assertIsDisplayed()
        listOf("学生" to "xuésheng", "老师" to "lǎoshī", "书" to "shū").forEach { (hanzi, pinyin) ->
            composeRule.onNode(hasText(hanzi) and hasText(pinyin)).assertIsDisplayed()
            val upper = composeRule.onNodeWithText(hanzi, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val lower = composeRule.onNodeWithText(pinyin, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals("$pinyin is under its word", 4f, (lower.top - upper.bottom).value, 0.5f)
            assertEquals(upper.left.value, lower.left.value, 0.5f)
        }
    }

    @Test
    fun text_pinyinFollowsTheSwitch() {
        show(wordForMeaning(), pinyinShown = false)

        composeRule.onNodeWithText("学生").assertIsDisplayed()
        val said = composeRule.everythingSaid()
        listOf("xuésheng", "lǎoshī", "shū").forEach { assertFalse(it, it in said) }
    }

    @Test
    fun text_optionsAreReadAsChinese() {
        show(wordForMeaning())

        val option = composeRule.onNodeWithText("学生", useUnmergedTree = true).fetchSemanticsNode().texts().single()
        assertTrue(option.spanStyles.any { it.item.localeList == LocaleList("zh-Hans") && it.end - it.start == 2 })
    }

    /** To hear the word while choosing would tell which one it is. */
    @Test
    fun text_canOnlyBeHeardOnceItIsOver() {
        val goOn = show(wordForMeaning())
        val speaker = composeRule.onNodeWithContentDescription("Nghe")

        speaker.assertDoesNotExist()
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        speaker.assertDoesNotExist()
        goOn(AnswerFeedback.WRONG_FINAL, WRONG)
        speaker.performClick()
        assertEquals(listOf(Sound(audioOf("xuesheng"))), taps)
        composeRule.onNodeWithText("Chưa đúng. Đáp án: 学生").assertIsDisplayed()
    }

    @Test
    fun text_ofTwoWords_namesEachSound() {
        val goOn = show(wordForMeaning("cảm ơn học sinh", listOf(thanks.id, student.id)))
        goOn(AnswerFeedback.CORRECT, RIGHT)

        composeRule.onNodeWithContentDescription("Nghe 谢谢").performClick()
        composeRule.onNodeWithContentDescription("Nghe 学生").performClick()

        assertEquals(listOf(Sound(audioOf("xiexie")), Sound(audioOf("xuesheng"))), taps)
    }

    @Test
    fun text_wordWithoutSound_hasNoButton() {
        val silent = student.copy(audio = null)
        composeRule.setContent {
            ChoiceFrame(asking(AnswerFeedback.CORRECT, RIGHT, wordForMeaning()), words = listOf(silent))
        }

        composeRule.onAllNodesWithContentDescription("Nghe").fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }
    }

    @Test
    fun wrongAnswer_saysWhyOfTheChosenOption() {
        val goOn = show(meaningOfThing(explanation = null))

        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        composeRule.onNodeWithText(WHY_WRONG).assertIsDisplayed()
        goOn(AnswerFeedback.WRONG_FIRST, OTHER)
        composeRule.onNodeWithText(WHY_WRONG).assertDoesNotExist()
        goOn(AnswerFeedback.WRONG_FINAL, WRONG)
        composeRule.onNodeWithText("Chưa đúng. Đáp án: đồ vật").assertIsDisplayed()
        composeRule.onNodeWithText(WHY_WRONG).assertIsDisplayed()
    }

    /** The word stands in the middle of the room left over, and moves up when the panel needs that room. */
    @Test
    fun parts_standWhereTheDesignHasThem() {
        val goOn = show(meaningOfThing())

        val title = boundsOf("Từ này nghĩa là gì?")
        val word = boundsOf("东西")
        val first = boundsOf("đồ vật")
        assertEquals(84f, title.top.value, 0.5f)
        val above = word.top - title.bottom
        val below = first.top - word.bottom
        assertEquals("in the middle", above.value, below.value, 1f)
        assertTrue("there is room", above > 80.dp)
        assertEquals("options end above the button", 783f, boundsOf("phía đông").bottom.value, 0.5f)
        goOn(AnswerFeedback.CORRECT, RIGHT)
        assertEquals(124f, topOf("东西"), 0.5f)
        assertEquals(376f, topOf("đồ vật"), 1f)
    }

    private fun assertOptionsAreAboveThePanel() {
        val last = boundsOf("phía đông").bottom.value
        assertTrue("options end at $last, panel starts at $panelTop", last <= panelTop)
    }

    @Test
    fun twoWords_leaveTheOptionsInSight() {
        val goOn = show(meaningOfPhrase("谢谢老师", thanks, teacher))
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)

        composeRule.onNodeWithText("谢谢老师, xièxielǎoshī").assertIsDisplayed()
        assertOptionsAreAboveThePanel()
    }

    @Test
    fun sentence_leavesTheOptionsInSight() {
        val goOn = show(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student))
        val speaker = composeRule.onNodeWithContentDescription("Nghe").assertIsDisplayed()
        val sentence = boundsOf("谢谢老师")
        assertTrue("beside the sentence", sentence.right <= speaker.getUnclippedBoundsInRoot().left)

        goOn(AnswerFeedback.WRONG_FIRST, WRONG)

        composeRule.onNodeWithText("谢谢老师，学生买东西。").assertIsDisplayed()
        composeRule.onNodeWithText("lǎo", useUnmergedTree = true).assertExists()
        assertOptionsAreAboveThePanel()
        speaker.performClick()
        assertEquals(listOf(Sound(audioOf("phrase"))), taps)
    }

    /** 东 alone would fit at the end of the first line. */
    @Test
    fun sentence_breaksBetweenWords() {
        show(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student))

        listOf("老师，", "学生", "东西。").forEach(::assertOnOneLine)
        val (first, last) = drawn("老东").map { it.second }
        assertTrue("there are two lines", last.top > first.bottom)
    }

    /** With the largest text two of these wide syllables fit on a line, and the second one begins a word. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun twoWords_breakBetweenWords() {
        fun wordOf(vararg syllables: Syllable) =
            thing.copy(syllables[0].hanzi, syllables.joinToString("") { it.hanzi }, syllables.toList())
        val install = wordOf(Syllable("装", "zhuāng", "zh", "uang", 1))
        val window = wordOf(Syllable("窗", "chuāng", "ch", "uang", 1), Syllable("户", "hu", "h", "u", 5))
        composeRule.setContent {
            ChoiceFrame(
                stage = asking(exercise = meaningOfPhrase("装窗户", install, window)),
                fontScale = 2f,
                words = listOf(install, window),
            )
        }

        assertOnOneLine("窗户")
        val (first, last) = drawn("装窗").map { it.second }
        assertTrue("there are two lines", last.top > first.bottom)
    }

    /** The panel takes room from the word, not from the options. */
    @Test
    @Config(qualifiers = "vi-w411dp-h640dp-xxhdpi")
    fun hanzi_onALowWindow_isSmallerWhileThePanelIsOpen() {
        val goOn = show(meaningOfThing())
        val before = boundsOf("东西").height
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        val after = boundsOf("东西").height

        assertTrue("$before before, $after after", after < before)
    }

    /** Every kind of question says why there is nothing to hear, and the kind in words only once it has a button. */
    @Test
    fun missingSound_isSaidInWords() {
        soundState = AudioButtonState.Failed
        val stage = mutableStateOf(asking(exercise = meaningOfThing()))
        composeRule.setContent { ChoiceFrame(stage.value, audio = audio) }
        fun underTheButton(exercise: ChooseMeaningExercise, name: String, feedback: AnswerFeedback? = null) {
            stage.value = asking(feedback, feedback?.let { RIGHT }, exercise)
            val notice = composeRule.onNodeWithText(NOTICE).assertIsDisplayed().getUnclippedBoundsInRoot()
            val button = composeRule.onNodeWithContentDescription(name).getUnclippedBoundsInRoot()
            assertTrue("$notice is under $button", notice.top >= button.bottom)
        }

        underTheButton(meaningOfThing(), "Thử lại, Nghe")
        underTheButton(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student), "Thử lại, Nghe")
        underTheButton(meaningOfSound(), "Thử lại, Nghe chậm")
        stage.value = asking(exercise = wordForMeaning())
        composeRule.onNodeWithText(NOTICE).assertDoesNotExist()
        underTheButton(wordForMeaning(), "Thử lại, Nghe", AnswerFeedback.CORRECT)
    }

    /** The buttons of this kind are in the middle, so the words are too. */
    @Test
    fun listen_missingSound_isSaidInTheMiddle() {
        soundState = AudioButtonState.Failed
        show(meaningOfSound())

        val results = mutableListOf<TextLayoutResult>()
        val notice = composeRule.onNodeWithText(NOTICE)
        notice.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        val layout = results.single()
        val middle = (layout.getLineLeft(0) + layout.getLineRight(0)) / 2
        assertEquals(layout.size.width / 2f, middle, 1f)
        assertEquals(205.5f, notice.getUnclippedBoundsInRoot().run { left + right }.value / 2, 0.5f)
    }

    @Test
    fun pieces_areTheLongestWordsAndWhatIsBetween() {
        val east = thing.copy(hanzi = "东", syllables = thing.syllables.take(1))

        val pieces = piecesOf("买东西，东！", listOf(east, thing))

        assertEquals(
            listOf(
                SentencePiece.Plain("买"),
                SentencePiece.Word(thing.toneSyllables),
                SentencePiece.Plain("，"),
                SentencePiece.Word(east.toneSyllables),
                SentencePiece.Plain("！"),
            ),
            pieces,
        )
    }

    private companion object {
        const val NOTICE = "Chưa tải được tiếng"
    }
}
