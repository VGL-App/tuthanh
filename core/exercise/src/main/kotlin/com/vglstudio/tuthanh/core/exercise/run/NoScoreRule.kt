package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.OmitReason

internal data class Dropped(val reason: OmitReason, val scored: Boolean)

internal val Lesson.droppedWhileReading: List<Dropped> get() = skipped.map { Dropped(it.reason, it.scored) }

/**
 * Not null when the lesson is over before it starts. Check it before downloading files: this screen shows at once,
 * also when there are cards left (spec lesson, KB-11).
 */
fun Lesson.noScoreAtOpening(): NoScoreReason? = noScoreReason(exercises, droppedWhileReading)

/**
 * The reasons of scored questions decide; only a lesson without any looks at the others. A missing file of a question
 * that never counts must not offer a reload that cannot lead to a score.
 */
internal fun noScoreReason(left: List<Exercise>, dropped: List<Dropped>): NoScoreReason? {
    if (left.any { it.isScored }) return null
    val scored = dropped.filter { it.scored }
    if (scored.isEmpty() && left.isNotEmpty()) return null
    val reasons = scored.ifEmpty { dropped }.map { it.reason }
    return when {
        OmitReason.ASSET_UNAVAILABLE in reasons -> NoScoreReason.MISSING_FILES
        OmitReason.UNSUPPORTED_TYPE in reasons -> NoScoreReason.UPDATE_NEEDED
        else -> NoScoreReason.BROKEN_CONTENT
    }
}
