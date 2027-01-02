package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.BottomNavItem

@Composable
fun StateCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "States and tabs", modifier = modifier) {}
}

/** Empty until the commit with the code. */
@Composable
internal fun PathErrorMessage(modifier: Modifier = Modifier) = Unit

internal val SampleTabs = listOf(
    BottomNavItem("Học", R.drawable.ic_school_fill),
    BottomNavItem("Ôn tập", R.drawable.ic_history),
    BottomNavItem("Luyện", R.drawable.ic_draw),
    BottomNavItem("Tôi", R.drawable.ic_person),
)
