package com.vglstudio.tuthanh.core.analytics.di

import com.vglstudio.tuthanh.core.analytics.AdFunnel
import com.vglstudio.tuthanh.core.analytics.AdMetrics
import com.vglstudio.tuthanh.core.analytics.Analytics
import com.vglstudio.tuthanh.core.analytics.AndroidCountrySource
import com.vglstudio.tuthanh.core.analytics.AppsFlyerLibSink
import com.vglstudio.tuthanh.core.analytics.AppsFlyerSink
import com.vglstudio.tuthanh.core.analytics.AppsFlyerStartup
import com.vglstudio.tuthanh.core.analytics.AppsFlyerTracker
import com.vglstudio.tuthanh.core.analytics.CountrySource
import com.vglstudio.tuthanh.core.analytics.FanOutAdMetrics
import com.vglstudio.tuthanh.core.analytics.FirebaseAdMetrics
import com.vglstudio.tuthanh.core.analytics.FirebaseAnalyticsLogger
import com.vglstudio.tuthanh.core.logging.AppLogger
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The analytics of the app; [com.vglstudio.tuthanh.core.analytics.AppsFlyerConfig] comes from :app (ADR-0027). */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AnalyticsModule {
    @Binds
    abstract fun bindAnalytics(impl: FirebaseAnalyticsLogger): Analytics

    @Binds
    abstract fun bindAdFunnel(impl: AppsFlyerTracker): AdFunnel

    @Binds
    abstract fun bindAppsFlyerStartup(impl: AppsFlyerTracker): AppsFlyerStartup

    @Binds
    abstract fun bindAppsFlyerSink(impl: AppsFlyerLibSink): AppsFlyerSink

    @Binds
    abstract fun bindCountrySource(impl: AndroidCountrySource): CountrySource
}

/** Every ad metric goes to Firebase, then to AppsFlyer (section 8.3); a failing one never stops the other. */
@Module
@InstallIn(SingletonComponent::class)
internal object AdMetricsModule {
    @Provides
    fun adMetrics(firebase: FirebaseAdMetrics, appsFlyer: AppsFlyerTracker, logger: AppLogger): AdMetrics =
        FanOutAdMetrics(listOf(firebase, appsFlyer), logger)
}
