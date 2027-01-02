package com.vglstudio.tuthanh.feature.path.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.vglstudio.tuthanh.feature.path.PathRoute
import kotlinx.serialization.Serializable

/** Navigation destination of the Learn tab. */
@Serializable
data object PathDestination

/** [onOpenLesson] gets the id of the lesson to open. */
fun NavGraphBuilder.pathScreen(onOpenLesson: (lessonId: String) -> Unit) {
    composable<PathDestination> {
        PathRoute(onOpenLesson = onOpenLesson)
    }
}
