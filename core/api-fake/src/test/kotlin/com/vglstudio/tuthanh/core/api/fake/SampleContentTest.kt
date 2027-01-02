package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SentenceToken
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import java.lang.Character.UnicodeScript
import java.nio.charset.Charset
import java.text.Normalizer
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The sample content is only for trying the app, but what it teaches must be right. */
class SampleContentTest {
    private val fixture = FakeServerFixture()

    private suspend fun lessons(): List<Lesson> = listOf(LESSON_1, LESSON_2).map { fixture.lesson(it) }

    private suspend fun words(): List<Word> = lessons().flatMap { it.words.values }

    @Test
    fun path_isOneUnitWithTheLessons() = runTest {
        val units = fixture.path().courses.flatMap { it.units }
        assertEquals(1, units.size)
        val onPath = units.single().lessons
        assertEquals(listOf(LESSON_1, LESSON_2), onPath.map { it.id })
        // The same title and pass score in both places.
        assertEquals(onPath.map { it.title to it.passScore }, lessons().map { it.title to it.passScore })
    }

    @Test
    fun onlyTheUnknownType_isSkipped() = runTest {
        assertEquals(
            listOf(SkippedExercise("e07", "odd_one_out", OmitReason.UNSUPPORTED_TYPE, scored = true)),
            lessons().flatMap { it.skipped },
        )
        // Nothing else was dropped: no broken word, no bad path.
        assertEquals(1, fixture.logger.entries.size)
    }

    @Test
    fun everyLesson_hasFiveScoredQuestions() = runTest {
        assertEquals(listOf(5, 5), lessons().map { lesson -> lesson.exercises.count { it.isScored } })
    }

    @Test
    fun firstSliceTypes_areAllUsed() = runTest {
        val exercises = lessons().flatMap { it.exercises }
        assertEquals(FIRST_SLICE_TYPES, exercises.map { it.type }.toSet())
        assertEquals(
            setOf(MeaningPrompt.Hanzi::class, MeaningPrompt.Listen::class, MeaningPrompt.Text::class),
            exercises.filterIsInstance<ChooseMeaningExercise>().map { it.prompt::class }.toSet(),
        )
        val statements = exercises.filterIsInstance<TrueFalseExercise>()
        assertEquals(setOf(true, false), statements.map { it.context != null }.toSet())
        assertEquals(setOf(true, false), statements.map { it.answer }.toSet())
        assertEquals(setOf(true, false), statements.map { it.statement is Statement.Chinese }.toSet())
        assertTrue(exercises.flatMap { it.blocks() }.any { it is IntroBlock.SentenceCard })
    }

    @Test
    fun wordCards_withAndWithoutImage() = runTest {
        val cards = lessons().flatMap { it.exercises }.flatMap { it.blocks() }.filterIsInstance<IntroBlock.WordCard>()
        // Only words that have a picture in the design package.
        assertEquals(
            setOf("w_dongxi", "w_shu", "w_laoshi", "w_xuesheng"),
            cards.filter { it.image != null }.map { it.word.id }.toSet(),
        )
        assertEquals(listOf("w_shenme"), cards.filter { it.image == null }.map { it.word.id })
    }

    @Test
    fun assetPaths_useTheVersionFolder() = runTest {
        val paths = lessons().flatMap { assetPaths(it) }.map { it.value }.toSet()
        assertEquals(21, paths.size)
        val pattern = Regex("audio/v1/[wsd]_[a-z]+\\.m4a|images/v1/w_[a-z]+\\.webp")
        assertEquals(emptyList<String>(), paths.filterNot { pattern.matches(it) })
    }

    @Test
    fun tones_matchThePinyin() = runTest {
        // Control: the marks are read right.
        assertEquals(listOf(1, 2, 3, 4, 5), listOf("mā", "xué", "lǎo", "shì", "ma").map { toneOf(it) })
        assertTrue(words().isNotEmpty())
        words().flatMap { it.syllables }.forEach { assertEquals(it.toString(), toneOf(it.pinyin), it.tone) }
    }

