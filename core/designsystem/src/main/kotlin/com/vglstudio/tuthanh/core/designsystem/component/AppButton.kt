package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The look of an [AppButton]. The main action of a screen is a [PrimaryButton].
 * [Focus] is for a button on the `focus` color of [AppTheme], in both themes.
 */
enum class AppButtonStyle { Secondary, Text, Focus }

/**
 * Button next to, or instead of, the main action of a screen. It has the size of [PrimaryButton].
 * An optional [icon] is drawn before the text, in the color of the text.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    style: AppButtonStyle,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Painter? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(Radius.md),
        colors = appButtonColors(style),
        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
        modifier = modifier.heightIn(min = Sizes.button),
    ) {
        if (icon != null) {
            Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.icon))
            Spacer(modifier = Modifier.width(Spacing.sm))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
private fun appButtonColors(style: AppButtonStyle): ButtonColors {
    val scheme = MaterialTheme.colorScheme
    val app = AppTheme.colors
    val disabledContainer = if (style == AppButtonStyle.Text) Color.Transparent else scheme.surfaceContainerHighest
    return when (style) {
        AppButtonStyle.Secondary -> ButtonDefaults.buttonColors(
            containerColor = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
            disabledContainerColor = disabledContainer,
            disabledContentColor = scheme.onSurfaceVariant,
        )

        AppButtonStyle.Text -> ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = scheme.primary,
            disabledContainerColor = disabledContainer,
            disabledContentColor = scheme.onSurfaceVariant,
        )

        AppButtonStyle.Focus -> ButtonDefaults.buttonColors(
            containerColor = app.focusAction,
            contentColor = app.onFocusAction,
            disabledContainerColor = disabledContainer,
            disabledContentColor = scheme.onSurfaceVariant,
        )
    }
}
