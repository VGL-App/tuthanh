package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** Top of a stage that is open: the course, the name of the stage, and how many lessons are passed. */
@Composable
internal fun StageHeader(courseTitle: String, stage: PathStage, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Spacing.md, top = Spacing.xs, end = Spacing.md, bottom = Spacing.sm),
    ) {
        Text(
            text = stringResource(R.string.path_stage_label, courseTitle, stage.number),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stage.title,
            modifier = Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
        )
        SegmentedProgress(
            done = stage.doneCount,
            total = stage.lessons.size,
            modifier = Modifier.padding(top = Spacing.sm),
        )
    }
}

/** One segment for each lesson. The first [done] of [total] are filled, whichever lessons they are. */
@Composable
internal fun SegmentedProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Spacing.mdl),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { index ->
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .height(Sizes.progress)
                    .background(
                        color = if (index < done) scheme.primary else scheme.outlineVariant,
                        shape = RoundedCornerShape(Radius.full),
                    )
                    .testTag(PathTestTags.SEGMENT),
            )
        }
        Text(
            text = pluralStringResource(R.plurals.path_stage_lessons, total, done, total),
            modifier = Modifier.padding(start = Spacing.sm),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Top of a stage that is still locked. Its lessons follow on the same ground. */
@Composable
internal fun StagePeek(stage: PathStage, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(start = Spacing.xs + Sizes.pathRail, top = Spacing.smd, end = Spacing.md)
            .heightIn(min = Sizes.touch),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Column(modifier = Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(
                text = stringResource(R.string.path_stage_number, stage.number),
                color = color,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = stage.lockHint.text(), color = color, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_lock),
            contentDescription = null,
            modifier = Modifier.size(Sizes.icon),
            tint = color,
        )
    }
}

/** What opens this locked stage: what opens its first lesson, as the server says. */
private val PathStage.lockHint: LockHint
    get() {
        val firstLesson = lessons.firstOrNull()?.status as? LessonStatus.Locked
        return firstLesson?.hint ?: if (number > 1) LockHint.FinishStage(number - 1) else LockHint.Unknown
    }
