package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * Block in place of content that is loading, as large as [modifier] says, 16 high by default. It pulses for as long
 * as it is there, so a test that draws it has to stop the clock. When the phone has animations turned off it stays in
 * its full color. Screen readers skip it: the container of the blocks says that the screen is loading.
 */
@Composable
fun Skeleton(modifier: Modifier = Modifier, radius: Dp = Radius.sm) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha = transition.animateFloat(
        initialValue = FAINT,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(PULSE_MILLIS), RepeatMode.Reverse),
        label = "skeleton alpha",
    )
    // Not a Spacer: with only a least height that one draws nothing.
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = Spacing.md)
            .graphicsLayer { this.alpha = alpha.value }
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(radius)),
    )
}

/** Time of one half of the pulse. */
internal const val PULSE_MILLIS = 800
private const val FAINT = 0.5f
