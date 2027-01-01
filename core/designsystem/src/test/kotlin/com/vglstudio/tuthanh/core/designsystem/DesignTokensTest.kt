package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.AppColors
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyleSet
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import com.vglstudio.tuthanh.core.designsystem.theme.AppTypography
import com.vglstudio.tuthanh.core.designsystem.theme.DarkAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.DarkColors
import com.vglstudio.tuthanh.core.designsystem.theme.LightAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.LightColors
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth
import java.io.File
import java.lang.reflect.Modifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * docs/design-system/tokens.json lists every value of the design system for designers (ADR-0020).
 * This test fails when the file no longer matches the code. To update the file after an approved change:
 * ./gradlew :core:designsystem:testDebugUnitTest -PdesignTokens.update=true
 */
class DesignTokensTest {
    @Test
    fun tokensFile_matchesTheDesignSystem() {
        val file = File(System.getProperty("designTokens.file") ?: error("designTokens.file is not set"))
        val expected = tokensJson()
        if (System.getProperty("designTokens.update") == "true") file.writeText(expected)
        assertEquals(
            "docs/design-system/tokens.json is out of date. Run with -PdesignTokens.update=true and commit it.",
            expected,
            if (file.exists()) file.readText() else "",
        )
    }

    @Test
    fun colorRoles_listEveryRoleOfColorScheme() {
        // Color is a value class, so its getters return long and carry a mangled suffix, e.g. getPrimary-0d7_KjU.
        val schemeRoles = ColorScheme::class.java.methods
            .filter { method ->
                method.name.startsWith("get") &&
                    method.parameterCount == 0 &&
                    method.returnType == Long::class.javaPrimitiveType
            }
            .map { method ->
                method.name.removePrefix("get").substringBefore('-').replaceFirstChar { it.lowercaseChar() }
            }
            .filter { it != "scrim" }
            .toSet()
        assertEquals(
            "tokens.json must list every color role of ColorScheme except scrim (L-024).",
            schemeRoles.sorted(),
            colorRoles(LightColors).map { it.first }.sorted(),
        )
    }

    @Test
    fun appColorRoles_listEveryFieldOfAppColors() {
        assertEquals(
            "tokens.json must list every color of AppColors: add the new one to appColorRoles.",
            fieldNames(AppColors::class.java),
            appColorRoles(LightAppColors).map { it.first }.sorted(),
        )
    }

    @Test
    fun appTextStyles_listEveryFieldOfAppTextStyleSet() {
        assertEquals(
            "tokens.json must list every style of AppTextStyleSet: add the new one to pinyinStyles or hanziStyles.",
            fieldNames(AppTextStyleSet::class.java),
            (pinyinStyles(AppTextStyles) + hanziStyles(AppTextStyles)).map { it.first }.sorted(),
        )
    }

    /** `#RRGGBBAA`, as in the token file of the design; the other colors of the file are opaque. */
    @Test
    fun scrim_keepsItsOpacity() {
        val json = tokensJson()
        listOf("#12152B99", "#05070FB3").forEach { assertTrue("$it is not in tokens.json", it in json) }
    }

    private fun fieldNames(type: Class<*>): List<String> = type.declaredFields
        .filter { !Modifier.isStatic(it.modifiers) }
        .map { it.name }
        .sorted()
}

internal fun tokensJson(): String = buildString {
    appendLine("{")
    appendLine("  \"fontFamily\": \"Onest\",")
    appendLine("  \"color\": {")
    appendLine("    \"light\": ${colors(LightColors, LightAppColors)},")
    appendLine("    \"dark\": ${colors(DarkColors, DarkAppColors)}")
    appendLine("  },")
    appendStyles("typography", typographyStyles(AppTypography))
    appendStyles("typographyPinyin", pinyinStyles(AppTextStyles))
    appendStyles("typographyHanzi", hanziStyles(AppTextStyles))
    appendLine("  \"spacingDp\": ${dimens(Spacing.scale)},")
    appendLine("  \"radiusDp\": ${dimens(Radius.all)},")
    appendLine("  \"strokeDp\": ${dimens(StrokeWidth.all)},")
    appendLine("  \"sizeDp\": ${dimens(Sizes.all)},")
    // Not in "color": its colors have six digits, and the scrim is not opaque.
    val scrim = "{\"light\": \"${hexWithAlpha(LightColors.scrim)}\", \"dark\": \"${hexWithAlpha(DarkColors.scrim)}\"}"
    appendLine("  \"scrim\": $scrim")
    appendLine("}")
}

private fun dimens(values: List<Pair<String, Dp>>): String =
    values.joinToString(prefix = "{", postfix = "}", separator = ", ") { (name, dp) ->
        "\"$name\": ${dp.value.toInt()}"
    }

private fun StringBuilder.appendStyles(section: String, styles: List<Pair<String, TextStyle>>) {
    appendLine("  \"$section\": {")
    styles.forEachIndexed { index, (name, style) ->
        val comma = if (index < styles.lastIndex) "," else ""
        appendLine("    \"$name\": ${textStyle(style)}$comma")
    }
    appendLine("  },")
}

