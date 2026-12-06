package com.jp.biblioteca_mvp_android.di

import android.content.Context
import com.jp.biblioteca_mvp_android.data.hardware.BiometricAuthManager
import com.jp.biblioteca_mvp_android.data.hardware.LocationManager
import com.jp.biblioteca_mvp_android.data.hardware.ScannerManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HardwareModule {
    @Provides
    @Singleton
    fun provideLocationManager(@ApplicationContext context: Context): LocationManager =
        LocationManager(context)

    @Provides
    @Singleton
    fun provideBiometricAuthManager(@ApplicationContext context: Context): BiometricAuthManager =
        BiometricAuthManager(context)

    @Provides
    @Singleton
    fun provideScannerManager(): ScannerManager = ScannerManager()
}
