package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.designsystem.component.coloredArguments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Colors and sizes are those of the design, `components.md`, section HanVietNote. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class HanVietNoteTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun misleading_warnsInWordsIconAndColors() {
        composeRule.setOnGround { HanVietNote("đông tây", Modifier.width(379.dp).testTag(NOTE), "đồ vật") }

        val note = composeRule.onNodeWithTag(NOTE)
        note.assertSize(width = 379f, height = 102f)
        note.assertTextEquals("Hán Việt lệch nghĩa", SENTENCE)
        val window = composeRule.drawWindow()
        assertEquals("#DFE4FF", hexOf(note.pixelAt(window, 8.dp, 50.dp)))
        val icon = (16..33).flatMap { x -> (12..29).map { y -> hexOf(note.pixelAt(window, x.dp, y.dp)) } }
        assertTrue("warning icon", "#14208A" in icon)
        val sentence = composeRule.part(NOTE, SENTENCE).rect
        listOf(0xFF12152B, 0xFF7F1B04, 0xFF0B4F22).forEach {
            assertTrue("sentence has ${it.toString(16)}", window.shows(Color(it), sentence))
        }
    }

    @Test
    fun sameMeaning_showsTheReadingWithoutAWarning() {
        composeRule.setOnGround { HanVietNote("lão sư", note = "Ghi chú của bài.", Modifier.testTag(NOTE)) }

        val note = composeRule.onNodeWithTag(NOTE)
        note.assertTextEquals("Hán Việt", "lão sư", "Ghi chú của bài.")
        val window = composeRule.drawWindow()
        assertEquals("#E6E9F3", hexOf(note.pixelAt(window, 8.dp, 50.dp)))
        assertTrue(window.shows(Color(0xFF12152B), composeRule.part(NOTE, "lão sư").rect))
        assertFalse("no warning color", window.shows(Color(0xFF7F1B04), note.rect))
    }

    @Test
    fun note_keepsTheFontAndLanguageOfItsChinese() {
        composeRule.setOnGround {
            HanVietNote("lão sư", Modifier.testTag(NOTE), note = withTeacherInChinese("Viết là "))
        }

        composeRule.part(NOTE, "Viết là 老师").assertChineseKeepsItsStyle("老师")
    }

    @Test
    fun word_isNamedInChinese_inBothLooks() {
        composeRule.setOnGround {
            HanVietNote("lão sư", Modifier.testTag(NOTE), word = "老师")
            HanVietNote("đông tây", "Ghi chú của bài.", Modifier.testTag(WARNING), "đồ vật", word = "东西")
        }

        composeRule.onNodeWithTag(NOTE).assertTextEquals("Hán Việt: 老师", "lão sư")
        composeRule.part(NOTE, "Hán Việt: 老师").assertChineseKeepsItsStyle("老师")
        composeRule.part(WARNING, "Hán Việt lệch nghĩa: 东西").assertChineseKeepsItsStyle("东西")
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun word_onTwoLines_linesDoNotTouch() {
        composeRule.setOnGround {
            HanVietNote("xuất tô xa tư cơ", Modifier.width(240.dp).testTag(NOTE), word = "出租车司机")
            HanVietNote("xuất tô xa tư cơ", Modifier.width(320.dp).testTag(WARNING), "tài xế taxi", word = "出租车司机")
        }

        assertLinesDoNotTouch(NOTE, "Sino-Vietnamese reading: 出租车司机")
        assertLinesDoNotTouch(WARNING, "Misleading Sino-Vietnamese reading: 出租车司机")
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun english_fillsBothArguments() {
        composeRule.setOnGround { HanVietNote("đông tây", Modifier.testTag(NOTE), "đồ vật") }

        composeRule.onNodeWithTag(NOTE).assertTextEquals(
            "Misleading Sino-Vietnamese reading",
            "The Sino-Vietnamese reading is “đông tây”, but it means “đồ vật”.",
        )
    }

    @Test
    fun coloredArguments_colorsEachArgumentWithItsQuotes() {
        val text = coloredArguments("%2\$s là “%1\$s”.", listOf("a%2\$s" to Color.Red, "b" to Color.Green))

        assertEquals("b là “a%2\$s”.", text.text)
        fun colored(color: Color): List<String> =
            text.spanStyles.filter { it.item.color == color }.map { it.textIn(text) }
        assertEquals(listOf("“a%2\$s”"), colored(Color.Red))
        assertEquals(listOf("b"), colored(Color.Green))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_isNotCut() {
        composeRule.setOnGround(fontScale = 2f) {
            HanVietNote("đông tây", "Chữ thứ hai đọc nhẹ.", Modifier.width(328.dp).testTag(NOTE), "đồ vật", "东西")
        }

        composeRule.assertNoTextIsCut()
        assertLinesDoNotTouch(NOTE, "Hán Việt lệch nghĩa: 东西")
    }

    /** No stroke is drawn within 1 dp of the edge between two lines of [text]. The box of a line does not show that. */
    private fun assertLinesDoNotTouch(tag: String, text: String) {
        val label = composeRule.part(tag, text)
        val layout = label.textLayout()
        assertTrue("$text is on more than one line", layout.lineCount > 1)
        val rect = label.rect
        val columns = rect.left.toInt() until rect.right.toInt()
        val window = composeRule.drawWindow()
        val ground = window.getPixel(columns.first, rect.top.toInt() - 6)
        repeat(layout.lineCount - 1) { line ->
            val edge = (rect.top + layout.getLineBottom(line)).toInt()
            val drawn = (edge - 3 until edge + 3).filter { y -> columns.any { x -> window.getPixel(x, y) != ground } }
            assertEquals("$text, rows drawn at the end of line $line", emptyList<Int>(), drawn.map { it - edge })
        }
    }

    private fun AnnotatedString.Range<*>.textIn(text: AnnotatedString): String = text.text.substring(start, end)

    private companion object {
        const val NOTE = "note"
        const val WARNING = "warning"
        const val SENTENCE = "Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”."
    }
}
