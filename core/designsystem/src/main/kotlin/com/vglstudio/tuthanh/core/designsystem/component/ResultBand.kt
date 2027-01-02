package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

enum class ResultBandStyle { Good, Flat, Focus }

/** Empty until the commit with the code. */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    label: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    labelIcon: Painter? = null,
    headline: String? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) = Unit

/** Empty until the commit with the code. */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    headline: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    content: @Composable ColumnScope.() -> Unit = {},
) = Unit
