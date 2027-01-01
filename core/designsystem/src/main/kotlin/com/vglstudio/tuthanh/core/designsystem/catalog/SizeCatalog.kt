package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Test tag of each box that shows a corner radius. */
internal const val CATALOG_RADIUS_TAG = "catalog_radius"

@Composable
fun SizeCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Radius, stroke and size", modifier = modifier) {}
}
