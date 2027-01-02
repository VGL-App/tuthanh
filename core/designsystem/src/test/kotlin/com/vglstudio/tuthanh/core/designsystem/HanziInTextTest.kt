package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.component.ResultBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBandStyle
import com.vglstudio.tuthanh.core.designsystem.component.ScoreLine
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.WordRow
import com.vglstudio.tuthanh.core.designsystem.theme.HanziFamily
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Chinese inside a Vietnamese sentence, in every component of a result that takes one. */

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class HanziInTextTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun chineseInASentence_hasItsFontAndLanguage_inEveryComponent() {
        composeRule.setInFrame {
            ResultBand(style = ResultBandStyle.Flat, label = sentence("label"), headline = sentence("headline")) {
                ScoreLine(value = "5", label = sentence("score label"), detail = sentence("score detail"))
            }
            WordRow(syllables = Dongxi, title = sentence("row title"), detail = sentence("row detail"))
            val icon = painterResource(R.drawable.ic_history)
            InfoCard(icon = icon, title = sentence("card title"), detail = sentence("card detail"))
            StateMessage(icon = icon, title = sentence("state title"), message = sentence("state message"))
        }

        val drawn = composeRule.frameTexts().map { composeRule.frameText(it.string).textLayout().layoutInput.text }
        listOf("spoken" to composeRule.spokenTexts().flatten(), "drawn" to drawn).forEach { (name, texts) ->
            val sentences = texts.filter { it.text.startsWith("Ôn ") }
            assertEquals("$name sentences", 10, sentences.size)
            sentences.forEach { assertEquals("$name: ${it.text}", listOf("老师", "东西"), it.chineseParts()) }
        }
    }

    @Test
    fun textWithoutChinese_isLeftAlone() {
        composeRule.setInFrame { WordRow(syllables = Dongxi, title = "đồ vật, 92%") }

        assertEquals(0, composeRule.spokenTexts().flatten().single { it.text.startsWith("đồ") }.spanStyles.size)
    }

    private fun sentence(where: String) = "Ôn 老师 và 东西, $where"

    /** The parts with the font and the language of Chinese. */
    private fun AnnotatedString.chineseParts(): List<String> = spanStyles
        .filter { it.item.localeList == HanziLocale && it.item.fontFamily == HanziFamily }
        .map { text.substring(it.start, it.end) }
}
