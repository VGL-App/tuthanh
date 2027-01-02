package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.FailedBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBandStyle
import com.vglstudio.tuthanh.core.designsystem.component.ScoreLine
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Heights are those of the design, `LessonResultScreen_passed_light.md` and `_failed_light.md`, section 3. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultBandTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun passed_isWhereTheDesignHasIt() {
        composeRule.setInFrame { PassedBand() }

        composeRule.onNodeWithTag(BAND).assertSize(width = 411f, height = 228f)
        assertEquals("label left", 48f, left("Đạt bài 3"), 0.5f)
        assertEquals("label top", 120f, top("Đạt bài 3"), 0.5f)
        assertEquals("words top", 156f, top("điểm bài"), 0.5f)
        val number = composeRule.frameText("92%").getUnclippedBoundsInRoot()
        // The design has it from 152 to 204. The font needs more than that, by the same amount above and below.
        assertEquals("number middle", 178f, (number.top.value + number.bottom.value) / 2, 0.5f)
        assertEquals("words left", number.right.value + 12f, left("điểm bài"), 0.5f)
    }

    @Test
    fun failed_isWhereTheDesignHasIt() {
        composeRule.setInFrame { FailedBand(modifier = Modifier.testTag(BAND)) }

        composeRule.onNodeWithTag(BAND).assertSize(width = 411f, height = 264f)
        assertEquals("headline top", 152f, top("Cần thêm 11%"), 0.5f)
        assertEquals("gauge top", 200f, top("Bạn được 69%"), 0.5f)
    }

    @Test
    fun withoutTones_leavesNoGap() {
        composeRule.setInFrame {
            ResultBand(style = ResultBandStyle.Focus, modifier = Modifier.testTag(BAND), label = "Chuỗi ngày học") {
                ScoreLine(value = "6 ngày")
                Text(text = "Tính từ Chủ nhật tuần trước.")
            }
        }

        // As LessonResultScreen_streak_light.
        composeRule.onNodeWithTag(BAND).assertSize(height = 164f)
    }

    @Test
    fun colors_followTheStyleAndTheFirstTone() {
        val bands = listOf(
            Triple(ResultBandStyle.Good, Tone.First, "#4FC9F2" to "#12152B"),
            Triple(ResultBandStyle.Good, Tone.Fourth, "#FF8ACB" to "#12152B"),
            Triple(ResultBandStyle.Flat, Tone.First, "#E6E9F3" to "#747A96"),
            Triple(ResultBandStyle.Focus, Tone.First, "#2338DB" to "#8BE4FF"),
        )
        composeRule.setInFrame {
            bands.forEachIndexed { index, (style, tone) ->
                ResultBand(
                    style = style,
                    modifier = Modifier.testTag("$BAND $index"),
                    tones = listOf(tone),
                    label = "Bài $index",
                )
            }
        }

        val window = composeRule.drawWindow()
        bands.forEachIndexed { index, (style, tone, colors) ->
            val band = composeRule.onNodeWithTag("$BAND $index")
            assertEquals("$style $tone ground", colors.first, hexOf(band.pixelAt(window, 8.dp, 8.dp)))
            // One line is 80 high, in the middle. The first tone is at 12 of 46, the middle of the fourth at 23.
            val y = 24 + 80 * (if (tone == Tone.First) 12 else 23) / 46f
            assertEquals("$style $tone line", colors.second, hexOf(band.pixelAt(window, 205.5.dp, y.dp)))
        }
    }

    @Test
    fun fourTones_keepTheirShape() {
        composeRule.setInFrame {
            ResultBand(
                style = ResultBandStyle.Focus,
                modifier = Modifier.testTag(BAND),
                tones = Tone.entries.take(4),
                headline = "Giữ tiến độ của bạn",
            )
        }

        // Each part is 88.75 wide, so its line is 34 high, in the middle of 80: the first tone is at 47 + 8.9.
        // Stretched to the height of 80 it would be at 44.9.
        val window = composeRule.drawWindow()
        val band = composeRule.onNodeWithTag(BAND)
        assertEquals("#8BE4FF", hexOf(band.pixelAt(window, 60.dp, 55.9.dp)))
        assertEquals("#2338DB", hexOf(band.pixelAt(window, 60.dp, 44.9.dp)))
    }

    @Test
    fun isReadInOrder_withOneHeading() {
        composeRule.setInFrame { PassedBand() }

        assertEquals(
            listOf("Đạt bài 3", "92%", "điểm bài", "Cần đạt từ 80%"),
            composeRule.spokenTexts().flatten().map { it.text },
        )
        composeRule.onNode(isHeading()).assert(hasText("Đạt bài 3"))
        // One stop for the number and what it is.
        composeRule.onNode(hasText("92%")).assert(hasText("điểm bài")).assert(hasText("Cần đạt từ 80%"))
    }

    /** A band without words does not compile. With only a headline, every style still says it, as the heading. */
    @Test
    fun headlineAlone_saysTheResult_inEveryStyle() {
        composeRule.setInFrame {
            ResultBandStyle.entries.forEach { ResultBand(style = it, headline = "Kết quả ${it.name}") }
        }

        val headlines = ResultBandStyle.entries.map { "Kết quả ${it.name}" }
        assertEquals(headlines, composeRule.spokenTexts().flatten().map { it.text })
        headlines.forEach { composeRule.onNode(hasText(it)).assert(isHeading()) }
    }

    @Test
    fun heading_isTheLabel_orTheHeadlineWithoutOne() {
        composeRule.setInFrame {
            FailedBand()
            ResultBand(style = ResultBandStyle.Focus, headline = "Giữ tiến độ của bạn")
        }

        composeRule.onAllNodes(isHeading()).assertCountEquals(2)
        composeRule.onNode(hasText("Chưa đạt bài 3")).assert(isHeading())
        composeRule.onNode(hasText("Giữ tiến độ của bạn")).assert(isHeading())
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_textsFit() {
        composeRule.setInFrame(fontScale = 2f) {
            PassedBand()
            FailedBand()
            ResultBand(style = ResultBandStyle.Good, label = "Đã vượt chặng 2") {
                ScoreLine(value = "100%", label = "câu đúng", detail = "Cần đúng từ 16 câu")
            }
        }

        composeRule.assertTextsFit()
        // The number is so wide that the words go below it, where each of them has a line of its own.
        listOf("câu đúng", "Cần đúng từ 16 câu").forEach {
            assertEquals("$it on one line", 1, composeRule.frameText(it).textLayout().lineCount)
        }
    }

    @Composable
    private fun PassedBand() {
        ResultBand(
            style = ResultBandStyle.Good,
            modifier = Modifier.testTag(BAND),
            tones = listOf(Tone.First, Tone.Neutral),
            label = "Đạt bài 3",
            labelIcon = painterResource(R.drawable.ic_check),
        ) {
            ScoreLine(value = "92%", label = "điểm bài", detail = "Cần đạt từ 80%")
        }
    }

    private fun left(text: String): Float = composeRule.frameText(text).getUnclippedBoundsInRoot().left.value

    private fun top(text: String): Float = composeRule.frameText(text).getUnclippedBoundsInRoot().top.value

    private companion object {
        const val BAND = "band"
    }
}
