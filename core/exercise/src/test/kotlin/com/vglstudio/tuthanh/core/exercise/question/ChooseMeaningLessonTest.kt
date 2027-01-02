package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.asking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The real type in a running lesson with its files and sounds. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ChooseMeaningLessonTest : SoundTestBase() {
    override val types = chooseMeaningTypes

    @Test
    fun listen_playsByItselfOnce_throughBothTries() {
        open(meaningOfSound("q1"), meaningOfThing("q2"))
        arrive("dongxi")
        assertEquals(listOf(normal("dongxi")), lesson.plays)

        val before = lesson.run.asking.optionIds
        choose("đông và tây")
        press("Kiểm tra")
        composeRule.onNodeWithText(WHY_WRONG).assertExists()
        press("Làm lại")
        assertNotEquals(before, lesson.run.asking.optionIds)
        choose("đông và tây")
        press("Kiểm tra")
        composeRule.onNode(hasText("đồ vật") and hasText("Đáp án")).assertExists()
        composeRule.onNodeWithText("东西, dōngxi").assertExists()

        assertEquals(1, lesson.plays.size)
        press("Tiếp tục")
        assertEquals("q2", lesson.run.askedId)
    }

    /** The word is in view, so nothing has to be heard. */
    @Test
    fun hanzi_isSilentUntilTapped() {
        open(meaningOfThing("q1"))
        arrive("dongxi")
        assertEquals(0, lesson.plays.size)

        tap("Nghe")

        assertEquals(listOf(normal("dongxi")), lesson.plays)
    }

    @Test
    fun listen_slowButtonPlaysSlowly() {
        open(meaningOfSound("q1"))
        arrive("dongxi")

        tap("Nghe chậm")

        assertEquals(listOf(normal("dongxi"), slow("dongxi")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe chậm"))
        composeRule.onNodeWithContentDescription("Nghe").assertExists()
    }
}
