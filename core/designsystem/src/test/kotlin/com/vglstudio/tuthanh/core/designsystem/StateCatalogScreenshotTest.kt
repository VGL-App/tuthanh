package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.PathErrorMessage
import com.vglstudio.tuthanh.core.designsystem.catalog.SampleTabs
import com.vglstudio.tuthanh.core.designsystem.catalog.StateCatalog
import com.vglstudio.tuthanh.core.designsystem.component.BottomNav
import com.vglstudio.tuthanh.core.designsystem.component.PULSE_MILLIS
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference images of states and tabs (ADR-0020), in the standard design frame. The skeleton pulses forever, so the
 * clock stands still at a fixed time.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class StateCatalogScreenshotTest {
    @Test
    fun light() = runComposeUiTest {
        showStill { AppTheme(darkTheme = false) { StateCatalog() } }
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_states_light.png")
    }

    @Test
    fun dark() = runComposeUiTest {
        showStill { AppTheme(darkTheme = true) { StateCatalog() } }
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_states_dark.png")
    }

    /** An error above the tabs on the smallest screen, at the largest font size of Android. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun small() = runComposeUiTest {
        showStill {
            CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = 2f)) {
                AppTheme(darkTheme = false) { ErrorAboveTabs() }
            }
        }
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_states_small.png")
    }

    @Composable
    private fun ErrorAboveTabs() = Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { PathErrorMessage() }
            BottomNav(items = SampleTabs, selectedIndex = 0, onSelect = {})
        }
    }

    private fun ComposeUiTest.showStill(content: @Composable () -> Unit) {
        mainClock.autoAdvance = false
        setContent(content)
        mainClock.advanceTimeBy(PULSE_MILLIS.toLong())
    }
}
