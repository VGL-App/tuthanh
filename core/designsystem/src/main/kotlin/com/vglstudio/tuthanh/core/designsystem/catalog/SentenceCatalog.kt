package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.PinyinText
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.MAX_HANZI_SCALE
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

@Composable
fun SentenceCatalog(modifier: Modifier = Modifier) {
    val styles = AppTheme.textStyles
    val what = listOf(ToneSyllable("什", "shén", Tone.Second), ToneSyllable("么", "me", Tone.Neutral))
    val student = listOf(ToneSyllable("学", "xué", Tone.Second), ToneSyllable("生", "sheng", Tone.Neutral))
    val whatIsThis = listOf(
        word(ToneSyllable("这", "zhè", Tone.Fourth)),
        word(ToneSyllable("是", "shì", Tone.Fourth)),
        SentencePiece.Word(what),
        SentencePiece.Plain("？"),
    )
    val hello = listOf(
        word(ToneSyllable("你", "nǐ", Tone.Third), ToneSyllable("好", "hǎo", Tone.Third)),
        SentencePiece.Plain("！"),
    )
    val areYouATeacher = listOf(
        word(ToneSyllable("你", "nǐ", Tone.Third)),
        word(ToneSyllable("是", "shì", Tone.Fourth)),
        word(ToneSyllable("老", "lǎo", Tone.Third), ToneSyllable("师", "shī", Tone.First)),
        word(ToneSyllable("吗", "ma", Tone.Neutral)),
        SentencePiece.Plain("？"),
    )
    CatalogPage(title = "Sentences and pinyin", modifier = modifier) {
        PinyinText(what)
        PinyinText(what, style = styles.pinyinMedium)
        Box(Modifier.background(AppTheme.colors.focus).padding(Spacing.sm)) {
            PinyinText(what, style = styles.pinyinMedium, onFocus = true)
        }
        HanziText("老师")
        SentenceLine(whatIsThis)
        SentenceLine(hello, size = ToneWordSize.Medium)
        SentenceLine(hello, size = ToneWordSize.Small)
        SentenceLine(areYouATeacher, size = ToneWordSize.Small, showPinyin = false)
        ToneWord(student, hanziScale = MAX_HANZI_SCALE)
    }
}

private fun word(vararg syllables: ToneSyllable) = SentencePiece.Word(syllables.toList())
