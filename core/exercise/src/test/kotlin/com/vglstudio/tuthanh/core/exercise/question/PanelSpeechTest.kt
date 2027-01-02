package com.vglstudio.tuthanh.core.exercise.question

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.text.Spanned
import android.text.style.LocaleSpan
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** What Android tells a screen reader when an answer is checked (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PanelSpeechTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val liveRegion = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
    private val changedNodes = mutableListOf<Int>()

    @Before
    fun turnOnAScreenReader() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        shadowOf(context.getSystemService(AccessibilityManager::class.java)).apply {
            setEnabled(true)
            setTouchExplorationEnabled(true)
            setEnabledAccessibilityServiceList(listOf(AccessibilityServiceInfo()))
        }
    }

    private fun composeView() = (composeRule.onRoot().fetchSemanticsNode().root as ViewRootForTest).view

    private fun listen() {
        (composeView().parent as ViewGroup).accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onRequestSendAccessibilityEvent(
                host: ViewGroup,
                child: View,
                event: AccessibilityEvent,
            ): Boolean {
                if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
                    changedNodes += shadowOf(event).virtualDescendantId
                }
                return true
            }
        }
    }

    private fun settle() {
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.waitForIdle()
    }

    /** A screen reader reads a live region when Android reports a change in a node it already knew as one. */
    @Test
    fun panel_isReadByItself() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }
        listen()
        // What the screen itself sends when it opens.
        settle()
        changedNodes.clear()
        composeRule.onNodeWithText("đông và tây").performClick()
        settle()
        val before = composeRule.onNode(liveRegion).fetchSemanticsNode().id
        val info = composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(before)
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, info!!.liveRegion)
        assertTrue("choosing says nothing: $changedNodes", before !in changedNodes)
        changedNodes.clear()

        composeRule.onNodeWithText("Kiểm tra").performClick()
        settle()

        val panel = composeRule.onNode(liveRegion).fetchSemanticsNode()
        assertEquals("the same node", before, panel.id)
        assertEquals("changes of the panel in $changedNodes", 1, changedNodes.count { it == panel.id })
        assertEquals(listOf("Chưa đúng, thử lại nhé", WHY_WRONG, "Làm lại"), panel.texts().map { it.text })

        changedNodes.clear()
        composeRule.onNodeWithText("Pinyin").performClick()
        settle()
        assertTrue("the switch does not read the panel again", panel.id !in changedNodes)
    }

    @Test
    fun chineseInTheExplanation_hasItsLanguage() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }
        composeRule.onNodeWithText("đồ vật").performClick()
        settle()
        composeRule.onNodeWithText("Kiểm tra").performClick()
        settle()

        val id = composeRule.onNodeWithText(EXPLANATION).fetchSemanticsNode().id
        val spoken = composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(id)!!.text as Spanned
        val span = spoken.getSpans(0, spoken.length, LocaleSpan::class.java).single()
        assertEquals("zh-Hans", span.locale!!.toLanguageTag())
        assertEquals("西", spoken.substring(spoken.getSpanStart(span), spoken.getSpanEnd(span)))
    }
}
