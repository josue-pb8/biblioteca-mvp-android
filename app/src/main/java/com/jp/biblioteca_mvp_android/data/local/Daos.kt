package com.jp.biblioteca_mvp_android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query(
        """
        SELECT * FROM books
        WHERE :query = ''
            OR title LIKE '%' || :query || '%'
            OR author LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
            OR isbn LIKE '%' || :query || '%'
        ORDER BY title
        """,
    )
    fun observeBooks(query: String): Flow<List<BookEntity>>

    @Query(
        """
        SELECT * FROM books
        WHERE id = :id
        LIMIT 1
        """,
    )
    suspend fun getBook(id: String): BookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<BookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BookEntity)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM books")
    suspend fun clear()
}

@Dao
interface LoanDao {
    @Query("SELECT * FROM loans ORDER BY dueDate ASC")
    fun observeLoans(): Flow<List<LoanEntity>>

    @Query("SELECT * FROM loans WHERE id = :id LIMIT 1")
    suspend fun getLoan(id: String): LoanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LoanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LoanEntity>)

    @Query("SELECT COUNT(*) FROM loans")
    suspend fun count(): Int

    @Query("DELETE FROM loans")
    suspend fun clear()
}

@Dao
interface ReservationDao {
    @Query("SELECT * FROM reservations ORDER BY createdAt DESC")
    fun observeReservations(): Flow<List<ReservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ReservationEntity>)

    @Query("SELECT COUNT(*) FROM reservations")
    suspend fun count(): Int

    @Query("DELETE FROM reservations")
    suspend fun clear()
}
