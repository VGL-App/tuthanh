package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.assets.AssetPath

/**
 * A lesson this app version can show. Questions that could not be read are in [skipped], never in [sections].
 * A lesson may have no question left: the lesson screen picks the message (spec lesson, KB-11).
 */
data class Lesson(
    val id: String,
    val version: Int,
    val title: String,
    val hskLevel: Int,
    val passScore: Double,
    /** New words in the order of the result screen. Every id is in [words]. */
    val newWordIds: List<String>,
    /** Every word of the lesson by id, also those only looked up. */
    val words: Map<String, Word>,
    val sections: List<LessonSection>,
    val skipped: List<SkippedExercise>,
) {
    /** Every question that can be shown, in order. */
    val exercises: List<Exercise> get() = sections.flatMap { it.exercises }
}

data class LessonSection(val id: String, val feedback: SectionFeedback, val exercises: List<Exercise>)

enum class SectionFeedback(internal val code: String) {
    IMMEDIATE("immediate"),
    ON_SUBMIT("on_submit"),
}

/** [audio] is null when the word has no usable file. A question asking about such a word is skipped. */
data class Word(
    val id: String,
    val hanzi: String,
    val syllables: List<Syllable>,
    val meaning: String,
    val sinoVietnamese: SinoVietnamese?,
    val audio: AssetPath?,
    val hskLevel: Int,
)

data class Syllable(
    val hanzi: String,
    val pinyin: String,
    val initialSound: String?,
    val finalSound: String?,
    val tone: Int,
)

data class SinoVietnamese(val reading: String, val note: String?, val sameMeaning: Boolean)

/**
 * A question left out while reading. [id] is null when it cannot be named in a submission: it has no id, or its id
 * is already used by another question. [type] is null when it is not known: then the question is taken as [scored],
 * which tells whether it would have counted for the score.
 */
data class SkippedExercise(val id: String?, val type: String?, val reason: OmitReason, val scored: Boolean)
