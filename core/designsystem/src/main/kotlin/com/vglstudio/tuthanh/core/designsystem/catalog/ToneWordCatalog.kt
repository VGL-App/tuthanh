package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneContour
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** Test tag of each pitch line that shows on its own. */
internal const val CATALOG_CONTOUR_TAG = "catalog_contour"

@Composable
fun ToneWordCatalog(modifier: Modifier = Modifier) {
    val thing = listOf(ToneSyllable("东", "dōng", Tone.First), ToneSyllable("西", "xi", Tone.Neutral))
    val teacher = listOf(ToneSyllable("老", "lǎo", Tone.Third), ToneSyllable("师", "shī", Tone.First))
    val hello = listOf(ToneSyllable("你", "nǐ", Tone.Third), ToneSyllable("好", "hǎo", Tone.Third))
    CatalogPage(title = "Tone words", modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Tone.entries.forEach {
                ToneContour(tone = it, height = Sizes.contourLarge, modifier = Modifier.testTag(CATALOG_CONTOUR_TAG))
            }
        }
        ToneWord(thing, size = ToneWordSize.Display)
        ToneWord(thing, size = ToneWordSize.DisplayCompact)
        ToneWord(teacher, size = ToneWordSize.Large)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.lg), verticalAlignment = Alignment.Bottom) {
            ToneWord(hello, size = ToneWordSize.Medium)
            ToneWord(hello, size = ToneWordSize.Small)
        }
    }
}
