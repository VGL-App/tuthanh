package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import java.io.File
import java.nio.ByteBuffer
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** The JSON of the fake lessons and the packed files belong together. */
class SampleAssetsTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val packedFolder = File("src/main/resources/fake-assets")

    /** Read from the raw JSON: a question the app skips, or a word nobody asks, needs its file too. */
    private val paths: Set<String> = File("src/main/resources/fake-api").listFiles().orEmpty()
        .flatMap { file -> Regex("\"(?:audio|image)\": \"([^\"]+)\"").findAll(file.readText()) }
        .map { it.groupValues[1] }
        .toSet()

    private fun packed(extension: String): List<File> =
        packedFolder.walkTopDown().filter { it.extension == extension }.toList()

    private fun File.text(from: Int, length: Int): String = String(readBytes(), from, length, Charsets.US_ASCII)

    @Test
    fun everyPathOfTheJson_isPacked() = runTest {
        // Control: the scan finds the 17 sounds and the 4 pictures.
        assertEquals(mapOf("m4a" to 17, "webp" to 4), paths.groupingBy { it.substringAfterLast('.') }.eachCount())
        val source = BundledAssetSource(temporary.root, {})
        assertEquals(emptyList<String>(), paths.filter { source.find(AssetPath(it)) !is AssetResult.Ready })
    }

    @Test
    fun everyPackedFile_isUsedOrTheNotice() {
        val files = packedFolder.walkTopDown().filter { it.isFile }.map { it.relativeTo(packedFolder).path }.toSet()
        assertEquals(paths + "NOTICE.md", files)
    }

    @Test
    fun sounds_areShortM4a() {
        val sounds = packed("m4a")
        assertEquals(17, sounds.size)
        sounds.forEach { file ->
            assertEquals(file.name, "ftypM4A ", file.text(4, 8))
            // The movie header: version, flags and two dates, then the time scale and the length.
            val bytes = file.readBytes()
            val header = String(bytes, Charsets.ISO_8859_1).indexOf("mvhd") + 4
            val seconds = ByteBuffer.wrap(bytes).run { getInt(header + 16).toDouble() / getInt(header + 12) }
            assertTrue("${file.name}: $seconds s", seconds in 0.4..4.0)
        }
    }

    @Test
    fun pictures_areWebp() {
        val pictures = packed("webp")
        assertEquals(4, pictures.size)
        pictures.forEach { assertEquals(it.name, "RIFF" to "WEBP", it.text(0, 4) to it.text(8, 4)) }
    }

    /** Both kinds of word card can be tried on staging. */
    @Test
    fun someWordsHaveAPicture_someHaveNone() = runTest {
        val lessons = listOf(LESSON_1, LESSON_2).map { FakeServerFixture().lesson(it) }
        val withPicture = lessons.flatMap { it.exercises }.filterIsInstance<IntroExercise>().flatMap { it.blocks }
            .filterIsInstance<IntroBlock.WordCard>()
            .mapNotNull { card -> card.image?.let { card.word.id to it } }
        val source = BundledAssetSource(temporary.root, {})
        withPicture.forEach { (word, image) -> assertTrue(word, source.find(image) is AssetResult.Ready) }
        val shown = withPicture.map { it.first }.toSet()
        assertEquals(setOf("w_dongxi", "w_shu", "w_laoshi", "w_xuesheng"), shown)
        assertTrue("w_ren" in lessons.flatMap { it.words.keys } - shown)
    }
}
