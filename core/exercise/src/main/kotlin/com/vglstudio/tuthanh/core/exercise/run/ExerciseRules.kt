package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import kotlin.random.Random

internal val Exercise.optionIds: List<String> get() = emptyList()

internal fun Exercise.isRight(answer: List<String>): Boolean = false

internal val Exercise.hasSecondTry: Boolean get() = false

internal fun Exercise.files(words: Map<String, Word>): List<AssetPath> = emptyList()

internal val Exercise.requiredFiles: List<AssetPath> get() = emptyList()

internal fun List<String>.reordered(random: Random): List<String> = this
