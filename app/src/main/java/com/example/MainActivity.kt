package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.MovieRepository
import com.example.ui.MovieViewModel
import com.example.ui.MovieViewModelFactory
import com.example.ui.components.FreeAnimationApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite Room database, Repository and MVVM ViewModel
        val database = AppDatabase.getDatabase(this)
        val repository = MovieRepository(
            database.watchlistDao(),
            database.watchHistoryDao(),
            database.userRatingDao(),
            database.userDao()
        )
        val viewModelFactory = MovieViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[MovieViewModel::class.java]

        setContent {
            MyApplicationTheme {
                FreeAnimationApp(viewModel = viewModel)
            }
        }
    }
}
