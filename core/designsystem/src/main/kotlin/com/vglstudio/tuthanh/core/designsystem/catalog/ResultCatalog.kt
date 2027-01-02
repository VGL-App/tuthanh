package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ResultCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Results", modifier = modifier) {}
}

/** Empty until the commit with the code. */
@Composable
internal fun FailedBand(modifier: Modifier = Modifier) = Unit

/** Empty until the commit with the code. */
@Composable
internal fun SubmitErrorCard(modifier: Modifier = Modifier) = Unit
