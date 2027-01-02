package com.vglstudio.tuthanh

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every repository of :core:api has a Hilt binding in both flavors (ADR-1001). Production is not built on CI, so a
 * missing one would only show when a release is built. The working directory of a unit test is the module directory.
 */
class ApiBindingsSourceTest {
    private fun kotlinSources(folder: String): String = File(folder).walkTopDown()
        .filter { it.isFile && it.extension == "kt" }
        .joinToString("\n") { it.readText() }

    @Test
    fun everyRepository_isBoundInBothFlavors() {
        val repositories = Regex("(?m)^interface (\\w+Repository)\\b")
            .findAll(kotlinSources("../core/api/src/main/kotlin"))
            .map { it.groupValues[1] }
            .toList()
        // Control: the scan finds the interfaces.
        assertTrue("found $repositories", repositories.containsAll(listOf("PathRepository", "LessonRepository")))
        listOf("staging", "production").forEach { flavor ->
            val sources = kotlinSources("src/$flavor/kotlin")
            repositories.forEach { name ->
                val binding = Regex("fun \\w+\\([^)]*\\): $name\\b")
                assertTrue("src/$flavor has no binding for $name", binding.containsMatchIn(sources))
            }
        }
    }
}
