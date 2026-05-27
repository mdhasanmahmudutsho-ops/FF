package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.TournamentRepository
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.TournamentAppUI
import com.example.ui.TournamentViewModel
import com.example.ui.TournamentViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    // Initialize Room details database
    val database = AppDatabase.getDatabase(applicationContext)
    val dao = database.tournamentDao()
    val repository = TournamentRepository(dao)
    
    // Set up ViewModel
    val viewModel: TournamentViewModel by viewModels {
      TournamentViewModelFactory(repository)
    }

    setContent {
      MyApplicationTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
          TournamentAppUI(viewModel = viewModel)
        }
      }
    }
  }
}
