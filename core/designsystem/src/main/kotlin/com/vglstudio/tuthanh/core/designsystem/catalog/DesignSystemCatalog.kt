package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** Test tag of the column that holds the title and the rows of a catalog page. */
internal const val CATALOG_CONTENT_TAG = "catalog_content"

/**
 * One page of the catalog. The pages show every value of the design system, so designers can rebuild it in Claude
 * Design or Figma (ADR-0020). Screenshot tests keep them as reference images; docs/design-system/tokens.json has the
 * same values. Text on a page is a design reference, not user-facing app text, so it is not in strings.xml.
 * Each page is a file of its own, `<Name>Catalog.kt`, with its own screenshot test and layout test.
 *
 * The content is measured without a height limit, so a page taller than the frame overflows past its bottom edge
 * instead of squeezing its last rows, and a test that checks the page fits the frame sees it.
 */
@Composable
internal fun CatalogPage(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .wrapContentHeight(align = Alignment.Top, unbounded = true)
                .testTag(CATALOG_CONTENT_TAG)
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}
