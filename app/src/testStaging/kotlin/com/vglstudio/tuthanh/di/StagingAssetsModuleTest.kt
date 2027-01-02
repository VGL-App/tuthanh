package com.vglstudio.tuthanh.di

import android.content.Context
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.LocalAssetSource
import dagger.multibindings.IntoSet
import io.mockk.every
import io.mockk.mockk
import java.io.File
import javax.inject.Singleton
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class StagingAssetsModuleTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun source_hasTheSampleFiles() = runTest {
        val context = mockk<Context> { every { noBackupFilesDir } returns folder.root }
        val source = StagingAssetsModule.bundledAssets(context) {}
        // Not the folder of R2: a sample must never be taken for a downloaded file.
        listOf("audio/v1/w_dongxi.m4a", "images/v1/w_dongxi.webp").forEach {
            assertEquals(AssetResult.Ready(File(folder.root, "bundled-assets/$it")), source.find(AssetPath(it)))
        }
    }

    /** Without `@IntoSet`, `RemoteAssets` would not ask it. Once for the app: a planned failure is kept in the object. */
    @Test
    fun source_isOneElementOfTheSet() {
        val provider = StagingAssetsModule::class.java.methods.single { it.returnType == LocalAssetSource::class.java }
        assertTrue(provider.isAnnotationPresent(IntoSet::class.java))
        assertTrue(provider.isAnnotationPresent(Singleton::class.java))
    }
}
