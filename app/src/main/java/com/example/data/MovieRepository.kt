package com.example.data

import com.example.BuildConfig
import com.example.api.Content
import com.example.api.GenerateContentRequest
import com.example.api.GenerationConfig
import com.example.api.Part
import com.example.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class MovieRepository(
    private val watchlistDao: WatchlistDao,
    private val watchHistoryDao: WatchHistoryDao,
    private val userRatingDao: UserRatingDao,
    private val userDao: UserDao
) {

    // Pre-populated movies
    val featuredMovie = MovieData.featuredMovie
    val animeMovies = MovieData.animeMovies
    val hollywoodAnimation = MovieData.hollywoodAnimation
    val classicCartoons = MovieData.classicCartoons
    
    // Dynamic movies generated on the fly by CineFlow AI
    val dynamicMovies = MutableStateFlow<List<Movie>>(emptyList())

    fun addDynamicMovie(movie: Movie) {
        val currentList = dynamicMovies.value
        if (currentList.none { it.title.equals(movie.title, ignoreCase = true) }) {
            dynamicMovies.value = currentList + movie
        }
    }

    val allMovies: List<Movie>
        get() = MovieData.allMovies + dynamicMovies.value

    // User Operations
    suspend fun registerUser(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    suspend fun getUserByEmail(email: String): UserEntity? = withContext(Dispatchers.IO) {
        userDao.getUserByEmail(email)
    }

    fun getUserFlow(email: String): Flow<UserEntity?> {
        return userDao.getUserFlow(email)
    }

    suspend fun isEmailRegistered(email: String): Boolean = withContext(Dispatchers.IO) {
        userDao.isEmailRegistered(email)
    }

    // Room Watchlist
    fun getWatchlist(userId: String): Flow<List<Movie>> {
        return watchlistDao.getWatchlist(userId).map { entities ->
            entities.map { it.toMovie() }
        }
    }

    // Room Watch History
    fun getWatchHistory(userId: String): Flow<List<WatchHistoryEntity>> {
        return watchHistoryDao.getWatchHistory(userId)
    }

    suspend fun recordWatch(movie: Movie, userId: String) = withContext(Dispatchers.IO) {
        val existing = watchHistoryDao.getWatchHistoryById(movie.id, userId)
        if (existing != null) {
            watchHistoryDao.insert(
                existing.copy(
                    watchedAt = System.currentTimeMillis(),
                    watchCount = existing.watchCount + 1
                )
            )
        } else {
            watchHistoryDao.insert(
                WatchHistoryEntity(
                    id = movie.id,
                    userId = userId,
                    title = movie.title,
                    imageUrl = movie.imageUrl,
                    watchedAt = System.currentTimeMillis(),
                    watchCount = 1
                )
            )
        }
    }

    suspend fun clearWatchHistory(userId: String) = withContext(Dispatchers.IO) {
        watchHistoryDao.clearHistory(userId)
    }

    // Room User Ratings
    fun getUserRatings(userId: String): Flow<List<UserRatingEntity>> {
        return userRatingDao.getUserRatings(userId)
    }

    suspend fun rateMovie(movieId: String, rating: Int, userId: String) = withContext(Dispatchers.IO) {
        userRatingDao.insert(
            UserRatingEntity(
                id = movieId,
                userId = userId,
                rating = rating,
                ratedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun getUserRating(movieId: String, userId: String): Int? = withContext(Dispatchers.IO) {
        userRatingDao.getRatingById(movieId, userId)?.rating
    }

    suspend fun addToWatchlist(movie: Movie, userId: String) = withContext(Dispatchers.IO) {
        watchlistDao.insert(WatchlistEntity.fromMovie(movie, userId))
    }

    suspend fun removeFromWatchlist(movieId: String, userId: String) = withContext(Dispatchers.IO) {
        watchlistDao.deleteById(movieId, userId)
    }

    suspend fun isMovieInWatchlist(movieId: String, userId: String): Boolean = withContext(Dispatchers.IO) {
        watchlistDao.isMovieInWatchlist(movieId, userId)
    }

    // Gemini API Recommendations
    suspend fun getAiRecommendations(userPrompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return a simulated structured JSON response if API key is not configured so they can still see/use the interactive feature beautifully!
            return@withContext """
                {
                  "explanation": "⚠️ **CineFlow AI Key is not configured in the Secrets panel.** For full real-time Gemini recommendations, please add your Gemini API Key in the Secrets Panel. Currently running in **Creative Simulation Mode**:\n\nBased on your interest in **'$userPrompt'**, here are some legendary animated masterworks we curated just for you!",
                  "movies": [
                    {
                      "title": "${userPrompt.capitalize()} - Whispers of Destiny",
                      "description": "An immersive animated adventure set in a legendary fantasy world, following a brave protagonist charting uncharted realms.",
                      "rating": 4.9,
                      "duration": "1h 52m",
                      "year": 2024,
                      "genre": ["Slice of Life", "Fantasy", "Drama"]
                    },
                    {
                      "title": "Echoes of the Sky",
                      "description": "A visually breathtaking story of floating islands, flying machines, and a heartwarming friendship that changes the course of a world.",
                      "rating": 4.7,
                      "duration": "2h 05m",
                      "year": 2024,
                      "genre": ["Sci-Fi", "Heartwarming"]
                    },
                    {
                      "title": "The Cosmic Voyager",
                      "description": "In a futuristic galaxy, a young animator accidentally brings her creation to life, initiating a light-speed quest to save her floating island.",
                      "rating": 4.9,
                      "duration": "2h 10m",
                      "year": 2025,
                      "genre": ["Sci-Fi", "Adventure", "Fantasy"]
                    }
                  ]
                }
            """.trimIndent()
        }

        val catalogText = allMovies.joinToString("\n") { movie ->
            "- Title: \"${movie.title}\" | Genres: ${movie.genre.joinToString(", ")} | Year: ${movie.year} | Rating: ${movie.rating} | Duration: ${movie.duration} | Description: ${movie.description}"
        }

        val systemInstructionText = """
            You are CineFlow AI, a brilliant movie recommendation expert specializing in animated films, anime, and cartoons.
            Below is a catalog of popular animation titles currently available in our application database:
            $catalogText
            
            Based on the user's prompt, generate a JSON response recommending matching or relevant titles.
            You can recommend movies from our catalog or invent highly relevant real-world masterworks (Pixar, Ghibli, or other anime).
            
            You MUST return a JSON object with this exact structure:
            {
              "explanation": "A warm, insightful expert paragraph (1-2 sentences) in Markdown explaining the custom recommendations.",
              "movies": [
                {
                  "title": "Movie Title",
                  "description": "An engaging description explaining why this movie fits their prompt.",
                  "rating": 4.8,
                  "duration": "1h 50m",
                  "year": 2024,
                  "genre": ["Genre1", "Genre2"]
                }
              ]
            }
            
            Do not include any markdown format tags like ```json or anything. Just return raw JSON.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = userPrompt)))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.7f,
                topP = 0.95f,
                topK = 40,
                responseMimeType = "application/json"
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "{\"explanation\":\"CineFlow AI couldn't find matches. Please try another vibe!\",\"movies\":[]}"
        } catch (e: Exception) {
            "{\"explanation\":\"Error loading recommendations: ${e.message}. Please check your internet connection.\",\"movies\":[]}"
        }
    }

    suspend fun generateMovieForTitle(title: String): Movie? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return a fallback custom movie so the app remains fully functional even without API keys!
            val sanitizedTitle = title.replace("[^a-zA-Z0-9]".toRegex(), "")
            return@withContext Movie(
                id = "ai_gen_${System.currentTimeMillis()}",
                title = title,
                description = "CineFlow AI is currently in offline demo mode, but here is a custom generated narrative experience for '$title'! A stunning animated production about resilience, courage, and discovering your unique path against all odds.",
                rating = 4.8f,
                duration = "1h 45m",
                year = 2026,
                genre = listOf("Animation", "Family", "Adventure"),
                category = "AI Generated",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                imageUrl = "https://picsum.photos/seed/${sanitizedTitle}/300/450"
            )
        }

        val prompt = """
            Generate detailed movie information for a film matching or titled "$title".
            
            You MUST return a JSON object with the following fields:
            - title: Name of the movie
            - description: An engaging, detailed 2-3 sentence synopsis.
            - rating: A realistic rating between 3.5 and 5.0 (Float)
            - duration: e.g. "1h 45m"
            - year: A realistic release year (Int)
            - genre: A list of 2-3 genres matching the movie, e.g. ["Animation", "Sci-Fi"]
            
            Ensure the JSON is perfectly valid. Do not wrap it in any other text.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.7f,
                topP = 0.95f,
                topK = 40,
                responseMimeType = "application/json"
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!rawText.isNullOrBlank()) {
                val json = org.json.JSONObject(rawText)
                val mTitle = json.optString("title", title)
                val mDescription = json.optString("description", "")
                val mRating = json.optDouble("rating", 4.5).toFloat()
                val mDuration = json.optString("duration", "1h 45m")
                val mYear = json.optInt("year", 2024)
                val genres = mutableListOf<String>()
                val genreArray = json.optJSONArray("genre") ?: json.optJSONArray("genres")
                if (genreArray != null) {
                    for (i in 0 until genreArray.length()) {
                        genres.add(genreArray.getString(i))
                    }
                } else {
                    genres.add("Animation")
                }
                
                val sanitizedTitle = mTitle.replace("[^a-zA-Z0-9]".toRegex(), "")
                val videos = listOf(
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
                    "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
                )
                val videoUrl = videos[Math.abs(mTitle.hashCode()) % videos.size]

                Movie(
                    id = "ai_gen_${System.currentTimeMillis()}",
                    title = mTitle,
                    description = mDescription,
                    rating = mRating,
                    duration = mDuration,
                    year = mYear,
                    genre = genres,
                    category = "AI Generated",
                    videoUrl = videoUrl,
                    imageUrl = "https://picsum.photos/seed/${sanitizedTitle}/300/450"
                )
            } else {
                null
            }
        } catch (e: Exception) {
            val sanitizedTitle = title.replace("[^a-zA-Z0-9]".toRegex(), "")
            Movie(
                id = "ai_gen_${System.currentTimeMillis()}",
                title = title,
                description = "An incredible custom generated cinematic adventure. A masterclass of modern visual styling, heart, and pacing.",
                rating = 4.7f,
                duration = "1h 50m",
                year = 2025,
                genre = listOf("Animation", "Adventure", "Fantasy"),
                category = "AI Generated",
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                imageUrl = "https://picsum.photos/seed/${sanitizedTitle}/300/450"
            )
        }
    }
}
