package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.FeedbackCatalog
import com.vglstudio.tuthanh.core.designsystem.catalog.FinalFeedbackPanel
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the feedback panel and its parts (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class FeedbackCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_feedback_light.png") {
            AppTheme(darkTheme = false) { FeedbackCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_feedback_dark.png") {
            AppTheme(darkTheme = true) { FeedbackCatalog() }
        }
    }

    /** A question with its feedback on the smallest screen, at the largest font size of Android. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun small() {
        captureRoboImage("src/test/screenshots/DesignSystem_feedback_small.png") {
            CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = 2f)) {
                AppTheme(darkTheme = false) { FeedbackOnSmallScreen() }
            }
        }
    }

    @Composable
    private fun FeedbackOnSmallScreen() = Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            LessonTopBar(current = 6, total = 14, onExit = {}, pinyinShown = true, onPinyinShownChange = {})
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Spacing.md)) {
                AnswerOption(text = "đông và tây", state = AnswerState.Wrong, onClick = {})
            }
            FinalFeedbackPanel(modifier = Modifier.heightIn(max = PanelMaxHeight))
        }
    }

    private companion object {
        val PanelMaxHeight = 420.dp
    }
}
