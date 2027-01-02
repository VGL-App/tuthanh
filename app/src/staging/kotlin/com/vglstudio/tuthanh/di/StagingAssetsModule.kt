package com.vglstudio.tuthanh.di

import android.content.Context
import com.vglstudio.tuthanh.core.api.fake.BundledAssetSource
import com.vglstudio.tuthanh.core.assets.LocalAssetSource
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import java.io.File
import javax.inject.Singleton

/** Staging plays the sample speech and shows the sample pictures of :core:api-fake (ADR-1001, section 2). */
@Module
@InstallIn(SingletonComponent::class)
object StagingAssetsModule {
    @Provides
    @IntoSet
    @Singleton
    fun bundledAssets(
        @ApplicationContext context: Context,
        networkFailures: NetworkFailureReporter,
    ): LocalAssetSource = BundledAssetSource(File(context.noBackupFilesDir, "bundled-assets"), networkFailures)
}
