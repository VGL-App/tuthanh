package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The icons of the design: name in the design, drawable. */
internal val DESIGN_ICONS = listOf(
    "calendar_today_fill" to R.drawable.ic_calendar_today_fill,
    "check" to R.drawable.ic_check,
    "close" to R.drawable.ic_close,
    "cloud_off" to R.drawable.ic_cloud_off,
    "draw" to R.drawable.ic_draw,
    "error" to R.drawable.ic_error,
    "history" to R.drawable.ic_history,
    "lock" to R.drawable.ic_lock,
    "person" to R.drawable.ic_person,
    "replay" to R.drawable.ic_replay,
    "school_fill" to R.drawable.ic_school_fill,
    "speed" to R.drawable.ic_speed,
    "stop_fill" to R.drawable.ic_stop_fill,
    "visibility" to R.drawable.ic_visibility,
    "visibility_off" to R.drawable.ic_visibility_off,
    "volume_up" to R.drawable.ic_volume_up,
)

/** An icon converted from SVG without its offset is drawn outside its frame, or cut by it. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class IconsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun everyIcon_isDrawnInsideItsFrame() {
        val naturalSizes = mutableMapOf<String, Size>()
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    DESIGN_ICONS.chunked(4).forEach { row ->
                        Row {
                            row.forEach { (name, id) ->
                                val painter = painterResource(id)
                                naturalSizes[name] = painter.intrinsicSize
                                Icon(painter, contentDescription = null, Modifier.testTag(name).size(48.dp))
                            }
                        }
                    }
                }
            }
        }

        val window = composeRule.drawWindow()
        assertEquals(16, DESIGN_ICONS.size)
        DESIGN_ICONS.forEach { (name, _) ->
            // 24 dp and 48 dp at 3 pixels per dp; 1 dp of margin is 3 pixels.
            assertEquals("$name natural size", Size(72f, 72f), naturalSizes[name])
            val frame = composeRule.onNodeWithTag(name).fetchSemanticsNode().boundsInWindow
            assertEquals("$name drawn size", Size(144f, 144f), frame.size)
            val drawn = (0 until 144 * 144).map { it % 144 to it / 144 }.filter { (x, y) ->
                hexOf(window.getPixel(frame.left.toInt() + x, frame.top.toInt() + y)) != BACKGROUND
            }
            assertTrue("$name draws nothing inside its frame", drawn.isNotEmpty())
            val nearEdge = drawn.filter { (x, y) -> minOf(x, y) < 3 || maxOf(x, y) >= 141 }
            assertTrue("$name is drawn up to its edge at ${nearEdge.take(3)}", nearEdge.isEmpty())
        }
    }

    private companion object {
        const val BACKGROUND = "#F3F5FA"
    }
}
