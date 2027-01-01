package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/** Test tag of each box that shows a corner radius. */
internal const val CATALOG_RADIUS_TAG = "catalog_radius"

/** Five boxes of this size and their gaps fit the width of the design frame. */
private val RadiusBoxSize = 64.dp

@Composable
fun SizeCatalog(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    CatalogPage(title = "Radius, stroke and size", modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Radius.all.forEach { (name, value) ->
                Box(
                    modifier = Modifier
                        .testTag(CATALOG_RADIUS_TAG)
                        .size(RadiusBoxSize)
                        .background(colors.primaryContainer, RoundedCornerShape(value)),
                    contentAlignment = Alignment.Center,
                ) {
                    DimenText(name, value, color = colors.onPrimaryContainer)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StrokeWidth.all.forEach { (name, value) ->
                Box(modifier = Modifier.weight(1f).border(value, colors.outline).padding(Spacing.md)) {
                    DimenText(name, value)
                }
            }
        }
        Sizes.all.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { (name, value) -> DimenText(name, value, modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DimenText(name: String, value: Dp, modifier: Modifier = Modifier, color: Color = Color.Unspecified) {
    Text(
        text = "$name ${value.value.toInt()}",
        modifier = modifier,
        color = color,
        style = MaterialTheme.typography.bodySmall,
    )
}
