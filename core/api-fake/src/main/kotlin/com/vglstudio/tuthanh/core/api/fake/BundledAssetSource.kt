package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.LocalAssetSource
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

    override suspend fun find(path: AssetPath): AssetResult? {
        val reason = failures[path] ?: return withContext(ioDispatcher) { copyOf(path) }
        // As a real download does, so the network dialog shows.
        if (reason == AssetFailureReason.NETWORK) networkFailures.reportNetworkFailure(SOURCE)
        return AssetResult.Unavailable(reason)
    }

    private fun copyOf(path: AssetPath): AssetResult? {
        val file = File(folder, path.value)
        if (file.isFile) return AssetResult.Ready(file)
        val packed = javaClass.getResourceAsStream("/fake-assets/${path.value}") ?: return null
        // Renamed when complete: a copy cut short, or still running in another load, never looks ready.
        val temp = File(folder, ".copy/${UUID.randomUUID()}")
        return try {
            temp.parentFile?.mkdirs()
            packed.use { input -> temp.outputStream().use { input.copyTo(it) } }
            file.parentFile?.mkdirs()
            if (!temp.renameTo(file)) throw IOException("Could not move ${path.value} into place")
            AssetResult.Ready(file)
        } catch (_: IOException) {
            AssetResult.Unavailable(AssetFailureReason.OTHER)
        } finally {
            temp.delete()
        }
    }

    private companion object {
        // Label in the network log; never a path.
        const val SOURCE = "bundled-assets"
    }
}

/** [RemoteAssets] for the unit tests of features: the packed files only, never a network. */
class FakeRemoteAssets(private val bundled: BundledAssetSource) : RemoteAssets {
    override suspend fun load(path: AssetPath): AssetResult =
        bundled.find(path) ?: AssetResult.Unavailable(AssetFailureReason.NOT_FOUND)
}
