package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.WordRow
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.MAX_HANZI_SCALE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `LessonResultScreen_passed_light.md` and `_failed_light.md`, section 3. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class WordRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun row_isWhereTheDesignHasIt() {
        composeRule.setInFrame {
            WordRow(syllables = Dongxi, title = "đồ vật", modifier = Modifier.testTag(ROW))
            WordRow(syllables = Shenme, title = "cái gì", modifier = Modifier.testTag(LONG_ROW), detail = "Câu 6")
        }

        composeRule.onNodeWithTag(ROW).assertSize(height = 56f)
        composeRule.onNodeWithTag(LONG_ROW).assertSize(height = 64f)
        val title = composeRule.frameText("đồ vật").getUnclippedBoundsInRoot()
        assertEquals("text left", 88f, title.left.value, 0.5f)
        assertEquals("title top", 26f, title.top.value, 0.5f)
        val hanzi = composeRule.frameText("东西").getUnclippedBoundsInRoot()
        assertEquals("hanzi top", 6f, hanzi.top.value, 0.5f)
        val pinyin = composeRule.frameText("dōng").getUnclippedBoundsInRoot()
        assertEquals("pinyin left", hanzi.right.value + 8f, pinyin.left.value, 0.5f)
    }

    @Test
    fun row_isReadAsOne() {
        composeRule.setInFrame { WordRow(syllables = Dongxi, title = "đồ vật", detail = "Câu 6, chọn nghĩa") }

        composeRule
            .onNode(hasText("东西"))
            .assert(hasText("dōngxi"))
            .assert(hasText("đồ vật"))
            .assert(hasText("Câu 6, chọn nghĩa"))
        assertEquals(
            listOf("东西", "dōngxi", "đồ vật", "Câu 6, chọn nghĩa"),
            composeRule.spokenTexts().flatten().map { it.text },
        )
        val language = composeRule.spokenTexts().flatten().first().spanStyles.single().item.localeList
        assertEquals("zh", language?.first()?.language)
    }

    @Test
    fun unknownReading_showsNoToneAtAll() {
        val word = listOf(ToneSyllable("东", "dōng", Tone.First), ToneSyllable("西", "", null))
        composeRule.setInFrame { WordRow(syllables = word, title = "đồ vật", modifier = Modifier.testTag(ROW)) }

        assertEquals(listOf("东西", "đồ vật"), composeRule.spokenTexts().flatten().map { it.text })
        val row = composeRule.onNodeWithTag(ROW)
        row.assertSize(height = 56f)
        assertFalse("tone color", composeRule.drawWindow().shows(Color(0xFF4FC9F2), row.rect))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_largestHanzi_textsFit() {
        val long = List(4) { Zhuang }
        composeRule.setInFrame(fontScale = 2f) {
            CompositionLocalProvider(LocalHanziScale provides MAX_HANZI_SCALE) {
                WordRow(syllables = Dongxi, title = "đồ vật", detail = "Câu 6, chọn nghĩa")
                WordRow(syllables = long, title = "Học bài 4: Người Trung Quốc", detail = "Khoảng 6 phút")
            }
        }

        composeRule.assertTextsFit()
    }

    private companion object {
        const val ROW = "row"
        const val LONG_ROW = "long row"
    }
}
