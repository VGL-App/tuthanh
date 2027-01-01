package com.vglstudio.tuthanh.core.designsystem.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Spacing scale of the design (ADR-0008). Features use these values instead of raw dp literals. */
object Spacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val smd: Dp = 12.dp
    val md: Dp = 16.dp
    val mdl: Dp = 20.dp
    val lg: Dp = 24.dp
    val xl: Dp = 32.dp
    val xxl: Dp = 48.dp

    /** Every step of the scale with its name, for the catalog and docs/design-system/tokens.json (ADR-0020). */
    val scale: List<Pair<String, Dp>> = listOf(
        "xxs" to xxs,
        "xs" to xs,
        "sm" to sm,
        "smd" to smd,
        "md" to md,
        "mdl" to mdl,
        "lg" to lg,
        "xl" to xl,
        "xxl" to xxl,
    )
}
