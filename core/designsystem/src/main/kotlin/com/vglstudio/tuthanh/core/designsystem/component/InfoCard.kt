package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

/** What an [InfoCard] is about: a plain fact, or something that failed. */
enum class InfoCardStyle { Plain, Error }

/** Empty until the commit with the code. */
@Composable
fun InfoCard(
    icon: Painter,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    style: InfoCardStyle = InfoCardStyle.Plain,
) = Unit
