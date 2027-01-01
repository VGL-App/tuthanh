package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.BrandLogo
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar

private const val CATALOG_PROGRESS = 0.68f

@Composable
fun BrandCatalog(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    CatalogPage(title = "Brand", modifier = modifier) {
        BrandLogo()
        Text(
            text = stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        ProgressBar(progress = { CATALOG_PROGRESS })
        ProgressBar(progress = { CATALOG_PROGRESS }, color = colors.error, trackColor = colors.errorContainer)
        PrimaryButton(text = "PrimaryButton", onClick = {}, icon = painterResource(R.drawable.brand_mark))
    }
}
