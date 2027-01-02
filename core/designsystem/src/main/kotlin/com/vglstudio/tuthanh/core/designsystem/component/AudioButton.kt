package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
 * two buttons that failed can be told apart.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
    failureInView: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> colors.primaryContainer to colors.onPrimaryContainer
        AudioButtonState.Playing -> colors.primary to colors.onPrimary
        AudioButtonState.Failed -> colors.surface to colors.onSurface
    }
    val icon = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> R.drawable.ic_volume_up
        AudioButtonState.Playing -> R.drawable.ic_stop_fill
        AudioButtonState.Failed -> R.drawable.ic_replay
    }
    val failed = state == AudioButtonState.Failed
    val retry = stringResource(R.string.exercise_listen_retry)
    val spokenName = if (failed) "$retry, $contentDescription" else contentDescription
    val spokenState = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> null
        AudioButtonState.Playing -> stringResource(R.string.exercise_listen_playing)
        AudioButtonState.Failed -> stringResource(R.string.exercise_listen_failed)
    }
    Surface(
        onClick = onClick,
        modifier = modifier.size(Sizes.audio).semantics {
            role = Role.Button
            this.contentDescription = spokenName
            if (spokenState != null) stateDescription = spokenState
        },
        shape = RoundedCornerShape(Radius.md),
        color = container,
        contentColor = content,
        border = if (failed) BorderStroke(StrokeWidth.hair, colors.outline) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
        }
    }
}
