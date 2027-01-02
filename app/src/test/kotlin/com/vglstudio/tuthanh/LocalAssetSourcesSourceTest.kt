package com.vglstudio.tuthanh

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Production loads every file from R2: its set of local sources is empty, and no sample speech or picture is in it
 * (ADR-1001, section 2). CI builds no production, so this scans the sources of all modules. `ProductionModulesTest`
 * checks the other half: `:core:api-fake`, which holds the samples, is not in production.
 * The working directory of a unit test is the module directory.
 */
class LocalAssetSourcesSourceTest {
    /** Every file under `src/` of every module, except tests and build output. */
    private val sources: List<File> = (listOf(File("..", "app")) + modulesIn("core") + modulesIn("feature"))
        .flatMap { it.resolve("src").listFiles().orEmpty().toList() }
        .filter { it.isDirectory && !it.name.startsWith("test") && it.name != "androidTest" }
        .flatMap { sourceSet -> sourceSet.walkTopDown().filter { it.isFile } }

    private fun modulesIn(group: String): List<File> = File("..", group).listFiles().orEmpty().toList()

    private fun File.isUnder(folder: String): Boolean = invariantSeparatorsPath.startsWith("../$folder/")

    @Test
    fun onlyStaging_addsALocalSource() {
        val files = sources.filter { it.extension == "kt" }
        val users = files.filter { IMPORT in it.readLines() }.filterNot { it.isUnder("core/assets/src/main") }
        // Control: the scan finds the class that reads the samples and the staging module that adds it.
        assertEquals(
            setOf("BundledAssetSource.kt", "StagingAssetsModule.kt"),
            users.map { it.name }.toSet(),
        )
        val allowed = listOf("core/api-fake/src/main", "app/src/staging")
        assertEquals(emptyList<File>(), users.filterNot { file -> allowed.any { file.isUnder(it) } })
        // The module that declares the set needs no import: it must not fill the set either.
        val fillers = files.filter { it.isUnder("core/assets/src/main") && "IntoSet" in it.readText() }
        assertEquals(emptyList<File>(), fillers)
    }

    @Test
    fun samples_areOnlyInTheFakeApi() {
        val (samples, others) = sources.partition { it.isUnder("core/api-fake/src/main/resources/fake-assets") }
        val packed = samples.filter { it.extension in setOf("m4a", "webp") }
        val contents = packed.map { it.readBytes().toList() }.toSet()
        assertEquals(21, contents.size)
        assertTrue("found ${others.size} files", others.size > 100)
        // Compared by content: a copy under another name counts too. Only files of the same length are read.
        val lengths = packed.map { it.length() }.toSet()
        assertEquals(emptyList<File>(), others.filter { it.length() in lengths && it.readBytes().toList() in contents })
    }

    private companion object {
        const val IMPORT = "import com.vglstudio.tuthanh.core.assets.LocalAssetSource"
    }
}
