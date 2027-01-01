package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.config.FeatureFlag
import dagger.Provides
import dagger.multibindings.IntoSet
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The flags staging builds turn on without Remote Config (ADR-0003; section 8 of the path and lesson specs). */
class StagingFeatureFlagsModuleTest {
    private val providers = StagingFeatureFlagsModule::class.java.declaredMethods
        .filter { it.isAnnotationPresent(Provides::class.java) }

    @Test
    fun stagingTurnsOn_sampleLoadingPathAndLesson() {
        assertTrue(providers.toString(), providers.all { it.isAnnotationPresent(IntoSet::class.java) })
        val keys = providers.map { (it.invoke(StagingFeatureFlagsModule) as FeatureFlag).key }
        assertEquals(
            listOf(
                "feature_lesson_enabled",
                "feature_loading_enabled",
                "feature_path_enabled",
                "feature_sample_enabled",
            ),
            keys.sorted(),
        )
    }

    @Test
    fun everyProvider_isQualified() {
        // LocallyEnabledFlags is not kept at run time, so this reads the source. Without the qualifier Hilt builds
        // another set that nobody reads, and the flag silently stays off.
        val source = File("src/staging/kotlin/com/vglstudio/tuthanh/di/StagingFeatureFlagsModule.kt").readText()
        val qualified = Regex("@Provides\\s+@IntoSet\\s+@LocallyEnabledFlags\\s+fun ").findAll(source).count()
        // Control: providers were found.
        assertTrue(providers.isNotEmpty())
        assertEquals(providers.size, qualified)
    }
}
