package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

enum class StateMessageStyle { Error, Notice }

/** Empty until the commit with the code. */
@Composable
fun StateMessage(
    icon: Painter,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    style: StateMessageStyle = StateMessageStyle.Error,
    action: (@Composable () -> Unit)? = null,
) = Unit
