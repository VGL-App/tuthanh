package com.vglstudio.tuthanh.core.designsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultDetailCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the gauge, word rows and the info card (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultDetailCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_result_details_light.png") {
            AppTheme(darkTheme = false) { ResultDetailCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_result_details_dark.png") {
            AppTheme(darkTheme = true) { ResultDetailCatalog() }
        }
    }
}
