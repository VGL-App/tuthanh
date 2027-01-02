package com.vglstudio.tuthanh.core.exercise.question

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** `LessonScreen_choose-meaning_light` of the design, and the two kinds of question the design only describes. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ChooseMeaningScreenshotTest {
    private val sentence = meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student)

    @Test
    fun hanzi_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning_light.png") { ChoiceFrame(asking()) }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun hanzi_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning_small.png") { ChoiceFrame(asking()) }
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun hanzi_turned() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning_turned.png") { ChoiceFrame(asking()) }
    }

    @Test
    fun sentence_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-sentence_light.png") {
            ChoiceFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG, exercise = sentence))
        }
    }

    @Test
    fun listen_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen_light.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()))
        }
    }

    @Test
    fun listen_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen_dark.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()), darkTheme = true)
        }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun listen_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen_small.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()))
        }
    }

    @Test
    fun listen_missing_light() {
        val failed = object : QuestionAudio {
            override fun stateOf(sound: Sound) = AudioButtonState.Failed

            override fun onTap(sound: Sound) = Unit
        }
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen-missing_light.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()), audio = failed)
        }
    }

    @Test
    fun text_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text_light.png") {
            ChoiceFrame(asking(exercise = wordForMeaning()))
        }
    }

    @Test
    fun text_wrongFinal_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_light.png") {
            ChoiceFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = wordForMeaning()))
        }
    }

    @Test
    fun text_wrongFinal_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_dark.png") {
            ChoiceFrame(
                asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = wordForMeaning()),
                darkTheme = true,
            )
        }
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun text_wrongFinal_smallWithLargeText() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_small-large-text.png") {
            ChoiceFrame(
                asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = wordForMeaning()),
                fontScale = 2f,
            )
        }
    }
}