// Material 3 roles first, then the app colors without a role, in one table: scripts/figma-export.py names a color of a
// design from it.
private fun colors(scheme: ColorScheme, app: AppColors): String = (colorRoles(scheme) + appColorRoles(app))
    .joinToString(prefix = "{", postfix = "}", separator = ", ") { (name, color) -> "\"$name\": \"${hex(color)}\"" }

internal fun colorRoles(scheme: ColorScheme): List<Pair<String, Color>> = listOf(
    "primary" to scheme.primary,
    "onPrimary" to scheme.onPrimary,
    "primaryContainer" to scheme.primaryContainer,
    "onPrimaryContainer" to scheme.onPrimaryContainer,
    "secondary" to scheme.secondary,
    "onSecondary" to scheme.onSecondary,
    "secondaryContainer" to scheme.secondaryContainer,
    "onSecondaryContainer" to scheme.onSecondaryContainer,
    "tertiary" to scheme.tertiary,
    "onTertiary" to scheme.onTertiary,
    "tertiaryContainer" to scheme.tertiaryContainer,
    "onTertiaryContainer" to scheme.onTertiaryContainer,
    "error" to scheme.error,
    "onError" to scheme.onError,
    "errorContainer" to scheme.errorContainer,
    "onErrorContainer" to scheme.onErrorContainer,
    "background" to scheme.background,
    "onBackground" to scheme.onBackground,
    "surface" to scheme.surface,
    "onSurface" to scheme.onSurface,
    "surfaceVariant" to scheme.surfaceVariant,
    "onSurfaceVariant" to scheme.onSurfaceVariant,
    "outline" to scheme.outline,
    "outlineVariant" to scheme.outlineVariant,
    "inversePrimary" to scheme.inversePrimary,
    "inverseSurface" to scheme.inverseSurface,
    "inverseOnSurface" to scheme.inverseOnSurface,
    "surfaceTint" to scheme.surfaceTint,
    "surfaceBright" to scheme.surfaceBright,
    "surfaceDim" to scheme.surfaceDim,
    "surfaceContainerLowest" to scheme.surfaceContainerLowest,
    "surfaceContainerLow" to scheme.surfaceContainerLow,
    "surfaceContainer" to scheme.surfaceContainer,
    "surfaceContainerHigh" to scheme.surfaceContainerHigh,
    "surfaceContainerHighest" to scheme.surfaceContainerHighest,
)

internal fun appColorRoles(app: AppColors): List<Pair<String, Color>> = listOf(
    "success" to app.success,
    "onSuccess" to app.onSuccess,
    "successContainer" to app.successContainer,
    "onSuccessContainer" to app.onSuccessContainer,
    "focus" to app.focus,
    "onFocus" to app.onFocus,
    "onFocusVariant" to app.onFocusVariant,
    "focusAction" to app.focusAction,
    "onFocusAction" to app.onFocusAction,
    "tone1" to app.tone1,
    "tone2" to app.tone2,
    "tone3" to app.tone3,
    "tone4" to app.tone4,
    "tone5" to app.tone5,
    "tone1Line" to app.tone1Line,
    "tone2Line" to app.tone2Line,
    "tone3Line" to app.tone3Line,
    "tone4Line" to app.tone4Line,
    "tone5Line" to app.tone5Line,
    "tone1Container" to app.tone1Container,
    "tone2Container" to app.tone2Container,
    "tone3Container" to app.tone3Container,
    "tone4Container" to app.tone4Container,
    "tone5Container" to app.tone5Container,
    "onToneContainer" to app.onToneContainer,
    "tone1OnFocus" to app.tone1OnFocus,
    "tone2OnFocus" to app.tone2OnFocus,
    "tone3OnFocus" to app.tone3OnFocus,
    "tone4OnFocus" to app.tone4OnFocus,
    "tone5OnFocus" to app.tone5OnFocus,
)

private fun hex(color: Color): String = "#%06X".format(color.toArgb() and 0xFFFFFF)

/** `#RRGGBBAA`, as in the token file of the design. */
private fun hexWithAlpha(color: Color): String = hex(color) + "%02X".format(color.toArgb() ushr 24)

internal fun pinyinStyles(styles: AppTextStyleSet): List<Pair<String, TextStyle>> = listOf(
    "pinyinLarge" to styles.pinyinLarge,
    "pinyinMedium" to styles.pinyinMedium,
    "pinyinSmall" to styles.pinyinSmall,
)

internal fun hanziStyles(styles: AppTextStyleSet): List<Pair<String, TextStyle>> = listOf(
    "hanziDisplay" to styles.hanziDisplay,
    "hanziDisplayCompact" to styles.hanziDisplayCompact,
    "hanziLarge" to styles.hanziLarge,
    "hanziMedium" to styles.hanziMedium,
    "hanziSmall" to styles.hanziSmall,
    "hanziInline" to styles.hanziInline,
)

internal fun typographyStyles(type: Typography): List<Pair<String, TextStyle>> = listOf(
    "displayLarge" to type.displayLarge,
    "displayMedium" to type.displayMedium,
    "displaySmall" to type.displaySmall,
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

private fun textStyle(style: TextStyle): String =
    "{\"fontSizeSp\": ${style.fontSize.value}, \"lineHeightSp\": ${style.lineHeight.value}, " +
        "\"fontWeight\": ${style.fontWeight?.weight}, \"letterSpacingSp\": ${style.letterSpacing.value}}"
