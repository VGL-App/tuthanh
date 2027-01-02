package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.BottomNav
import com.vglstudio.tuthanh.core.designsystem.component.BottomNavItem
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.StateMessageStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** The blocks of [Skeleton] never stop moving: a test of this page stops the clock before it draws. */
@Composable
fun StateCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "States and tabs", modifier = modifier) {
        PathErrorMessage()
        StateMessage(
            icon = painterResource(R.drawable.ic_history),
            title = "Sắp có",
            message = "Phần ôn tập đang được làm.",
            style = StateMessageStyle.Notice,
        )
        Skeleton(modifier = Modifier.width(265.dp).height(Sizes.iconLg))
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Skeleton(modifier = Modifier.size(Sizes.markerWidth, Sizes.marker), radius = Radius.md)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Skeleton(modifier = Modifier.width(116.dp))
                Skeleton(modifier = Modifier.width(247.dp))
            }
        }
        BottomNav(items = SampleTabs, selectedIndex = 0, onSelect = {}, windowInsets = WindowInsets(0, 0, 0, 0))
    }
}

/** As in the design `PathScreen_error_light`. */
@Composable
internal fun PathErrorMessage(modifier: Modifier = Modifier) {
    StateMessage(
        icon = painterResource(R.drawable.ic_cloud_off),
        title = "Không tải được lộ trình",
        message = "Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn.",
        modifier = modifier,
        action = { PrimaryButton(text = "Thử lại", onClick = {}) },
    )
}

internal val SampleTabs = listOf(
    BottomNavItem("Học", R.drawable.ic_school_fill),
    BottomNavItem("Ôn tập", R.drawable.ic_history),
    BottomNavItem("Luyện", R.drawable.ic_draw),
    BottomNavItem("Tôi", R.drawable.ic_person),
)
