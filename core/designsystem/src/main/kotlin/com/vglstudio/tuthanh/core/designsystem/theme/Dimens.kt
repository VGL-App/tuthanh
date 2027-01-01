package com.vglstudio.tuthanh.core.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Corner radii of the design (ADR-0008). [full] rounds both ends of any component. */
object Radius {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 16.dp
    val lg: Dp = 24.dp
    val full: Dp = 999.dp

    /** Every value with its name, for the catalog and docs/design-system/tokens.json (ADR-0020). */
    val all: List<Pair<String, Dp>> = listOf("xs" to xs, "sm" to sm, "md" to md, "lg" to lg, "full" to full)
}

/** Border and line widths of the design (ADR-0008). Not named `Stroke`, which is a class of Compose. */
object StrokeWidth {
    val hair: Dp = 1.dp
    val thin: Dp = 2.dp
    val thick: Dp = 4.dp

    /** Every value with its name, for the catalog and docs/design-system/tokens.json (ADR-0020). */
    val all: List<Pair<String, Dp>> = listOf("hair" to hair, "thin" to thin, "thick" to thick)
}

/** Fixed sizes of components of the design (ADR-0008). Heights of components with text are minimums. */
object Sizes {
    val goal: Dp = 136.dp
    val topBar: Dp = 56.dp
    val navBar: Dp = 64.dp
    val navPillWidth: Dp = 60.dp
    val navPillHeight: Dp = 32.dp
    val touch: Dp = 48.dp
    val button: Dp = 52.dp
    val chip: Dp = 36.dp
    val answer: Dp = 56.dp
    val audio: Dp = 56.dp
    val iconSm: Dp = 18.dp
    val icon: Dp = 24.dp
    val iconLg: Dp = 32.dp
    val iconXl: Dp = 48.dp
    val badge: Dp = 28.dp
    val progress: Dp = 8.dp
    val pathRail: Dp = 96.dp
    val marker: Dp = 56.dp
    val markerWidth: Dp = 72.dp
    val markerGlyph: Dp = 36.dp
    val contourInline: Dp = 14.dp
    val contourLarge: Dp = 24.dp
    val contourDisplay: Dp = 52.dp
    val contourDisplayCompact: Dp = 36.dp
    val syllableLarge: Dp = 72.dp
    val record: Dp = 80.dp
    val recordRing: Dp = 112.dp
    val waveform: Dp = 32.dp
    val waveformBar: Dp = 4.dp
    val blankWidth: Dp = 80.dp
    val chart: Dp = 144.dp
    val pad: Dp = 280.dp
    val flashcard: Dp = 320.dp
    val toggleWidth: Dp = 52.dp
    val toggleHeight: Dp = 32.dp
    val toggleThumb: Dp = 24.dp
    val sheetHandle: Dp = 32.dp
    val keyRow: Dp = 52.dp

    /** Every value with its name, for the catalog and docs/design-system/tokens.json (ADR-0020). */
    val all: List<Pair<String, Dp>> = listOf(
        "goal" to goal,
        "topBar" to topBar,
        "navBar" to navBar,
        "navPillWidth" to navPillWidth,
        "navPillHeight" to navPillHeight,
        "touch" to touch,
        "button" to button,
        "chip" to chip,
        "answer" to answer,
        "audio" to audio,
        "iconSm" to iconSm,
        "icon" to icon,
        "iconLg" to iconLg,
        "iconXl" to iconXl,
        "badge" to badge,
        "progress" to progress,
        "pathRail" to pathRail,
        "marker" to marker,
        "markerWidth" to markerWidth,
        "markerGlyph" to markerGlyph,
        "contourInline" to contourInline,
        "contourLarge" to contourLarge,
        "contourDisplay" to contourDisplay,
        "contourDisplayCompact" to contourDisplayCompact,
        "syllableLarge" to syllableLarge,
        "record" to record,
        "recordRing" to recordRing,
        "waveform" to waveform,
        "waveformBar" to waveformBar,
        "blankWidth" to blankWidth,
        "chart" to chart,
        "pad" to pad,
        "flashcard" to flashcard,
        "toggleWidth" to toggleWidth,
        "toggleHeight" to toggleHeight,
        "toggleThumb" to toggleThumb,
        "sheetHandle" to sheetHandle,
        "keyRow" to keyRow,
    )
}
