package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserRatingDao {
    @Query("SELECT * FROM user_ratings WHERE userId = :userId ORDER BY ratedAt DESC")
    fun getUserRatings(userId: String): Flow<List<UserRatingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: UserRatingEntity)

    @Query("SELECT * FROM user_ratings WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getRatingById(id: String, userId: String): UserRatingEntity?

    @Query("DELETE FROM user_ratings WHERE id = :id AND userId = :userId")
    suspend fun deleteById(id: String, userId: String)
}
