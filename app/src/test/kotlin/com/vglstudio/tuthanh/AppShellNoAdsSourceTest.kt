package com.vglstudio.tuthanh

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The app shell starts no ads SDK and asks for no ad consent (ADR-1006, decision 1); only the ad gallery of staging
 * may ask. Scans the sources by symbol, without comments. The working directory of a unit test is the module
 * directory.
 */
class AppShellNoAdsSourceTest {
    private fun sources(vararg dirs: String): Map<File, String> = dirs.map(::File)
        .flatMap { dir -> dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList() }
        .associateWith { withoutComments(it.readText()) }

    /** Strings are matched first and kept: a URL or a path pattern in one is not the start of a comment. */
    private fun withoutComments(text: String): String =
        STRING_OR_COMMENT.replace(text) { match -> if (match.value.startsWith("\"")) match.value else "" }

    private fun Map<File, String>.matching(regex: Regex): List<String> =
        filterValues { regex.containsMatchIn(it) }.keys.map { it.name }.sorted()

    @Test
    fun appMain_neverStartsAdsNorAsksConsent() {
        val main = sources("src/main")
        // Control: the scan sees the shell.
        val names = main.keys.map { it.name }
        assertTrue("MainActivity.kt not scanned", "MainActivity.kt" in names)
        assertTrue("TemplateApplication.kt not scanned", "TemplateApplication.kt" in names)
        val offenders = FORBIDDEN.associate { it.pattern to main.matching(it) }.filterValues { it.isNotEmpty() }
        assertEquals(emptyMap<String, List<String>>(), offenders)
    }

    @Test
    fun onlyAdGallery_gathersConsent() {
        val all = sources("src/main", "src/staging", "src/production")
        assertEquals(listOf("AdGalleryActivity.kt"), all.matching(GATHER_CONSENT))
    }

    @Test
    fun noScreenOfTheApp_hasThePrivacyOptionsEntry() {
        val features = File("../feature").listFiles().orEmpty().map { File(it, "src/main").path }
        val screens = sources("src/main", *features.toTypedArray())
        // Control: the scan sees the screens of the features.
        assertTrue("SampleScreen.kt not scanned", screens.keys.any { it.name == "SampleScreen.kt" })
        assertEquals(emptyList<String>(), screens.matching(PRIVACY_OPTIONS_IMPORT))
    }

    private companion object {
        val STRING_OR_COMMENT = Regex(
            "\"\"\".*?\"\"\"|\"(?:\\\\.|[^\"\\\\\\n])*\"|/\\*.*?\\*/|//[^\\n]*",
            RegexOption.DOT_MATCHES_ALL,
        )
        val GATHER_CONSENT = Regex("\\bgatherConsent\\s*\\(")
        val PRIVACY_OPTIONS_IMPORT =
            Regex("import com\\.vglstudio\\.tuthanh\\.core\\.ads\\.PrivacyOptions(Button|Entry)\\b")
        val FORBIDDEN = listOf(
            GATHER_CONSENT,
            Regex("\\bshowPrivacyOptionsForm\\s*\\("),
            Regex("\\bads\\s*\\.\\s*start\\s*\\("),
            Regex("\\bAppActivityFilter\\b"),
            Regex("\\bAppsFlyerStartup\\b"),
            Regex("^\\s*import com\\.google\\.android\\.(ump|gms\\.ads)\\b", RegexOption.MULTILINE),
        )
    }
}
