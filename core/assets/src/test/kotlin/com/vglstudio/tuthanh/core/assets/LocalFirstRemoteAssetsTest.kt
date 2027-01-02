package com.vglstudio.tuthanh.core.assets

import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalFirstRemoteAssetsTest {
    private val path = AssetPath("audio/v1/w_shu.m4a")
    private val fromR2 = AssetResult.Ready(File("from-r2"))
    private val asked = mutableListOf<String>()

    private val remote = object : RemoteAssets {
        override suspend fun load(path: AssetPath): AssetResult {
            asked += "r2 ${path.value}"
            return fromR2
        }
    }

    private fun source(name: String, answer: AssetResult?) = object : LocalAssetSource {
        override suspend fun find(path: AssetPath): AssetResult? {
            asked += "$name ${path.value}"
            return answer
        }
    }

    @Test
    fun noSources_loadsFromR2() = runTest {
        assertEquals(fromR2, LocalFirstRemoteAssets(emptySet(), remote).load(path))
        assertEquals(listOf("r2 audio/v1/w_shu.m4a"), asked)
    }

    @Test
    fun sourceWithTheFile_isEnough() = runTest {
        val packed = AssetResult.Ready(File("packed"))
        assertEquals(packed, LocalFirstRemoteAssets(setOf(source("one", packed)), remote).load(path))
        assertEquals(listOf("one audio/v1/w_shu.m4a"), asked)
    }

    @Test
    fun noSourceHasTheFile_asksAllThenR2() = runTest {
        val assets = LocalFirstRemoteAssets(linkedSetOf(source("one", null), source("two", null)), remote)
        assertEquals(fromR2, assets.load(path))
        assertEquals(listOf("one", "two", "r2").map { "$it audio/v1/w_shu.m4a" }, asked)
    }

    /** A planned failure must reach the screen, not be hidden by a download that works. */
    @Test
    fun failureOfASource_isTheAnswer() = runTest {
        AssetFailureReason.entries.forEach { reason ->
            val failed = AssetResult.Unavailable(reason)
            assertEquals(failed, LocalFirstRemoteAssets(setOf(source("one", failed)), remote).load(path))
        }
        assertEquals(List(3) { "one audio/v1/w_shu.m4a" }, asked)
    }
}