    @Test
    fun toneMarks_areOnTheRightVowel() = runTest {
        // Control: wrong places are seen, right ones are not.
        val right = listOf("xué", "lǎo", "wǒ", "gǒu", "shuǐ", "lǜ", "ma")
        val wrong = listOf("xúe", "laǒ", "ẃo", "goǔ", "shǔi")
        assertEquals(right, (right + wrong).filter { isMarkInPlace(it) })
        assertTrue(words().isNotEmpty())
        words().flatMap { it.syllables }.forEach { assertTrue(it.toString(), isMarkInPlace(it.pinyin)) }
    }

    @Test
    fun chooseMeaning_answerIsTheAskedWord() = runTest {
        lessons().forEach { lesson ->
            val questions = lesson.exercises.filterIsInstance<ChooseMeaningExercise>()
            assertEquals(3, questions.size)
            questions.forEach { question ->
                val word = lesson.words.getValue(question.wordIds.single())
                val audio = requireNotNull(word.audio)
                val meaning = OptionLabel.Meaning(word.meaning)
                val hanzi = OptionLabel.Hanzi(word.hanzi, word.pinyin)
                val (prompt, answer) = when (question.prompt) {
                    is MeaningPrompt.Hanzi -> MeaningPrompt.Hanzi(word.hanzi, audio) to meaning
                    is MeaningPrompt.Listen -> MeaningPrompt.Listen(audio, word.hanzi) to meaning
                    is MeaningPrompt.Text -> MeaningPrompt.Text(word.meaning) to hanzi
                }
                assertEquals(question.id, prompt, question.prompt)
                assertEquals(question.id, answer, question.options.single { it.id == question.answerId }.label)
            }
        }
    }

    @Test
    fun words_matchTheirSyllables() = runTest {
        assertTrue(words().isNotEmpty())
        words().forEach { word ->
            assertEquals(word.hanzi, word.syllables.joinToString("") { it.hanzi })
            word.syllables.forEach { assertEquals(it.toString(), withoutMarks(it.pinyin), spelling(it)) }
            assertNotNull(word.id, word.audio)
        }
    }

    @Test
    fun sentencesAndOptions_useTheWordsOfTheLesson() = runTest {
        lessons().forEach { lesson ->
            val tokens = lesson.exercises.flatMap { tokensOf(it) }
            assertTrue(tokens.isNotEmpty())
            tokens.forEach { token ->
                val isPunctuation = token.text in setOf("？", "。")
                assertEquals(token.text.takeUnless { isPunctuation }, token.wordId?.let { lesson.words[it]?.hanzi })
            }
            val readings = lesson.words.values.associate { it.hanzi to it.pinyin }
            lesson.exercises.filterIsInstance<ChooseMeaningExercise>()
                .flatMap { it.options }
                .map { it.label }
                .filterIsInstance<OptionLabel.Hanzi>()
                .forEach { assertEquals(it.hanzi, readings[it.hanzi], it.pinyin) }
        }
    }

    @Test
    fun mainWord_isTaughtInTheLesson() = runTest {
        lessons().forEach { lesson ->
            val onPath = fixture.lessonOnPath(lesson.id)
            val newWords = lesson.newWordIds.map { lesson.words.getValue(it) }.map { it.hanzi to it.pinyin }
            assertTrue(onPath.mainHanzi, (onPath.mainHanzi to onPath.mainPinyin) in newWords)
        }
    }

    @Test
    fun mainTones_matchTheWordInTheLesson() = runTest {
        lessons().forEach { lesson ->
            val onPath = fixture.lessonOnPath(lesson.id)
            val word = lesson.words.values.single { it.hanzi == onPath.mainHanzi }
            assertEquals(onPath.mainHanzi, word.syllables.map { it.tone }, onPath.mainTones)
        }
    }

    @Test
    fun sameWord_isTheSameInEveryLesson() = runTest {
        val byId = words().groupBy { it.id }.mapValues { (_, same) -> same.toSet() }
        // Control: some words are in both lessons.
        assertTrue(words().size > byId.size)
        byId.forEach { (id, same) -> assertEquals(id, 1, same.size) }
    }

