package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PathViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val server = ControlledPathRepository()
    private val network = FakeNetworkStatus()
    private val logger = RecordingAppLogger()

    private val before = ready(pathBeforeLesson1())
    private val after = ready(pathAfterLesson1())

    private fun viewModel() = PathViewModel(server, network, logger)

    /** On screen with [pathBeforeLesson1] loaded. */
    private fun loadedViewModel(): PathViewModel = viewModel().also {
        it.onScreenStarted()
        server.answer(pathBeforeLesson1())
    }

    @Test
    fun firstStart_showsLoadingThenThePath() {
        val viewModel = viewModel()
        assertEquals(0, server.callCount)

        viewModel.onScreenStarted()
        assertEquals(1, server.callCount)
        assertEquals(PathUiState.Loading, viewModel.uiState.value)

        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun secondStartDuringFirstLoad_doesNotLoadAgain() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        viewModel.onScreenStarted()
        assertEquals(1, server.callCount)

        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun firstLoadFails_showsErrorForEveryKind() {
        val kinds = mapOf(
            ApiError.Network to "network",
            ApiError.Server("maintenance") to "server code=maintenance",
            ApiError.InvalidResponse to "invalid_response",
            ApiError.NoServer to "no_server",
        )
        kinds.forEach { (error, logged) ->
            val viewModel = viewModel()
            viewModel.onScreenStarted()
            server.fail(error)

            assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)
            val entry = logger.entries.last()
            assertEquals(LogLevel.WARN, entry.level)
            assertEquals("Path load failed: $logged keepsOldPath=false", entry.message)
        }
    }

    @Test
    fun startAfterFailedFirstLoad_loadsAgain() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())
        assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)

        viewModel.onScreenStarted()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)
        assertEquals(2, server.callCount)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun pathWithoutCourse_isAFailure() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.answer(path())

        assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)
    }

    @Test
    fun retry_showsLoadingThenThePath() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())

        viewModel.onRetry()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun retryWhileLoading_isIgnored() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())

        viewModel.onRetry()
        viewModel.onRetry()
        assertEquals(2, server.callCount)
        assertEquals(1, server.maxRunning)
    }

    @Test
    fun comingBack_keepsOldPathUntilNewOneIsThere() {
        val viewModel = loadedViewModel()

        viewModel.onScreenStarted()
        assertEquals(before.copy(refreshing = true), viewModel.uiState.value)

        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
        // Control: the new path differs in everything the learner expects to see updated.
        assertEquals(listOf(0, 1), listOf(before, after).map { it.path.stages.single().doneCount })
        assertEquals(listOf("l1", "l2"), listOf(before, after).map { it.path.featured?.lessonId })
        assertEquals(listOf(5, 6), listOf(before, after).map { it.path.today.streakDays })
        assertEquals(listOf(6, 12), listOf(before, after).map { it.path.today.minutes })
    }

    @Test
    fun comingBack_whenServerFails_keepsOldPathAndCanRetry() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())
        assertEquals(before.copy(refreshFailed = true), viewModel.uiState.value)
        assertEquals("Path load failed: server code=null keepsOldPath=true", logger.entries.last().message)

        // The line stays while retrying, and after another failure.
        viewModel.onRetry()
        assertEquals(before.copy(refreshing = true, refreshFailed = true), viewModel.uiState.value)
        server.fail(ApiError.Network)
        assertEquals(before.copy(refreshFailed = true), viewModel.uiState.value)

        viewModel.onRetry()
        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun comingBackDuringRefresh_dropsOldAnswer() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        viewModel.onScreenStarted()
        assertEquals(3, server.callCount)
        assertEquals(1, server.maxRunning)

        server.answer(pathAfterLesson1(), call = 2)
        server.answer(pathBeforeLesson1(), call = 1)
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun networkBack_loadsAgain_afterFailedFirstLoad() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Network)

        network.comeBack()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun networkBack_loadsAgain_afterFailedRefresh() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Network)

        network.comeBack()
        assertEquals(before.copy(refreshing = true, refreshFailed = true), viewModel.uiState.value)
        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun networkBack_replacesRunningLoad() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()

        network.comeBack()
        assertEquals(2, server.callCount)
        assertEquals(1, server.maxRunning)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun networkBack_doesNothing_whenPathIsFine() {
        val notStarted = viewModel()
        network.comeBack()
        assertEquals(0, server.callCount)
        assertEquals(PathUiState.Loading, notStarted.uiState.value)

        val viewModel = loadedViewModel()
        network.comeBack()
        assertEquals(1, server.callCount)
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun featuredClick_asksToOpenLessonOnce() {
        val viewModel = loadedViewModel()
        viewModel.onFeaturedLessonClick()
        viewModel.onFeaturedLessonClick()
        assertEquals(before.copy(openLessonId = "l1"), viewModel.uiState.value)

        viewModel.onLessonOpened()
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun openRequestLeftOver_isDroppedOnNextStart() {
        val viewModel = loadedViewModel()
        viewModel.onFeaturedLessonClick()

        viewModel.onScreenStarted()
        assertEquals(before.copy(refreshing = true), viewModel.uiState.value)
        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun openRequestDuringRefresh_survivesTheNewPath() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        viewModel.onFeaturedLessonClick()
        server.answer(pathAfterLesson1())

        assertEquals(after.copy(openLessonId = "l1"), viewModel.uiState.value)
    }

    @Test
    fun featuredClick_removesLockNotice() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        assertEquals("l2", viewModel.readyState().lockNotice?.lessonId)

        viewModel.onFeaturedLessonClick()
        assertEquals(before.copy(openLessonId = "l1"), viewModel.uiState.value)
    }

    @Test
    fun noFeaturedLesson_clickDoesNothing() {
        val allPassed = path(course(stage("u1", lesson("l1", LessonState.PASSED)), currentLessonId = null))
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.answer(allPassed)

        viewModel.onFeaturedLessonClick()
        assertEquals(ready(allPassed), viewModel.uiState.value)
    }

    @Test
    fun lockedLesson_explainsAndNeverOpens() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        assertEquals(before.copy(lockNotice = LockNotice("l2", LockHint.FinishLesson(1))), viewModel.uiState.value)
        assertNull(viewModel.readyState().openLessonId)

        viewModel.onLockedLessonClick("l3")
        assertEquals(before.copy(lockNotice = LockNotice("l3", LockHint.FinishLesson(2))), viewModel.uiState.value)
        assertNull(viewModel.readyState().openLessonId)

        viewModel.onLockNoticeDismissed()
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun openLesson_hasNoLockNotice() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l1")
        viewModel.onLockedLessonClick("missing")

        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun lockNotice_followsNewPath() {
        val l1Failed = path(
            course(
                stage(
                    "u1",
                    lesson("l1", LessonState.FAILED, bestScore = 69.0),
                    lesson("l2", LessonState.LOCKED, LockReason.SCORE_TOO_LOW),
                ),
                currentLessonId = "l1",
            ),
        )
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")

        viewModel.onScreenStarted()
        server.answer(l1Failed)
        assertEquals(LockNotice("l2", LockHint.ScoreNeeded(1, 80)), viewModel.readyState().lockNotice)

        viewModel.onScreenStarted()
        server.answer(pathAfterLesson1())
        assertNull(viewModel.readyState().lockNotice)
    }

    @Test
    fun lockNotice_survivesFailedRefresh() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        val notice = LockNotice("l2", LockHint.FinishLesson(1))

        viewModel.onScreenStarted()
        assertEquals(before.copy(lockNotice = notice, refreshing = true), viewModel.uiState.value)
        server.fail(ApiError.Server())
        assertEquals(before.copy(lockNotice = notice, refreshFailed = true), viewModel.uiState.value)
    }

    @Test
    fun actionsWithoutPath_doNothing() {
        val viewModel = viewModel()
        viewModel.tapEverything()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)

        viewModel.onScreenStarted()
        server.fail(ApiError.Server())
        viewModel.tapEverything()
        assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)
        assertEquals(1, server.callCount)
    }

    @Test
    fun logs_haveNoLessonData() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        viewModel.onFeaturedLessonClick()

        val messages = logger.entries.map { it.message }
        assertEquals(
            listOf(
                "Path loaded: stages=1 next=START",
                "Locked lesson tapped",
                "Opening the featured lesson: START",
            ),
            messages,
        )
        assertTrue(logger.entries.all { it.tag == PathViewModel.LOG_TAG })
        assertFalse(messages.any { "l1" in it || "l2" in it || "Title of" in it })
    }

    private fun PathViewModel.tapEverything() {
        onFeaturedLessonClick()
        onLessonOpened()
        onLockedLessonClick("l2")
        onLockNoticeDismissed()
    }

    private fun PathViewModel.readyState(): PathUiState.Ready = uiState.value as PathUiState.Ready
}

private fun ready(path: LearningPath): PathUiState.Ready =
    PathUiState.Ready(checkNotNull(path.toContent()) { "No content" })

/** Each call waits until the test answers it. A call may be answered out of order, or after it was cancelled. */
private class ControlledPathRepository : PathRepository {
    private val calls = mutableListOf<CompletableDeferred<ApiResult<LearningPath>>>()
    private var running = 0

    val callCount: Int get() = calls.size
    var maxRunning = 0
        private set

    override suspend fun loadPath(): ApiResult<LearningPath> {
        val answer = CompletableDeferred<ApiResult<LearningPath>>()
        calls += answer
        running++
        maxRunning = maxOf(maxRunning, running)
        try {
            return answer.await()
        } finally {
            running--
        }
    }

    fun answer(path: LearningPath, call: Int = calls.lastIndex) {
        calls[call].complete(ApiResult.Success(path))
    }

    fun fail(error: ApiError) {
        calls.last().complete(ApiResult.Failure(error))
    }
}

private class FakeNetworkStatus : NetworkStatus {
    override val dialogShown = MutableStateFlow(false)
    override val recovered = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    fun comeBack() {
        check(recovered.tryEmit(Unit)) { "Nobody took the event" }
    }
}
