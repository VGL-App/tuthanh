package com.vglstudio.tuthanh.core.designsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.FailedBand
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultCatalog
import com.vglstudio.tuthanh.core.designsystem.component.WordRow
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the parts of a result (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_results_light.png") {
            AppTheme(darkTheme = false) { ResultCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_results_dark.png") {
            AppTheme(darkTheme = true) { ResultCatalog() }
        }
    }

    /** The top of a failed result on the smallest screen, at the largest font size of Android. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun small() {
        captureRoboImage("src/test/screenshots/DesignSystem_results_small.png") {
            InFrame(fontScale = 2f) {
                FailedBand()
                WordRow(syllables = Dongxi, title = "đồ vật", detail = "Câu 6, chọn nghĩa")
            }
        }
    }
}
