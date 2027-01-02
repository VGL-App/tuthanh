package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.DialogueLine
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.TrueFalseContext
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every wait is in virtual time. */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonFilesTest {
    private val assets = FakeAssets()

    @Test
    fun preload_returnsAsSoonAsAllFilesAreHere() = runTest {
        assets.delays[audioOf("e1")] = 3.seconds
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))

        files.preload()

        assertEquals(3_000, currentTime)
        assertEquals(FileState.Ready(File(audioOf("e1").value)), files.state.value.of(audioOf("e1")))
        assertFalse(files.state.value.isBlocked(listen("e1")))
    }

    @Test
    fun preload_stopsWaitingAfterTenSeconds_butNotTheDownload() = runTest {
        assets.delays[audioOf("e1")] = 12.seconds
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))

        files.preload()

        assertEquals(10_000, currentTime)
        assertEquals(FileState.Loading, files.state.value.of(audioOf("e1")))
        assertTrue(files.state.value.isBlocked(listen("e1")))
        assertFalse("its file is here", files.state.value.isBlocked(listen("e2")))

        files.enter(listen("e1"))
        advanceTimeBy(2.seconds)
        runCurrent()
        assertFalse(files.state.value.isBlocked(listen("e1")))
        assertEquals("one download", 1, assets.asked.count { it == audioOf("e1") })
    }

    @Test
    fun preload_failedFiles_doNotHoldTheLesson() = runTest {
        assets.missing[audioOf("e1")] = AssetFailureReason.NOT_FOUND
        val files = filesOf(lessonOf(listen("e1")))

        files.preload()

        assertEquals(0, currentTime)
        assertEquals(FileState.Missing(AssetFailureReason.NOT_FOUND), files.state.value.of(audioOf("e1")))
    }

    @Test
    fun preload_asksForEveryFileOnce() = runTest {
        val sentence = card("e2").copy(blocks = listOf(IntroBlock.SentenceCard(emptyList(), "", audioOf("s1"))))
        val hanzi = choose("e3", MeaningPrompt.Hanzi("书", audioOf("h1")))
        val files = filesOf(
            lessonOf(card("e1"), sentence, hanzi, choose("e4"), listen("e5"), trueFalse("e6", true).withDialogue("d1")),
        )

        files.preload()

        // The word is on the card and, through its id, in the question that shows its meaning.
        val image = AssetPath("images/v1/e1.webp")
        assertEquals(listOf(wordBook.audio, image) + listOf("s1", "h1", "e5", "d1").map(::audioOf), assets.asked)
    }

    @Test
    fun enter_loadsWhatFailedBefore() = runTest {
        assets.missing[audioOf("e1")] = AssetFailureReason.OTHER
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))
        files.preload()
        assets.missing.clear()

        files.enter(listen("e1"))
        assertEquals(FileState.Loading, files.state.value.of(audioOf("e1")))
        runCurrent()
        files.enter(listen("e2"))
        runCurrent()

        assertFalse(files.state.value.isBlocked(listen("e1")))
        assertEquals("a file that is here is not asked for again", 3, assets.asked.size)
    }

    @Test
    fun skip_onlyAfterOneFailedRetry() = runTest {
        val question = listen("e1")
        assets.missing[audioOf("e1")] = AssetFailureReason.OTHER
        assets.delays[audioOf("e1")] = 1.seconds
        val files = filesOf(lessonOf(question))

        files.preload()
        files.enter(question)
        files.retry(question)
        advanceTimeBy(1.seconds)
        runCurrent()
        assertFalse("nothing was missing when retry was called", files.state.value.canSkip(question))

        files.retry(question)
        assertFalse("still trying", files.state.value.canSkip(question))
        advanceTimeBy(1.seconds)
        runCurrent()
        assertTrue(files.state.value.canSkip(question))

        assets.missing.clear()
        files.retry(question)
        advanceTimeBy(1.seconds)
        runCurrent()
        assertFalse("the file came", files.state.value.canSkip(question))
        assertFalse(files.state.value.isBlocked(question))
    }

    @Test
    fun retryOnOneQuestion_doesNotAllowSkippingAnother() = runTest {
        val first = listen("e1")
        val second = first.copy(id = "e2")
        assets.missing[audioOf("e1")] = AssetFailureReason.OTHER
        val files = filesOf(lessonOf(first, second))
        files.preload()
        files.retry(first)
        runCurrent()

        files.enter(second)
        runCurrent()

        assertTrue(files.state.value.canSkip(first))
        assertFalse(files.state.value.canSkip(second))
    }

    @Test
    fun fileNotNeededToAnswer_doesNotBlock() = runTest {
        val readable = listOf(
            card("e1"),
            choose("e2"),
            choose("e3", MeaningPrompt.Hanzi("书", audioOf("h1"))),
            trueFalse("e4", answer = true).withDialogue("d1", DialogueLine("A", emptyList(), null)),
        )
        val onlyHeard = trueFalse("e5", answer = true).withDialogue("d2")
        val files = filesOf(lessonOf(*readable.toTypedArray(), onlyHeard))
        assets.missing += (listOf("w_shu", "h1", "d1", "d2").map(::audioOf) + AssetPath("images/v1/e1.webp"))
            .associateWith { AssetFailureReason.NOT_FOUND }
        files.preload()

        for (question in readable) {
            files.retry(question)
            runCurrent()
            assertFalse(question.id, files.state.value.isBlocked(question))
            assertFalse(question.id, files.state.value.canSkip(question))
        }
        assertTrue(files.state.value.isBlocked(onlyHeard))
    }

    @Test
    fun lostConnection_isToldApart() = runTest {
        assets.missing[audioOf("e1")] = AssetFailureReason.NETWORK
        assets.missing[audioOf("e2")] = AssetFailureReason.NOT_FOUND
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))

        files.preload()

        assertEquals(FileState.Missing(AssetFailureReason.NETWORK), files.state.value.of(audioOf("e1")))
        assertEquals(FileState.Missing(AssetFailureReason.NOT_FOUND), files.state.value.of(audioOf("e2")))
    }

    @Test
    fun cancelledScope_stopsDownloads() = runTest {
        assets.delays[audioOf("e1")] = 5.seconds
        val files = filesOf(lessonOf(listen("e1")))
        files.enter(listen("e1"))
        runCurrent()

        backgroundScope.coroutineContext.job.cancelChildren()
        advanceTimeBy(6.seconds)

        assertEquals(1, assets.asked.size)
        assertEquals(0, assets.finished)
    }

    @Test
    fun reload_allBack() = runTest {
        val (run, files) = lessonWithoutFiles()
        val askedBefore = assets.asked.size
        assets.missing.clear()

        run.reopen(files.reload(run.questionsMissingFiles()))

        assertEquals(listOf(audioOf("e2"), audioOf("e3")), assets.asked.drop(askedBefore))
        assertEquals("the card is not shown again", "e2", run.askedId)
        assertEquals(LessonProgress(2, 3), run.state.value.progress)
        run.answerAndNext("a")
        run.answerAndNext("a")
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(OTHER_DROPPED, run.settled?.submission?.omitted?.map { it.exerciseId })
        assertEquals("id-1", run.settled?.submission?.sessionId)
    }

    @Test
    fun reload_someBack() = runTest {
        val (run, files) = lessonWithoutFiles()
        assets.missing -= audioOf("e3")

        run.reopen(files.reload(run.questionsMissingFiles()))

        assertEquals("e3", run.askedId)
        assertEquals(LessonProgress(2, 2), run.state.value.progress)
        run.answerAndNext("a")
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(OTHER_DROPPED + "e2", run.settled?.submission?.omitted?.map { it.exerciseId })
    }

    @Test
    fun reload_nothingBack_staysThere() = runTest {
        val (run, files) = lessonWithoutFiles()
        val before = run.state.value

        run.reopen(files.reload(run.questionsMissingFiles()))

        assertEquals(before, run.state.value)
        assertEquals(LessonStage.NoScore(NoScoreReason.MISSING_FILES), run.state.value.stage)
        assertEquals(listOf("e2", "e3"), run.questionsMissingFiles().map { it.id })
        assertNull(run.settled)
    }

    /** At the end of a lesson where both listening questions were skipped. */
    private fun TestScope.lessonWithoutFiles(): Pair<LessonRun, LessonFiles> {
        val lesson = lessonOf(
            card("e1"),
            listen("e2"),
            listen("e3"),
            skipped = OTHER_DROPPED.map { skipped(it, OmitReason.UNSUPPORTED_TYPE) },
        )
        assets.missing[audioOf("e2")] = AssetFailureReason.OTHER
        assets.missing[audioOf("e3")] = AssetFailureReason.OTHER
        val files = filesOf(lesson)
        val run = runOf(lesson)
        files.enter(card("e1"))
        run.next()
        for (question in listOf(listen("e2"), listen("e3"))) {
            files.enter(question)
            runCurrent()
            files.retry(question)
            runCurrent()
            assertTrue(files.state.value.canSkip(question))
            run.skipForMissingFile()
        }
        return run to files
    }

    private fun TestScope.filesOf(lesson: Lesson) = LessonFiles(lesson, assets, RecordingAppLogger(), backgroundScope)

    private fun TrueFalseExercise.withDialogue(audio: String, vararg lines: DialogueLine) =
        copy(context = TrueFalseContext(audioOf(audio), lines.toList()))

    private class FakeAssets : RemoteAssets {
        val delays = mutableMapOf<AssetPath, Duration>()
        val missing = mutableMapOf<AssetPath, AssetFailureReason>()
        val asked = mutableListOf<AssetPath>()
        var finished = 0

        override suspend fun load(path: AssetPath): AssetResult {
            asked += path
            delay(delays[path] ?: Duration.ZERO)
            finished++
            return missing[path]?.let { AssetResult.Unavailable(it) } ?: AssetResult.Ready(File(path.value))
        }
    }

    private companion object {
        val OTHER_DROPPED = listOf("e9")
    }
}
