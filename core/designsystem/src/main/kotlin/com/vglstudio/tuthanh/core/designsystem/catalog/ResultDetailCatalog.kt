package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGauge
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.WordRow

@Composable
fun ResultDetailCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Gauge, word rows, info card", modifier = modifier) {
        listOf(0, 79, 80, 100).forEach { score -> ScoreGauge(score = score, required = 80) }
        WordRow(syllables = listOf(ToneSyllable("书", "shū", Tone.First)), title = "sách")
        WordRow(syllables = listOf(ToneSyllable("人", "rén", Tone.Second)), title = "người")
        WordRow(syllables = listOf(ToneSyllable("好", "hǎo", Tone.Third)), title = "tốt")
        WordRow(syllables = listOf(ToneSyllable("是", "shì", Tone.Fourth)), title = "là")
        WordRow(
            syllables = listOf(ToneSyllable("东", "dōng", Tone.First), ToneSyllable("西", "xi", Tone.Neutral)),
            title = "đồ vật",
            detail = "Câu 6, chọn nghĩa",
        )
        WordRow(
            syllables = listOf(
                ToneSyllable("图", "tú", Tone.Second),
                ToneSyllable("书", "shū", Tone.First),
                ToneSyllable("馆", "guǎn", Tone.Third),
            ),
            title = "thư viện",
        )
        WordRow(
            syllables = listOf(
                ToneSyllable("马", "mǎ", Tone.Third),
                ToneSyllable("马", "mǎ", Tone.Third),
                ToneSyllable("虎", "hū", Tone.First),
                ToneSyllable("虎", "hū", Tone.First),
            ),
            title = "qua loa",
        )
        WordRow(syllables = listOf(ToneSyllable("吗", "", null)), title = "chưa có cách đọc")
        SpeakingScoreCard()
    }
}

@Composable
internal fun SpeakingScoreCard(modifier: Modifier = Modifier) {
    InfoCard(
        icon = painterResource(R.drawable.ic_volume_up),
        title = "Điểm nói: 78%",
        modifier = modifier,
        detail = "3 câu nói, không tính vào điểm bài",
    )
}