    @Test
    fun hanzi_isSimplified() {
        // GB 2312 has the simplified characters only.
        val simplified = Charset.forName("GB2312").newEncoder()
        assertEquals(listOf(true, false), listOf('东', '東').map { simplified.canEncode(it) })
        listOf("path", LESSON_1, LESSON_2).forEach { name ->
            val resource = requireNotNull(javaClass.getResource("/fake-api/$name.json")) { name }
            val hanzi = resource.readText().filter { UnicodeScript.of(it.code) == UnicodeScript.HAN }
            assertTrue(name, hanzi.isNotEmpty())
            assertEquals(name, "", hanzi.filterNot { simplified.canEncode(it) })
        }
    }

    private val Word.pinyin: String get() = syllables.joinToString("") { it.pinyin }

    private fun Exercise.blocks(): List<IntroBlock> = (this as? IntroExercise)?.blocks.orEmpty()

    private fun tokensOf(exercise: Exercise): List<SentenceToken> = when (exercise) {
        is IntroExercise -> exercise.blocks.filterIsInstance<IntroBlock.SentenceCard>().flatMap { it.tokens }

        is TrueFalseExercise -> exercise.context?.lines.orEmpty().flatMap { it.tokens } +
            (exercise.statement as? Statement.Chinese)?.tokens.orEmpty()

        is ChooseMeaningExercise -> emptyList()
    }

    private fun assetPaths(lesson: Lesson): List<AssetPath> = lesson.words.values.mapNotNull { it.audio } +
        lesson.exercises.flatMap { exercise ->
            when (exercise) {
                is IntroExercise -> exercise.blocks.mapNotNull { block ->
                    when (block) {
                        is IntroBlock.WordCard -> block.image
                        is IntroBlock.SentenceCard -> block.audio
                    }
                }

                is TrueFalseExercise -> listOfNotNull(exercise.context?.audio)

                is ChooseMeaningExercise -> when (val prompt = exercise.prompt) {
                    is MeaningPrompt.Hanzi -> listOf(prompt.audio)
                    is MeaningPrompt.Listen -> listOf(prompt.audio)
                    is MeaningPrompt.Text -> emptyList()
                }
            }
        }

    /** Combining macron, acute, caron, grave are the tones 1 to 4; no mark is the neutral tone. */
    private fun toneOf(pinyin: String): Int {
        val marks = Normalizer.normalize(pinyin, Normalizer.Form.NFD).filter { it in TONE_MARKS }
        return if (marks.isEmpty()) 5 else TONE_MARKS.indexOf(marks.single()) + 1
    }

    /** The mark is on a or e, else on the o of "ou", else on the last vowel. No mark is never in a wrong place. */
    private fun isMarkInPlace(pinyin: String): Boolean {
        val marked = Normalizer.normalize(pinyin, Normalizer.Form.NFC).indexOfFirst { toneOf(it.toString()) != 5 }
        val plain = Normalizer.normalize(withoutMarks(pinyin), Normalizer.Form.NFC)
        val lastVowel = plain.indexOfLast { it in "iouü" }
        val place = listOf(plain.indexOfAny(charArrayOf('a', 'e')), plain.indexOf("ou"), lastVowel).first { it >= 0 }
        return marked == -1 || marked == place
    }

    private fun withoutMarks(pinyin: String): String =
        Normalizer.normalize(pinyin, Normalizer.Form.NFD).filterNot { it in TONE_MARKS }

    /** Pinyin writes ü as u after x, and a syllable without initial "uo" as "wo". */
    private fun spelling(syllable: Syllable): String {
        val final = requireNotNull(syllable.finalSound) { syllable }
        return when (val initial = syllable.initialSound) {
            null -> final.replaceFirst("u", "w")
            "x" -> initial + final.replace("ü", "u")
            else -> initial + final
        }
    }

    private companion object {
        const val TONE_MARKS = "\u0304\u0301\u030C\u0300"
    }
}
