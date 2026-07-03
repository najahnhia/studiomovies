package com.example.data

import androidx.room.Entity

@Entity(tableName = "watch_history", primaryKeys = ["id", "userId"])
data class WatchHistoryEntity(
    val id: String, // Movie ID
    val userId: String, // Associated User Email/Id
    val title: String,
    val imageUrl: String,
    val watchedAt: Long = System.currentTimeMillis(),
    val watchCount: Int = 1
)
