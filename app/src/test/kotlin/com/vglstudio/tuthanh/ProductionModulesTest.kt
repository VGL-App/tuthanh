package com.vglstudio.tuthanh

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The fake server and its sample content never reach users (ADR-1001, section 2): `:core:api-fake` is on the runtime
 * classpath of staging builds only. Production is not built on CI, so app/build.gradle.kts resolves the runtime
 * classpath of each variant, direct and transitive modules, and passes the module paths to this test.
 */
class ProductionModulesTest {
    private fun modules(variant: String): List<String> {
        val value = System.getProperty("runtimeModules.$variant")
        assertNotNull("app/build.gradle.kts passes no modules of $variant", value)
        return value.orEmpty().split(",")
    }

    @Test
    fun production_hasNoFakeApi() {
        listOf("productionDebug", "productionRelease").forEach { variant ->
            val modules = modules(variant)
            // Control: the list is the real classpath of the app.
            assertTrue("$variant: $modules", ":core:api" in modules)
            assertFalse("$variant: $modules", FAKE_API in modules)
        }
    }

    @Test
    fun staging_hasFakeApi() {
        // Control of the test above: the same lookup finds the module where it is expected.
        listOf("stagingDebug", "stagingRelease").forEach { variant ->
            val modules = modules(variant)
            assertTrue("$variant: $modules", FAKE_API in modules)
        }
    }

    @Test
    fun everyVariant_hasLessonModules() {
        listOf("stagingDebug", "stagingRelease", "productionDebug", "productionRelease").forEach { variant ->
            val modules = modules(variant)
            LESSON_MODULES.forEach { assertTrue("$it not in $variant: $modules", it in modules) }
        }
    }

    private companion object {
        const val FAKE_API = ":core:api-fake"
        val LESSON_MODULES = listOf(":core:api", ":core:audio", ":core:exercise", ":feature:path", ":feature:lesson")
    }
}
