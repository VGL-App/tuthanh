package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** What a [StateMessage] is about: something failed, or there is just something to know. */
enum class StateMessageStyle { Error, Notice }

/**
 * Message in place of the content of a screen: an [icon], a [title], a [message] and an [action], such as a button
 * that tries again. The caller puts it in the middle and lets it scroll on a small screen.
 */
@Composable
fun StateMessage(
    icon: Painter,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    style: StateMessageStyle = StateMessageStyle.Error,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StateArt(icon, style)
        Text(
            text = hanziInText(title),
            modifier = Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = hanziInText(message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        if (action != null) Box(modifier = Modifier.padding(top = Spacing.md)) { action() }
    }
}

@Composable
private fun StateArt(icon: Painter, style: StateMessageStyle) {
    val scheme = MaterialTheme.colorScheme
    val isError = style == StateMessageStyle.Error
    Surface(
        modifier = Modifier.padding(bottom = Spacing.sm).size(Sizes.record),
        shape = RoundedCornerShape(Radius.lg),
        color = if (isError) scheme.errorContainer else scheme.primaryContainer,
        contentColor = if (isError) scheme.onErrorContainer else scheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.iconLg))
        }
    }
}
