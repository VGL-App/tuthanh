package com.vglstudio.tuthanh.core.designsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.SentenceCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of sentences, pinyin and plain Chinese text (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SentenceCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_sentence_light.png") {
            AppTheme(darkTheme = false) { SentenceCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_sentence_dark.png") {
            AppTheme(darkTheme = true) { SentenceCatalog() }
        }
    }
}
