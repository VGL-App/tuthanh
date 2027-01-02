package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** The streak and the minutes of today. With a large font the minutes go below the streak. */
@Composable
internal fun HomeTopBar(today: TodayProgress, modifier: Modifier = Modifier) {
    BarRow(modifier.testTag(PathTestTags.TOP_BAR)) {
        val spokenStreak = pluralStringResource(R.plurals.path_streak_description, today.streakDays, today.streakDays)
        Row(
            modifier = Modifier
                .heightIn(min = Sizes.touch)
                .clearAndSetSemantics { contentDescription = spokenStreak },
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_calendar_today_fill),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon),
                tint = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = pluralStringResource(R.plurals.path_streak_days, today.streakDays, today.streakDays),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Column(
            modifier = Modifier.width(IntrinsicSize.Max).widthIn(min = Sizes.goal),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                text = stringResource(R.string.path_goal_today, today.minutes, today.goalMinutes),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.labelMedium,
            )
            ProgressBar(progress = { today.goalProgress })
        }
    }
}

/** What [HomeTopBar] will show, before its numbers are there. */
@Composable
internal fun HomeTopBarSkeleton(modifier: Modifier = Modifier) {
    BarRow(modifier) {
        Skeleton(modifier = Modifier.width(SKELETON_STREAK_WIDTH))
        Skeleton(modifier = Modifier.width(SKELETON_GOAL_WIDTH))
    }
}

@Composable
private fun BarRow(modifier: Modifier, content: @Composable () -> Unit) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.topBar)
            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

private val SKELETON_STREAK_WIDTH = Spacing.xxl * 2 + Spacing.md + Spacing.xxs
private val SKELETON_GOAL_WIDTH = Sizes.goal - Spacing.sm
