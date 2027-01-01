package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.ads.AdFreeStatus
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The app shows no ads, so it is always ad-free (ADR-1006, decision 1). */
@Module
@InstallIn(SingletonComponent::class)
object AdFreeModule {
    private val alwaysAdFree = object : AdFreeStatus {
        override val adFree: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()
    }

    @Provides
    fun adFreeStatus(): AdFreeStatus = alwaysAdFree
}
