package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.TopBarCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference images of the top bars and the audio button (ADR-0020), in the standard design frame. The button that is
 * loading never stops moving, so the clock stands still at a fixed moment.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarCatalogScreenshotTest {
    @Test
    fun light() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { AppTheme(darkTheme = false) { TopBarCatalog() } }
        mainClock.advanceTimeBy(SPINNER_IN_VIEW_MILLIS)
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_top_bars_light.png")
    }

    @Test
    fun dark() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { AppTheme(darkTheme = true) { TopBarCatalog() } }
        mainClock.advanceTimeBy(SPINNER_IN_VIEW_MILLIS)
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_top_bars_dark.png")
    }

    private companion object {
        const val SPINNER_IN_VIEW_MILLIS = 600L
    }
}
