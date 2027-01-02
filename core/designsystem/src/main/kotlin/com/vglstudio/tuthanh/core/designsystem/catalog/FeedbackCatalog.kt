package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.component.BottomSheetPanel
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.StatusBadge
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** A panel scrolls, so it needs a limit that the page does not give. Every panel here is lower than this. */
private val PanelMaxHeight = 320.dp

@Composable
fun FeedbackCatalog(modifier: Modifier = Modifier) {
    val panel = Modifier.heightIn(max = PanelMaxHeight)
    CatalogPage(title = "Feedback", modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatusBadge(correct = true)
            StatusBadge(correct = false)
        }
        HanVietNote(reading = "lão sư", note = "“Lão” ở đây không có nghĩa là già.")
        FinalFeedbackPanel(panel)
        BottomSheetPanel(
            title = "Chưa đúng, thử lại nhé",
            correct = false,
            action = { PrimaryButton(text = "Làm lại", onClick = {}) },
            modifier = panel,
        ) {
            Text(text = "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác.")
        }
        BottomSheetPanel(
            title = "Đúng",
            correct = true,
            action = { PrimaryButton(text = "Tiếp tục", onClick = {}) },
            modifier = panel,
        )
    }
}

/** The panel with the most content, as in the design `LessonScreen_wrong-final_light`. */
@Composable
internal fun FinalFeedbackPanel(modifier: Modifier = Modifier) {
    BottomSheetPanel(
        title = "Chưa đúng. Đáp án: đồ vật",
        correct = false,
        action = { PrimaryButton(text = "Tiếp tục", onClick = {}) },
        modifier = modifier,
    ) {
        HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật")
        Text(text = "Từ này đọc nhẹ ở chữ thứ hai, chỉ đồ vật.")
    }
}
