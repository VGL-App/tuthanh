package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSection
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SectionFeedback
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.random.Random

internal fun audioOf(name: String) = AssetPath("audio/v1/$name.ogg")

internal fun word(id: String) = Word(
    id = id,
    hanzi = "书",
    syllables = emptyList(),
    meaning = "sách",
    sinoVietnamese = null,
    audio = audioOf(id),
    hskLevel = 1,
)

internal val wordBook = word("w_shu")

/** Can be read without its file. */
internal fun card(id: String) = IntroExercise(
    id = id,
    wordIds = listOf(wordBook.id),
    explanation = null,
    blocks = listOf(IntroBlock.WordCard(wordBook, image = AssetPath("images/v1/$id.webp"))),
)

/** The right option is `a`. */
internal fun choose(id: String, prompt: MeaningPrompt = MeaningPrompt.Text("sách"), options: String = "abc") =
    ChooseMeaningExercise(
        id = id,
        wordIds = listOf(wordBook.id),
        explanation = null,
        prompt = prompt,
        options = options.map { MeaningOption("$it", OptionLabel.Meaning("nghĩa $it"), whyWrong = null) },
        answerId = "a",
    )

/** Cannot be answered without the file `audio/v1/<id>.ogg`. */
internal fun listen(id: String) = choose(id, MeaningPrompt.Listen(audioOf(id), hanzi = "书"))

internal fun trueFalse(id: String, answer: Boolean) = TrueFalseExercise(
    id = id,
    wordIds = emptyList(),
    explanation = null,
    context = null,
    statement = Statement.Vietnamese("Đây là sách."),
    answer = answer,
)

internal fun lessonOf(vararg exercises: Exercise, skipped: List<SkippedExercise> = emptyList()) = Lesson(
    id = "hsk1-u02-l03",
    version = 3,
    title = "Đây là sách",
    hskLevel = 1,
    passScore = 80.0,
    newWordIds = emptyList(),
    words = mapOf(wordBook.id to wordBook),
    sections = listOf(LessonSection("learn", SectionFeedback.IMMEDIATE, exercises.toList())),
    skipped = skipped,
)

internal fun skipped(id: String?, reason: OmitReason, scored: Boolean = true) =
    SkippedExercise(id, type = null, reason = reason, scored = scored)

internal class SettableClock(var now: Instant = Instant.parse("2027-01-01T08:00:00Z")) : Clock() {
    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this

    fun advance(millis: Long) {
        now = now.plusMillis(millis)
    }
}

/** Ids are `id-1`, `id-2`, ...; the first one is the session. */
internal fun runOf(
    lesson: Lesson,
    clock: Clock = SettableClock(),
    logger: RecordingAppLogger = RecordingAppLogger(),
    seed: Int = 1,
    newId: () -> String = countingIds(),
) = LessonRun(lesson, logger, clock, Random(seed), newId)

internal fun countingIds(): () -> String {
    var last = 0
    return { "id-${++last}" }
}

internal val LessonRun.asking get() = state.value.stage as LessonStage.Asking

internal val LessonRun.askedId get() = asking.exercise.id

internal val LessonRun.settled get() = state.value.settled

/** The calls of a screen that is up to date: they name the question on screen. */
internal fun LessonRun.answer(answer: List<String>) = answer(askedId, answer)

internal fun LessonRun.next() = next(askedId)

internal fun LessonRun.skipForMissingFile() = skipForMissingFile(askedId)

internal fun LessonRun.answerAndNext(vararg answer: String) {
    answer(answer.toList())
    next()
}
