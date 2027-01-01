package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.logging.AppLogger
import javax.inject.Inject

/**
 * Turns the JSON of the server into models. Only for implementations of the repositories, real or fake; features use
 * the repositories. Reading a lesson takes a moment: call it off the main thread.
 */
class ContractReader @Inject constructor(private val logger: AppLogger) {
    fun readPath(text: String): ApiResult<LearningPath> = ApiResult.Failure(ApiError.InvalidResponse)

    /** A question of a type outside [supportedTypes], or with broken content, is left out and listed as skipped. */
    fun readLesson(text: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        ApiResult.Failure(ApiError.InvalidResponse)

    fun readReceipt(text: String): ApiResult<SubmissionReceipt> = ApiResult.Failure(ApiError.InvalidResponse)
}
