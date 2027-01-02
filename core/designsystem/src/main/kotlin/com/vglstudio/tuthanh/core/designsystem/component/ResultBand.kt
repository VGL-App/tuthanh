package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The look of a [ResultBand]: [Good] for a pass, in the color of the first tone; [Flat] for a result that is not
 * there yet; [Focus] for news or an offer. The look alone says nothing to a screen reader, so a band cannot be made
 * without a label or a headline that says the result in words.
 */
enum class ResultBandStyle { Good, Flat, Focus }

/**
 * Band over the whole width at the top of a result: the pitch lines of [tones] in equal parts, a [label] with its
 * [labelIcon], a [headline], then [content], all in the color of the band. The label is the heading of the screen.
 */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    label: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    labelIcon: Painter? = null,
    headline: String? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Band(style, modifier, tones, label, labelIcon, headline, content)
}

/** The band without a label: the [headline] is the heading of the screen. */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    headline: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Band(style, modifier, tones, label = null, labelIcon = null, headline, content)
}

@Composable
private fun Band(
    style: ResultBandStyle,
    modifier: Modifier,
    tones: List<Tone>,
    label: String?,
    labelIcon: Painter?,
    headline: String?,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bandColor(style, tones),
        contentColor = bandContentColor(style),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (tones.isNotEmpty()) BandTones(tones, style)
            if (label != null) BandLabel(label, labelIcon)
            if (headline != null) {
                Text(
                    text = hanziInText(headline),
                    modifier = Modifier
                        .exactLineHeight(MaterialTheme.typography.headlineLarge)
                        .then(if (label == null) Modifier.semantics { heading() } else Modifier),
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            ProvideTextStyle(MaterialTheme.typography.bodyLarge) { content() }
        }
    }
}

@Composable
private fun BandTones(tones: List<Tone>, style: ResultBandStyle) {
    Row(
        modifier = Modifier.padding(bottom = Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        tones.forEach { tone ->
            BoxWithConstraints(
                modifier = Modifier.weight(1f).height(Sizes.record),
                contentAlignment = Alignment.Center,
            ) {
                // As wide as its part: a line keeps its shape, it is never stretched to fill the height.
                val height = Sizes.record * (maxWidth / contourWidth(Sizes.record)).coerceAtMost(1f)
                ToneContour(tone = tone, height = height, color = toneLineColor(tone, style))
            }
        }
    }
}

@Composable
private fun BandLabel(label: String, icon: Painter?) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.icon))
        Text(
            text = hanziInText(label),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun bandColor(style: ResultBandStyle, tones: List<Tone>): Color = when (style) {
    ResultBandStyle.Good -> (tones.firstOrNull() ?: Tone.First).containerColor()
    ResultBandStyle.Flat -> MaterialTheme.colorScheme.surfaceVariant
    ResultBandStyle.Focus -> AppTheme.colors.focus
}

@Composable
private fun bandContentColor(style: ResultBandStyle): Color = when (style) {
    ResultBandStyle.Good -> AppTheme.colors.onToneContainer
    ResultBandStyle.Flat -> MaterialTheme.colorScheme.onSurface
    ResultBandStyle.Focus -> AppTheme.colors.onFocus
}

@Composable
private fun toneLineColor(tone: Tone, style: ResultBandStyle): Color = when (style) {
    ResultBandStyle.Good -> AppTheme.colors.onToneContainer
    ResultBandStyle.Flat -> MaterialTheme.colorScheme.outline
    ResultBandStyle.Focus -> tone.textColor(onFocus = true)
}
