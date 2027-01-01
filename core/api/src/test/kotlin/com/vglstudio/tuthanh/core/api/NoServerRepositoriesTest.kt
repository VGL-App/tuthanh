package com.vglstudio.tuthanh.core.api

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NoServerRepositoriesTest {
    @Test
    fun everyCall_failsWithNoServer() = runTest {
        val expected = ApiResult.Failure(ApiError.NoServer)
        assertEquals(expected, NoServerPathRepository().loadPath())
        val lessons = NoServerLessonRepository()
        assertEquals(expected, lessons.loadLesson("l1", setOf(ExerciseTypes.INTRO)))
        val submission = LessonSubmission(
            sessionId = "s1",
            lessonId = "l1",
            lessonVersion = 1,
            exerciseCount = 0,
            results = emptyList(),
            omitted = emptyList(),
        )
        assertEquals(expected, lessons.submit(submission))
    }
}
