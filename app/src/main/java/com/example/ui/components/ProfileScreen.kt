package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Movie
import com.example.data.UserEntity
import com.example.ui.MovieViewModel

data class AvatarOption(val id: String, val emoji: String, val name: String, val color: Color)

val AvatarList = listOf(
    AvatarOption("avatar_1", "🍿", "Movie Buff", Color(0xFFFF5722)),
    AvatarOption("avatar_2", "🎬", "Director", Color(0xFF4CAF50)),
    AvatarOption("avatar_3", "🐉", "Anime Otaku", Color(0xFF00BCD4)),
    AvatarOption("avatar_4", "🧙‍♂️", "Fairy Tale", Color(0xFF9C27B0)),
    AvatarOption("avatar_5", "🐱", "Cute Neko", Color(0xFFE91E63)),
    AvatarOption("avatar_6", "🤖", "Sci-Fi Bot", Color(0xFF607D8B))
)

val GenreList = listOf(
    "Fantasy", "Adventure", "Sci-Fi", "Action", "Drama",
    "Comedy", "Slice of Life", "Classic", "Romance", "Mystery"
)

@Composable
fun ProfileScreen(
    viewModel: MovieViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (currentUser == null) {
            AuthSection(viewModel = viewModel)
        } else {
            ProfileDashboard(viewModel = viewModel, user = currentUser!!)
        }
    }
}

