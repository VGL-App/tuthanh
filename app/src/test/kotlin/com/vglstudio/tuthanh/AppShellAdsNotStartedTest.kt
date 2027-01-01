package com.vglstudio.tuthanh

import com.vglstudio.tuthanh.core.ads.StartupAdTurn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The real app shell never starts the ads, so the loading screen gets its answer at once (ADR-1006, decision 1). The
 * activity is created but never made visible: no loading screen is composed and nothing calls the network.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = TemplateApplication::class)
class AppShellAdsNotStartedTest {
    @Test
    fun startupAd_isNullAtOnce() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        var answers = 0
        var turn: StartupAdTurn? = null
        val job = Job()
        try {
            CoroutineScope(Dispatchers.Main.immediate + job).launch {
                turn = activity.ads.awaitStartupAd()
                answers++
            }
            // No clock runs here: an answer that waits for the ads or the consent is not there yet.
            assertEquals(1, answers)
            assertNull(turn)
            assertFalse(activity.ads.canRequestAds.value)
        } finally {
            job.cancel()
        }
    }
}
