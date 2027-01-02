package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.api.SubmissionReceipt

/** Give it the same [FakeServer] as [FakeLessonRepository], so that a passed lesson opens the next one here. */
class FakePathRepository(private val server: FakeServer) : PathRepository {
    override suspend fun loadPath(): ApiResult<LearningPath> = server.loadPath()
}

class FakeLessonRepository(private val server: FakeServer) : LessonRepository {
    override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        server.loadLesson(lessonId, supportedTypes)

    override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> = server.submit(submission)
}
