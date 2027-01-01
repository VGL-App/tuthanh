package com.vglstudio.tuthanh.core.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Corner radii of the design (ADR-0008). [full] rounds both ends of any component. */
object Radius {
    val xs: Dp = 0.dp
    val sm: Dp = 0.dp
    val md: Dp = 0.dp
    val lg: Dp = 0.dp
    val full: Dp = 0.dp

    /** Every value with its name, for the catalog and docs/design-system/tokens.json (ADR-0020). */
    val all: List<Pair<String, Dp>> = listOf("xs" to xs, "sm" to sm, "md" to md, "lg" to lg, "full" to full)
}

/** Border and line widths of the design (ADR-0008). Not named `Stroke`, which is a class of Compose. */
object StrokeWidth {
    val hair: Dp = 0.dp
    val thin: Dp = 0.dp
    val thick: Dp = 0.dp

    /** Every value with its name, for the catalog and docs/design-system/tokens.json (ADR-0020). */
    val all: List<Pair<String, Dp>> = listOf("hair" to hair, "thin" to thin, "thick" to thick)
}

/** Fixed sizes of components of the design (ADR-0008). Heights of components with text are minimums. */
object Sizes {
    val goal: Dp = 0.dp
    val topBar: Dp = 0.dp
    val navBar: Dp = 0.dp
    val navPillWidth: Dp = 0.dp
    val navPillHeight: Dp = 0.dp
    val touch: Dp = 0.dp
    val button: Dp = 0.dp
    val chip: Dp = 0.dp
    val answer: Dp = 0.dp
    val audio: Dp = 0.dp
    val iconSm: Dp = 0.dp
    val icon: Dp = 0.dp
    val iconLg: Dp = 0.dp
    val iconXl: Dp = 0.dp
    val badge: Dp = 0.dp
    val progress: Dp = 0.dp
    val pathRail: Dp = 0.dp
    val marker: Dp = 0.dp
    val markerWidth: Dp = 0.dp
    val markerGlyph: Dp = 0.dp
    val contourInline: Dp = 0.dp
    val contourLarge: Dp = 0.dp
    val contourDisplay: Dp = 0.dp
    val contourDisplayCompact: Dp = 0.dp
    val syllableLarge: Dp = 0.dp
    val record: Dp = 0.dp
    val recordRing: Dp = 0.dp
    val waveform: Dp = 0.dp
    val waveformBar: Dp = 0.dp
    val blankWidth: Dp = 0.dp
    val chart: Dp = 0.dp
    val pad: Dp = 0.dp
    val flashcard: Dp = 0.dp
    val toggleWidth: Dp = 0.dp
    val toggleHeight: Dp = 0.dp
    val toggleThumb: Dp = 0.dp
    val sheetHandle: Dp = 0.dp
    val keyRow: Dp = 0.dp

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