@Composable
fun AuthSection(viewModel: MovieViewModel) {
    var isSignUpTab by remember { mutableStateOf(false) }
    
    // Auth input fields
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("Animation enthusiast. Critic of cute and high-stakes adventures.") }
    
    // Sign-up specific
    var selectedAvatar by remember { mutableStateOf(AvatarList[0]) }
    val selectedGenres = remember { mutableStateListOf<String>() }
    
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        // Brand Header
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Logo",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(36.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "CineFlow AI",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Text(
            text = "Join our animation movie community",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // Auth Tab Row
        TabRow(
            selectedTabIndex = if (isSignUpTab) 1 else 0,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            indicator = { } // Hide the default bottom line indicator for a clean pill style
        ) {
            Tab(
                selected = !isSignUpTab,
                onClick = { 
                    isSignUpTab = false 
                    errorMessage = null
                    successMessage = null
                },
                modifier = Modifier
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (!isSignUpTab) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .testTag("login_tab_btn")
            ) {
                Text(
                    text = "Sign In",
                    modifier = Modifier.padding(vertical = 10.dp),
                    fontWeight = FontWeight.SemiBold,
                    color = if (!isSignUpTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Tab(
                selected = isSignUpTab,
                onClick = { 
                    isSignUpTab = true 
                    errorMessage = null
                    successMessage = null
                },
                modifier = Modifier
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSignUpTab) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .testTag("signup_tab_btn")
            ) {
                Text(
                    text = "Register",
                    modifier = Modifier.padding(vertical = 10.dp),
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSignUpTab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Display Messages
        errorMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        successMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF1B5E20)
                    )
                }
            }
        }

        // Common Fields
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email_input"),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input"),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true
        )

        // Sign-Up Specific Fields
        if (isSignUpTab) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Profile Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Avatar Chooser Label
            Text(
                text = "Select Avatar Theme",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AvatarList) { avatar ->
                    val isSelected = selectedAvatar.id == avatar.id
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(avatar.color)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedAvatar = avatar },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = avatar.emoji, fontSize = 28.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preferred Genres Checkboxes
            Text(
                text = "Favorite Animation Genres",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GenreList.forEach { genre ->
                    val isChecked = selectedGenres.contains(genre)
                    FilterChip(
                        selected = isChecked,
                        onClick = {
                            if (isChecked) {
                                selectedGenres.remove(genre)
                            } else {
                                selectedGenres.add(genre)
                            }
                        },
                        label = { Text(genre, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Main Submit Button
        Button(
            onClick = {
                errorMessage = null
                if (isSignUpTab) {
                    viewModel.register(
                        username = username,
                        email = email,
                        passwordHash = password,
                        favoriteGenres = selectedGenres.joinToString(", "),
                        avatarId = selectedAvatar.id,
                        onSuccess = {
                            successMessage = "Welcome, $username! Your profile is ready."
                        },
                        onError = {
                            errorMessage = it
                        }
                    )
                } else {
                    viewModel.login(
                        email = email,
                        passwordHash = password,
                        onSuccess = {
                            successMessage = "Logged in successfully!"
                        },
                        onError = {
                            errorMessage = it
                        }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("auth_submit_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isSignUpTab) "Create Free Account" else "Sign In",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Demo Account Bypass
        OutlinedButton(
            onClick = {
                errorMessage = null
                // Quick login or signup a gorgeous preloaded Anime Reviewer profile
                viewModel.register(
                    username = "Ghibli Critic 🎬",
                    email = "critic@cineflow.app",
                    passwordHash = "critic",
                    favoriteGenres = "Fantasy, Adventure, Sci-Fi",
                    avatarId = "avatar_3",
                    onSuccess = {
                        successMessage = "Welcome, CineFlow critic! Loading sample stats."
                        // Seed watchlist & history
                        viewModel.recordWatch(
                            Movie(
                                "anime_01", "Spirited Away", "Chihiro finds herself trapped in a bathhouse.",
                                4.9f, "2h 05m", 2001, listOf("Fantasy", "Adventure"), "Anime", "",
                                "https://picsum.photos/seed/spiritedaway/300/450"
                            )
                        )
                        viewModel.recordWatch(
                            Movie(
                                "hollywood_01", "Spider-Man: Into the Spider-Verse", "Miles Morales learns to swing.",
                                4.9f, "1h 57m", 2018, listOf("Sci-Fi", "Action"), "Hollywood", "",
                                "https://picsum.photos/seed/spiderverse/300/450"
                            )
                        )
                        viewModel.toggleWatchlist(
                            Movie(
                                "classic_01", "The Lion King", "Simba grows up in exile then returns.",
                                4.8f, "1h 28m", 1994, listOf("Classic", "Drama"), "Classic", "",
                                "https://picsum.photos/seed/lionking/300/450"
                            )
                        )
                    },
                    onError = {
                        // Already exists? Just log them in!
                        viewModel.login(
                            email = "critic@cineflow.app",
                            passwordHash = "critic",
                            onSuccess = { },
                            onError = { err -> errorMessage = err }
                        )
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("quick_demo_btn"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = "Stars")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Quick Demo Account Login",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun ProfileDashboard(
    viewModel: MovieViewModel,
    user: UserEntity
) {
    val watchlist by viewModel.watchlist.collectAsState()
    val watchHistory by viewModel.watchHistory.collectAsState()
    val userRatings by viewModel.userRatings.collectAsState()

    var isEditing by remember { mutableStateOf(false) }
    
    // Editing states
    var editUsername by remember { mutableStateOf(user.username) }
    var editBio by remember { mutableStateOf(user.bio) }
    var editAvatarId by remember { mutableStateOf(user.avatarId) }
    val editSelectedGenres = remember { mutableStateListOf<String>() }

    // Synchronize edit fields when entering edit mode
    LaunchedEffect(isEditing) {
        if (isEditing) {
            editUsername = user.username
            editBio = user.bio
            editAvatarId = user.avatarId
            editSelectedGenres.clear()
            user.favoriteGenres.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach {
                editSelectedGenres.add(it)
            }
        }
    }

    val userAvatar = AvatarList.find { it.id == user.avatarId } ?: AvatarList[0]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // Header Row / Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Personal Space",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            
            IconButton(
                onClick = { 
                    if (isEditing) {
                        viewModel.updateProfile(
                            username = editUsername,
                            bio = editBio,
                            favoriteGenres = editSelectedGenres.joinToString(", "),
                            avatarId = editAvatarId
                        )
                        isEditing = false
                    } else {
                        isEditing = true
                    }
                },
                modifier = Modifier.testTag("edit_profile_toggle")
            ) {
                Icon(
                    imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                    contentDescription = if (isEditing) "Save profile" else "Edit profile",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isEditing) {
            // EDITING VIEW
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Customize Profile",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Avatar Row Selection
                    LazyRow(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(AvatarList) { avatar ->
                            val isSelected = editAvatarId == avatar.id
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(avatar.color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { editAvatarId = avatar.id },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = avatar.emoji, fontSize = 24.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = editUsername,
                        onValueChange = { editUsername = it },
                        label = { Text("Display Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_username_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text("Custom Bio") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_bio_input"),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Preferred Genres",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GenreList.forEach { genre ->
                            val isChecked = editSelectedGenres.contains(genre)
                            FilterChip(
                                selected = isChecked,
                                onClick = {
                                    if (isChecked) {
                                        editSelectedGenres.remove(genre)
                                    } else {
                                        editSelectedGenres.add(genre)
                                    }
                                },
                                label = { Text(genre, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }
        } else {
            // DISPLAY DASHBOARD VIEW
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(userAvatar.color),
                contentAlignment = Alignment.Center
            ) {
                Text(text = userAvatar.emoji, fontSize = 48.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = user.username,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = user.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = user.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Preferred Genres horizontal row of tags
            val favGenres = user.favoriteGenres.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (favGenres.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    favGenres.take(4).forEach { g ->
                        SuggestionChip(
                            onClick = { },
                            label = { Text(g, fontSize = 11.sp) },
                            modifier = Modifier.padding(horizontal = 4.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // VIEWING STATS DASHBOARD
        Text(
            text = "Viewing Statistics",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            textAlign = TextAlign.Start
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Saved count
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("${watchlist.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("Saved", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Watched count
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("${watchHistory.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("Watched", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Hours Watched count
            val totalWatches = watchHistory.sumOf { it.watchCount }
            val totalHours = String.format("%.1f", totalWatches * 1.8f)
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("$totalHours", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("Hours", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Rated count
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.StarOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("${userRatings.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("Reviews", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // WATCH HISTORY ROW
        if (watchHistory.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Watch History",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Text(
                    text = "Clear All",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable { viewModel.clearWatchHistory() }
                        .testTag("clear_history_btn")
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(watchHistory) { hist ->
                    val matchedMovie = viewModel.featuredMovie // fallback or look up
                    val movieRepresentation = Movie(
                        id = hist.id,
                        title = hist.title,
                        description = "Watched recently.",
                        rating = 4.5f,
                        duration = "1h 45m",
                        year = 2024,
                        genre = listOf("Animation"),
                        category = "History",
                        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                        imageUrl = hist.imageUrl
                    )

                    Column(
                        modifier = Modifier
                            .width(100.dp)
                            .clickable { viewModel.selectMovie(movieRepresentation) },
                        horizontalAlignment = Alignment.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .width(100.dp)
                                .height(140.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            AsyncImage(
                                model = hist.imageUrl,
                                contentDescription = hist.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        
                        Text(
                            text = hist.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Watched ${hist.watchCount}x",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Empty History State
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = "Empty History",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your Watch History is empty.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Play trailers and movies to start tracking your view stats!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Log out button
        Button(
            onClick = { viewModel.logout() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("logout_btn"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = "Exit")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out Profile", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(64.dp))
    }
}
