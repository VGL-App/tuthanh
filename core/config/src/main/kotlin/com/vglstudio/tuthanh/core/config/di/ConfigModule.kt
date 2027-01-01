package com.vglstudio.tuthanh.core.config.di

import com.vglstudio.tuthanh.core.config.DefaultFeatureFlags
import com.vglstudio.tuthanh.core.config.DefaultRemoteSettings
import com.vglstudio.tuthanh.core.config.FeatureFlag
import com.vglstudio.tuthanh.core.config.FeatureFlags
import com.vglstudio.tuthanh.core.config.FirebaseRemoteConfigRefresher
import com.vglstudio.tuthanh.core.config.FirebaseRemoteFlagSource
import com.vglstudio.tuthanh.core.config.LocalRemoteValue
import com.vglstudio.tuthanh.core.config.LocalRemoteValues
import com.vglstudio.tuthanh.core.config.LocallyEnabledFlags
import com.vglstudio.tuthanh.core.config.RemoteConfigRefresher
import com.vglstudio.tuthanh.core.config.RemoteFlagSource
import com.vglstudio.tuthanh.core.config.RemoteSettings
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ConfigModule {
    @Binds
    abstract fun bindFeatureFlags(impl: DefaultFeatureFlags): FeatureFlags

    @Binds
    abstract fun bindRemoteSettings(impl: DefaultRemoteSettings): RemoteSettings

    @Binds
    abstract fun bindRemoteFlagSource(impl: FirebaseRemoteFlagSource): RemoteFlagSource

    @Binds
    abstract fun bindRemoteConfigRefresher(impl: FirebaseRemoteConfigRefresher): RemoteConfigRefresher

    /** Declares the set so it exists (empty) in builds that enable nothing locally, such as production. */
    @Multibinds
    @LocallyEnabledFlags
    abstract fun locallyEnabledFlags(): Set<FeatureFlag>

    /** Declares the set so it exists (empty) in builds that give no key a local value, such as production. */
    @Multibinds
    @LocalRemoteValues
    abstract fun localRemoteValues(): Set<LocalRemoteValue>
}
