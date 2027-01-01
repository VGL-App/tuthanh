package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.AppChip
import com.vglstudio.tuthanh.core.designsystem.component.AppIconButton
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

private const val BUTTON_CATALOG_PROGRESS = 0.68f

@Composable
fun ButtonCatalog(modifier: Modifier = Modifier) {
    val icon = painterResource(R.drawable.ic_volume_up)
    CatalogPage(title = "Buttons, chips, progress", modifier = modifier) {
        PrimaryButton(text = "Primary", onClick = {}, modifier = Modifier.fillMaxWidth(), icon = icon)
        PrimaryButton(text = "Primary disabled", onClick = {}, enabled = false, icon = icon)
        ButtonPair(AppButtonStyle.Secondary)
        ButtonPair(AppButtonStyle.Text)
        ButtonPair(
            style = AppButtonStyle.Focus,
            modifier = Modifier.fillMaxWidth().background(AppTheme.colors.focus).padding(Spacing.md),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AppIconButton(icon = painterResource(R.drawable.ic_close), contentDescription = "Close", onClick = {})
            AppIconButton(
                icon = painterResource(R.drawable.ic_speed),
                contentDescription = "Slow",
                onClick = {},
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            listOf(true to R.drawable.ic_visibility, false to R.drawable.ic_visibility_off).forEach { (on, id) ->
                AppChip(text = "Pinyin", selected = on, onSelectedChange = {}, icon = painterResource(id))
            }
        }
        ProgressBar(progress = { BUTTON_CATALOG_PROGRESS })
        ProgressBar(progress = { BUTTON_CATALOG_PROGRESS }, height = Spacing.smd)
    }
}

/** A button of [style] with an icon, named after the style, and a disabled one. */
@Composable
private fun ButtonPair(style: AppButtonStyle, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        AppButton(text = style.name, onClick = {}, style = style, icon = painterResource(R.drawable.ic_volume_up))
        AppButton(text = "Disabled", onClick = {}, style = style, enabled = false)
    }
}
