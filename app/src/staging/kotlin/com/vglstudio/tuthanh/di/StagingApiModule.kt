package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.NoServerLessonRepository
import com.vglstudio.tuthanh.core.api.NoServerPathRepository
import com.vglstudio.tuthanh.core.api.PathRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Until the fake server of :core:api-fake is here (T-004), staging has no server either. */
@Module
@InstallIn(SingletonComponent::class)
object StagingApiModule {
    @Provides
    fun pathRepository(): PathRepository = NoServerPathRepository()

    @Provides
    fun lessonRepository(): LessonRepository = NoServerLessonRepository()
}
