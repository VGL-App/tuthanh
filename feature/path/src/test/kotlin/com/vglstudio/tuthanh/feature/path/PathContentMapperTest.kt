package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.UnitState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PathContentMapperTest {
    @Test
    fun header_usesNumbersOfServer() {
        val content = content(pathBeforeLesson1())

        assertEquals(TodayProgress(streakDays = 5, minutes = 6, goalMinutes = 10), content.today)
        assertEquals("Title of hsk1", content.courseTitle)
        assertEquals(listOf(1), content.stages.map { it.number })
        assertEquals("Title of u1", content.stages.single().title)
        val item = content.stages.single().lessons.first()
        assertEquals(PathLessonItem("l1", 1, "Title of l1", "东西", "dōngxi", listOf(1, 5), LessonStatus.Open(6)), item)
    }

    @Test
    fun lessonWithoutTones_staysOnThePath() {
        val content = contentOf(lesson("l1", tones = emptyList()), lesson("l2", tones = listOf(3, 1)))

        assertEquals(listOf(emptyList(), listOf(3, 1)), content.stages.single().lessons.map { it.tones })
        assertEquals(FeaturedLesson("l1", LessonAction.START), content.featured)
    }

    @Test
    fun newLearner_hasZeroes() {
        val path = pathBeforeLesson1().copy(streakDays = 0, minutesToday = 0)

        assertEquals(TodayProgress(streakDays = 0, minutes = 0, goalMinutes = 10), content(path).today)
    }

    @Test
    fun goalProgress_staysFullPastTheGoal() {
        assertEquals(0f, TodayProgress(0, minutes = 0, goalMinutes = 10).goalProgress)
        assertEquals(0.6f, TodayProgress(5, minutes = 6, goalMinutes = 10).goalProgress)
        assertEquals(1f, TodayProgress(5, minutes = 12, goalMinutes = 10).goalProgress)
        assertEquals(0f, TodayProgress(5, minutes = 6, goalMinutes = 0).goalProgress)
    }

    @Test
    fun doneCount_countsPassedLessonsOnly() {
        val lessons = arrayOf(
            lesson("l1", LessonState.PASSED, bestScore = 90.0),
            lesson("l2", LessonState.FAILED, bestScore = 69.0),
            lesson("l3", LessonState.SKIPPED),
            lesson("l4"),
            lesson("l5", LessonState.LOCKED),
        )
        val stage = content(path(course(stage("u1", *lessons), currentLessonId = "l2"))).stages.single()

        assertEquals(1, stage.doneCount)
        assertEquals(5, stage.lessons.size)
    }

    @Test
    fun featured_isOfCourseStudiedLast() {
        val courses = arrayOf(
            course(stage("u1", lesson("a")), currentLessonId = "a", id = "hsk1"),
            course(stage("u2", lesson("b")), currentLessonId = "b", id = "hsk2"),
        )
        val first = content(path(*courses, lastStudied = "hsk1"))
        val second = content(path(*courses, lastStudied = "hsk2"))

        assertEquals("Title of hsk1" to "a", first.courseTitle to first.featured?.lessonId)
        assertEquals("Title of hsk2" to "b", second.courseTitle to second.featured?.lessonId)
    }

    @Test
    fun featured_movesToOtherCourse_whenLastOneHasNone() {
        val content = content(
            path(
                course(stage("u1", lesson("a")), currentLessonId = "a", id = "hsk1"),
                course(stage("u2", lesson("b", LessonState.PASSED)), currentLessonId = null, id = "hsk2"),
                lastStudied = "hsk2",
            ),
        )

        assertEquals("Title of hsk1", content.courseTitle)
        assertEquals(FeaturedLesson("a", LessonAction.START), content.featured)
    }

    @Test
    fun nothingLeftToLearn_keepsCourseStudiedLast() {
        val content = content(
            path(
                course(stage("u1", lesson("a", LessonState.PASSED)), currentLessonId = null, id = "hsk1"),
                course(stage("u2", lesson("b", LessonState.PASSED)), currentLessonId = null, id = "hsk2"),
                lastStudied = "hsk2",
            ),
        )

        assertEquals("Title of hsk2", content.courseTitle)
        assertNull(content.featured)
    }

    @Test
    fun lockedOrUnknownLesson_isNeverFeatured() {
        val stage = stage("u1", lesson("l1"), lesson("l2", LessonState.LOCKED))

        assertNull(content(path(course(stage, currentLessonId = "l2"))).featured)
        assertNull(content(path(course(stage, currentLessonId = "missing"))).featured)
        // Control: the same stage with a lesson that is open.
        assertEquals("l1", content(path(course(stage, currentLessonId = "l1"))).featured?.lessonId)
    }

    @Test
    fun failedLesson_isRetakenWithItsScore() {
        val content = contentOf(lesson("l1", LessonState.FAILED, bestScore = 69.2))

        assertEquals(FeaturedLesson("l1", LessonAction.RETAKE), content.featured)
        assertEquals(LessonStatus.NotPassed(scorePercent = 69, neededPercent = 80), content.statusOf("l1"))
    }

    @Test
    fun failedLessonWithoutScore_showsMinutes() {
        val content = contentOf(lesson("l1", LessonState.FAILED, bestScore = null, minutes = 7))

        assertEquals(FeaturedLesson("l1", LessonAction.RETAKE), content.featured)
        assertEquals(LessonStatus.Open(7), content.statusOf("l1"))
    }

    @Test
    fun shownPercents_neverLookPassed() {
        val almost = contentOf(lesson("l1", LessonState.FAILED, bestScore = 79.9, passScore = 80.0))
        val halfPoint = contentOf(lesson("l1", LessonState.FAILED, bestScore = 79.2, passScore = 79.5))

        assertEquals(LessonStatus.NotPassed(scorePercent = 79, neededPercent = 80), almost.statusOf("l1"))
        assertEquals(LessonStatus.NotPassed(scorePercent = 79, neededPercent = 80), halfPoint.statusOf("l1"))
    }

    @Test
    fun openLessons_showMinutes() {
        val content = contentOf(lesson("l1", minutes = 4), lesson("l2", LessonState.SKIPPED, minutes = 5))

        assertEquals(LessonStatus.Open(4), content.statusOf("l1"))
        assertEquals(LessonStatus.Open(5), content.statusOf("l2"))
    }

    @Test
    fun lessonLockedByServer_staysLocked_afterPassedLesson() {
        val content = contentOf(lesson("l1", LessonState.PASSED), lesson("l2", LessonState.LOCKED))

        assertEquals(LessonStatus.Done, content.statusOf("l1"))
        assertEquals(LessonStatus.Locked(LockHint.FinishLesson(1)), content.statusOf("l2"))
    }

    @Test
    fun lockHint_namesPreviousLesson() {
        val content = content(pathBeforeLesson1())

        assertEquals(LockNotice("l2", LockHint.FinishLesson(1)), content.lockNoticeOf("l2"))
        assertEquals(LockNotice("l3", LockHint.FinishLesson(2)), content.lockNoticeOf("l3"))
    }

    @Test
    fun lockHint_usesNeededScoreOfPreviousLesson() {
        val content = contentOf(
            lesson("l1", LessonState.FAILED, bestScore = 60.0, passScore = 70.0),
            lesson("l2", LessonState.LOCKED, LockReason.SCORE_TOO_LOW, passScore = 90.0),
        )

        assertEquals(LessonStatus.Locked(LockHint.ScoreNeeded(1, neededPercent = 70)), content.statusOf("l2"))
    }

    @Test
    fun lockHint_ofLockedStage_namesStageBefore() {
        val content = content(
            path(
                course(
                    stage("u1", lesson("a"), state = UnitState.COMPLETED),
                    stage("u2", lesson("b", LessonState.LOCKED), lesson("c", LessonState.LOCKED)),
                    stage(
                        "u3",
                        lesson("d", LessonState.LOCKED),
                        lesson("e", LessonState.LOCKED, LockReason.SCORE_TOO_LOW),
                        state = UnitState.LOCKED,
                    ),
                    currentLessonId = "a",
                ),
            ),
        )

        // First lesson of a stage: the lesson before it is in another stage.
        assertEquals(LessonStatus.Locked(LockHint.FinishStage(1)), content.statusOf("b"))
        assertEquals(LessonStatus.Locked(LockHint.FinishLesson(1)), content.statusOf("c"))
        // Every lesson of a locked stage.
        assertEquals(LessonStatus.Locked(LockHint.FinishStage(2)), content.statusOf("d"))
        assertEquals(LessonStatus.Locked(LockHint.FinishStage(2)), content.statusOf("e"))
    }

    @Test
    fun lockHint_paidPlanAndUnknown() {
        val content = contentOf(
            // Nothing comes before the first lesson of the first stage.
            lesson("l1", LessonState.LOCKED, LockReason.PREVIOUS_LESSON),
            lesson("l2", LessonState.LOCKED, LockReason.PREMIUM),
            lesson("l3", LessonState.LOCKED, LockReason.OTHER),
            lesson("l4", LessonState.LOCKED, lockReason = null),
        )

        assertEquals(LessonStatus.Locked(LockHint.Unknown), content.statusOf("l1"))
        assertEquals(LessonStatus.Locked(LockHint.PaidPlan), content.statusOf("l2"))
        assertEquals(LessonStatus.Locked(LockHint.Unknown), content.statusOf("l3"))
        assertEquals(LessonStatus.Locked(LockHint.Unknown), content.statusOf("l4"))
    }

    private fun contentOf(vararg lessons: PathLesson): PathContent =
        content(path(course(stage("u1", *lessons), currentLessonId = "l1")))

    private fun content(path: LearningPath): PathContent = checkNotNull(path.toContent()) { "No content" }

    private fun PathContent.statusOf(lessonId: String): LessonStatus =
        stages.flatMap { it.lessons }.single { it.id == lessonId }.status
}
