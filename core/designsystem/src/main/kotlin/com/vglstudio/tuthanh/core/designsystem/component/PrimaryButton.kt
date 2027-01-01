package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/**
 * Main call-to-action button. Minimum height 52 dp keeps the touch target above 48 dp.
 * An optional [icon] is drawn before the text, in the button's content color. While [loading], a spinner takes the
 * place of the icon, the button keeps its enabled look and clicks are ignored.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Painter? = null,
    loading: Boolean = false,
) {
    Button(
        onClick = { if (!loading) onClick() },
        enabled = enabled,
        shape = RoundedCornerShape(Radius.md),
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
        modifier = modifier.heightIn(min = Sizes.button),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Sizes.iconSm).testTag(PrimaryButtonTestTags.SPINNER),
                color = LocalContentColor.current,
                strokeWidth = StrokeWidth.thin,
            )
            Spacer(modifier = Modifier.width(Spacing.sm))
        } else if (icon != null) {
            Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.icon))
            Spacer(modifier = Modifier.width(Spacing.sm))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** Tags for UI tests of screens that use [PrimaryButton]. */
object PrimaryButtonTestTags {
    const val SPINNER = "primary_button_spinner"
}
