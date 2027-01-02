package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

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
    val scrollState = rememberScrollState()
    val moreLine = MaterialTheme.colorScheme.outlineVariant
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(windowInsets)) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState)
                    .padding(start = Spacing.md, top = Spacing.mdl, end = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = TitleHeight),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadge(correct = correct)
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                if (body != null) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.smd), content = body)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        if (scrollState.canScrollForward) {
                            drawRect(moreLine, size = Size(size.width, StrokeWidth.hair.toPx()))
                        }
                    }
                    .padding(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.sm),
                propagateMinConstraints = true,
            ) {
                action()
            }
        }
    }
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
    BottomSheetPanel(
        title = AnnotatedString(title),
        correct = correct,
        action = action,
        modifier = modifier,
        windowInsets = windowInsets,
        body = body,
    )
}

/** Height of the title line in the design, which leaves room for a button at its end. */
private val TitleHeight = 32.dp
