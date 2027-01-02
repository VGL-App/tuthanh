package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.logging.AppLogger
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Suppress("UNUSED_PARAMETER")
class LessonResultSender(
    private val repository: LessonRepository,
    private val logger: AppLogger,
    private val scope: CoroutineScope,
) : LessonResults {
    @Inject
    constructor(repository: LessonRepository, logger: AppLogger) :
        this(repository, logger, CoroutineScope(SupervisorJob() + Dispatchers.Default))

    override val recorded: Flow<String> = emptyFlow()

    fun send(submission: LessonSubmission): Deferred<LessonResult?> = CompletableDeferred(value = null)
}
