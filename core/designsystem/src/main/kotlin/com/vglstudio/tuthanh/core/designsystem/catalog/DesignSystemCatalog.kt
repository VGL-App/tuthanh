package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.BrandLogo
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * Shows every value of the design system, so designers can rebuild it in Claude Design or Figma (ADR-0020).
 * Screenshot tests keep these pages as reference images; docs/design-system/tokens.json has the same values.
 * Text here is a design reference, not user-facing app text, so it is not in strings.xml.
 */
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
fun PinyinAndHanziCatalog(modifier: Modifier = Modifier) {
    val styles = AppTheme.textStyles
    CatalogPage(title = "Pinyin and hanzi", modifier = modifier) {
        Text(text = "ā á ǎ à ē é ě è ī í ǐ ì", style = styles.pinyinLarge, maxLines = 1)
        Text(text = "ō ó ǒ ò ū ú ǔ ù ǖ ǘ ǚ ǜ", style = styles.pinyinLarge, maxLines = 1)
        TypeSample("pinyinMedium Lǜ nǚ", styles.pinyinMedium)
        TypeSample("pinyinSmall Lǜ nǚ", styles.pinyinSmall)
        Text(text = "中国", style = styles.hanziDisplay, maxLines = 1)
        Text(text = "中国", style = styles.hanziDisplayCompact, maxLines = 1)
        TypeSample("中国人", styles.hanziLarge)
        TypeSample("中国人", styles.hanziMedium)
        TypeSample("中国人", styles.hanziSmall)
        TypeSample("中国人", styles.hanziInline)
    }
}

@Composable
fun TypographyCatalog(modifier: Modifier = Modifier) {
    val type = MaterialTheme.typography
    val styles = listOf(
        "headlineLarge" to type.headlineLarge,
        "headlineMedium" to type.headlineMedium,
        "headlineSmall" to type.headlineSmall,
        "titleLarge" to type.titleLarge,
        "titleMedium" to type.titleMedium,
        "titleSmall" to type.titleSmall,
        "bodyLarge" to type.bodyLarge,
        "bodyMedium" to type.bodyMedium,
        "bodySmall" to type.bodySmall,
        "labelLarge" to type.labelLarge,
        "labelMedium" to type.labelMedium,
        "labelSmall" to type.labelSmall,
    )
    CatalogPage(title = "Typography", modifier = modifier) {
        styles.forEach { (name, style) -> TypeSample(name, style) }
    }
}

@Composable
fun SpacingAndComponentCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Spacing and components", modifier = modifier) {
        Spacing.scale.forEach { (name, value) -> SpacingSample(name, value) }
        PrimaryButton(text = "PrimaryButton", onClick = {})
        PrimaryButton(text = "PrimaryButton disabled", onClick = {}, enabled = false)
    }
}

@Composable
fun BrandCatalog(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    CatalogPage(title = "Brand", modifier = modifier) {
        BrandLogo()
        Text(
            text = stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        ProgressBar(progress = { CATALOG_PROGRESS })
        ProgressBar(progress = { CATALOG_PROGRESS }, color = colors.error, trackColor = colors.errorContainer)
        PrimaryButton(text = "PrimaryButton", onClick = {}, icon = painterResource(R.drawable.brand_mark))
    }
}

private const val CATALOG_PROGRESS = 0.68f

/** Test tag of the column that holds the title and the rows of a catalog page. */
internal const val CATALOG_CONTENT_TAG = "catalog_content"

/**
 * The content is measured without a height limit, so a page taller than the frame overflows past its bottom edge
 * instead of squeezing its last rows, and a test that checks the page fits the frame sees it.
 */
@Composable
internal fun CatalogPage(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .wrapContentHeight(align = Alignment.Top, unbounded = true)
                .testTag(CATALOG_CONTENT_TAG)
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            content()
        }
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

@Composable
private fun TypeSample(name: String, style: TextStyle) {
    Text(text = "$name ${style.fontSize.value.toInt()}/${style.lineHeight.value.toInt()}", style = style, maxLines = 1)
}

@Composable
private fun SpacingSample(name: String, value: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(modifier = Modifier.width(value).height(Spacing.md).background(MaterialTheme.colorScheme.primary))
        Text(text = "$name ${value.value.toInt()} dp", style = MaterialTheme.typography.bodyMedium)
    }
}
