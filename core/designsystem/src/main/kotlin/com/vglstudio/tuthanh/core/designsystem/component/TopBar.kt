package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * Bar at the top of a screen: a button that leaves it, the [title], and [actions] at the end. A long title goes on
 * to more lines and makes the bar higher. The bar has no ground and no space for the status bar.
 */
@Composable
fun TopBar(
    title: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: Painter = painterResource(R.drawable.ic_close),
    navigationDescription: String = stringResource(R.string.exercise_exit_description),
    actions: @Composable RowScope.() -> Unit = {},
) {
    BarRow(modifier) {
        AppIconButton(icon = navigationIcon, contentDescription = navigationDescription, onClick = onNavigate)
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
        )
        actions()
    }
}

/**
 * Bar at the top of every question of a lesson: leave, how far the lesson is, and the switch that shows pinyin.
 * [current] counts from 1. [pinyinShown] is null for a question that must not offer the switch.
 */
@Composable
fun LessonTopBar(
    current: Int,
    total: Int,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spokenProgress = stringResource(R.string.exercise_progress_description, current, total)
    BarRow(modifier) {
        AppIconButton(
            icon = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.exercise_exit_description),
            onClick = onExit,
        )
        // The bar and the count say the same thing, so a screen reader gets it once, in words.
        Row(
            modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = spokenProgress },
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressBar(
                progress = { if (total > 0) current.toFloat() / total else 0f },
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.exercise_progress, current, total),
                modifier = Modifier.padding(horizontal = Spacing.sm),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
            )
        }
        if (pinyinShown != null) {
            AppChip(
                text = stringResource(R.string.exercise_pinyin),
                selected = pinyinShown,
                onSelectedChange = onPinyinShownChange,
                icon = painterResource(if (pinyinShown) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
            )
        }
    }
}

@Composable
private fun BarRow(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Sizes.topBar).padding(start = Spacing.xs, end = Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
