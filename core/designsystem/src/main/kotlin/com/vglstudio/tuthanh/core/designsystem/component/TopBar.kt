package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.designsystem.R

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
}
