package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.api.ContractSamples.PATH
import com.vglstudio.tuthanh.core.api.ContractSamples.parse
import com.vglstudio.tuthanh.core.logging.LogEntry
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadPathTest {
    private val logger = RecordingAppLogger()
    private val reader = ContractReader(logger)
    private val sample = parse(PATH)

    /** The model of the sample in the contract, section 8.1. */
    private val expected = LearningPath(
        streakDays = 5,
        minutesToday = 6,
        dailyGoalMinutes = 10,
        dueWordCount = 12,
        lastStudiedCourseId = "hsk1",
        courses = listOf(
            Course(
                id = "hsk1",
                title = "HSK 1 (HSK 3.0)",
                hskLevel = 1,
                currentUnitId = "hsk1-u02",
                currentLessonId = "hsk1-u02-l03",
                units = listOf(
                    PathUnit(
                        id = "hsk1-u02",
                        title = "Đồ vật quanh ta",
                        state = UnitState.CURRENT,
                        lessons = listOf(
                            PathLesson(
                                id = "hsk1-u02-l02",
                                title = "Đây là ai",
                                state = LessonState.PASSED,
                                access = Access.FREE,
                                lockReason = null,
                                bestScore = 83.3,
                                passScore = 80.0,
                                estimatedMinutes = 6,
                                mainHanzi = "谁",
                                mainPinyin = "shéi",
                                mainTones = listOf(2),
                            ),
                            PathLesson(
                                id = "hsk1-u02-l03",
                                title = "Đây là cái gì",
                                state = LessonState.AVAILABLE,
                                access = Access.FREE,
                                lockReason = null,
                                bestScore = null,
                                passScore = 80.0,
                                estimatedMinutes = 7,
                                mainHanzi = "什么",
                                mainPinyin = "shénme",
                                mainTones = listOf(2, 5),
                            ),
                            PathLesson(
                                id = "hsk1-u02-l04",
                                title = "Người Trung Quốc",
                                state = LessonState.LOCKED,
                                access = Access.FREE,
                                lockReason = LockReason.PREVIOUS_LESSON,
                                bestScore = null,
                                passScore = 80.0,
                                estimatedMinutes = 7,
                                mainHanzi = "中国人",
                                mainPinyin = "Zhōngguórén",
                                mainTones = listOf(1, 2, 2),
                            ),
                        ),
                    ),
                ),
            ),
        ),
    )

    private fun read(path: JsonObject): LearningPath = reader.readPath(path.toString()).value()

    private fun LearningPath.lessons() = courses.flatMap { it.units }.flatMap { it.lessons }

    private fun JsonObject.changeEach(key: String, change: (Int, JsonObject) -> JsonObject): JsonObject =
        with(key, JsonArray(getValue(key).jsonArray.mapIndexed { index, item -> change(index, item.jsonObject) }))

    private fun changeCourse(change: (JsonObject) -> JsonObject) =
        sample.changeEach("courses") { _, course -> change(course) }

    private fun changeUnit(change: (JsonObject) -> JsonObject) =
        changeCourse { course -> course.changeEach("units") { _, unit -> change(unit) } }

    /** [change] gets the index of the lesson, 0 to 2. */
    private fun changeLessons(change: (Int, JsonObject) -> JsonObject) =
        changeUnit { unit -> unit.changeEach("lessons", change) }

    private fun changeLastLesson(change: (JsonObject) -> JsonObject) =
        changeLessons { index, lesson -> if (index == 2) change(lesson) else lesson }

    private fun expectedWithLastTones(tones: List<Int>): LearningPath {
        val course = expected.courses.single()
        val unit = course.units.single()
        val lessons = unit.lessons.dropLast(1) + unit.lessons.last().copy(mainTones = tones)
        return expected.copy(courses = listOf(course.copy(units = listOf(unit.copy(lessons = lessons)))))
    }

    private fun assertInvalid(name: String, path: JsonObject) =
        assertEquals(name, ApiResult.Failure(ApiError.InvalidResponse), reader.readPath(path.toString()))

    @Test
    fun contractPath_isRead() {
        assertEquals(expected, read(sample))
        assertEquals(emptyList<LogEntry>(), logger.entries)
    }

    @Test
    fun everyCode_isRead() {
        val unitStates = mapOf(
            "locked" to UnitState.LOCKED,
            "current" to UnitState.CURRENT,
            "completed" to UnitState.COMPLETED,
            "skipped" to UnitState.SKIPPED,
        )
        assertEquals(UnitState.entries, unitStates.values.toList())
        unitStates.forEach { (code, state) ->
            val path = read(changeUnit { it.with("state", code) })
            assertEquals(code, state, path.courses.single().units.single().state)
        }

        val lessonStates = mapOf(
            "locked" to LessonState.LOCKED,
            "available" to LessonState.AVAILABLE,
            "failed" to LessonState.FAILED,
            "passed" to LessonState.PASSED,
            "skipped" to LessonState.SKIPPED,
        )
        assertEquals(LessonState.entries, lessonStates.values.toList())
        lessonStates.forEach { (code, state) ->
            assertEquals(code, state, read(changeLastLesson { it.with("state", code) }).lessons().last().state)
        }

        val accesses = mapOf("free" to Access.FREE, "premium" to Access.PREMIUM)
        assertEquals(Access.entries, accesses.values.toList())
        accesses.forEach { (code, access) ->
            assertEquals(code, access, read(changeLastLesson { it.with("access", code) }).lessons().last().access)
        }

        val lockReasons = mapOf(
            "previous_lesson" to LockReason.PREVIOUS_LESSON,
            "score_too_low" to LockReason.SCORE_TOO_LOW,
            "premium" to LockReason.PREMIUM,
            "maintenance" to LockReason.OTHER,
        )
        assertEquals(LockReason.entries, lockReasons.values.toList())
        lockReasons.forEach { (code, reason) ->
            val lesson = read(changeLastLesson { it.with("lockReason", code) }).lessons().last()
            assertEquals(code, reason, lesson.lockReason)
        }
    }

    @Test
    fun noCurrentUnitOrLesson_isRead() {
        val noLesson = read(changeCourse { it.with("currentLessonId", JsonNull) }).courses.single()
        assertEquals("hsk1-u02", noLesson.currentUnitId)
        assertNull(noLesson.currentLessonId)
        val done = changeCourse { it.with("currentLessonId", JsonNull).with("currentUnitId", JsonNull) }
        val course = read(done).courses.single()
        assertNull(course.currentUnitId)
        assertNull(course.currentLessonId)
    }

    @Test
    fun missingNullableField_isInvalid() {
        // Control: the same answer with every field is read.
        read(sample)
        listOf("currentUnitId", "currentLessonId").forEach { key ->
            assertInvalid(key, changeCourse { it.without(key) })
        }
        listOf("lockReason", "bestScore").forEach { key ->
            assertInvalid(key, changeLastLesson { it.without(key) })
        }
    }

    @Test
    fun unknownState_isInvalid() {
        // Control: the same answer with known values is read.
        read(sample)
        assertInvalid("state of a unit", changeUnit { it.with("state", "paused") })
        assertInvalid("state of a lesson", changeLastLesson { it.with("state", "paused") })
        assertInvalid("access", changeLastLesson { it.with("access", "trial") })
    }

    @Test
    fun unusableTones_leaveTheLessonWithoutTones() {
        // null stands for a missing key.
        val unusable = listOf(
            null,
            "null",
            "[]",
            "[1, 0, 2]",
            "[1, 6, 2]",
            "[1, null, 2]",
            "[1, 2.5, 2]",
            """[1, "2", 2]""",
            "[1, [2], 2]",
            """"122"""",
            "{}",
        )
        unusable.forEach { tones ->
            val ownLogger = RecordingAppLogger()
            val path = changeLastLesson { lesson ->
                if (tones == null) {
                    lesson.without("mainTones")
                } else {
                    lesson.with("mainTones", Json.parseToJsonElement(tones))
                }
            }
            val read = ContractReader(ownLogger).readPath(path.toString()).value()
            assertEquals("tones $tones", expectedWithLastTones(emptyList()), read)
            val warning = LogEntry(LogLevel.WARN, "api", "lessons without tones: count=1 first=hsk1-u02-l04")
            assertEquals("tones $tones", listOf(warning), ownLogger.entries)
        }
        // Control: every tone of the contract is kept.
        val good = changeLastLesson { it.with("mainTones", Json.parseToJsonElement("[1, 2, 3, 4, 5]")) }
        assertEquals(expectedWithLastTones(listOf(1, 2, 3, 4, 5)), read(good))
        assertEquals(emptyList<LogEntry>(), logger.entries)
    }

    @Test
    fun manyLessonsWithoutTones_logOneLine() {
        fun assertOneLine(path: JsonObject, message: String) {
            val ownLogger = RecordingAppLogger()
            ContractReader(ownLogger).readPath(path.toString()).value()
            assertEquals(listOf(LogEntry(LogLevel.WARN, "api", message)), ownLogger.entries)
        }

        val twoLessons = changeLessons { index, lesson -> if (index == 0) lesson else lesson.without("mainTones") }
        assertOneLine(twoLessons, "lessons without tones: count=2 first=hsk1-u02-l03")
        val course = twoLessons.getValue("courses").jsonArray.single()
        val twoCourses = twoLessons.with("courses", JsonArray(listOf(course, course)))
        assertOneLine(twoCourses, "lessons without tones: count=4 first=hsk1-u02-l03")
        val longId = "0123456789".repeat(20)
        val longLesson = changeLastLesson { it.without("mainTones").with("lessonId", longId) }
        assertOneLine(longLesson, "lessons without tones: count=1 first=${longId.take(64)}")
    }
}
