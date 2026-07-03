package com.example.data

data class Movie(
    val id: String,
    val title: String,
    val description: String,
    val rating: Float, // e.g. 4.8
    val duration: String, // e.g. "1h 45m"
    val year: Int, // e.g. 2024
    val genre: List<String>,
    val category: String, // e.g. "Trending", "Popular Anime", "Classic", "Hollywood"
    val videoUrl: String, // Mock or real trailer stream url
    val imageUrl: String, // Coil URL
    val localDrawableName: String? = null // Optional fallback
)

object MovieData {
    val featuredMovie = Movie(
        id = "featured_1",
        title = "The Cosmic Guardian",
        description = "In a futuristic galaxy, a young animator accidentally brings her creation to life, initiating a light-speed quest to save her floating island from an space anomaly.",
        rating = 4.9f,
        duration = "2h 10m",
        year = 2025,
        genre = listOf("Sci-Fi", "Adventure", "Fantasy"),
        category = "Trending Now",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        imageUrl = "hero_banner", // We can use our generated hero banner!
        localDrawableName = "hero_banner_1782562121196"
    )

    val animeMovies = listOf(
        Movie(
            id = "anime_1",
            title = "Whisper of the Wind",
            description = "A wholesome, visually breathtaking story of a girl who discovers a hidden wind-spirit living in her grandmother's clock shop in rural Kyoto.",
            rating = 4.8f,
            duration = "1h 52m",
            year = 2024,
            genre = listOf("Slice of Life", "Fantasy", "Drama"),
            category = "Popular Anime",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            imageUrl = "https://picsum.photos/seed/whisper/300/450"
        ),
        Movie(
            id = "anime_2",
            title = "Neon City 2099",
            description = "A high-octane cyberpunk masterpiece following a hacker cyborg fighting corporate overload through underground holo-kart racing in Neo Tokyo.",
            rating = 4.7f,
            duration = "1h 40m",
            year = 2025,
            genre = listOf("Action", "Cyberpunk", "Sci-Fi"),
            category = "Popular Anime",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            imageUrl = "https://picsum.photos/seed/cyberpunk/300/450"
        ),
        Movie(
            id = "anime_3",
            title = "Island of Dragons",
            description = "A young dragon-rider must find the legendary Sun Stone to heal her wounded companion before the seasonal storm swallows their oceanic home.",
            rating = 4.6f,
            duration = "2h 05m",
            year = 2023,
            genre = listOf("Fantasy", "Action", "Adventure"),
            category = "Popular Anime",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            imageUrl = "https://picsum.photos/seed/dragons/300/450"
        )
    )

    val hollywoodAnimation = listOf(
        Movie(
            id = "hw_1",
            title = "Toy Box Rumble",
            description = "When a brand-new electronic toy claims leadership in the nursery, the classic wooden toys plan an elaborate, humorous jailbreak to escape.",
            rating = 4.5f,
            duration = "1h 36m",
            year = 2024,
            genre = listOf("Comedy", "Family", "Adventure"),
            category = "Hollywood Hits",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            imageUrl = "https://picsum.photos/seed/toybox/300/450"
        ),
        Movie(
            id = "hw_2",
            title = "The Forest Whisperer",
            description = "An adorable young bear cub sets out on a courageous journey to return a lost human baby to the village, guided by a sarcastic squirrel.",
            rating = 4.8f,
            duration = "1h 42m",
            year = 2025,
            genre = listOf("Family", "Heartwarming", "Comedy"),
            category = "Hollywood Hits",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
            imageUrl = "https://picsum.photos/seed/bear/300/450"
        ),
        Movie(
            id = "hw_3",
            title = "Deep Blue Odyssey",
            description = "An adventurous dolphin and a cautious jellyfish dive into the absolute deepest trench of the ocean to discover an ancient glowing reef.",
            rating = 4.4f,
            duration = "1h 28m",
            year = 2023,
            genre = listOf("Musical", "Family", "Adventure"),
            category = "Hollywood Hits",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
            imageUrl = "https://picsum.photos/seed/ocean/300/450"
        )
    )

    val classicCartoons = listOf(
        Movie(
            id = "classic_1",
            title = "Retro Toon Chase",
            description = "A hilarious tribute to 1930s hand-drawn cartoons, featuring endless slapstick chase sequences between a clever mouse and a clumsy cat.",
            rating = 4.9f,
            duration = "1h 15m",
            year = 1995,
            genre = listOf("Slapstick", "Classic", "Comedy"),
            category = "Classic Cartoons",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            imageUrl = "https://picsum.photos/seed/retro/300/450"
        ),
        Movie(
            id = "classic_2",
            title = "Space Ranger Go!",
            description = "An archival retro-futuristic space odyssey about a clumsy captain charting uncharted planets with his high-tech robot companion.",
            rating = 4.3f,
            duration = "1h 24m",
            year = 1999,
            genre = listOf("Sci-Fi", "Classic", "Comedy"),
            category = "Classic Cartoons",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            imageUrl = "https://picsum.photos/seed/spaceranger/300/450"
        )
    )

    val allMovies = listOf(featuredMovie) + animeMovies + hollywoodAnimation + classicCartoons
}
