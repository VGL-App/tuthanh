package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.ResourceFont
import androidx.compose.ui.text.intl.LocaleList
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import java.nio.ByteBuffer
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment

/**
 * Reads the font files themselves. Asking the system (`Paint.hasGlyph`) also counts the fonts it falls back to, so a
 * missing character or a wrong weight would not show.
 */
@RunWith(AndroidJUnit4::class)
class HanziFontTest {
    @Test
    fun everyHanziStyle_usesAFontOfItsExactWeight() {
        val weights = hanziStyles(AppTextStyles).map { (name, style) ->
            val weight = FontFile(ByteBuffer.wrap(fontBytes(name, style))).weight
            assertEquals("$name: weight in the font file", style.fontWeight?.weight, weight)
            weight
        }
        assertEquals(listOf(900, 900, 900, 700, 700, 700), weights)
    }

    @Test
    fun everyHanziStyle_isSimplifiedChinese() {
        hanziStyles(AppTextStyles).forEach { (name, style) ->
            assertEquals(name, LocaleList("zh-Hans"), style.localeList)
        }
    }

    @Test
    fun bothFonts_haveEveryCharacterOfTheList() {
        // Only the line breaks go: the list has a space and an ideographic space.
        val characters = checkNotNull(javaClass.getResource("/hanzi-charset.txt")).readText().filter { it != '\n' }
        assertEquals(7050, characters.toSet().size)
        assertEquals(7050, characters.length)
        "啰〇。《·—…".forEach { assertTrue("$it is in the list", it in characters) }

        val fonts = bothFonts()
        assertEquals(setOf(700, 900), fonts.keys)
        fonts.forEach { (weight, bytes) ->
            val font = FontFile(ByteBuffer.wrap(bytes))
            assertEquals("characters missing in $weight", "", characters.filter { font.glyph(it) == 0 })
            "龘ǎ".forEach { assertEquals("$it in $weight", 0, font.glyph(it)) }
            assertNotEquals("中 in $weight", 0, font.glyph('中'))
        }
    }

    /** CI cannot run `scripts/hanzi-font.py --check`, which needs the source font. */
    @Test
    fun bothFonts_areTheFilesOfTheScript() {
        val expected = mapOf(
            700 to "55abb05bb4ba2fa9b91693c442455b8584b9865afe95487bb243d16e0233950b",
            900 to "5cd550fb911374be882507662cd6fe1a5cd3db3eeed1fe52e512d5a8bd5b8161",
        )
        assertEquals(expected, bothFonts().mapValues { (_, bytes) -> sha256(bytes) })
    }

    /** The two font files by the weight of the styles that use them. */
    private fun bothFonts(): Map<Int?, ByteArray> = hanziStyles(AppTextStyles)
        .distinctBy { (_, style) -> style.fontWeight }
        .associate { (name, style) -> style.fontWeight?.weight to fontBytes(name, style) }

    /** The file [style] points to. It must be a file of the app, and the only one of its weight. */
    private fun fontBytes(name: String, style: TextStyle): ByteArray {
        val family = style.fontFamily
        assertTrue("$name should use font files of the app, not $family", family is FontListFontFamily)
        val fonts = (family as FontListFontFamily).fonts.filter { it.weight == style.fontWeight }
        assertEquals("$name: fonts of weight ${style.fontWeight}", 1, fonts.size)
        val font = fonts.single()
        assertTrue("$name should use a font resource, not $font", font is ResourceFont)
        return RuntimeEnvironment.getApplication().resources.openRawResource((font as ResourceFont).resId)
            .use { it.readBytes() }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}

private class FontFile(private val data: ByteBuffer) {
    private val tables = (0 until data.getShort(4)).associate { index ->
        val record = 12 + 16 * index
        val tag = String(ByteArray(4) { data.get(record + it) }, Charsets.US_ASCII)
        tag to data.getInt(record + 8)
    }

    val weight: Int get() = u16(tables.getValue("OS/2") + 4)

    /** Glyph of [char] in the format 4 table of the Windows BMP encoding; 0 when the font does not have it. */
    fun glyph(char: Char): Int {
        val cmap = tables.getValue("cmap")
        val record = (0 until u16(cmap + 2)).map { cmap + 4 + 8 * it }.first { u16(it) == 3 && u16(it + 2) == 1 }
        val table = cmap + data.getInt(record + 4)
        check(u16(table) == 4)
        val doubled = u16(table + 6)
        val ends = table + 14
        val starts = ends + doubled + 2
        val segment = (0 until doubled step 2).first { u16(ends + it) >= char.code }
        if (u16(starts + segment) > char.code) return 0
        val delta = u16(starts + doubled + segment)
        val rangeAt = starts + 2 * doubled + segment
        val range = u16(rangeAt)
        if (range == 0) return (char.code + delta) and 0xFFFF
        val glyph = u16(rangeAt + range + 2 * (char.code - u16(starts + segment)))
        return if (glyph == 0) 0 else (glyph + delta) and 0xFFFF
    }

    private fun u16(at: Int) = data.getShort(at).toInt() and 0xFFFF
}
