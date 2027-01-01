package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

@Composable
fun SpacingAndComponentCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Spacing and components", modifier = modifier) {
        Spacing.scale.forEach { (name, value) -> SpacingSample(name, value) }
        PrimaryButton(text = "PrimaryButton", onClick = {})
        PrimaryButton(text = "PrimaryButton disabled", onClick = {}, enabled = false)
    }
}

@Composable
private fun SpacingSample(name: String, value: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(modifier = Modifier.width(value).height(Spacing.md).background(MaterialTheme.colorScheme.primary))
        Text(text = "$name ${value.value.toInt()} dp", style = MaterialTheme.typography.bodyMedium)
    }
}
