package com.vglstudio.tuthanh.core.assets

/** Asks each of [sources], then [remote]. Without sources it is [remote]. */
internal class LocalFirstRemoteAssets(private val sources: Set<LocalAssetSource>, private val remote: RemoteAssets) :
    RemoteAssets {
    override suspend fun load(path: AssetPath): AssetResult =
        sources.firstNotNullOfOrNull { it.find(path) } ?: remote.load(path)
}
