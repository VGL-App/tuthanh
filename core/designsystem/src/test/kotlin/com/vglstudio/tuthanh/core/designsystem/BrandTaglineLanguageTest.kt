package com.vglstudio.tuthanh.core.designsystem

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The brand tagline of Tứ Thanh in each language (ADR-0008): `res/values/` is English, `res/values-vi/` is Vietnamese.
 * `fr` stands for any language without its own folder, so it proves `values/` itself is English.
 */
@RunWith(AndroidJUnit4::class)
class BrandTaglineLanguageTest {
    @Test
    @Config(qualifiers = "fr")
    fun otherLocale_isEnglish() {
        assertEquals("Learn Chinese, tone by tone", tagline())
    }

    @Test
    @Config(qualifiers = "vi")
    fun vietnamese_isVietnamese() {
        assertEquals("Học tiếng Trung, rõ từng thanh", tagline())
    }

    private fun tagline(): String =
        ApplicationProvider.getApplicationContext<Context>().getString(R.string.brand_tagline)
}
