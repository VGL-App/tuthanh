package com.vglstudio.tuthanh.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/** One tab of [BottomNav]. [selectedIcon] is the filled form of [icon]. */
@Immutable
data class BottomNavItem(val label: String, @DrawableRes val icon: Int, @DrawableRes val selectedIcon: Int = icon)

/**
 * The tabs at the bottom of the app. The selected one has a filled pill behind its icon, and a screen reader says that
 * it is selected. The ground goes on under the navigation bar of the phone, [windowInsets] keeps the tabs above it.
 */
@Composable
fun BottomNav(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
) {
    Column(modifier = modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        HorizontalDivider(thickness = StrokeWidth.hair, color = MaterialTheme.colorScheme.outlineVariant)
        BoxWithConstraints(modifier = Modifier.windowInsetsPadding(windowInsets)) {
            val labelStyle = fittingLabelStyle(items, room = maxWidth / items.size - Spacing.xs * 2)
            Row(modifier = Modifier.fillMaxWidth().selectableGroup()) {
                items.forEachIndexed { index, item ->
                    NavTab(
                        item = item,
                        selected = index == selectedIndex,
                        labelStyle = labelStyle,
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun NavTab(
    item: BottomNavItem,
    selected: Boolean,
    labelStyle: TextStyle,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = Sizes.navBar - StrokeWidth.hair)
            .padding(vertical = Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(width = Sizes.navPillWidth, height = Sizes.navPillHeight)
                .background(if (selected) scheme.primary else Color.Transparent, RoundedCornerShape(Radius.md)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (selected) item.selectedIcon else item.icon),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon),
                tint = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            )
        }
        Text(
            text = item.label,
            modifier = Modifier.exactLineHeight(labelStyle),
            color = if (selected) scheme.primary else scheme.onSurfaceVariant,
            style = labelStyle,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** The style of the labels, all smaller by the same factor when a large font makes one wider than its tab. */
@Composable
private fun fittingLabelStyle(items: List<BottomNavItem>, room: Dp): TextStyle {
    val style = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    val widest = items.maxOf { measurer.measure(it.label, style, maxLines = 1, softWrap = false).size.width }
    return with(LocalDensity.current) {
        val factor = room.toPx() / widest
        if (factor >= 1f) style else style.copy(fontSize = (style.fontSize.toPx() * factor).toSp())
    }
}
