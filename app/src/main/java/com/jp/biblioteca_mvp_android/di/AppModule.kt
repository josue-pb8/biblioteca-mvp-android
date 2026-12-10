package com.jp.biblioteca_mvp_android.di

import android.content.Context
import androidx.room.Room
import com.jp.biblioteca_mvp_android.BuildConfig
import com.jp.biblioteca_mvp_android.data.local.BiblioDatabase
import com.jp.biblioteca_mvp_android.data.local.BookDao
import com.jp.biblioteca_mvp_android.data.local.LoanDao
import com.jp.biblioteca_mvp_android.data.local.ReservationDao
import com.jp.biblioteca_mvp_android.data.remote.AuthInterceptor
import com.jp.biblioteca_mvp_android.data.remote.BiblioApiService
import com.jp.biblioteca_mvp_android.data.remote.UnauthorizedInterceptor
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BiblioDatabase =
        Room.databaseBuilder(context, BiblioDatabase::class.java, "biblio.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideBookDao(db: BiblioDatabase): BookDao = db.bookDao()

    @Provides
    fun provideLoanDao(db: BiblioDatabase): LoanDao = db.loanDao()

    @Provides
    fun provideReservationDao(db: BiblioDatabase): ReservationDao = db.reservationDao()

    @Provides
    @Singleton
    fun provideAuthInterceptor(sessionRepository: SessionRepository): AuthInterceptor =
        AuthInterceptor(sessionRepository)

    @Provides
    @Singleton
    fun provideUnauthorizedInterceptor(sessionRepository: SessionRepository): UnauthorizedInterceptor =
        UnauthorizedInterceptor(sessionRepository)

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        unauthorizedInterceptor: UnauthorizedInterceptor,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(unauthorizedInterceptor)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BASIC
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                },
            )
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideBiblioApiService(retrofit: Retrofit): BiblioApiService =
        retrofit.create(BiblioApiService::class.java)
}
