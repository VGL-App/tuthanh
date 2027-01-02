package com.vglstudio.tuthanh.core.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.exactLineHeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ExactLineHeightTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var styles = emptyList<TextStyle>()
    private var style by mutableStateOf(TextStyle.Default)
    private var exact by mutableStateOf(false)
    private var height = 0

    @Test
    fun lines_haveTheHeightOfTheDesign() {
        setText()

        // In px, 3 for each dp: 52, 40 and 16.
        assertEquals(listOf(156, 120, 48), styles.map { heightOf(it) })
    }

    @Test
    fun marksAndTails_areNotCut() = assertNothingIsCut(fontScale = 1f)

    @Test
    fun fontScale2_marksAndTails_areNotCut() = assertNothingIsCut(fontScale = 2f)

    /** The text has the same pixels, row by row, as without the modifier. */
    private fun assertNothingIsCut(fontScale: Float) {
        setText(fontScale)

        styles.forEach { shown ->
            exact = false
            style = shown
            val natural = inkRows(composeRule.drawWindow())
            val naturalHeight = height
            exact = true
            val inked = inkRows(composeRule.drawWindow())
            assertTrue("${shown.fontSize} is lower than without the modifier", height < naturalHeight)
            assertTrue("there is text", natural.size > 10)
            assertEquals("${shown.fontSize}", natural, inked)
        }
    }

    private fun heightOf(shown: TextStyle): Int {
        style = shown
        exact = true
        composeRule.waitForIdle()
        return height
    }

    /** The number of pixels that are not the ground, in each row from the first to the last one that has any. */
    private fun inkRows(window: Bitmap): List<Int> {
        val ground = window.getPixel(1, 1)
        val row = IntArray(window.width)
        return List(window.height) { y ->
            window.getPixels(row, 0, window.width, 0, y, window.width, 1)
            row.count { it != ground }
        }.dropWhile { it == 0 }.dropLastWhile { it == 0 }
    }

    private fun setText(fontScale: Float = 1f) {
        composeRule.setInFrame(fontScale) {
            val typography = MaterialTheme.typography
            styles = listOf(typography.displayMedium, typography.headlineLarge, typography.labelMedium)
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    // Marks above marks, a mark below, and tails.
                    text = "\u1EA4\u1EB6\u1EC4 gy\u1EF5",
                    modifier = Modifier
                        .onSizeChanged { height = it.height }
                        .then(if (exact) Modifier.exactLineHeight(style) else Modifier),
                    style = style,
                )
            }
        }
        composeRule.waitForIdle()
    }
}
