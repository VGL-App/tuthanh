package com.vglstudio.tuthanh.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier

@Immutable
data class BottomNavItem(val label: String, @DrawableRes val icon: Int, @DrawableRes val selectedIcon: Int = icon)

/** Empty until the commit with the code. */
@Composable
fun BottomNav(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
) = Unit
