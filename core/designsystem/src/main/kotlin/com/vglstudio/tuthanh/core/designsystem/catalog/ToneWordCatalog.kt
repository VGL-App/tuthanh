package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Test tag of each pitch line that shows on its own. */
internal const val CATALOG_CONTOUR_TAG = "catalog_contour"

@Composable
fun ToneWordCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Tone words", modifier = modifier) {}
}
