package com.vglstudio.tuthanh.feature.path

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference images (Roborazzi). `default`, `loading` and `error` have the name of a design image in
 * docs/features/path/design/screens/ (ADR-0020). They differ from it where README.md of the design says so: the
 * button and the minutes of slice 1, no row that skips the stage yet, no streak on an error; the tabs belong to the
 * app. Skeleton and spinner move forever, so the clock stands still at a fixed time.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathScreenScreenshotTest {
    @Test
    fun default_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_light.png")
    }

    @Test
    fun default_dark() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath), darkTheme = true)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_dark.png")
    }

    @Test
    fun loading_light() = runComposeUiTest {
        showStill(PathUiState.Loading)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_loading_light.png")
    }

    @Test
    fun error_light() = runComposeUiTest {
        showStill(PathUiState.LoadFailed)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_error_light.png")
    }

    @Test
    fun retake_light() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_retake_light.png")
    }

    @Test
    fun refreshFailed_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath, refreshFailed = true))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_light.png")
    }

    @Test
    fun refreshRetrying_dark() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath, refreshing = true, refreshFailed = true), darkTheme = true)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-retrying_dark.png")
    }

    @Test
    fun lockReason_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath, lockNotice = LockNotice("l4", LockHint.FinishLesson(3))))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_lock-reason_light.png")
    }

    @Test
    fun empty_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null)))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_empty_light.png")
    }

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun default_en() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_en.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun default_small() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_small.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun loading_small() = runComposeUiTest {
        showStill(PathUiState.Loading)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_loading_small.png")
    }

    /** The most that is on the page at once, at the largest font of Android and of the Chinese characters. */
    @Test
    @Config(qualifiers = SMALL)
    fun refreshFailed_largeFont_small() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath, refreshFailed = true), fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_large-font_small.png")
    }

    /** [SMALL] without the bar at the top of the phone and the tabs: the notice is in place of the top bar. */
    @Test
    @Config(qualifiers = "vi-w360dp-h536dp-xxhdpi")
    fun refreshFailed_largeFont_short() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath, refreshFailed = true), fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_large-font_short.png")
    }

    /** The same on a phone of 640 x 360. */
    @Test
    @Config(qualifiers = "vi-w640dp-h256dp-land-xxhdpi")
    fun refreshFailed_landscape() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath, refreshFailed = true))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_landscape.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun default_largeFont_small() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath), fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_large-font_small.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun error_largeFont_small() = runComposeUiTest {
        showStill(PathUiState.LoadFailed, fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_error_large-font_small.png")
    }

    private fun ComposeUiTest.showStill(uiState: PathUiState, darkTheme: Boolean = false, fontScale: Float = 1f) {
        mainClock.autoAdvance = false
        setContent {
            PathFrame(darkTheme, fontScale, hanziScale = if (fontScale > 1f) 1.3f else 1f) {
                StillPathScreen(uiState)
            }
        }
        mainClock.advanceTimeBy(CLOCK_MILLIS)
    }

    private companion object {
        const val SMALL = "vi-w360dp-h640dp-xxhdpi"

        /** The skeleton is in its full color then. */
        const val CLOCK_MILLIS = 800L
    }
}
