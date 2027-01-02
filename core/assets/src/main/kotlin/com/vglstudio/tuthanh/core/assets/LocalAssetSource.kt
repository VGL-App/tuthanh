package com.vglstudio.tuthanh.core.assets

/**
 * A place on the device that [RemoteAssets] asks before it downloads, for example files packed into a staging build.
 * A build adds its sources to the Hilt set (multibindings). The set is empty by default, and production keeps it
 * empty: every file then comes from R2.
 */
interface LocalAssetSource {
    /**
     * The answer for [path], or null when this source does not have the file: the next source is asked, then R2.
     * [AssetResult.Unavailable] is an answer too: nothing else is asked.
     *
     * Main-safe, and never throws an [java.io.IOException]: a file that cannot be read or copied is
     * [AssetResult.Unavailable]. [RemoteAssets] does not catch what a source throws.
     */
    suspend fun find(path: AssetPath): AssetResult?
}
