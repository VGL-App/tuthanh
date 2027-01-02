package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private class OneStateAudio(private val state: AudioButtonState) : QuestionAudio {
    override fun stateOf(sound: Sound) = state

    override fun onTap(sound: Sound) = Unit
}

/** Places a look may put its buttons in that give no width, or no height, for the words. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class SoundsWithNoticeTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** The button keeps its size, and the words have their region, in view or not. */
    private fun assertHolds(state: AudioButtonState, place: @Composable (@Composable () -> Unit) -> Unit) {
        val audio = OneStateAudio(state)
        val sound = Sound(audioOf("q1"))
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                place { SoundsWithNotice(audio, listOf(sound)) { SoundButton(audio, sound) } }
            }
        }

        val failed = state == AudioButtonState.Failed
        val button = composeRule.onNodeWithContentDescription(if (failed) "Thử lại, Nghe" else "Nghe")
            .getUnclippedBoundsInRoot()
        assertEquals("width", Sizes.audio.value, button.width.value, 0.5f)
        assertEquals("height", Sizes.audio.value, button.height.value, 0.5f)
        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        composeRule.onAllNodes(polite).assertCountEquals(1)
        composeRule.onAllNodes(hasText("Chưa tải được tiếng") and hasAnyAncestor(polite))
            .assertCountEquals(if (failed) 1 else 0)
    }

    private fun assertHoldsInScrollingRow(state: AudioButtonState) = assertHolds(state) { buttons ->
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) { buttons() }
    }

    private fun assertHoldsInIntrinsicWidth(state: AudioButtonState) = assertHolds(state) { buttons ->
        Box(modifier = Modifier.width(IntrinsicSize.Max)) { buttons() }
    }

    private fun assertHoldsInHeightOfTheButton(state: AudioButtonState) = assertHolds(state) { buttons ->
        Box(modifier = Modifier.height(Sizes.audio)) { buttons() }
    }

    /** Android does not know a node without a size, and would not read out the words that come into it later. */
    @Test
    fun ordinaryPlace_emptyRegionHasASize() {
        assertHolds(AudioButtonState.Idle) { buttons -> Box { buttons() } }

        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        val region = composeRule.onNode(polite).fetchSemanticsNode().size
        assertTrue("region of $region", region.width > 0 && region.height > 0)
    }

    @Test
    fun scrollingRow_idle() = assertHoldsInScrollingRow(AudioButtonState.Idle)

    @Test
    fun scrollingRow_failed() = assertHoldsInScrollingRow(AudioButtonState.Failed)

    @Test
    fun intrinsicWidth_idle() = assertHoldsInIntrinsicWidth(AudioButtonState.Idle)

    @Test
    fun intrinsicWidth_failed() = assertHoldsInIntrinsicWidth(AudioButtonState.Failed)

    @Test
    fun heightOfTheButton_idle() = assertHoldsInHeightOfTheButton(AudioButtonState.Idle)

    @Test
    fun heightOfTheButton_failed() = assertHoldsInHeightOfTheButton(AudioButtonState.Failed)
}
