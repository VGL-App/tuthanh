package com.vglstudio.tuthanh.core.api

import kotlinx.coroutines.flow.Flow

interface LessonResults {
    val recorded: Flow<String>
}
