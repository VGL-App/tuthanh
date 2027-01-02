package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay

/**
 * How long the main button ignores taps after what it does has changed. The buttons of a question follow each other
 * on the same spot, so the second half of a double tap would land on the next one. Android counts two taps up to
 * 300 ms apart as a double tap; the rest leaves room for the tap itself and for the frame that draws the change. It
 * is too short to notice: nobody reads the panel or a card within it.
 */
internal const val TAP_GUARD_MILLIS = 500L

/** [onTap], ignored for [TAP_GUARD_MILLIS] from the moment any of [meaning], what the button stands for, changes. */
@Composable
internal fun guardedTap(vararg meaning: Any?, onTap: () -> Unit): () -> Unit {
    val isOpen = remember(*meaning) { mutableStateOf(false) }
    LaunchedEffect(isOpen) {
        delay(TAP_GUARD_MILLIS)
        isOpen.value = true
    }
    val currentOnTap = rememberUpdatedState(onTap)
    return remember(isOpen) { { if (isOpen.value) currentOnTap.value() } }
}
