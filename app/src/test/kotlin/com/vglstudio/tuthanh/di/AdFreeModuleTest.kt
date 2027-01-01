package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.ads.AdFreeStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** The binding of the ad-free signal (KB-30 of the ads spec): the app shows no ads at all (ADR-1006). */
class AdFreeModuleTest {
    @Test
    fun always_adFree() {
        assertTrue(AdFreeModule.adFreeStatus().adFree.value)
        assertSame(AdFreeModule.adFreeStatus(), AdFreeModule.adFreeStatus())
        // Control: the default of :core:ads is not ad-free.
        assertFalse(AdFreeStatus.NONE.adFree.value)
    }
}
