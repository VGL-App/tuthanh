package com.vglstudio.tuthanh.core.analytics

import javax.inject.Inject

/**
 * The calls :core:analytics makes to AppsFlyer (ADR-0027). Tests use a fake: they never call the SDK (decision 5).
 */
internal interface AppsFlyerSink {
    fun init(devKey: String)

    fun start()

    fun logEvent(name: String, params: Map<String, Any>?)
}

/** The app has no AppsFlyer SDK (ADR-1006, AppsFlyerSdkUseTest): every call does nothing. */
internal class NoAppsFlyerSink @Inject constructor() : AppsFlyerSink {
    override fun init(devKey: String) = Unit

    override fun start() = Unit

    override fun logEvent(name: String, params: Map<String, Any>?) = Unit
}
