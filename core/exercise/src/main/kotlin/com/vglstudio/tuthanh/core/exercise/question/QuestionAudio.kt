package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.audioSemantics
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R

/** One thing to hear. The same [file] at normal speed and slowly are two sounds, each with its own button. */
data class Sound(val file: AssetPath, val slow: Boolean = false)

/**
 * The sounds of a question, for the looks of every type. A look never plays anything itself. The real one comes from
 * [rememberQuestionAudio].
 *
 * [stateOf] is called while drawing but is no composable. Read it from Compose state (`mutableStateOf`), or give the
 * frame a new [QuestionAudio] for each change. With `StateFlow.value` the button would keep its old state.
 */
interface QuestionAudio {
    /** Null when there is nothing to offer: then no button shows. */
    fun stateOf(sound: Sound): AudioButtonState?

    /** Plays, stops or loads again, depending on the state. */
    fun onTap(sound: Sound)

    /** A question without sound. */
    object None : QuestionAudio {
        override fun stateOf(sound: Sound): AudioButtonState? = null

        override fun onTap(sound: Sound) = Unit
    }
}

/** "Nghe" or "Nghe chậm": two buttons for the same file must not have the same name. */
internal val Sound.defaultName: String
    @Composable get() =
        stringResource(if (slow) R.string.exercise_action_listen_slow else R.string.exercise_action_listen)

/**
 * Puts one line of words under [buttons] while one of their [sounds] is missing or broken. An icon alone does not tell
 * why there is nothing to hear. Every [SoundButton] and [SoundTextButton] goes inside one of these: they leave it to the
 * words to say what went wrong. [noticeAlign] puts the words where the buttons are.
 */
@Composable
internal fun SoundsWithNotice(
    audio: QuestionAudio,
    sounds: List<Sound>,
    modifier: Modifier = Modifier,
    noticeAlign: TextAlign = TextAlign.Start,
    buttons: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        buttons()
        // Always here, also while empty: a screen reader only reads what is added to a live region it already knows.
        Box(
            modifier = Modifier
                .then(NoticeHeight)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            if (sounds.any { audio.stateOf(it) == AudioButtonState.Failed }) {
                Text(
                    text = stringResource(DesignR.string.exercise_listen_failed),
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = noticeAlign,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/**
 * No height while empty, except for one pixel over the buttons: Android does not know a node without a size. A row that
 * scrolls sideways has no width to fill, and the buttons may have taken all the height there is.
 */
private val NoticeHeight = Modifier.layout { measurable, constraints ->
    val room = constraints.copy(
        minWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth,
        minHeight = 1,
        maxHeight = constraints.maxHeight.coerceAtLeast(1),
    )
    val placeable = measurable.measure(room)
    val height = if (placeable.height > 1) placeable.height else 0
    layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
}

/** [name] says what is heard, for screen readers. [large] is for a question that is only heard. */
@Composable
internal fun SoundButton(
    audio: QuestionAudio,
    sound: Sound,
    modifier: Modifier = Modifier,
    name: String = sound.defaultName,
    large: Boolean = false,
) {
    val state = audio.stateOf(sound) ?: return
    AudioButton(
        state = state,
        onClick = { audio.onTap(sound) },
        modifier = modifier,
        contentDescription = name,
        failureInView = true,
        large = large,
    )
}

/** The wide form of [SoundButton], with its name in view. */
@Composable
internal fun SoundTextButton(
    audio: QuestionAudio,
    sound: Sound,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Secondary,
) {
    val state = audio.stateOf(sound) ?: return
    val icon = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle ->
            if (sound.slow) DesignR.drawable.ic_speed else DesignR.drawable.ic_volume_up
        AudioButtonState.Playing -> DesignR.drawable.ic_stop_fill
        AudioButtonState.Failed -> DesignR.drawable.ic_replay
    }
    AppButton(
        text = sound.defaultName,
        onClick = { audio.onTap(sound) },
        style = style,
        modifier = modifier.audioSemantics(state, sound.defaultName, failureInView = true),
        enabled = state != AudioButtonState.Loading,
        icon = painterResource(icon),
    )
}
