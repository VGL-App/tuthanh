package com.vglstudio.tuthanh.feature.path

import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import java.time.Duration
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** [PathRoute] with the real [PathViewModel], on a lifecycle that the test moves. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathRouteTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val server = CountingPathRepository()
    private val viewModel = PathViewModel(server, NetworkAlwaysThere, RecordingAppLogger())
    private val owner = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry(this)
    }
    private val opened = mutableListOf<String>()

    private fun moveTo(state: Lifecycle.State) {
        composeRule.runOnUiThread { owner.lifecycle.currentState = state }
        composeRule.waitForIdle()
    }

    private fun show() = composeRule.setContent {
        CompositionLocalProvider(LocalLifecycleOwner provides owner) {
            AppTheme { PathRoute(onOpenLesson = { opened += it }, viewModel = viewModel) }
        }
    }

    private val openLessonId get() = (viewModel.uiState.value as PathUiState.Ready).openLessonId

    @Test
    fun path_isLoadedEachTimeTheScreenStarts() {
        moveTo(Lifecycle.State.CREATED)
        show()
        composeRule.waitForIdle()
        assertEquals(0, server.loads)

        moveTo(Lifecycle.State.RESUMED)
        assertEquals(1, server.loads)

        // Behind a dialog of another app the screen is paused, not stopped: nothing could have changed.
        moveTo(Lifecycle.State.STARTED)
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(1, server.loads)

        // To the background and back.
        moveTo(Lifecycle.State.CREATED)
        assertEquals(1, server.loads)
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(2, server.loads)
    }

    @Test
    fun tap_opensTheLessonOnce() {
        moveTo(Lifecycle.State.RESUMED)
        show()

        composeRule.onNodeWithText("Học").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("l1"), opened)
        assertNull(openLessonId)

        // Back from the lesson.
        moveTo(Lifecycle.State.CREATED)
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(listOf("l1"), opened)

        composeRule.onNodeWithText("Học").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("l1", "l1"), opened)
    }

    @Test
    fun tapWhileLeaving_isIgnored() {
        moveTo(Lifecycle.State.RESUMED)
        show()
        moveTo(Lifecycle.State.STARTED)

        composeRule.onNodeWithText("Học").performClick()
        composeRule.waitForIdle()
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(emptyList<String>(), opened)
    }

    @Test
    fun tapOnALockedLesson_saysWhy_andOpensNothing() {
        moveTo(Lifecycle.State.RESUMED)
        show()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Xong bài 2 để mở").performClick()
        composeRule.mainClock.advanceTimeBy(1_000)
        assertEquals(LockHint.FinishLesson(2), (viewModel.uiState.value as PathUiState.Ready).lockNotice?.hint)

        composeRule.mainClock.advanceTimeBy(10_000)
        assertNull((viewModel.uiState.value as PathUiState.Ready).lockNotice)
        assertEquals(emptyList<String>(), opened)
    }
}

/**
 * The phone is turned right after a tap, before the screen could navigate. In real activities, because the order of
 * the effects of the new one is what matters. They share the [PathViewModel], as its store does.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathRouteRecreationTest {
    @After
    fun tearDown() = RouteHost.opened.clear()

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))

    @Test
    fun turningRightAfterATap_stillOpensTheLessonOnce() {
        val server = CountingPathRepository()
        RouteHost.viewModel = PathViewModel(server, NetworkAlwaysThere, RecordingAppLogger())
        val controller = Robolectric.buildActivity(PathRouteTestActivity::class.java).setup()
        idle()
        val first = controller.get()

        RouteHost.viewModel.onFeaturedLessonClick()
        // Control: the first activity had no time to open it.
        assertEquals(emptyList<String>(), RouteHost.opened)
        controller.recreate()
        idle()

        assertNotSame(first, controller.get())
        assertEquals(2, server.loads)
        assertEquals(listOf("l1"), RouteHost.opened)
        assertNull((RouteHost.viewModel.uiState.value as PathUiState.Ready).openLessonId)
    }
}

/** What the activities of [PathRouteRecreationTest] share. */
private object RouteHost {
    lateinit var viewModel: PathViewModel
    val opened = mutableListOf<String>()
}

/** Not in the manifest: Robolectric builds it all the same. */
class PathRouteTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme { PathRoute(onOpenLesson = { RouteHost.opened += it }, viewModel = RouteHost.viewModel) }
        }
    }
}

private class CountingPathRepository : PathRepository {
    var loads = 0
        private set

    override suspend fun loadPath(): ApiResult<LearningPath> {
        loads++
        return ApiResult.Success(pathBeforeLesson1())
    }
}

private object NetworkAlwaysThere : NetworkStatus {
    override val dialogShown = MutableStateFlow(false)
    override val recovered = MutableSharedFlow<Unit>()
}
