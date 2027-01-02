package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** Where the notice is that the path could not be updated. The first place that leaves room for the list is taken. */
internal enum class NoticePlace {
    BelowTopBar,

    /** In view wherever the list is, like [BelowTopBar]. The top bar is back when the path is updated. */
    InsteadOfTopBar,

    /** Scrolls away with the first row, in a frame that is too low for anything above the list but the top bar. */
    InList,
}

/**
 * Calls [content] with the place of [notice], or with null when there is none. Both parts are measured in the real
 * frame, because their height depends on its width, on the font and on the language.
 */
@Composable
internal fun NoticeLayout(
    topBar: @Composable () -> Unit,
    notice: (@Composable () -> Unit)?,
    content: @Composable ColumnScope.(NoticePlace?) -> Unit,
) = SubcomposeLayout { constraints ->
    val place = notice?.let {
        // A copy to measure: it is never placed, so it is not drawn, and a screen reader does not find it.
        val (barHeight, noticeHeight) = subcompose(NoticeSlot.Sizes) {
            MeasuredOnly(topBar)
            MeasuredOnly(notice)
        }.map { part -> part.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)).height }
        val forList = constraints.maxHeight * LIST_SHARE
        when {
            constraints.maxHeight - barHeight - noticeHeight - Spacing.smd.roundToPx() >= forList ->
                NoticePlace.BelowTopBar

            constraints.maxHeight - noticeHeight - Spacing.xs.roundToPx() * 2 >= forList -> NoticePlace.InsteadOfTopBar

            else -> NoticePlace.InList
        }
    }
    val page = subcompose(NoticeSlot.Page) { Column { content(place) } }.single().measure(constraints)
    layout(page.width, page.height) { page.place(0, 0) }
}

@Composable
private fun MeasuredOnly(content: @Composable () -> Unit) = Box(Modifier.clearAndSetSemantics {}) { content() }

private enum class NoticeSlot { Sizes, Page }

/** The space around the notice. */
internal fun Modifier.noticeMargin(place: NoticePlace): Modifier = when (place) {
    NoticePlace.BelowTopBar -> padding(bottom = Spacing.smd)
    NoticePlace.InsteadOfTopBar, NoticePlace.InList -> padding(vertical = Spacing.xs)
}

/** Says that the path that is still shown could not be updated. */
@Composable
internal fun RefreshNotice(retrying: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) = Surface(
    modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = Spacing.md)
        .testTag(PathTestTags.REFRESH_NOTICE),
    shape = RoundedCornerShape(Radius.md),
    color = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onBackground,
) {
    val message: @Composable (Modifier) -> Unit = { textModifier ->
        Text(
            text = stringResource(R.string.path_refresh_error),
            modifier = textModifier.saidWhenItComes(retrying),
            style = MaterialTheme.typography.titleSmall,
        )
    }
    BoxWithConstraints {
        if (maxWidth / LocalDensity.current.fontScale < ONE_ROW_WIDTH) {
            Column(modifier = Modifier.padding(Spacing.smd), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                message(Modifier)
                NoticeRetryButton(retrying, onRetry, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.padding(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(DesignSystemR.drawable.ic_error),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconLg),
                )
                message(Modifier.weight(1f))
                NoticeRetryButton(retrying, onRetry)
            }
        }
    }
}

/**
 * Secondary, so the button of the next lesson stays the main one. [AppButton] has no spinner: while [retrying] it is
 * disabled and a screen reader hears why.
 */
@Composable
private fun NoticeRetryButton(retrying: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val loading = stringResource(R.string.path_loading_description)
    AppButton(
        text = stringResource(R.string.path_action_retry),
        onClick = onRetry,
        style = AppButtonStyle.Secondary,
        modifier = modifier.semantics { if (retrying) stateDescription = loading },
        enabled = !retrying,
    )
}

/** The part of the height that the list keeps when the notice is above it. */
private const val LIST_SHARE = 0.5f

/** Width in the notice, at the normal font, from which the text and the button fit next to each other. */
private val ONE_ROW_WIDTH = 230.dp
