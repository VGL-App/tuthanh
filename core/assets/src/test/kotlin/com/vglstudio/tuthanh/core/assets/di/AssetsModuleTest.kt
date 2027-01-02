package com.vglstudio.tuthanh.core.assets.di

import android.content.Context
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.AssetsConfig
import com.vglstudio.tuthanh.core.assets.LocalAssetSource
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import dagger.multibindings.Multibinds
import io.mockk.every
import io.mockk.mockk
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AssetsModuleTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val path = AssetPath("audio/v1/w_shu.m4a")

    private fun assets(sources: Set<LocalAssetSource>) = AssetsModule.remoteAssets(
        context = mockk<Context> { every { noBackupFilesDir } returns folder.root },
        config = AssetsConfig("https://assets.example.com"),
        logger = RecordingAppLogger(),
        networkFailures = {},
        sources = sources,
    )

    /** Production: the files already downloaded are still found in the same folder. */
    @Test
    fun noSources_usesTheR2Folder() = runTest {
        val kept = File(folder.root, "r2-assets/${path.value}")
        kept.parentFile?.mkdirs()
        kept.writeText("downloaded")
        assertEquals(AssetResult.Ready(kept), assets(emptySet()).load(path))
    }

    @Test
    fun sources_areAskedFirst() = runTest {
        val packed = AssetResult.Ready(File("packed"))
        val source = object : LocalAssetSource {
            override suspend fun find(path: AssetPath): AssetResult = packed
        }
        assertEquals(packed, assets(setOf(source)).load(path))
    }

    /** Without it a build that packs no files, such as production, does not compile. CI builds no production. */
    @Test
    fun emptySet_isDeclared() {
        val declaration = LocalAssetSourcesModule::class.java.methods.single { it.returnType == Set::class.java }
        assertTrue(declaration.isAnnotationPresent(Multibinds::class.java))
    }
}
