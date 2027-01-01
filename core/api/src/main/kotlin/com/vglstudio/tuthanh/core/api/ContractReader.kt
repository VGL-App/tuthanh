package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.api.json.LessonDto
import com.vglstudio.tuthanh.core.api.json.LessonMapper
import com.vglstudio.tuthanh.core.api.json.PathDto
import com.vglstudio.tuthanh.core.api.json.ReceiptDto
import com.vglstudio.tuthanh.core.api.json.missingFields
import com.vglstudio.tuthanh.core.api.json.toModel
import com.vglstudio.tuthanh.core.logging.AppLogger
import javax.inject.Inject
import kotlinx.serialization.json.Json

/**
 * Turns the JSON of the server into models. Only for implementations of the repositories, real or fake; features use
 * the repositories. Reading a lesson takes a moment: call it off the main thread.
 */
class ContractReader @Inject constructor(private val logger: AppLogger) {
    private val json = Json { ignoreUnknownKeys = true }

    fun readPath(text: String): ApiResult<LearningPath> =
        read("path") { json.decodeFromString(PathDto.serializer(), text).toModel(logger) }

    /** A question of a type outside [supportedTypes], or with broken content, is left out and listed as skipped. */
    fun readLesson(text: String, supportedTypes: Set<String>): ApiResult<Lesson> = read("lesson") {
        LessonMapper(json, logger, supportedTypes).map(json.decodeFromString(LessonDto.serializer(), text))
    }

    fun readReceipt(text: String): ApiResult<SubmissionReceipt> =
        read("receipt") { json.decodeFromString(ReceiptDto.serializer(), text).toModel(logger) }

    private inline fun <T> read(what: String, block: () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: IllegalArgumentException) {
        // The exception is not logged: its message quotes the answer of the server (ADR-1001).
        logger.error(API_LOG_TAG, "unreadable answer: $what${missingFields(e)}")
        ApiResult.Failure(ApiError.InvalidResponse)
    }
}

internal const val API_LOG_TAG = "api"
