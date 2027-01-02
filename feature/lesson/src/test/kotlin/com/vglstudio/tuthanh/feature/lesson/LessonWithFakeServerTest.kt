package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.fake.FakeCall
import com.vglstudio.tuthanh.core.api.fake.FakeConditions
import com.vglstudio.tuthanh.core.api.fake.FakeFailure
import com.vglstudio.tuthanh.core.api.fake.FakeLessonRepository
import com.vglstudio.tuthanh.core.api.fake.FakePathRepository
import com.vglstudio.tuthanh.core.api.fake.FakeServer
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Whole lessons against the server of the staging build, which scores by itself: both sides have to agree. */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonWithFakeServerTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val conditions = FakeConditions()
    private val server = FakeServer(
        reader = ContractReader(RecordingAppLogger()),
        networkFailures = {},
        conditions = conditions,
        dispatcher = UnconfinedTestDispatcher(),
    )
    private val lessons = FakeLessonRepository(server)

    /** The first lesson of the sample content, under the id of the fixture. The true or false type is not shown. */
    private val firstLesson = object : LessonRepository by lessons {
        override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
            lessons.loadLesson(SAMPLE, supportedTypes)
    }

    private fun Exercise.rightAnswer(): String? = when (this) {
        is IntroExercise -> null
        is ChooseMeaningExercise -> answerId
        is TrueFalseExercise -> answer.toString()
    }

    /** To the result screen. The first [wrong] scored questions get a wrong answer, twice. */
    private fun LessonHost.learn(wrong: Int = 0) {
        var left = wrong
        while (state is LessonUiState.Learning) {
            val right = learning.question.exercise.rightAnswer()
            when {
                right == null -> next()
                left > 0 -> {
                    left--
                    val other = learning.question.optionIds.first { it != right }
                    check(other)
                    retry()
                    answerAndNext(other)
                }
                else -> answerAndNext(right)
            }
        }
    }

    private suspend fun stateOfSecondLesson(): LessonState {
        val path = (FakePathRepository(server).loadPath() as ApiResult.Success).value
        return path.courses.first().units.first().lessons[1].state
    }

    @Test
    fun passedLesson_opensTheNextOne() = runTest {
        val host = LessonHost(folder.root, firstLesson)
        host.learn()

        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals("hsk1-u01-l02", (host.finished.delivery as ResultDelivery.Sent).openLesson?.lessonId)
        assertEquals(LessonState.AVAILABLE, stateOfSecondLesson())
        assertEquals(listOf(SAMPLE), host.recorded)
    }

    /** Here the lesson names itself otherwise than the destination that opened it, so a mix would show. */
    @Test
    fun everyEvent_namesTheLessonThatWasOpened() = runTest {
        val host = LessonHost(folder.root, firstLesson)
        host.learn()
        host.viewModel.onLearnAgain()
        host.next()
        host.viewModel.onExitClick()
        host.viewModel.onExitConfirmed()

        assertEquals(
            listOf(started(), completed(passed = true, score = 100), started(), exited(index = 2)),
            host.events,
        )
    }

    @Test
    fun appAndServer_giveTheSameScore() = runTest {
        conditions.fail(FakeCall.SUBMIT, FakeFailure.Server())
        val host = LessonHost(folder.root, firstLesson)
        host.learn(wrong = 1)
        val own = host.finished.outcome
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)

        conditions.recover(FakeCall.SUBMIT)
        host.viewModel.onSendAgain()
        assertEquals(ResultDelivery.Sent(openLesson = null), host.finished.delivery)
        assertEquals(own, host.finished.outcome)
        assertEquals(LessonState.LOCKED, stateOfSecondLesson())
    }

    /** The server has the result, only its answer was lost: the same ids must not count twice. */
    @Test
    fun lostAnswer_isSentAgain_andCountsOnce() = runTest {
        conditions.fail(FakeCall.SUBMIT, FakeFailure.Network, afterWork = true)
        val host = LessonHost(folder.root, firstLesson)
        host.learn()
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(emptyList<String>(), host.recorded)

        conditions.recover(FakeCall.SUBMIT)
        host.viewModel.onSendAgain()
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(listOf(SAMPLE), host.recorded)
    }

    @Test
    fun withheldResult_comesWithTheNextSending() = runTest {
        conditions.withholdNextResult()
        val host = LessonHost(folder.root, firstLesson)
        host.learn()
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)

        host.viewModel.onSendAgain()
        assertEquals("hsk1-u01-l02", (host.finished.delivery as ResultDelivery.Sent).openLesson?.lessonId)
    }

    @Test
    fun refusedAnswer_changesTheScore_toThatOfTheServer() = runTest {
        conditions.reject("e02")
        val host = LessonHost(folder.root, firstLesson)
        host.learn(wrong = 1)

        assertEquals("only the right ones are left", LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        val logged = host.logger.entries.map { it.message }
        assertEquals(1, logged.count { it == "Question e02, try 1 rejected: unknown_exercise" })
    }

    private companion object {
        const val SAMPLE = "hsk1-u01-l01"
    }
}
