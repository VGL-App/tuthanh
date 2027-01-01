package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.theme.AppColors
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.AppTypography
import com.vglstudio.tuthanh.core.designsystem.theme.DarkAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.DarkColors
import com.vglstudio.tuthanh.core.designsystem.theme.LightAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.LightColors
import com.vglstudio.tuthanh.core.designsystem.theme.OnestFamily
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The theme has exactly the colours, text styles, spacing, radii, strokes and sizes of the "Bốn thanh" design
 * (ADR-0008). `brand-tokens.json` in the test resources is a copy of the token file of the design; when the design
 * changes, copy the new file first, then change the theme.
 */
@RunWith(AndroidJUnit4::class)
class BrandTokensTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val design = JSONObject(
        checkNotNull(javaClass.classLoader).getResource("brand-tokens.json")!!.readText(),
    )

    @Test
    fun materialRoles_matchTheDesign() {
        assertEquals(designColors("color", "light"), colorRoles(LightColors).plus("scrim" to LightColors.scrim).toMap())
        assertEquals(designColors("color", "dark"), colorRoles(DarkColors).plus("scrim" to DarkColors.scrim).toMap())
    }

    @Test
    fun appColors_matchTheDesign() {
        assertEquals(designColors("extendedColor", "light"), appColorRoles(LightAppColors).toMap())
        assertEquals(designColors("extendedColor", "dark"), appColorRoles(DarkAppColors).toMap())
    }

    @Test
    fun textStyles_matchTheDesign() {
        assertStyles("typography", typographyStyles(AppTypography))
        assertStyles("typographyPinyin", pinyinStyles(AppTextStyles))
        assertStyles("typographyHanzi", hanziStyles(AppTextStyles))
        (typographyStyles(AppTypography) + pinyinStyles(AppTextStyles)).forEach { (name, style) ->
            assertEquals(name, OnestFamily, style.fontFamily)
        }
    }

    @Test
    fun spacing_matchesTheDesign() = assertDimens("spacingDp", 9, Spacing.scale)

    @Test
    fun radius_matchesTheDesign() = assertDimens("radiusDp", 5, Radius.all)

    @Test
    fun stroke_matchesTheDesign() = assertDimens("strokeDp", 3, StrokeWidth.all)

    @Test
    fun size_matchesTheDesign() = assertDimens("sizeDp", 38, Sizes.all, skipped = DEVICE_FRAME_SIZES)

    @Test
    fun appTheme_givesTheAppColorsOfTheLightTheme() = assertEquals(LightAppColors, colorsIn(darkTheme = false))

    @Test
    fun appTheme_givesTheAppColorsOfTheDarkTheme() = assertEquals(DarkAppColors, colorsIn(darkTheme = true))

    /** WCAG AA for text: 4.5 to 1. */
    @Test
    fun textColors_areReadable() {
        listOf(LightColors to LightAppColors, DarkColors to DarkAppColors).forEach { (scheme, app) ->
            val onSurfaces = listOf(scheme.background, scheme.surface).flatMap { ground ->
                listOf(
                    scheme.onSurface,
                    scheme.onSurfaceVariant,
                    scheme.primary,
                    scheme.error,
                    app.success,
                    app.tone1,
                    app.tone2,
                    app.tone3,
                    app.tone4,
                    app.tone5,
                ).map { it to ground }
            }
            val onContainers = listOf(
                scheme.onPrimary to scheme.primary,
                scheme.onPrimaryContainer to scheme.primaryContainer,
                scheme.onSecondary to scheme.secondary,
                scheme.onSecondaryContainer to scheme.secondaryContainer,
                scheme.onTertiary to scheme.tertiary,
                scheme.onTertiaryContainer to scheme.tertiaryContainer,
                scheme.onError to scheme.error,
                scheme.onErrorContainer to scheme.errorContainer,
                scheme.onSurfaceVariant to scheme.surfaceVariant,
                scheme.inverseOnSurface to scheme.inverseSurface,
                app.onSuccess to app.success,
                app.onSuccessContainer to app.successContainer,
                app.onFocus to app.focus,
                app.onFocusVariant to app.focus,
                app.onFocusAction to app.focusAction,
                app.tone1OnFocus to app.focus,
                app.tone2OnFocus to app.focus,
                app.tone3OnFocus to app.focus,
                app.tone4OnFocus to app.focus,
                app.tone5OnFocus to app.focus,
                app.onToneContainer to app.tone1Container,
                app.onToneContainer to app.tone2Container,
                app.onToneContainer to app.tone3Container,
                app.onToneContainer to app.tone4Container,
                app.onToneContainer to app.tone5Container,
            )
            (onSurfaces + onContainers).forEach { (text, ground) ->
                val ratio = contrast(text, ground)
                assertTrue("$text on $ground has contrast $ratio", ratio >= 4.5f)
            }
        }
    }

    private fun assertDimens(
        section: String,
        count: Int,
        values: List<Pair<String, Dp>>,
        skipped: Set<String> = emptySet(),
    ) {
        val tokens = design.getJSONObject(section)
        assertTrue("$section has every skipped name", skipped.all { tokens.has(it) })
        val expected = (tokens.keys().asSequence().toSet() - skipped).associateWith { tokens.getInt(it).dp }
        assertEquals("$section names", expected.keys.sorted(), values.map { it.first }.sorted())
        assertEquals("$section count", count, values.size)
        assertEquals("$section values", expected, values.toMap())
    }

    private fun assertStyles(section: String, styles: List<Pair<String, TextStyle>>) {
        val expected = design.getJSONObject(section)
        assertEquals(section, expected.keys().asSequence().toSet(), styles.map { it.first }.toSet())
        styles.forEach { (name, style) ->
            val token = expected.getJSONObject(name)
            assertEquals("$name size", token.getInt("fontSizeSp").sp, style.fontSize)
            assertEquals("$name line height", token.getInt("lineHeightSp").sp, style.lineHeight)
            assertEquals("$name weight", token.getInt("fontWeight"), style.fontWeight?.weight)
            assertEquals("$name letter spacing", token.getInt("letterSpacingSp").sp, style.letterSpacing)
        }
    }

    private fun designColors(section: String, theme: String): Map<String, Color> {
        val roles = design.getJSONObject(section).getJSONObject(theme)
        return roles.keys().asSequence().associateWith { parse(roles.getString(it)) }
    }

    /** `#RRGGBB` or `#RRGGBBAA`, as in the design; `android.graphics.Color` would read the second as `#AARRGGBB`. */
    private fun parse(hex: String): Color {
        val digits = hex.removePrefix("#").padEnd(8, 'F')
        return Color((digits.takeLast(2) + digits.take(6)).toLong(16))
    }

    private fun contrast(text: Color, ground: Color): Float {
        val a = text.compositeOver(ground).luminance() + 0.05f
        val b = ground.luminance() + 0.05f
        return maxOf(a, b) / minOf(a, b)
    }

    private fun colorsIn(darkTheme: Boolean): AppColors {
        var captured: AppColors? = null
        composeRule.setContent { AppTheme(darkTheme = darkTheme) { captured = AppTheme.colors } }
        composeRule.waitForIdle()
        return checkNotNull(captured)
    }

    private companion object {
        /** Sizes of the phone drawn around each screen of the design, not of the app. */
        val DEVICE_FRAME_SIZES = setOf(
            "frameWidth",
            "frameHeight",
            "frameWidthCompact",
            "frameHeightCompact",
            "statusBar",
            "gestureBar",
            "gestureWidth",
            "gestureInset",
            "batteryWidth",
            "batteryHeight",
        )
    }
}
