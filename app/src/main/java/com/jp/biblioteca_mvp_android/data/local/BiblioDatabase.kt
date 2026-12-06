package com.jp.biblioteca_mvp_android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookEntity::class,
        LoanEntity::class,
        ReservationEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BiblioDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao

    abstract fun loanDao(): LoanDao

    abstract fun reservationDao(): ReservationDao
}
