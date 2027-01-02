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
