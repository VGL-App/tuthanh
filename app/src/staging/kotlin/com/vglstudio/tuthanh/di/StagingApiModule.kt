package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.api.fake.FakeConditions
import com.vglstudio.tuthanh.core.api.fake.FakeLessonRepository
import com.vglstudio.tuthanh.core.api.fake.FakePathRepository
import com.vglstudio.tuthanh.core.api.fake.FakeServer
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

/** Staging runs on the fake server of :core:api-fake until the backend is there (ADR-1001, section 2). */
@Module
@InstallIn(SingletonComponent::class)
object StagingApiModule {
    /** One for the whole app: a lesson sent through one repository must open the next one in the other. */
    @Provides
    @Singleton
    fun fakeServer(reader: ContractReader, networkFailures: NetworkFailureReporter): FakeServer =
        FakeServer(reader, networkFailures, FakeConditions(delay = ANSWER_DELAY))

    @Provides
    fun pathRepository(server: FakeServer): PathRepository = FakePathRepository(server)

    @Provides
    fun lessonRepository(server: FakeServer): LessonRepository = FakeLessonRepository(server)

    /** Long enough to see the loading states. */
    private val ANSWER_DELAY = 600.milliseconds
}
