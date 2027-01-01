package com.vglstudio.tuthanh.core.analytics

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The app has no AppsFlyer SDK (ADR-1006): no source file imports it and no build file declares it, so a sync from the
 * template cannot bring it back unnoticed. Scans the main sources and the build files of every module by symbol; the
 * build file of this module declares them as inputs of the test task. The working directory of a unit test is the
 * module directory.
 */
class AppsFlyerSdkUseTest {
    private val root = File("../..")

    private val repoFiles: List<File> by lazy {
        root.walkTopDown()
            .onEnter { it.name !in SKIPPED_DIRS }
            .filter { it.isFile }
            .toList()
    }

    private val mainSources: List<File> by lazy {
        repoFiles.filter { it.extension == "kt" && "/src/main/" in it.invariantSeparatorsPath }
    }

    @Test
    fun noFile_importsTheSdk() {
        // Control: the scan sees the main sources of this module.
        assertTrue(
            "No main source found from ${root.absolutePath}",
            mainSources.any { "core/analytics/src/main/" in it.invariantSeparatorsPath },
        )
        val importing = mainSources.filter { file ->
            file.readLines().any { it.trimStart().startsWith("import com.appsflyer") }
        }
        assertEquals(emptyList<String>(), importing.map { it.name })
    }

    @Test
    fun noAdRevenueApi() {
        assertTrue(mainSources.isNotEmpty())
        val offenders = mainSources.filter { file ->
            val text = file.readText()
            "logAdRevenue" in text || "import com.appsflyer.adrevenue" in text
        }
        assertTrue("Ad revenue API of AppsFlyer used in: $offenders", offenders.isEmpty())
    }

    @Test
    fun noBuildFile_declaresTheSdk() {
        val catalog = File(root, "gradle/libs.versions.toml")
        val buildFiles = repoFiles.filter { it.name.endsWith(".gradle.kts") } + catalog
        val paths = buildFiles.map { it.relativeTo(root).invariantSeparatorsPath }
        // Controls: the scan sees the build file of this module and the catalog, and the pattern finds a declaration.
        assertTrue("core/analytics/build.gradle.kts not scanned", "core/analytics/build.gradle.kts" in paths)
        assertTrue("Missing ${catalog.absolutePath}", catalog.isFile)
        assertTrue(SDK_DECLARATION.containsMatchIn("implementation(libs.appsflyer)"))
        val declaring = buildFiles.filter { SDK_DECLARATION.containsMatchIn(it.readText()) }
        assertEquals(emptyList<String>(), declaring.map { it.relativeTo(root).invariantSeparatorsPath })
    }

    private companion object {
        val SKIPPED_DIRS = setOf("build", ".gradle", ".git", ".idea", "node_modules")
        val SDK_DECLARATION = Regex("com\\.appsflyer:|libs\\.appsflyer|group = \"com\\.appsflyer\"")
    }
}
