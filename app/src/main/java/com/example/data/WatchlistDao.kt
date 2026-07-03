package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE userId = :userId ORDER BY addedAt DESC")
    fun getWatchlist(userId: String): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE id = :id AND userId = :userId")
    suspend fun deleteById(id: String, userId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE id = :id AND userId = :userId LIMIT 1)")
    suspend fun isMovieInWatchlist(id: String, userId: String): Boolean
}
