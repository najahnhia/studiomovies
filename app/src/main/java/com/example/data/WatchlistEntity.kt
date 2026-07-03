package com.example.data

import androidx.room.Entity

@Entity(tableName = "watchlist", primaryKeys = ["id", "userId"])
data class WatchlistEntity(
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val rating: Float,
    val duration: String,
    val year: Int,
    val genres: String, // Comma-separated list of genres
    val imageUrl: String,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun toMovie(): Movie {
        return Movie(
            id = id,
            title = title,
            description = description,
            rating = rating,
            duration = duration,
            year = year,
            genre = genres.split(",").map { it.trim() }.filter { it.isNotEmpty() },
            category = "Watchlist",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", // Default trailer
            imageUrl = imageUrl
        )
    }

    companion object {
        fun fromMovie(movie: Movie, userId: String): WatchlistEntity {
            return WatchlistEntity(
                id = movie.id,
                userId = userId,
                title = movie.title,
                description = movie.description,
                rating = movie.rating,
                duration = movie.duration,
                year = movie.year,
                genres = movie.genre.joinToString(","),
                imageUrl = movie.imageUrl
            )
        }
    }
}
