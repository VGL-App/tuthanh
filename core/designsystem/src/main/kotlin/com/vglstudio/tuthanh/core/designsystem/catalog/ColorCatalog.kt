package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

@Composable
fun ColorCatalog(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val roles = listOf(
        Triple("primary", colors.primary, colors.onPrimary),
        Triple("primaryContainer", colors.primaryContainer, colors.onPrimaryContainer),
        Triple("secondary", colors.secondary, colors.onSecondary),
        Triple("secondaryContainer", colors.secondaryContainer, colors.onSecondaryContainer),
        Triple("tertiary", colors.tertiary, colors.onTertiary),
        Triple("tertiaryContainer", colors.tertiaryContainer, colors.onTertiaryContainer),
        Triple("error", colors.error, colors.onError),
        Triple("errorContainer", colors.errorContainer, colors.onErrorContainer),
        Triple("background", colors.background, colors.onBackground),
        Triple("surface", colors.surface, colors.onSurface),
        Triple("surfaceVariant", colors.surfaceVariant, colors.onSurfaceVariant),
        Triple("outline", colors.outline, colors.surface),
    )
    CatalogPage(title = "Colors", modifier = modifier) {
        roles.forEach { (name, color, onColor) -> ColorSwatch(name, color, onColor) }
    }
}

/** Colors of [AppTheme] without a Material 3 role. Each tone shows its text, line, marker and on-focus colors. */
@Composable
fun AppColorCatalog(modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val tones = listOf(
        ToneSample("tone1", "mā", colors.tone1, colors.tone1Line, colors.tone1Container, colors.tone1OnFocus),
        ToneSample("tone2", "má", colors.tone2, colors.tone2Line, colors.tone2Container, colors.tone2OnFocus),
        ToneSample("tone3", "mǎ", colors.tone3, colors.tone3Line, colors.tone3Container, colors.tone3OnFocus),
        ToneSample("tone4", "mà", colors.tone4, colors.tone4Line, colors.tone4Container, colors.tone4OnFocus),
        ToneSample("tone5", "ma", colors.tone5, colors.tone5Line, colors.tone5Container, colors.tone5OnFocus),
    )
    CatalogPage(title = "App colors", modifier = modifier) {
        ColorSwatch("success", colors.success, colors.onSuccess)
        ColorSwatch("successContainer", colors.successContainer, colors.onSuccessContainer)
        ColorSwatch("focus", colors.focus, colors.onFocus)
        ColorSwatch("focus, onFocusVariant", colors.focus, colors.onFocusVariant)
        ColorSwatch("focusAction", colors.focusAction, colors.onFocusAction)
        Text(text = "text, Line, Container, OnFocus", style = MaterialTheme.typography.bodyMedium)
        tones.forEach { tone -> ToneRow(tone) }
    }
}

@Composable
private fun ColorSwatch(name: String, color: Color, onColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color)
            .border(Dp.Hairline, MaterialTheme.colorScheme.outline)
            .padding(Spacing.md),
    ) {
        Text(text = name, color = onColor, style = MaterialTheme.typography.labelLarge)
    }
}

private class ToneSample(
    val name: String,
    val syllable: String,
    val text: Color,
    val line: Color,
    val container: Color,
    val onFocus: Color,
)

@Composable
private fun ToneRow(tone: ToneSample) {
    val app = AppTheme.colors
    val pinyin = AppTheme.textStyles.pinyinMedium
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Text(text = tone.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
        Text(text = tone.syllable, modifier = Modifier.weight(1f), color = tone.text, style = pinyin)
        Box(modifier = Modifier.weight(1f).height(Spacing.sm).background(tone.line))
        listOf(tone.container to app.onToneContainer, app.focus to tone.onFocus).forEach { (ground, text) ->
            Box(modifier = Modifier.weight(1f).background(ground).padding(Spacing.md)) {
                Text(text = tone.syllable, color = text, style = pinyin)
            }
        }
    }
}
