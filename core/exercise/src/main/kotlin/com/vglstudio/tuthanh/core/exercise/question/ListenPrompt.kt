package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** A question that is only heard: a large button, and the same file slowly. It plays by itself, see `LessonSounds`. */
@Composable
internal fun ListenPrompt(audio: QuestionAudio, file: AssetPath, modifier: Modifier = Modifier) {
    val sounds = listOf(Sound(file), Sound(file, slow = true))
    SoundsWithNotice(audio, sounds, modifier, noticeAlign = TextAlign.Center) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SoundButton(audio, sounds.first(), large = true)
            SoundTextButton(audio, sounds.last(), style = AppButtonStyle.Text)
        }
    }
}
