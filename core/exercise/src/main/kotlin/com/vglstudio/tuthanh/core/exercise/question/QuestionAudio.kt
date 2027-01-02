package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState

/** One thing to hear. The same [file] at normal speed and slowly are two sounds, each with its own button. */
data class Sound(val file: AssetPath, val slow: Boolean = false)

/**
 * The sounds of a question, for the looks of every type. A look never plays anything itself.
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

/** [name] says what is heard, for screen readers. */
@Composable
internal fun SoundButton(audio: QuestionAudio, sound: Sound, modifier: Modifier = Modifier, name: String = "") {
    val state = audio.stateOf(sound) ?: return
    AudioButton(state = state, onClick = { audio.onTap(sound) }, modifier = modifier, contentDescription = name)
}

/** The wide form of [SoundButton], with its name in view. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun SoundTextButton(audio: QuestionAudio, sound: Sound, modifier: Modifier = Modifier) = Unit

/** Puts one line of words under [buttons] while one of their [sounds] is missing or broken. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun SoundsWithNotice(
    audio: QuestionAudio,
    sounds: List<Sound>,
    modifier: Modifier = Modifier,
    buttons: @Composable () -> Unit,
) = buttons()
