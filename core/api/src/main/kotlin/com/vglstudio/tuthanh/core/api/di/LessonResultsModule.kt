package com.vglstudio.tuthanh.core.api.di

import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.api.LessonResults
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface LessonResultsModule {
    /** The sender is a singleton, so whoever listens hears the one that the lesson sends with. */
    @Binds
    fun bindLessonResults(sender: LessonResultSender): LessonResults
}
