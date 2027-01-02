package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * What is chosen but not checked yet, empty at the start of every try. It outlives a turn of the device. Android may
 * also bring it back after it closed the app, when the lesson is at another question: then it is dropped.
 */
@Composable
internal fun rememberChoice(exerciseId: String, tryNumber: Int): MutableState<List<String>> =
    rememberSaveable(exerciseId, tryNumber, saver = choiceSaver(exerciseId, tryNumber)) {
        mutableStateOf(emptyList())
    }

private fun choiceSaver(exerciseId: String, tryNumber: Int): Saver<MutableState<List<String>>, ArrayList<String>> {
    val owner = listOf(exerciseId, tryNumber.toString())
    return Saver(
        save = { choice -> ArrayList(owner + choice.value) },
        restore = { saved ->
            if (saved.take(owner.size) == owner) mutableStateOf(saved.drop(owner.size)) else null
        },
    )
}
