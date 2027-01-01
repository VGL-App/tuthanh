package com.vglstudio.tuthanh.core.api

/** Learning path of the current learner. */
interface PathRepository {
    suspend fun loadPath(): ApiResult<LearningPath>
}

interface LessonRepository {
    /**
     * [supportedTypes] are the question types the caller can show, see [ExerciseTypes]. Other questions come back in
     * [Lesson.skipped]. Success does not mean there is a question left.
     */
    suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson>

    /** Safe to call again with the same [submission]. The receipt has the same session id as the submission. */
    suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt>
}
