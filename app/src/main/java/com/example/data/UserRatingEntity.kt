package com.example.data

import androidx.room.Entity

@Entity(tableName = "user_ratings", primaryKeys = ["id", "userId"])
data class UserRatingEntity(
    val id: String, // Movie ID
    val userId: String, // Associated User Email/Id
    val rating: Int, // 1 to 5 stars
    val ratedAt: Long = System.currentTimeMillis()
)
