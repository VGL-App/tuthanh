package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.API_LOG_TAG
import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

/**
 * Nullable fields have no default: null has a meaning in the contract, a missing field is an error. Only the tones of
 * a lesson may be missing, see [PathLessonDto.readTones].
 */
@Serializable
internal data class PathDto(
    val streakDays: Int,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
    val lastStudiedCourseId: String,
    val courses: List<CourseDto>,
)

@Serializable
internal data class CourseDto(
    val courseId: String,
    val title: String,
    val hskLevel: Int,
    val currentUnitId: String?,
    val currentLessonId: String?,
    val units: List<UnitDto>,
)

@Serializable
internal data class UnitDto(val unitId: String, val title: String, val state: String, val lessons: List<PathLessonDto>)

@Serializable
internal data class PathLessonDto(
    val lessonId: String,
    val title: String,
    val state: String,
    val access: String,
    val lockReason: String?,
    val bestScore: Double?,
    val passScore: Double,
    val estimatedMinutes: Int,
    val mainHanzi: String,
    val mainPinyin: String,
    val mainTones: JsonElement? = null,
)

internal fun PathDto.toModel(logger: AppLogger): LearningPath {
    val path = LearningPath(
        streakDays = streakDays,
        minutesToday = minutesToday,
        dailyGoalMinutes = dailyGoalMinutes,
        dueWordCount = dueWordCount,
        lastStudiedCourseId = lastStudiedCourseId,
        courses = courses.map { it.toModel() },
    )
    path.logMissingTones(logger)
    return path
}

/** One line for the whole path: a server that sends no tones at all must not fill the log on every load. */
private fun LearningPath.logMissingTones(logger: AppLogger) {
    val lessons = courses.flatMap { it.units }.flatMap { it.lessons }.filter { it.mainTones.isEmpty() }
    lessons.firstOrNull()?.let { first ->
        logger.warn(API_LOG_TAG, "lessons without tones: count=${lessons.size} first=${first.id.forLog()}")
    }
}

private fun CourseDto.toModel(): Course =
    Course(courseId, title, hskLevel, currentUnitId, currentLessonId, units.map { it.toModel() })

private fun UnitDto.toModel(): PathUnit =
    PathUnit(unitId, title, UnitState.entries.withCode(state) { it.code }, lessons.map { it.toModel() })

private fun PathLessonDto.toModel(): PathLesson = PathLesson(
    id = lessonId,
    title = title,
    state = LessonState.entries.withCode(state) { it.code },
    access = Access.entries.withCode(access) { it.code },
    lockReason = lockReason(lockReason),
    bestScore = bestScore,
    passScore = passScore,
    estimatedMinutes = estimatedMinutes,
    mainHanzi = mainHanzi,
    mainPinyin = mainPinyin,
    mainTones = readTones(),
)

/** One bad tone drops them all, or the next ones would move to another syllable. The lesson itself stays usable. */
private fun PathLessonDto.readTones(): List<Int> {
    val items = (mainTones as? JsonArray).orEmpty()
    val tones = items.mapNotNull { it.toneOrNull() }
    return if (tones.size == items.size) tones else emptyList()
}

private fun JsonElement.toneOrNull(): Int? =
    (this as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull?.takeIf { it in 1..5 }
