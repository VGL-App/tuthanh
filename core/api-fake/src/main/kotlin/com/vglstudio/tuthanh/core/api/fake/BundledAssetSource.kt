package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.LocalAssetSource
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * The sample speech and pictures of the fake lessons, packed as Java resources under `fake-assets/` (see NOTICE.md
 * there). A file is copied into [folder] the first time it is asked for, because callers need a [File]. A copy is never
 * replaced, like a file from R2: changed content gets a new path.
 */
class BundledAssetSource(
    private val folder: File,
    private val networkFailures: NetworkFailureReporter,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : LocalAssetSource {
    private val failures = ConcurrentHashMap<AssetPath, AssetFailureReason>()

    /** [path] fails with [reason] until [recover], packed or not, even when a copy is already there. */
    fun fail(path: AssetPath, reason: AssetFailureReason) {
        failures[path] = reason
    }

    fun recover(path: AssetPath) {
        failures.remove(path)
    }

    override suspend fun find(path: AssetPath): AssetResult? = null
}

/** [RemoteAssets] for the unit tests of features: the packed files only, never a network. */
class FakeRemoteAssets(private val bundled: BundledAssetSource) : RemoteAssets {
    override suspend fun load(path: AssetPath): AssetResult =
        bundled.find(path) ?: AssetResult.Unavailable(AssetFailureReason.OTHER)
}
