package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** Icons of the design, named as in its handoff files, in the three sizes the screens use. */
@Composable
fun IconCatalog(modifier: Modifier = Modifier) {
    val icons = listOf(
        "calendar_today_fill" to R.drawable.ic_calendar_today_fill,
        "check" to R.drawable.ic_check,
        "close" to R.drawable.ic_close,
        "cloud_off" to R.drawable.ic_cloud_off,
        "draw" to R.drawable.ic_draw,
        "error" to R.drawable.ic_error,
        "history" to R.drawable.ic_history,
        "lock" to R.drawable.ic_lock,
        "person" to R.drawable.ic_person,
        "replay" to R.drawable.ic_replay,
        "school_fill" to R.drawable.ic_school_fill,
        "speed" to R.drawable.ic_speed,
        "stop_fill" to R.drawable.ic_stop_fill,
        "visibility" to R.drawable.ic_visibility,
        "visibility_off" to R.drawable.ic_visibility_off,
        "volume_up" to R.drawable.ic_volume_up,
    )
    CatalogPage(title = "Icons", modifier = modifier) {
        icons.forEach { (name, id) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                listOf(Sizes.iconSm, Sizes.icon, Sizes.iconLg).forEach { size ->
                    Icon(painter = painterResource(id), contentDescription = null, modifier = Modifier.size(size))
                }
                Text(text = name, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
