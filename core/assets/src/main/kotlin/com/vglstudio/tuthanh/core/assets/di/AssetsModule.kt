package com.vglstudio.tuthanh.core.assets.di

import android.content.Context
import com.vglstudio.tuthanh.core.assets.AssetsConfig
import com.vglstudio.tuthanh.core.assets.DefaultRemoteAssets
import com.vglstudio.tuthanh.core.assets.HttpAssetDownloader
import com.vglstudio.tuthanh.core.assets.LocalAssetSource
import com.vglstudio.tuthanh.core.assets.LocalFirstRemoteAssets
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.assets.downloadFailureLogger
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds
import java.io.File
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers

/** :app provides [AssetsConfig] for its build flavor. */
@Module
@InstallIn(SingletonComponent::class)
internal object AssetsModule {
    @Provides
    @Singleton
    fun remoteAssets(
        @ApplicationContext context: Context,
        config: AssetsConfig,
        logger: AppLogger,
        networkFailures: NetworkFailureReporter,
        sources: Set<@JvmSuppressWildcards LocalAssetSource>,
    ): RemoteAssets = LocalFirstRemoteAssets(
        sources = sources,
        remote = DefaultRemoteAssets(
            config = config,
            // Not the cache dir: the system may clear that, and files must stay available offline.
            // Not backed up: they can always be downloaded again.
            cacheDir = File(context.noBackupFilesDir, "r2-assets"),
            downloader = HttpAssetDownloader(),
            ioDispatcher = Dispatchers.IO,
            onDownloadFailed = downloadFailureLogger(logger),
            networkFailures = networkFailures,
        ),
    )
}

@Module
@InstallIn(SingletonComponent::class)
internal interface LocalAssetSourcesModule {
    /** Declares the set so it exists (empty) in builds that pack no files, such as production. */
    @Multibinds
    fun localAssetSources(): Set<LocalAssetSource>
}
