package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

enum class AudioButtonState {
    /** The sound file is still being loaded. The button takes no taps. */
    Loading,
    Idle,
    Playing,

    /** The sound file could not be loaded. A tap asks for it again. */
    Failed,
}

/**
 * Button that plays one sound. The caller plays, stops or loads again in [onClick], depending on [state].
 * [contentDescription] says what is played; after a failed load "Try again" comes before it, so that
 * two buttons that failed can be told apart. Set [failureInView] when `exercise_listen_failed` is shown next to the button.
 * [large] is the look for a question that is only heard.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
    failureInView: Boolean = false,
    large: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> colors.primaryContainer to colors.onPrimaryContainer
        AudioButtonState.Playing -> colors.primary to colors.onPrimary
        AudioButtonState.Failed -> colors.surface to colors.onSurface
    }
    val icon = when (state) {
        AudioButtonState.Loading -> null
        AudioButtonState.Idle -> R.drawable.ic_volume_up
        AudioButtonState.Playing -> R.drawable.ic_stop_fill
        AudioButtonState.Failed -> R.drawable.ic_replay
    }
    val iconSize = if (large) Sizes.iconXl else Sizes.icon
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(if (large) LargeAudio else Sizes.audio)
            .audioSemantics(state, contentDescription, failureInView),
        enabled = state != AudioButtonState.Loading,
        shape = RoundedCornerShape(if (large) Radius.lg else Radius.md),
        color = container,
        contentColor = content,
        border = if (state == AudioButtonState.Failed) BorderStroke(StrokeWidth.hair, colors.outline) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon == null) {
                // The state of the button already says it is loading, so the spinner itself stays silent.
                Box(modifier = Modifier.clearAndSetSemantics {}) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(iconSize),
                        color = content,
                        strokeWidth = StrokeWidth.thin,
                    )
                }
            } else {
                Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(iconSize))
            }
        }
    }
}

private val LargeAudio = Sizes.pad / 2

/**
 * What a screen reader says for a button that plays [name], the same for every look such a button has. After a failed
 * load the name becomes "Try again, [name]". With [failureInView] the words on screen say what went wrong, so the button
 * does not say it a second time.
 */
@Composable
fun Modifier.audioSemantics(state: AudioButtonState, name: String, failureInView: Boolean = false): Modifier {
    val retry = stringResource(R.string.exercise_listen_retry)
    val spokenState = when (state) {
        AudioButtonState.Loading -> stringResource(R.string.exercise_listen_loading)
        AudioButtonState.Idle -> null
        AudioButtonState.Playing -> stringResource(R.string.exercise_listen_playing)
        AudioButtonState.Failed -> if (failureInView) null else stringResource(R.string.exercise_listen_failed)
    }
    return semantics {
        role = Role.Button
        contentDescription = if (state == AudioButtonState.Failed) "$retry, $name" else name
        if (spokenState != null) stateDescription = spokenState
    }
}
