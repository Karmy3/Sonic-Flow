package com.example.sonicflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.presentation.screen.AuthScreen
import com.example.sonicflow.presentation.screen.HomeScreen
import com.example.sonicflow.presentation.screen.PlayerScreen
import com.example.sonicflow.presentation.viewmodel.AuthViewModel
import com.example.sonicflow.presentation.viewmodel.HomeViewModel
import com.example.sonicflow.presentation.viewmodel.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val viewModel: HomeViewModel = hiltViewModel()
            val authViewModel: AuthViewModel = hiltViewModel()

            val playerViewModel: PlayerViewModel = hiltViewModel()
            val context = LocalContext.current

            // Initialise la connexion au service audio
            LaunchedEffect(Unit) {
                playerViewModel.setupController(context)
            }

            // État pour mémoriser la piste sélectionnée entre les écrans
            var selectedTrack by remember { mutableStateOf<Track?>(null) }

            NavHost(
                navController = navController,
                startDestination = if (authViewModel.isLoggedIn) "library" else "auth"
            ) {

                // Écran 1 : Authentification
                composable("auth") {
                    AuthScreen(onAuthSuccess = {
                        navController.navigate("library") {
                            popUpTo("auth") { inclusive = true }
                        }
                    })
                }

                // Écran 2 : La Bibliothèque
                composable("library") {
                    HomeScreen(
                        viewModel = viewModel,
                        onTrackClick = { track ->
                            selectedTrack = track
                            playerViewModel.playTrack(track)
                            navController.navigate("player")
                        }
                    )
                }

                // Écran 3 : Le Lecteur
                composable("player") {
                    selectedTrack?.let { track ->
                        PlayerScreen(track = track)
                    }
                }
            }
        }
    }
}