package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import com.vglstudio.tuthanh.core.designsystem.R

enum class AudioButtonState {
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
) {
}
