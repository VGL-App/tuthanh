package com.vglstudio.tuthanh.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colors of "Bốn thanh" that have no Material 3 role (ADR-0008). Read them with `AppTheme.colors`.
 *
 * Tones 1 to 4 are the four tones of Mandarin and tone 5 is the neutral tone. Each has four colors: `toneN` for
 * pinyin text, `toneNLine` for the pitch line, `toneNContainer` for a filled marker with [onToneContainer] on it,
 * and `toneNOnFocus` for pinyin on [focus]. Color never stands alone: a tone also shows its line or its mark.
 */
@Immutable
data class AppColors(
    /** Correct answers and finished work. */
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    /** Strong ground of the one thing to do next, such as the current lesson. */
    val focus: Color,
    val onFocus: Color,
    val onFocusVariant: Color,
    /** Button on [focus]. */
    val focusAction: Color,
    val onFocusAction: Color,
    val tone1: Color,
    val tone2: Color,
    val tone3: Color,
    val tone4: Color,
    val tone5: Color,
    val tone1Line: Color,
    val tone2Line: Color,
    val tone3Line: Color,
    val tone4Line: Color,
    val tone5Line: Color,
    val tone1Container: Color,
    val tone2Container: Color,
    val tone3Container: Color,
    val tone4Container: Color,
    val tone5Container: Color,
    val onToneContainer: Color,
    val tone1OnFocus: Color,
    val tone2OnFocus: Color,
    val tone3OnFocus: Color,
    val tone4OnFocus: Color,
    val tone5OnFocus: Color,
)

internal val LightAppColors = AppColors(
    success = Color(0xFF1B7438),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFDDF5E1),
    onSuccessContainer = Color(0xFF0B4F22),
    focus = Color(0xFF2338DB),
    onFocus = Color(0xFFFFFFFF),
    onFocusVariant = Color(0xFFDCE1FF),
    focusAction = Color(0xFFFFFFFF),
    onFocusAction = Color(0xFF1B2CB8),
    tone1 = Color(0xFF006A88),
    tone2 = Color(0xFF8C5000),
    tone3 = Color(0xFF5F3FD3),
    tone4 = Color(0xFFB0107A),
    tone5 = Color(0xFF505672),
    tone1Line = Color(0xFF0089B5),
    tone2Line = Color(0xFFC26F00),
    tone3Line = Color(0xFF7F57F5),
    tone4Line = Color(0xFFD9308F),
    tone5Line = Color(0xFF747A96),
    tone1Container = Color(0xFF4FC9F2),
    tone2Container = Color(0xFFFFB52E),
    tone3Container = Color(0xFFAC92FF),
    tone4Container = Color(0xFFFF8ACB),
    tone5Container = Color(0xFFC3C9DC),
    onToneContainer = Color(0xFF12152B),
    tone1OnFocus = Color(0xFF8BE4FF),
    tone2OnFocus = Color(0xFFFFD27A),
    tone3OnFocus = Color(0xFFD9CEFF),
    tone4OnFocus = Color(0xFFFFC6E6),
    tone5OnFocus = Color(0xFFDCE1FF),
)

internal val DarkAppColors = AppColors(
    success = Color(0xFF86DB9B),
    onSuccess = Color(0xFF06391A),
    successContainer = Color(0xFF173F26),
    onSuccessContainer = Color(0xFFC9F5D2),
    focus = Color(0xFF2F43E0),
    onFocus = Color(0xFFFFFFFF),
    onFocusVariant = Color(0xFFE0E4FF),
    focusAction = Color(0xFFFFFFFF),
    onFocusAction = Color(0xFF1B2CB8),
    tone1 = Color(0xFF6AD3F5),
    tone2 = Color(0xFFFFC04D),
    tone3 = Color(0xFFB9ABFF),
    tone4 = Color(0xFFFF94D0),
    tone5 = Color(0xFFB1B7D0),
    tone1Line = Color(0xFF25B5E5),
    tone2Line = Color(0xFFF5A81C),
    tone3Line = Color(0xFF9D80FF),
    tone4Line = Color(0xFFF062B0),
    tone5Line = Color(0xFF8188A6),
    tone1Container = Color(0xFF4FC9F2),
    tone2Container = Color(0xFFFFB52E),
    tone3Container = Color(0xFFAC92FF),
    tone4Container = Color(0xFFFF8ACB),
    tone5Container = Color(0xFFC3C9DC),
    onToneContainer = Color(0xFF12152B),
    tone1OnFocus = Color(0xFF8BE4FF),
    tone2OnFocus = Color(0xFFFFD27A),
    tone3OnFocus = Color(0xFFD9CEFF),
    tone4OnFocus = Color(0xFFFFC6E6),
    tone5OnFocus = Color(0xFFE0E4FF),
)

internal val LocalAppColors = staticCompositionLocalOf { LightAppColors }
