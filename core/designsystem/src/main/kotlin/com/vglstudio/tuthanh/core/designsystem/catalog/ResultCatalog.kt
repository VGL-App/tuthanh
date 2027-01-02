package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.component.InfoCardStyle
import com.vglstudio.tuthanh.core.designsystem.component.ResultBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBandStyle
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGauge
import com.vglstudio.tuthanh.core.designsystem.component.ScoreLine
import com.vglstudio.tuthanh.core.designsystem.component.Tone

@Composable
fun ResultCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Results", modifier = modifier) {
        ResultBand(
            style = ResultBandStyle.Good,
            tones = listOf(Tone.First, Tone.Neutral),
            label = "Đạt bài 3",
            labelIcon = painterResource(R.drawable.ic_check),
        ) {
            ScoreLine(value = "92%", label = "điểm bài", detail = "Cần đạt từ 80%")
        }
        FailedBand()
        ResultBand(
            style = ResultBandStyle.Focus,
            tones = Tone.entries.take(4),
            headline = "Giữ tiến độ của bạn",
        )
        SubmitErrorCard()
    }
}

/** The band with the most content, as in the design `LessonResultScreen_failed_light`. */
@Composable
internal fun FailedBand(modifier: Modifier = Modifier) {
    ResultBand(
        style = ResultBandStyle.Flat,
        modifier = modifier,
        tones = listOf(Tone.First, Tone.Neutral),
        label = "Chưa đạt bài 3",
        labelIcon = painterResource(R.drawable.ic_replay),
        headline = "Cần thêm 11%",
    ) {
        ScoreGauge(score = 69, required = 80)
    }
}

/** As in the design `LessonResultScreen_submit-error_light`. */
@Composable
internal fun SubmitErrorCard(modifier: Modifier = Modifier) {
    InfoCard(
        icon = painterResource(R.drawable.ic_cloud_off),
        title = "Chưa gửi được kết quả",
        modifier = modifier,
        detail = "Kết quả đã giữ trên máy này. Gửi được thì bài 4 mở.",
        style = InfoCardStyle.Error,
    )
}
