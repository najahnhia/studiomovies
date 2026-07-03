package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Movie
import com.example.data.MovieRepository
import com.example.data.UserEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MovieViewModel(private val repository: MovieRepository) : ViewModel() {

    // User session state
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    val activeUserId: String
        get() = _currentUser.value?.email ?: "guest"

    // Lists of preloaded movies
    val featuredMovie = repository.featuredMovie
    val animeMovies = repository.animeMovies
    val hollywoodAnimation = repository.hollywoodAnimation
    val classicCartoons = repository.classicCartoons

    // Search query State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filtered lists based on search
    val searchResults: StateFlow<List<Movie>> = _searchQuery
        .combine(repository.dynamicMovies) { query, dynamicList ->
            val allMoviesList = com.example.data.MovieData.allMovies + dynamicList
            if (query.isBlank()) {
                emptyList()
            } else {
                allMoviesList.filter {
                    it.title.contains(query, ignoreCase = true) ||
                    it.genre.any { g -> g.contains(query, ignoreCase = true) } ||
                    it.description.contains(query, ignoreCase = true)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Watchlist Flow (collected dynamically per user session)
    private val _watchlist = MutableStateFlow<List<Movie>>(emptyList())
    val watchlist: StateFlow<List<Movie>> = _watchlist.asStateFlow()

    // Watch History Flow (collected dynamically per user session)
    private val _watchHistory = MutableStateFlow<List<com.example.data.WatchHistoryEntity>>(emptyList())
    val watchHistory: StateFlow<List<com.example.data.WatchHistoryEntity>> = _watchHistory.asStateFlow()

    // User Ratings Flow (collected dynamically per user session)
    private val _userRatings = MutableStateFlow<List<com.example.data.UserRatingEntity>>(emptyList())
    val userRatings: StateFlow<List<com.example.data.UserRatingEntity>> = _userRatings.asStateFlow()

    private var userCollectionJob: Job? = null

    init {
        observeUserSession()
    }

    private fun observeUserSession() {
        viewModelScope.launch {
            _currentUser.collect { user ->
                // Cancel previous user collection job
                userCollectionJob?.cancel()
                
                val userId = user?.email ?: "guest"
                
                // Start a new job to collect from the repository for this specific userId
                userCollectionJob = viewModelScope.launch {
                    // Collect watchlist
                    launch {
                        repository.getWatchlist(userId).collect { list ->
                            _watchlist.value = list
                        }
                    }
                    // Collect watch history
                    launch {
                        repository.getWatchHistory(userId).collect { list ->
                            _watchHistory.value = list
                        }
                    }
                    // Collect user ratings
                    launch {
                        repository.getUserRatings(userId).collect { list ->
                            _userRatings.value = list
                        }
                    }
                }
            }
        }
    }

    // User Session Operations
    fun login(email: String, passwordHash: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (email.isBlank() || passwordHash.isBlank()) {
                onError("Fields cannot be empty")
                return@launch
            }
            val user = repository.getUserByEmail(email)
            if (user != null && user.passwordHash == passwordHash) {
                _currentUser.value = user
                onSuccess()
            } else {
                onError("Invalid email or password")
            }
        }
    }

    fun register(
        username: String,
        email: String,
        passwordHash: String,
        favoriteGenres: String,
        avatarId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (username.isBlank() || email.isBlank() || passwordHash.isBlank()) {
                onError("Fields cannot be empty")
                return@launch
            }
            if (repository.isEmailRegistered(email)) {
                onError("Email is already registered")
                return@launch
            }
            val newUser = UserEntity(
                email = email,
                username = username,
                passwordHash = passwordHash,
                favoriteGenres = favoriteGenres,
                avatarId = avatarId
            )
            repository.registerUser(newUser)
            _currentUser.value = newUser
            onSuccess()
        }
    }

    fun updateProfile(username: String, bio: String, favoriteGenres: String, avatarId: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(
                username = username,
                bio = bio,
                favoriteGenres = favoriteGenres,
                avatarId = avatarId
            )
            repository.registerUser(updatedUser) // Insert acts as replace/update
            _currentUser.value = updatedUser
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    // Dynamic Personalized Recommendations Engine Flow
    val personalizedRecommendations: StateFlow<List<Movie>> = combine(
        _watchHistory,
        _userRatings,
        _watchlist,
        repository.dynamicMovies,
        _currentUser
    ) { history, ratings, watchlistItems, dynamicList, user ->
        val allCatalog = com.example.data.MovieData.allMovies + dynamicList
        
        // Calculate genre scores based on user interaction history
        val genreScores = mutableMapOf<String, Float>()
        
        // Include user's preferred genres from signup/profile
        user?.favoriteGenres?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.forEach { g ->
            genreScores[g] = (genreScores[g] ?: 0f) + 8.0f // Heavier initial weight for explicitly favorited genres
        }
        
        // 1. Watch History factor: Heavier weight for frequent watches
        history.forEach { histItem ->
            val movie = allCatalog.find { it.id == histItem.id }
            if (movie != null) {
                movie.genre.forEach { g ->
                    genreScores[g] = (genreScores[g] ?: 0f) + (histItem.watchCount * 4.5f)
                }
            }
        }
        
        // 2. Ratings factor: Highly rated genres get a boost, low rating genres get penalized
        ratings.forEach { ratingItem ->
            val movie = allCatalog.find { it.id == ratingItem.id }
            if (movie != null) {
                val weight = when (ratingItem.rating) {
                    5 -> 7.0f
                    4 -> 4.0f
                    3 -> 1.0f
                    2 -> -3.0f
                    1 -> -6.0f
                    else -> 0.0f
                }
                movie.genre.forEach { g ->
                    genreScores[g] = (genreScores[g] ?: 0f) + weight
                }
            }
        }
        
        // 3. Watchlist factor: Saved movies represent active interest
        watchlistItems.forEach { watchItem ->
            watchItem.genre.forEach { g ->
                genreScores[g] = (genreScores[g] ?: 0f) + 3.0f
            }
        }
        
        // Score each movie in the general catalog
        val watchedIds = history.map { it.id }.toSet()
        val ratedIds = ratings.map { it.id }.toSet()
        
        val scoredMovies = allCatalog.map { movie ->
            var score = 0.0f
            
            // Sum of user genre affinity scores
            movie.genre.forEach { g ->
                score += genreScores[g] ?: 0.0f
            }
            
            // Add movie's base rating to maintain quality recommendations
            score += movie.rating * 1.5f
            
            // Apply slight deduction to already watched/fully rated to prioritize new content
            if (watchedIds.contains(movie.id)) {
                score -= 12.0f
            }
            if (ratedIds.contains(movie.id)) {
                score -= 15.0f
            }
            
            // Major penalty for poorly rated movies
            val uRating = ratings.find { it.id == movie.id }?.rating
            if (uRating != null && uRating < 3) {
                score -= 50.0f
            }
            
            Pair(movie, score)
        }
        
        val hasActivity = history.isNotEmpty() || ratings.isNotEmpty() || watchlistItems.isNotEmpty() || (user != null && user.favoriteGenres.isNotBlank())
        if (hasActivity) {
            scoredMovies
                .sortedByDescending { it.second }
                .map { it.first }
                .take(10)
        } else {
            // Fallback: Default onboarding recommendation using general high rating animation titles
            allCatalog
                .sortedByDescending { it.rating }
                .take(6)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Movie for Detail Sheet
    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie: StateFlow<Movie?> = _selectedMovie.asStateFlow()

    // Track if currently selected movie is in watchlist
    private val _isSelectedMovieInWatchlist = MutableStateFlow(false)
    val isSelectedMovieInWatchlist: StateFlow<Boolean> = _isSelectedMovieInWatchlist.asStateFlow()

    // Track user-submitted rating for the selected movie
    private val _selectedMovieRating = MutableStateFlow<Int?>(null)
    val selectedMovieRating: StateFlow<Int?> = _selectedMovieRating.asStateFlow()

    // Immersive active playing movie (Video Player)
    private val _activePlayingMovie = MutableStateFlow<Movie?>(null)
    val activePlayingMovie: StateFlow<Movie?> = _activePlayingMovie.asStateFlow()

    // AI Recommendation states
    private val _aiRecommendationResult = MutableStateFlow<String?>(null)
    val aiRecommendationResult: StateFlow<String?> = _aiRecommendationResult.asStateFlow()

    private val _aiRecommendedMovies = MutableStateFlow<List<Movie>>(emptyList())
    val aiRecommendedMovies: StateFlow<List<Movie>> = _aiRecommendedMovies.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _isGeneratingSearchMovie = MutableStateFlow(false)
    val isGeneratingSearchMovie: StateFlow<Boolean> = _isGeneratingSearchMovie.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectMovie(movie: Movie?) {
        _selectedMovie.value = movie
        if (movie != null) {
            checkWatchlistStatus(movie.id)
            fetchSelectedMovieRating(movie.id)
        } else {
            _isSelectedMovieInWatchlist.value = false
            _selectedMovieRating.value = null
        }
    }

    fun playMovie(movie: Movie?) {
        _activePlayingMovie.value = movie
        if (movie != null) {
            recordWatch(movie)
        }
    }

    private fun fetchSelectedMovieRating(movieId: String) {
        viewModelScope.launch {
            _selectedMovieRating.value = repository.getUserRating(movieId, activeUserId)
        }
    }

    fun rateMovie(movie: Movie, rating: Int) {
        viewModelScope.launch {
            repository.rateMovie(movie.id, rating, activeUserId)
            _selectedMovieRating.value = rating
        }
    }

    fun recordWatch(movie: Movie) {
        viewModelScope.launch {
            repository.recordWatch(movie, activeUserId)
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            repository.clearWatchHistory(activeUserId)
        }
    }

    private fun checkWatchlistStatus(movieId: String) {
        viewModelScope.launch {
            _isSelectedMovieInWatchlist.value = repository.isMovieInWatchlist(movieId, activeUserId)
        }
    }

    fun toggleWatchlist(movie: Movie) {
        viewModelScope.launch {
            val exists = repository.isMovieInWatchlist(movie.id, activeUserId)
            if (exists) {
                repository.removeFromWatchlist(movie.id, activeUserId)
                _isSelectedMovieInWatchlist.value = false
            } else {
                repository.addToWatchlist(movie, activeUserId)
                _isSelectedMovieInWatchlist.value = true
            }
        }
    }

    fun generateMovieForSearch(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            _isGeneratingSearchMovie.value = true
            try {
                val movie = repository.generateMovieForTitle(title)
                if (movie != null) {
                    repository.addDynamicMovie(movie)
                    // Automatically trigger selection to show the detail view
                    selectMovie(movie)
                }
            } catch (e: Exception) {
                // Ignore
            } finally {
                _isGeneratingSearchMovie.value = false
            }
        }
    }

    fun askAiRecommendations(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _aiLoading.value = true
            _aiRecommendationResult.value = null
            _aiRecommendedMovies.value = emptyList()
            try {
                val rawResult = repository.getAiRecommendations(prompt)
                val parsed = parseRecommendationResponse(rawResult)
                _aiRecommendationResult.value = parsed.first
                _aiRecommendedMovies.value = parsed.second
                
                // Add these movies dynamically to the global registered repo list so they can be played & saved!
                parsed.second.forEach { movie ->
                    repository.addDynamicMovie(movie)
                }
            } catch (e: Exception) {
                _aiRecommendationResult.value = "An error occurred. Please try again."
            } finally {
                _aiLoading.value = false
            }
        }
    }

    private fun parseRecommendationResponse(rawResponse: String): Pair<String, List<Movie>> {
        try {
            var cleaned = rawResponse.trim()
            if (cleaned.startsWith("```json")) {
                cleaned = cleaned.substringAfter("```json").substringBeforeLast("```").trim()
            } else if (cleaned.startsWith("```")) {
                cleaned = cleaned.substringAfter("```").substringBeforeLast("```").trim()
            }
            
            val json = org.json.JSONObject(cleaned)
            val explanation = json.optString("explanation", "Here are your custom curated recommendations:")
            val moviesArray = json.optJSONArray("movies")
            val moviesList = mutableListOf<Movie>()
            if (moviesArray != null) {
                for (i in 0 until moviesArray.length()) {
                    val movieJson = moviesArray.getJSONObject(i)
                    val title = movieJson.optString("title", "Unknown Movie")
                    val description = movieJson.optString("description", "")
                    val rating = movieJson.optDouble("rating", 4.5).toFloat()
                    val duration = movieJson.optString("duration", "1h 45m")
                    val year = movieJson.optInt("year", 2024)
                    
                    val genres = mutableListOf<String>()
                    val genreArray = movieJson.optJSONArray("genre") ?: movieJson.optJSONArray("genres")
                    if (genreArray != null) {
                        for (j in 0 until genreArray.length()) {
                            genres.add(genreArray.getString(j))
                        }
                    } else {
                        genres.add("Animation")
                    }
                    
                    val sanitizedTitle = title.replace("[^a-zA-Z0-9]".toRegex(), "")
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
                    val videoUrl = videos[Math.abs(title.hashCode()) % videos.size]

                    val movie = Movie(
                        id = "ai_rec_${System.currentTimeMillis()}_$i",
                        title = title,
                        description = description,
                        rating = rating,
                        duration = duration,
                        year = year,
                        genre = genres,
                        category = "AI Recommendations",
                        videoUrl = videoUrl,
                        imageUrl = "https://picsum.photos/seed/${sanitizedTitle}/300/450"
                    )
                    moviesList.add(movie)
                }
            }
            return Pair(explanation, moviesList)
        } catch (e: Exception) {
            return Pair(rawResponse, emptyList())
        }
    }

    fun clearAiRecommendations() {
        _aiRecommendationResult.value = null
        _aiRecommendedMovies.value = emptyList()
    }
}

// Simple Factory for creating ViewModel with repository
class MovieViewModelFactory(private val repository: MovieRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MovieViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MovieViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
