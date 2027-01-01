package com.vglstudio.tuthanh.core.api

/** For builds without a server: every call fails with [ApiError.NoServer]. */
class NoServerPathRepository : PathRepository {
    override suspend fun loadPath(): ApiResult<LearningPath> = ApiResult.Failure(ApiError.NoServer)
}

/** For builds without a server: every call fails with [ApiError.NoServer]. */
class NoServerLessonRepository : LessonRepository {
    override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        ApiResult.Failure(ApiError.NoServer)

    override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> =
        ApiResult.Failure(ApiError.NoServer)
}
