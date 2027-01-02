package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString

/**
 * Panel pinned to the bottom of a question that tells whether the answer is right. [body] is null when there is
 * nothing to explain, and then takes no space. When the panel is higher than the space it gets, the title and the
 * body scroll together and [action], a button as wide as the panel, stays in sight; a line above it tells that there
 * is more to scroll to. Chinese in [title] needs its font and language on the characters themselves.
 *
 * The parent must limit the height. The ground goes on under the navigation bar, [windowInsets] keeps the content
 * above it.
 */
@Composable
fun BottomSheetPanel(
    title: AnnotatedString,
    correct: Boolean,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    body: (@Composable ColumnScope.() -> Unit)? = null,
) {
}

/** A panel whose [title] has no Chinese. */
@Composable
fun BottomSheetPanel(
    title: String,
    correct: Boolean,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    body: (@Composable ColumnScope.() -> Unit)? = null,
) {
}
