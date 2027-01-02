package com.vglstudio.tuthanh.core.exercise.di

import com.vglstudio.tuthanh.core.exercise.question.ExerciseType
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/** Declares the set, so the app also builds without a single type. Each type binds itself next to its own code. */
@Module
@InstallIn(SingletonComponent::class)
internal interface ExerciseTypesModule {
    @Multibinds
    fun exerciseTypes(): Set<ExerciseType<*>>
}
