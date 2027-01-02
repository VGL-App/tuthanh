package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.fake.FakeServer
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Instant
import java.util.UUID
import javax.inject.Singleton
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StagingApiModuleTest {
    private val server = StagingApiModule.fakeServer(ContractReader(RecordingAppLogger())) {}
    private val paths = StagingApiModule.pathRepository(server)
    private val lessons = StagingApiModule.lessonRepository(server)

    private suspend fun lessonStates(): List<LessonState> {
        val path = (paths.loadPath() as ApiResult.Success).value
        return path.courses.flatMap { it.units }.flatMap { it.lessons }.map { it.state }
    }

    private fun newId(): String = UUID.randomUUID().toString()

    /** A whole lesson through the two repositories of staging, as the app will do it. */
    @Test
    fun repositories_shareOneServer() = runTest {
        assertEquals(listOf(LessonState.AVAILABLE, LessonState.LOCKED), lessonStates())
        val types = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)
        val lesson = (lessons.loadLesson("hsk1-u01-l01", types) as ApiResult.Success).value
        val results = lesson.exercises.filter { it.isScored }.map {
            // A new id for every answer: the server knows an id again in any later session.
            AttemptResult(newId(), it.id, 1, AttemptOutcome.CORRECT, listOf("a"), 1_000, Instant.EPOCH)
        }
        lessons.submit(LessonSubmission(newId(), lesson.id, lesson.version, results.size, results, emptyList()))
        assertEquals(listOf(LessonState.PASSED, LessonState.AVAILABLE), lessonStates())
    }

    /** Without it each repository would get a server of its own, and no lesson would ever open. */
    @Test
    fun fakeServer_isSingleton() {
        val provider = StagingApiModule::class.java.methods.single { it.returnType == FakeServer::class.java }
        assertTrue(provider.isAnnotationPresent(Singleton::class.java))
    }
}
