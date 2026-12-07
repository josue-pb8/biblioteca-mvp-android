package com.jp.biblioteca_mvp_android.di

import com.jp.biblioteca_mvp_android.data.hardware.BiometricAuthManager
import com.jp.biblioteca_mvp_android.data.hardware.LocationManager
import com.jp.biblioteca_mvp_android.domain.provider.BiometricAuthenticator
import com.jp.biblioteca_mvp_android.domain.provider.LocationProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HardwareModule {
    @Binds
    @Singleton
    abstract fun bindLocationProvider(impl: LocationManager): LocationProvider

    @Binds
    @Singleton
    abstract fun bindBiometricAuthenticator(impl: BiometricAuthManager): BiometricAuthenticator
}
