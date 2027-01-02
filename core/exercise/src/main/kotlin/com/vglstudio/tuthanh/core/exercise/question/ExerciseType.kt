package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.Exercise

/**
 * How one type of question looks. Each type is one file of its own, added to the app with `@Binds @IntoSet`, so a new
 * type never touches the file of another one. What is right, which files a question needs and whether it has a second
 * try are rules, not looks: they are in `ExerciseRules.kt`.
 */
interface ExerciseType<E : Exercise> {
    /** One of `ExerciseTypes`. Questions of this type are always an [E]. */
    val type: String

    /**
     * The part of [Content], counted from 0, that stands in the middle of the height left over while the learner can
     * still choose. The parts after it then stand at the bottom, near the thumb. Null keeps every part at the top, as
     * all of them are while the panel is open.
     */
    val centeredPart: Int? get() = null

    /**
     * The question, without the bar above it and the main button below it. Its parts go under each other in a column
     * that scrolls and sets the space between them.
     */
    @Composable
    fun Content(question: Question<E>)

    /**
     * The right answer in words, for "Đáp án: ..." after the last wrong try. Chinese needs no mark here. Null for a
     * type that has no single answer: then the panel only says that the answer is wrong.
     */
    @Composable
    fun rightAnswer(exercise: E): String? = null

    /** Why [answer] is wrong, without telling the right one. Null when the lesson does not say. */
    fun whyWrong(exercise: E, answer: List<String>): String? = null
}
