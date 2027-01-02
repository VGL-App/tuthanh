package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.PinyinText
import com.vglstudio.tuthanh.core.designsystem.component.ToneMarker
import com.vglstudio.tuthanh.core.designsystem.component.hanziInText
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/** A part of the line that joins the lessons of a stage, above or below one marker. */
internal enum class RailPart { None, Done, Todo }

/** Place of a lesson on the line of its stage. */
internal data class Rail(val above: RailPart, val below: RailPart)

/**
 * One lesson on the path. Only a locked one can be tapped, which calls [onLockedClick]. In a locked stage
 * ([inLockedStage]) the reason is at the top of the stage, so the row only tells it to screen readers.
 */
@Composable
internal fun Milestone(
    lesson: PathLessonItem,
    rail: Rail,
    inLockedStage: Boolean,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val status = lesson.status
    val locked = status is LessonStatus.Locked
    val statusText = status.text()
    val statusShown = !(inLockedStage && locked)
    val whyLocked = stringResource(R.string.path_action_why_locked)
    MilestoneRow(
        lesson = lesson,
        rail = rail,
        modifier = modifier
            .background(if (inLockedStage) scheme.surfaceVariant else Color.Transparent)
            .then(if (locked) Modifier.clickable(onClickLabel = whyLocked, onClick = onLockedClick) else Modifier)
            .semantics(mergeDescendants = true) { if (!statusShown) stateDescription = statusText }
            .testTag(PathTestTags.lesson(lesson.id)),
        padding = if (status == LessonStatus.Done) Spacing.sm else Spacing.smd,
    ) {
        LessonWord(lesson, color = if (locked) scheme.onSurfaceVariant else scheme.onBackground, plainPinyin = locked)
        Text(
            text = hanziInText(lesson.title),
            color = if (locked) scheme.onSurfaceVariant else scheme.onBackground,
            style = MaterialTheme.typography.titleMedium,
        )
        if (statusShown) StatusLine(status, statusText)
    }
}

/** In the card of the next lesson, above the word and below the button. */
internal val FeaturedPadding = Spacing.md

/** The lesson to learn next, in a large card with the only button of the path. */
@Composable
internal fun FeaturedMilestone(
    lesson: PathLessonItem,
    action: LessonAction,
    rail: Rail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    MilestoneRow(
        lesson = lesson,
        rail = rail,
        modifier = modifier
            .background(colors.focus)
            .semantics(mergeDescendants = true) {}
            .testTag(PathTestTags.lesson(lesson.id)),
        padding = FeaturedPadding,
        featured = true,
    ) {
        LessonWord(lesson, color = colors.onFocus, onFocus = true)
        Text(text = hanziInText(lesson.title), color = colors.onFocus, style = MaterialTheme.typography.titleMedium)
        Text(
            text = lesson.status.text(),
            color = colors.onFocusVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        AppButton(
            text = action.text(),
            onClick = onClick,
            style = AppButtonStyle.Focus,
            modifier = Modifier.padding(top = Spacing.smd).fillMaxWidth(),
        )
    }
}

@Composable
private fun MilestoneRow(
    lesson: PathLessonItem,
    rail: Rail,
    modifier: Modifier,
    padding: Dp,
    featured: Boolean = false,
    content: @Composable () -> Unit,
) {
    val railColor: @Composable (RailPart) -> Color = { part ->
        when {
            part == RailPart.None -> Color.Transparent
            featured -> AppTheme.colors.onFocusVariant
            part == RailPart.Done -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outline
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.touch)
            .rail(above = railColor(rail.above), below = railColor(rail.below))
            .padding(start = Spacing.xs, end = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.width(Sizes.pathRail), contentAlignment = Alignment.Center) {
            LessonMarker(lesson, featured)
        }
        Column(modifier = Modifier.weight(1f).padding(vertical = padding)) { content() }
    }
}

/** The line behind the marker, from the top to the bottom of the row, so the lines of two rows meet. */
private fun Modifier.rail(above: Color, below: Color): Modifier = drawBehind {
    val fromStart = (Spacing.xs + Sizes.pathRail / 2).toPx()
    val x = if (layoutDirection == LayoutDirection.Ltr) fromStart else size.width - fromStart
    val middle = size.height / 2
    val width = StrokeWidth.thick.toPx()
    drawLine(above, Offset(x, 0f), Offset(x, middle), width)
    drawLine(below, Offset(x, middle), Offset(x, size.height), width)
}

@Composable
private fun LessonMarker(lesson: PathLessonItem, featured: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val tones = lesson.knownTones
    when {
        featured -> ToneMarker(
            tones = tones,
            containerColor = AppTheme.colors.focusAction,
            color = AppTheme.colors.onFocusAction,
        )

        lesson.status == LessonStatus.Done -> ToneMarker(tones = tones)

        else -> {
            val color = if (lesson.status is LessonStatus.Locked) scheme.outline else scheme.primary
            ToneMarker(
                tones = tones,
                containerColor = scheme.surface,
                color = color,
                border = BorderStroke(StrokeWidth.thin, color),
            )
        }
    }
}

/** The main word and its pinyin, in the colors of its tones unless [plainPinyin]. */
@Composable
private fun LessonWord(lesson: PathLessonItem, color: Color, plainPinyin: Boolean = false, onFocus: Boolean = false) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        HanziText(text = lesson.hanzi, style = AppTheme.textStyles.hanziInline, color = color)
        val syllables = if (plainPinyin) emptyList() else lesson.coloredPinyin()
        if (syllables.isEmpty()) {
            Text(
                text = lesson.pinyin,
                color = if (onFocus) color else MaterialTheme.colorScheme.onSurfaceVariant,
                style = AppTheme.textStyles.pinyinSmall,
            )
        } else {
            PinyinText(syllables = syllables, onFocus = onFocus)
        }
    }
}

@Composable
private fun StatusLine(status: LessonStatus, text: String) {
    val color = if (status == LessonStatus.Done) {
        AppTheme.colors.success
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when (status) {
        LessonStatus.Done -> DesignSystemR.drawable.ic_check
        is LessonStatus.Locked -> DesignSystemR.drawable.ic_lock
        else -> null
    }
    val style = MaterialTheme.typography.bodyMedium
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        if (icon != null) {
            // As high as one line, so the icon is in the middle of the first one at every size of the font.
            val lineHeight = with(LocalDensity.current) { style.lineHeight.toDp() }
            Box(modifier = Modifier.height(lineHeight), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconSm).testTag(PathTestTags.STATUS_ICON),
                    tint = color,
                )
            }
        }
        Text(text = text, color = color, style = style)
    }
}
