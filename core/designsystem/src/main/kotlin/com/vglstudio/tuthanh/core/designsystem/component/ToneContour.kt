package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

@Composable
fun ToneContour(tone: Tone, height: Dp, modifier: Modifier = Modifier, color: Color = tone.lineColor()) {
    Box(modifier)
}
