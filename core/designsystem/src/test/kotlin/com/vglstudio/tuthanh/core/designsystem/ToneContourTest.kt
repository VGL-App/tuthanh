package com.vglstudio.tuthanh.core.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneContour
import com.vglstudio.tuthanh.core.designsystem.theme.AppColors
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.DarkAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.LightAppColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ToneContourTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** Points of the 120 x 46 frame of the design that the line of each tone covers. */
    private val onLine = mapOf(
        Tone.First to listOf(60 to 12),
        Tone.Second to listOf(14 to 37, 106 to 9),
        Tone.Third to listOf(14 to 19, 57 to 37, 106 to 13),
        Tone.Fourth to listOf(14 to 9, 106 to 37),
        Tone.Neutral to listOf(60 to 30, 60 to 37),
    )

    /** Points that the line leaves free. (100, 35) is on the line of the fourth tone. */
    private val offLine = mapOf(
        Tone.First to listOf(60 to 38),
        Tone.Second to listOf(14 to 9),
        Tone.Third to listOf(57 to 12),
        Tone.Fourth to listOf(14 to 37),
        Tone.Neutral to listOf(20 to 30, 100 to 35, 60 to 42),
    )

    @Test
    fun eachTone_hasItsOwnShape() {
        var background = Color.Unspecified
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                background = MaterialTheme.colorScheme.background
                AllTones(height = 92.dp, tag = "light")
            }
        }

        val window = composeRule.drawWindow()
        Tone.entries.forEach { tone ->
            val node = composeRule.word("light$tone")
            node.assertSize(width = 240f, height = 92f)
            val line = lineColors(LightAppColors)[tone.ordinal]
            onLine.getValue(tone).forEach { node.assertColorAt(window, it, scale = 2, line, "$tone has a line") }
            offLine.getValue(tone).forEach { node.assertColorAt(window, it, scale = 2, background, "$tone is free") }
        }
    }

    @Test
    fun colors_followTheTone() {
        composeRule.setContent {
            Row {
                AppTheme(darkTheme = false) { AllTones(height = 46.dp, tag = "light") }
                AppTheme(darkTheme = true) { AllTones(height = 46.dp, tag = "dark") }
            }
        }

        val window = composeRule.drawWindow()
        listOf("light" to LightAppColors, "dark" to DarkAppColors).forEach { (theme, colors) ->
            Tone.entries.forEach { tone ->
                val node = composeRule.word("$theme$tone")
                node.assertSize(width = 120f, height = 46f)
                onLine.getValue(tone).forEach {
                    node.assertColorAt(window, it, scale = 1, lineColors(colors)[tone.ordinal], "$theme $tone")
                }
            }
        }
    }

    @Test
    fun size_keepsItsRatio() {
        val sizes = listOf(52 to 135.7f, 36 to 93.9f, 24 to 62.6f)
        composeRule.setContent {
            AppTheme {
                Column {
                    sizes.forEach { (height, _) ->
                        ToneContour(tone = Tone.Third, height = height.dp, modifier = Modifier.testTag("$height"))
                    }
                }
            }
        }

        sizes.forEach { (height, width) ->
            val size = composeRule.word("$height").fetchSemanticsNode().size
            assertEquals("height of $height", height.toFloat(), size.height / 3f, 0.2f)
            assertEquals("width of $height", width, size.width / 3f, 0.3f)
        }
    }

    @Composable
    private fun AllTones(height: Dp, tag: String) {
        Column(Modifier.background(MaterialTheme.colorScheme.background)) {
            Tone.entries.forEach { ToneContour(tone = it, height = height, modifier = Modifier.testTag("$tag$it")) }
        }
    }

    private fun lineColors(colors: AppColors): List<Color> =
        listOf(colors.tone1Line, colors.tone2Line, colors.tone3Line, colors.tone4Line, colors.tone5Line)

    private fun SemanticsNodeInteraction.assertColorAt(
        window: Bitmap,
        point: Pair<Int, Int>,
        scale: Int,
        color: Color,
        message: String,
    ) {
        val (x, y) = point
        val pixel = pixelAt(window, (x * scale).dp, (y * scale).dp)
        assertEquals("$message at $point", hexOf(color.toArgb()), hexOf(pixel))
    }
}
