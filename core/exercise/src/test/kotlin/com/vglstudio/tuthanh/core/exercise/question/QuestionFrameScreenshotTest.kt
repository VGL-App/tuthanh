package com.vglstudio.tuthanh.core.exercise.question

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The design images whose subject is the frame and its panel (ADR-0020). The question inside is a stand-in until the
 * real type draws it; the lesson screen has its own image of each.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class QuestionFrameScreenshotTest {
    private val correct = asking(AnswerFeedback.CORRECT, answer = RIGHT)
    private val wrongFirst = asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)
    private val wrongFinal =
        asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, optionIds = listOf(WRONG, RIGHT, OTHER))

    @Test
    fun correct_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_correct_light.png") { StillFrame(correct) }
    }

    @Test
    fun correct_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_correct_dark.png") { StillFrame(correct, darkTheme = true) }
    }

    /** Two words with a Sino-Vietnamese reading: each block names its word (spec lesson, KB-3). */
    @Test
    fun correct_twoWords() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        captureRoboImage("src/test/screenshots/LessonScreen_correct-two-words_light.png") {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher),
            )
        }
    }

    @Test
    fun wrongFirst_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-first_light.png") { StillFrame(wrongFirst) }
    }

    /** The lesson does not say why this option is wrong (design README, 2.3). */
    @Test
    fun wrongFirst_withoutReason() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-first-no-reason_light.png") {
            StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = OTHER))
        }
    }

    @Test
    fun wrongFinal_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_light.png") { StillFrame(wrongFinal) }
    }

    @Test
    fun wrongFinal_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_dark.png") {
            StillFrame(wrongFinal, darkTheme = true)
        }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun wrongFinal_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_small.png") { StillFrame(wrongFinal) }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun wrongFinal_smallWithLargeText() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_small-large-text.png") {
            StillFrame(wrongFinal, fontScale = 2f)
        }
    }
}
