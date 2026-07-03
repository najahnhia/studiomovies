package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Movie
import com.example.data.MovieData
import com.example.ui.MovieViewModel
import kotlinx.coroutines.delay

enum class PlayerMode {
    Standard,
    Theatre,
    Fullscreen
}

data class PlayerComment(
    val id: String,
    val username: String,
    val text: String,
    val timestamp: String
)

@Composable
fun ImmersivePlayer(
    movie: Movie,
    viewModel: MovieViewModel,
    onClose: () -> Unit
) {
    var playerMode by remember { mutableStateOf(PlayerMode.Standard) }
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.12f) }
    var isMuted by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.8f) }
    var showControls by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(true) }
    
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var selectedQuality by remember { mutableStateOf("Auto (1080p)") }
    var isQualityDropdownOpen by remember { mutableStateOf(false) }
    var isSpeedDropdownOpen by remember { mutableStateOf(false) }
    var theatreDimmerValue by remember { mutableFloatStateOf(0.85f) }
    
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    var newCommentText by remember { mutableStateOf("") }
    
    // List of simulated initial comments
    val comments = remember {
        mutableStateListOf(
            PlayerComment("1", "Anya_F", "The lighting in this specific animation is drop dead gorgeous! 😍", "2m ago"),
            PlayerComment("2", "cyber_ronin", "Insane frames here! The camera panning feels so cinematic.", "5m ago"),
            PlayerComment("3", "pixel_craft", "That ambient background score fits perfectly. Truly outstanding work.", "12m ago"),
            PlayerComment("4", "anime_connoisseur", "Gives me major classic retro anime vibes. Absolute masterpiece!", "20m ago")
        )
    }

    // Auto-hide controls timer in fullscreen/immersive modes
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000)
            showControls = false
        }
    }

    // Simulate initial loading buffering
    LaunchedEffect(movie) {
        isLoading = true
        delay(1000)
        isLoading = false
    }

    // Simulate progress progression when playing, factoring in playback speed
    LaunchedEffect(isPlaying, playbackSpeed) {
        while (isPlaying) {
            delay((1000 / playbackSpeed).toLong())
            if (progress < 1.0f) {
                progress += 0.002f
            } else {
                progress = 0.0f
            }
        }
    }

    val totalDurationSeconds = 6300 // 1h 45m in seconds
    val currentSeconds = (progress * totalDurationSeconds).toInt()
    val formattedCurrent = formatTime(currentSeconds)
    val formattedTotal = formatTime(totalDurationSeconds)

    // Infinite transition for Visualizer
    val infiniteTransition = rememberInfiniteTransition(label = "visualizer")
    val pulseScale1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    )
    val pulseScale2 by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    )
    val pulseScale3 by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse3"
    )
    val pulseScale4 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse4"
    )

    // Master container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
            .testTag("immersive_player_screen")
    ) {
        if (playerMode == PlayerMode.Fullscreen) {
            // Fullscreen View - Edge-to-Edge Player
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showControls = !showControls
                    }
            ) {
                VideoPlayerFrame(
                    movie = movie,
                    isLoading = isLoading,
                    isPlaying = isPlaying,
                    scales = listOf(pulseScale1, pulseScale2, pulseScale3, pulseScale4, pulseScale2, pulseScale1, pulseScale3, pulseScale4),
                    onPlayPause = { isPlaying = !isPlaying }
                )

                // HUD Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = showControls,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    PlayerControlsOverlay(
                        movie = movie,
                        playerMode = playerMode,
                        isPlaying = isPlaying,
                        progress = progress,
                        isMuted = isMuted,
                        volume = volume,
                        playbackSpeed = playbackSpeed,
                        selectedQuality = selectedQuality,
                        isQualityDropdownOpen = isQualityDropdownOpen,
                        isSpeedDropdownOpen = isSpeedDropdownOpen,
                        theatreDimmerValue = theatreDimmerValue,
                        formattedCurrent = formattedCurrent,
                        formattedTotal = formattedTotal,
                        onClose = onClose,
                        onPlayPause = { isPlaying = !isPlaying },
                        onProgressChange = { progress = it },
                        onMuteToggle = { isMuted = !isMuted },
                        onVolumeChange = { volume = it },
                        onRewind = { progress = (progress - 0.05f).coerceAtLeast(0.0f) },
                        onForward = { progress = (progress + 0.05f).coerceAtMost(1.0f) },
                        onModeChange = { playerMode = it },
                        onQualityToggle = { isQualityDropdownOpen = !isQualityDropdownOpen },
                        onSpeedToggle = { isSpeedDropdownOpen = !isSpeedDropdownOpen },
                        onQualitySelect = { selectedQuality = it; isQualityDropdownOpen = false },
                        onSpeedSelect = { playbackSpeed = it; isSpeedDropdownOpen = false },
                        onDimmerChange = { theatreDimmerValue = it }
                    )
                }
            }
        } else {
            // Standard or Theatre Mode Layout (Scrollable container with Player at top/prominent position)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Header Space
                Spacer(modifier = Modifier.height(36.dp))

                // The Video Player Container (Dynamic styling based on standard vs theatre)
                val playerAspectRatio = if (playerMode == PlayerMode.Theatre) 21f/9f else 16f/9f
                val playerPadding = if (playerMode == PlayerMode.Theatre) 0.dp else 16.dp
                val playerCornerRadius = if (playerMode == PlayerMode.Theatre) 0.dp else 16.dp

                // If Theatre mode is enabled, draw a glowing ambient background behind the player
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (playerMode == PlayerMode.Theatre) {
                                Modifier.background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                            Color(0xFF070707)
                                        )
                                    )
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = playerPadding)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(playerAspectRatio)
                            .shadow(
                                elevation = if (playerMode == PlayerMode.Theatre) 24.dp else 8.dp,
                                shape = RoundedCornerShape(playerCornerRadius),
                                ambientColor = MaterialTheme.colorScheme.primary,
                                spotColor = MaterialTheme.colorScheme.primary
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                showControls = !showControls
                            },
                        shape = RoundedCornerShape(playerCornerRadius),
                        colors = CardDefaults.cardColors(containerColor = Color.Black)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            VideoPlayerFrame(
                                movie = movie,
                                isLoading = isLoading,
                                isPlaying = isPlaying,
                                scales = listOf(pulseScale1, pulseScale2, pulseScale3, pulseScale4, pulseScale2, pulseScale1, pulseScale3, pulseScale4),
                                onPlayPause = { isPlaying = !isPlaying }
                            )

                            // Controls HUD
                            androidx.compose.animation.AnimatedVisibility(
                                visible = showControls,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                PlayerControlsOverlay(
                                    movie = movie,
                                    playerMode = playerMode,
                                    isPlaying = isPlaying,
                                    progress = progress,
                                    isMuted = isMuted,
                                    volume = volume,
                                    playbackSpeed = playbackSpeed,
                                    selectedQuality = selectedQuality,
                                    isQualityDropdownOpen = isQualityDropdownOpen,
                                    isSpeedDropdownOpen = isSpeedDropdownOpen,
                                    theatreDimmerValue = theatreDimmerValue,
                                    formattedCurrent = formattedCurrent,
                                    formattedTotal = formattedTotal,
                                    onClose = onClose,
                                    onPlayPause = { isPlaying = !isPlaying },
                                    onProgressChange = { progress = it },
                                    onMuteToggle = { isMuted = !isMuted },
                                    onVolumeChange = { volume = it },
                                    onRewind = { progress = (progress - 0.05f).coerceAtLeast(0.0f) },
                                    onForward = { progress = (progress + 0.05f).coerceAtMost(1.0f) },
                                    onModeChange = { playerMode = it },
                                    onQualityToggle = { isQualityDropdownOpen = !isQualityDropdownOpen },
                                    onSpeedToggle = { isSpeedDropdownOpen = !isSpeedDropdownOpen },
                                    onQualitySelect = { selectedQuality = it; isQualityDropdownOpen = false },
                                    onSpeedSelect = { playbackSpeed = it; isSpeedDropdownOpen = false },
                                    onDimmerChange = { theatreDimmerValue = it }
                                )
                            }
                        }
                    }
                }

                // Details Area
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Title, rating, genres
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = movie.title,
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${movie.year} • ${movie.duration}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFB400),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = movie.rating.toString(),
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Description Synopsis
                        Text(
                            text = movie.description,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Horizontal Scroll of Genres
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            movie.genre.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Recommendations Row: "Similar Cinematic Adventures"
                        Text(
                            text = "Similar Cinematic Adventures",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        val otherMovies = remember(movie) {
                            MovieData.allMovies.filter { it.id != movie.id }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(otherMovies) { currentMovie ->
                                Card(
                                    modifier = Modifier
                                        .width(140.dp)
                                        .clickable {
                                            viewModel.playMovie(currentMovie)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(90.dp)
                                        ) {
                                            ImageLoader(
                                                imageUrl = currentMovie.imageUrl,
                                                contentDescription = currentMovie.title,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(
                                                text = currentMovie.title,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${currentMovie.year} • ${currentMovie.rating} ★",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Interactive Comments section
                        Text(
                            text = "Live Fan Buzz (${comments.size})",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Comment post input
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newCommentText,
                                onValueChange = { newCommentText = it },
                                placeholder = { Text("What do you think of this masterpiece?", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), fontSize = 13.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_comment_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                maxLines = 2,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = {
                                    if (newCommentText.isNotBlank()) {
                                        comments.add(0, PlayerComment(System.currentTimeMillis().toString(), "You", newCommentText, "Just now"))
                                        newCommentText = ""
                                        focusManager.clearFocus()
                                    }
                                }),
                                shape = RoundedCornerShape(12.dp)
                            )
                            IconButton(
                                onClick = {
                                    if (newCommentText.isNotBlank()) {
                                        comments.add(0, PlayerComment(System.currentTimeMillis().toString(), "You", newCommentText, "Just now"))
                                        newCommentText = ""
                                        focusManager.clearFocus()
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("player_comment_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Send",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Scrollable Comments list
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            comments.forEach { comment ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Avatar placeholder
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (comment.username == "You") MaterialTheme.colorScheme.primary 
                                                else MaterialTheme.colorScheme.secondaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = comment.username.take(1).uppercase(),
                                            color = if (comment.username == "You") Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = comment.username,
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = comment.timestamp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                fontSize = 11.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = comment.text,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Theatre Mode Overlay Dimmer - Covers details below the player
                    if (playerMode == PlayerMode.Theatre) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = theatreDimmerValue))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    // Let clicking the dimmed area toggle standard mode or focus player controls
                                    showControls = true
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

@Composable
fun VideoPlayerFrame(
    movie: Movie,
    isLoading: Boolean,
    isPlaying: Boolean,
    scales: List<Float>,
    onPlayPause: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Base Movie Cover Artwork with darker blending layer
        ImageLoader(
            imageUrl = movie.imageUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay blur gradient simulating projection backlighting
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        if (isLoading) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Syncing streaming nodes...",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            // Live-dancing visualizer bars representing play state
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .fillMaxWidth(0.6f)
                    .height(30.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val barColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                scales.forEach { scale ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(if (isPlaying) scale else 0.12f)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(barColor)
                    )
                }
            }

            // Big Action Toggle center button (visible when paused)
            if (!isPlaying) {
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Resume Movie",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerControlsOverlay(
    movie: Movie,
    playerMode: PlayerMode,
    isPlaying: Boolean,
    progress: Float,
    isMuted: Boolean,
    volume: Float,
    playbackSpeed: Float,
    selectedQuality: String,
    isQualityDropdownOpen: Boolean,
    isSpeedDropdownOpen: Boolean,
    theatreDimmerValue: Float,
    formattedCurrent: String,
    formattedTotal: String,
    onClose: () -> Unit,
    onPlayPause: () -> Unit,
    onProgressChange: (Float) -> Unit,
    onMuteToggle: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onRewind: () -> Unit,
    onForward: () -> Unit,
    onModeChange: (PlayerMode) -> Unit,
    onQualityToggle: () -> Unit,
    onSpeedToggle: () -> Unit,
    onQualitySelect: (String) -> Unit,
    onSpeedSelect: (Float) -> Unit,
    onDimmerChange: (Float) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.85f),
                            Color.Transparent
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("player_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Exit Player",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Streaming Free • Live Node Active",
                    color = Color.LightGray.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }

            // Mode Tag indicator
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = playerMode.name.uppercase() + " VIEW",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // Center Quick Action Controls
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(36.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rewind
            IconButton(
                onClick = onRewind,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.FastRewind,
                    contentDescription = "Rewind 10s",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Play/Pause center circle
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause Toggle",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Fast Forward
            IconButton(
                onClick = onForward,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.FastForward,
                    contentDescription = "Forward 10s",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Bottom Dashboard Controller panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.95f)
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            // Slider seekbar/scrub bar row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedCurrent,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(10.dp))
                Slider(
                    value = progress,
                    onValueChange = onProgressChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("player_seekbar"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                    )
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = formattedTotal,
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Controls buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Block: Volume controller
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onMuteToggle) {
                        Icon(
                            imageVector = if (isMuted || volume == 0f) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                            contentDescription = "Mute",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Slider(
                        value = if (isMuted) 0f else volume,
                        onValueChange = onVolumeChange,
                        modifier = Modifier
                            .width(80.dp)
                            .testTag("player_volume_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                }

                // Middle/Right Block: Resolution and Playback Speed selectors
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Resolution quality dropdown
                    Box {
                        IconButton(onClick = onQualityToggle) {
                            Icon(
                                imageVector = Icons.Default.HighQuality,
                                contentDescription = "Resolution Select",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = isQualityDropdownOpen,
                            onDismissRequest = onQualityToggle,
                            modifier = Modifier.background(Color(0xFF1E1E1E))
                        ) {
                            listOf("Auto (1080p)", "1080p FHD", "720p HD", "480p SD").forEach { quality ->
                                DropdownMenuItem(
                                    text = { Text(text = quality, color = Color.White, fontSize = 12.sp) },
                                    onClick = { onQualitySelect(quality) }
                                )
                            }
                        }
                    }

                    // Speed selector dropdown
                    Box {
                        IconButton(onClick = onSpeedToggle) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = "Playback Speed",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = isSpeedDropdownOpen,
                            onDismissRequest = onSpeedToggle,
                            modifier = Modifier.background(Color(0xFF1E1E1E))
                        ) {
                            listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
                                DropdownMenuItem(
                                    text = { Text(text = "${speed}x" + (if (speed == 1.0f) " (Normal)" else ""), color = Color.White, fontSize = 12.sp) },
                                    onClick = { onSpeedSelect(speed) }
                                )
                            }
                        }
                    }

                    // Theatre Mode Dimmer Adjustment Slider (only shown in HUD during Theatre Mode!)
                    if (playerMode == PlayerMode.Theatre) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Dimmer",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Slider(
                                value = theatreDimmerValue,
                                onValueChange = onDimmerChange,
                                modifier = Modifier
                                    .width(70.dp)
                                    .testTag("theatre_dimmer_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                )
                            )
                        }
                    }

                    // Mode toggles
                    // Toggle Standard Mode
                    if (playerMode != PlayerMode.Standard) {
                        IconButton(onClick = { onModeChange(PlayerMode.Standard) }) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = "Standard Mode",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Toggle Theatre Mode
                    if (playerMode != PlayerMode.Theatre) {
                        IconButton(onClick = { onModeChange(PlayerMode.Theatre) }) {
                            Icon(
                                imageVector = Icons.Default.Slideshow,
                                contentDescription = "Theatre Mode",
                                tint = if (playerMode == PlayerMode.Theatre) MaterialTheme.colorScheme.primary else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Toggle Fullscreen Mode
                    IconButton(
                        onClick = {
                            if (playerMode == PlayerMode.Fullscreen) {
                                onModeChange(PlayerMode.Standard)
                            } else {
                                onModeChange(PlayerMode.Fullscreen)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (playerMode == PlayerMode.Fullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "Fullscreen Mode",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
