package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String, // Unique identifier / primary key
    val username: String,
    val passwordHash: String, // Simple password storage
    val bio: String = "Animation Lover. Movie Critic.",
    val favoriteGenres: String = "Fantasy, Adventure", // Comma-separated list of genres
    val avatarId: String = "avatar_1" // Cute identifier for avatar choice
)
