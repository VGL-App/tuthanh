package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.ToneWordCatalog
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of words with pinyin and pitch lines (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ToneWordCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_tone_word_light.png") {
            AppTheme(darkTheme = false) { ToneWordCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_tone_word_dark.png") {
            AppTheme(darkTheme = true) { ToneWordCatalog() }
        }
    }

    /** The smallest window with the largest text: font scale 200%, Chinese characters 1.3 times larger. */
    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun small() {
        captureRoboImage("src/test/screenshots/DesignSystem_tone_word_small.png") {
            AppTheme(darkTheme = false) {
                CompositionLocalProvider(LocalDensity provides Density(3f, 2f)) {
                    val colors = MaterialTheme.colorScheme
                    Box(Modifier.fillMaxSize().background(colors.background).padding(Spacing.md)) {
                        ToneWordHeadline(
                            syllables = Chuzuche,
                            hanziScale = 1.3f,
                            trailing = { Box(Modifier.size(Sizes.audio).background(colors.primary)) },
                        )
                    }
                }
            }
        }
    }
}
