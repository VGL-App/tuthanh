package com.vglstudio.tuthanh.core.api

import kotlinx.coroutines.flow.Flow

/** What the rest of the app may know about the results that [LessonResultSender] sends. */
interface LessonResults {
    /**
     * The id of a lesson, each time the server has recorded a whole go at it: the learning path may have changed.
     * Only for those who listen at that moment; whoever comes later loads the path anyway.
     */
    val recorded: Flow<String>
}
