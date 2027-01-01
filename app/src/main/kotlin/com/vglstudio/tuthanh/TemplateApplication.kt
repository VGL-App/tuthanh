package com.vglstudio.tuthanh

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Starts no ads SDK and no AppsFlyer: the app shows no ads (ADR-1006, decision 1). */
@HiltAndroidApp
class TemplateApplication : Application()
