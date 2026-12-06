package com.jp.biblioteca_mvp_android.di

import com.jp.biblioteca_mvp_android.data.local.SessionDataStore
import com.jp.biblioteca_mvp_android.data.repository.AuthRepositoryImpl
import com.jp.biblioteca_mvp_android.data.repository.BookRepositoryImpl
import com.jp.biblioteca_mvp_android.data.repository.LoanRepositoryImpl
import com.jp.biblioteca_mvp_android.domain.repository.AuthRepository
import com.jp.biblioteca_mvp_android.domain.repository.BookRepository
import com.jp.biblioteca_mvp_android.domain.repository.LoanRepository
import com.jp.biblioteca_mvp_android.domain.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository

    @Binds
    @Singleton
    abstract fun bindLoanRepository(impl: LoanRepositoryImpl): LoanRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionDataStore): SessionRepository
}
