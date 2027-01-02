package com.vglstudio.tuthanh.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp
import com.vglstudio.tuthanh.core.designsystem.R

/**
 * Brand typeface, Onest (SIL OFL 1.1, see third_party/onest). Static fonts cut from the variable font, one per weight
 * of the type scale. It has every Vietnamese letter and every pinyin vowel with a tone mark.
 */
internal val OnestFamily = FontFamily(
    Font(R.font.onest_medium, FontWeight.Medium),
    Font(R.font.onest_semibold, FontWeight.SemiBold),
    Font(R.font.onest_bold, FontWeight.Bold),
    Font(R.font.onest_extrabold, FontWeight.ExtraBold),
)

/** Chinese typeface, Noto Sans SC (SIL OFL 1.1, see third_party/noto-sans-sc), cut by scripts/hanzi-font.py. */
internal val HanziFamily = FontFamily(
    Font(R.font.noto_sans_sc_bold, FontWeight.Bold),
    Font(R.font.noto_sans_sc_black, FontWeight.Black),
)

/** Language of every Chinese text, for the font of the device and for screen readers. */
internal val HanziLocale = LocaleList("zh-Hans")

/** Type scale of the "Bốn thanh" design (ADR-0008); BrandTokensTest checks it against the token file. */
internal val AppTypography: Typography = Typography().run {
    Typography(
        displayLarge = displayLarge.onest(57, 64, FontWeight.ExtraBold),
        displayMedium = displayMedium.onest(45, 52, FontWeight.ExtraBold),
        displaySmall = displaySmall.onest(36, 44, FontWeight.ExtraBold),
        headlineLarge = headlineLarge.onest(32, 40, FontWeight.ExtraBold),
        headlineMedium = headlineMedium.onest(28, 36, FontWeight.ExtraBold),
        headlineSmall = headlineSmall.onest(24, 32, FontWeight.Bold),
        titleLarge = titleLarge.onest(22, 28, FontWeight.Bold),
        titleMedium = titleMedium.onest(18, 24, FontWeight.Bold),
        titleSmall = titleSmall.onest(16, 24, FontWeight.SemiBold),
        bodyLarge = bodyLarge.onest(16, 24, FontWeight.Medium),
        bodyMedium = bodyMedium.onest(14, 20, FontWeight.Medium),
        bodySmall = bodySmall.onest(13, 18, FontWeight.Medium),
        labelLarge = labelLarge.onest(16, 24, FontWeight.Bold),
        labelMedium = labelMedium.onest(13, 16, FontWeight.SemiBold),
        labelSmall = labelSmall.onest(12, 16, FontWeight.SemiBold),
    )
}

/**
 * Text styles without a Material 3 slot: pinyin in the brand typeface, Chinese characters in Noto Sans SC.
 * Read them with `AppTheme.textStyles`.
 */
@Immutable
data class AppTextStyleSet(
    val pinyinLarge: TextStyle,
    val pinyinMedium: TextStyle,
    val pinyinSmall: TextStyle,
    val hanziDisplay: TextStyle,
    /** [hanziDisplay] on a short screen. */
    val hanziDisplayCompact: TextStyle,
    val hanziLarge: TextStyle,
    val hanziMedium: TextStyle,
    val hanziSmall: TextStyle,
    /** Characters inside a line of Latin text. */
    val hanziInline: TextStyle,
)

internal val AppTextStyles: AppTextStyleSet = Typography().bodyLarge.run {
    AppTextStyleSet(
        pinyinLarge = onest(32, 40, FontWeight.Bold),
        pinyinMedium = onest(20, 28, FontWeight.Bold),
        pinyinSmall = onest(14, 20, FontWeight.SemiBold),
        hanziDisplay = hanzi(136, 144, FontWeight.Black),
        hanziDisplayCompact = hanzi(88, 96, FontWeight.Black),
        hanziLarge = hanzi(56, 64, FontWeight.Black),
        hanziMedium = hanzi(28, 36, FontWeight.Bold),
        hanziSmall = hanzi(20, 28, FontWeight.Bold),
        hanziInline = hanzi(16, 20, FontWeight.Bold),
    )
}

private fun TextStyle.onest(size: Int, line: Int, weight: FontWeight): TextStyle = copy(
    fontFamily = OnestFamily,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = 0.sp,
)

// The system draws a character that the bundled font does not have. The locale makes it pick the simplified Chinese form
// of a character that Japanese or traditional Chinese writes differently, whatever the language of the device.
private fun TextStyle.hanzi(size: Int, line: Int, weight: FontWeight): TextStyle = copy(
    fontFamily = HanziFamily,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = 0.sp,
    localeList = HanziLocale,
)
