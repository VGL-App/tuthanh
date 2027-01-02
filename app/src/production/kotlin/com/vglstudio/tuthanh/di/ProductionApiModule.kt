package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.NoServerLessonRepository
import com.vglstudio.tuthanh.core.api.NoServerPathRepository
import com.vglstudio.tuthanh.core.api.PathRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Production has no server yet: every call fails with `ApiError.NoServer` (ADR-1001). */
@Module
@InstallIn(SingletonComponent::class)
object ProductionApiModule {
    @Provides
    fun pathRepository(): PathRepository = NoServerPathRepository()

    @Provides
    fun lessonRepository(): LessonRepository = NoServerLessonRepository()
}
