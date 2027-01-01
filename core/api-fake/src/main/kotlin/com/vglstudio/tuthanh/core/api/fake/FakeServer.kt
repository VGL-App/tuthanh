package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.SubmissionReceipt
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import java.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Empty frame for the tests written first: every call fails. */
@Suppress("UNUSED_PARAMETER", "RedundantSuspendModifier")
class FakeServer(
    private val reader: ContractReader,
    private val networkFailures: NetworkFailureReporter,
    private val conditions: FakeConditions = FakeConditions(),
    private val clock: Clock = Clock.systemDefaultZone(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    internal suspend fun loadPath(): ApiResult<LearningPath> = ApiResult.Failure(ApiError.InvalidResponse)

    internal suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        ApiResult.Failure(ApiError.InvalidResponse)

    internal suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> =
        ApiResult.Failure(ApiError.InvalidResponse)
}
