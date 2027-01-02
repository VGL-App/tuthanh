package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.NoScoreReason
import com.vglstudio.tuthanh.core.logging.LogLevel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** From opening a lesson to its first question, or to the reason why there is none (spec lesson, KB-1, KB-11). */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonOpeningTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val lesson = lessonOf(card("e1"), choose("e2"))
    private val loading = LessonUiState.Loading("Title of the path")
    private val failed = LessonUiState.LoadFailed("Title of the path")

    private fun host(pinyinSaved: Boolean? = true) = LessonHost(folder.root, pinyinSaved = pinyinSaved)

    @Test
    fun opening_asksForTheTypesThisAppCanShow() {
        val host = host()

        assertEquals(loading, host.state)
        assertEquals(listOf(LESSON to setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING)), host.server.loads)
        assertEquals(emptyList<AnalyticsEvent>(), host.events)
    }

    @Test
    fun loaded_showsTheFirstQuestion() {
        val host = host()
        host.server.give(lesson)

        assertEquals("e1", host.askedId)
        assertEquals(LessonProgress(1, 2), host.learning.progress)
        assertEquals(lesson.words, host.learning.words)
        assertFalse(host.learning.askingToExit)
        assertEquals(listOf(started()), host.events)
    }

    @Test
    fun serverError_showsTheError_andRetryLoads() {
        val kinds = mapOf(
            ApiError.Server("maintenance") to "server code=maintenance",
            ApiError.Server("Anna wrote this") to "server code=unreadable",
            ApiError.InvalidResponse to "invalid_response",
            ApiError.NoServer to "no_server",
        )
        kinds.forEach { (error, logged) ->
            val host = host()
            host.server.failLoad(error)
            assertEquals(failed, host.state)
            val entry = host.logger.entries.last()
            assertEquals(LogLevel.WARN, entry.level)
            assertEquals("Lesson $LESSON did not load: $logged", entry.message)
            host.network.comeBack()
            assertEquals("no lost connection, so nothing to wait for", 1, host.server.loads.size)

            host.viewModel.onRetry()
            assertEquals(loading, host.state)
            assertEquals(2, host.server.loads.size)
            host.viewModel.onRetry()
            assertEquals("a second tap", 2, host.server.loads.size)
            host.server.give(lesson)
            assertEquals("e1", host.askedId)
        }
    }

    @Test
    fun lostConnection_loadsAgainOnce_whenTheDialogCloses() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        assertEquals("the dialog covers the screen", loading, host.state)
        assertEquals(1, host.server.loads.size)

        host.network.comeBack()
        assertEquals(loading, host.state)
        assertEquals(2, host.server.loads.size)

        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        assertEquals(failed, host.state)
        host.network.comeBack()
        assertEquals("once only", 2, host.server.loads.size)
        assertEquals(failed, host.state)
    }

    @Test
    fun lostConnection_loadedAgain_opensTheLesson() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        host.network.comeBack()
        host.server.give(lesson)

        assertEquals("e1", host.askedId)
        host.network.comeBack()
        assertEquals("the lesson is not loaded again under the learner", 2, host.server.loads.size)
        assertEquals(listOf(started()), host.events)
    }

    /** As when a full-screen ad comes up: the dialog goes, and nobody says that the network is back. */
    @Test
    fun dialogClosedWithoutTheNetwork_showsTheError() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        host.network.dialogShown.value = false
        assertEquals(failed, host.state)
        assertEquals(1, host.server.loads.size)

        host.network.dialogShown.value = true
        host.network.comeBack()
        assertEquals("the one automatic load is still due", loading, host.state)
        assertEquals(2, host.server.loads.size)
        host.server.give(lesson)
        assertEquals("e1", host.askedId)
    }

    @Test
    fun dialogClosedWithoutTheNetwork_retryLoads() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        host.network.dialogShown.value = false
        host.viewModel.onRetry()
        assertEquals(loading, host.state)
        assertEquals(2, host.server.loads.size)

        host.network.dialogShown.value = true
        host.network.dialogShown.value = false
        assertEquals("that load is still running", loading, host.state)
        host.server.give(lesson)
        assertEquals("e1", host.askedId)
    }

    /** The network tells it is back a moment before or after its dialog has closed. */
    @Test
    fun networkBackBeforeTheDialogCloses_keepsLoading() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        assertTrue(host.network.recovered.tryEmit(Unit))
        host.network.dialogShown.value = false

        assertEquals(loading, host.state)
        assertEquals(2, host.server.loads.size)
    }

    /** Nothing tells when to go on, so the learner must not be left with a spinner. */
    @Test
    fun lostConnection_withoutDialog_showsTheError() {
        val host = host()
        host.server.failLoad(ApiError.Network)
        assertEquals(failed, host.state)

        host.network.comeBack()
        assertEquals(2, host.server.loads.size)
        assertEquals(loading, host.state)
    }

    @Test
    fun retryByHand_mayLoadAgainByItselfOnceMore() {
        val host = host()
        host.server.failLoad(ApiError.Network)
        host.viewModel.onRetry()
        host.network.comeBack()
        assertEquals("the load by hand is still running", 2, host.server.loads.size)

        host.server.failLoad(ApiError.Network)
        host.network.comeBack()
        assertEquals(3, host.server.loads.size)
    }

    @Test
    fun filesOnTheirWay_holdTheLessonBack_tenSecondsAtMost() = runTest {
        val host = host()
        host.assets.gate = CompletableDeferred()
        host.server.give(lesson)
        advanceTimeBy(9_999)
        runCurrent()
        assertEquals(loading, host.state)
        assertEquals("the lesson has not begun", emptyList<AnalyticsEvent>(), host.events)

        advanceTimeBy(2)
        runCurrent()
        assertEquals("e1", host.askedId)
    }

    @Test
    fun savedPinyinChoice_isReadBeforeTheFirstQuestion() {
        val host = host(pinyinSaved = null)
        host.server.give(lesson)
        assertEquals(loading, host.state)

        host.pinyin.saved.value = false
        assertFalse(host.learning.pinyinShown)
    }

    @Test
    fun exitWhileLoading_closes_andNothingBeginsLater() {
        val host = host()
        host.viewModel.onExitClick()
        assertTrue(host.closed)

        host.network.comeBack()
        host.viewModel.onRetry()
        assertEquals(1, host.server.loads.size)
        assertEquals(loading, host.state)
        assertEquals(emptyList<AnalyticsEvent>(), host.events)
    }

    @Test
    fun exitAfterALostConnection_loadsNothingLater() {
        val host = host()
        host.server.failLoad(ApiError.Network)
        host.viewModel.onExitClick()
        host.network.comeBack()

        assertEquals(1, host.server.loads.size)
        assertEquals(failed, host.state)
    }

    @Test
    fun exitWhileFilesAreLoading_neverStartsTheLesson() {
        val host = host()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.server.give(lesson)
        host.viewModel.onExitClick()
        gate.complete(Unit)

        assertEquals(loading, host.state)
        assertEquals(emptyList<AnalyticsEvent>(), host.events)
    }

    @Test
    fun nothingThisAppCanScore_saysWhyAtOnce() {
        val reasons = mapOf(
            OmitReason.UNSUPPORTED_TYPE to NoScoreReason.UPDATE_NEEDED,
            OmitReason.INVALID_CONTENT to NoScoreReason.BROKEN_CONTENT,
        )
        reasons.forEach { (dropped, shown) ->
            val host = host()
            host.server.give(lessonOf(card("e1"), skipped = listOf(skipped("e2", dropped))))
            assertEquals(LessonUiState.NoScore(shown, reloading = false), host.state)
            assertEquals("no file is worth loading", emptyList<AssetPath>(), host.assets.asked)

            host.viewModel.onRetry()
            assertEquals(loading, host.state)
            assertEquals(2, host.server.loads.size)
            host.server.give(lesson)
            assertEquals("e1", host.askedId)
            assertEquals(listOf(started()), host.events)
        }
    }

    /** Answers nothing, drops the only scored question: "Tải lại bài" is all that is left. */
    private fun hostWithMissingFile(): LessonHost = host().also { host ->
        host.bundled.fail(SHU, AssetFailureReason.NOT_FOUND)
        host.server.give(lessonOf(choose("e1", sound = SHU), card("e2", audio = DONGXI)))
        host.skip()
        host.next()
        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = false), host.state)
        host.assets.asked.clear()
    }

    @Test
    fun reload_stillMissing_staysThere() {
        val host = hostWithMissingFile()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.viewModel.onRetry()
        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = true), host.state)
        host.viewModel.onRetry()
        gate.complete(Unit)

        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = false), host.state)
        assertEquals("only what is missing, once", listOf(SHU), host.assets.asked)
        val reloads = host.logger.entries.count { it.message == "Reload: 0 of 1 questions are back" }
        assertEquals("a second tap does not start another", 1, reloads)
        assertEquals("the lesson itself is not loaded again", 1, host.server.loads.size)
    }

    @Test
    fun reload_found_asksTheMissingQuestion() {
        val host = hostWithMissingFile()
        host.viewModel.onRetry()
        host.bundled.recover(SHU)
        host.viewModel.onRetry()

        assertEquals("e1", host.askedId)
        host.answerAndNext("a")
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals("the same go at the lesson", listOf(started()), host.events)
    }

    @Test
    fun reload_foundInPart_asksOnlyWhatCameBack() {
        val host = host()
        listOf(SHU, DONGXI).forEach { host.bundled.fail(it, AssetFailureReason.NOT_FOUND) }
        host.server.give(lessonOf(choose("e1", sound = SHU), choose("e2", sound = DONGXI)))
        host.skip()
        host.skip()
        host.bundled.recover(DONGXI)
        host.viewModel.onRetry()

        assertEquals("e2", host.askedId)
        assertEquals(LessonProgress(1, 1), host.learning.progress)
        host.answerAndNext("a")
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        val sent = host.server.submissions.single()
        assertEquals(listOf("e2"), sent.results.map { it.exerciseId })
        assertEquals(listOf(OmittedExercise("e1", OmitReason.ASSET_UNAVAILABLE)), sent.omitted)
    }

    @Test
    fun exitWhileReloading_closesWithoutAsking() {
        val host = hostWithMissingFile()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.bundled.recover(SHU)
        host.viewModel.onRetry()
        host.viewModel.onExitClick()
        gate.complete(Unit)

        assertTrue(host.closed)
        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = true), host.state)
        assertEquals("no lesson_exited: nobody was asked", listOf(started()), host.events)
    }
}
