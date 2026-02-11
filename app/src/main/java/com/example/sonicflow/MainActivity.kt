package com.example.sonicflow

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sonicflow.presentation.screen.AuthScreen
import com.example.sonicflow.presentation.screen.HomeScreen
import com.example.sonicflow.presentation.screen.PlayerScreen
import com.example.sonicflow.presentation.screen.SignOutScreen
import com.example.sonicflow.presentation.screen.SingInScreen
import com.example.sonicflow.presentation.viewmodel.AuthViewModel
import com.example.sonicflow.presentation.viewmodel.HomeViewModel
import com.example.sonicflow.presentation.viewmodel.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val permissionsToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        setContent {
            val navController = rememberNavController()
            val viewModel: HomeViewModel = hiltViewModel()
            val authViewModel: AuthViewModel = hiltViewModel()
            val playerViewModel: PlayerViewModel = hiltViewModel()
            val context = LocalContext.current

            val currentTrack = playerViewModel.currentTrack
            val isPlaying = playerViewModel.isPlaying

            // 1. Création du lanceur de permission
            val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                // Si la permission AUDIO est accordée, on charge la liste
                val audioGranted = permissions[Manifest.permission.READ_MEDIA_AUDIO] ?: false
                val storageGranted = permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false

                if (audioGranted || storageGranted) {
                    viewModel.loadMusic()
                }
            }


            LaunchedEffect(Unit) {
                // Initialise la connexion au service audio
                playerViewModel.setupController(context)
                val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    android.Manifest.permission.READ_MEDIA_AUDIO
                } else {
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                }

                // Initialise la connexion au service audio
                playerViewModel.setupController(context)

                // 2. On lance la demande groupée
                permissionLauncher.launch(permissionsToRequest)
            }

            NavHost(
                navController = navController,
                startDestination = if (authViewModel.isLoggedIn) "library" else "signIn"
            ) {

                // Écran 1 : Authentification
                composable("signIn") {
                    AuthScreen(onAuthSuccess = {
                        navController.navigate("library") {
                            popUpTo("signIn") { inclusive = true }
                        }
                    })
                }

                // Écran 2 : La Bibliothèque
                composable("library") {
                    HomeScreen(
                        navController=navController,
                        viewModel = viewModel,
                        playerViewModel = playerViewModel,
                        currentTrack = currentTrack,
                        isPlaying = isPlaying,
                        onTrackClick = { track ->
                            playerViewModel.playTrack(track, viewModel.tracks.value ?: emptyList())
                            navController.navigate("player")
                        },
                        onMiniPlayerClick = {
                            navController.navigate("player")
                        },
                        onSortSelected = { newSortOrder ->
                            viewModel.setSortOrder(newSortOrder)
                        }
                    )
                }

                // Écran 3 : Le Lecteur
                composable("player") {
                    currentTrack?.let { track ->
                        PlayerScreen(
                            track = track,
                            viewModel = playerViewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }

                //Écran 4 : Connexion
                composable("singUp") {
                    SingInScreen(onAuthSuccess = {
                        navController.navigate("library") {
                            popUpTo("singUp") { inclusive = true }
                        }
                    })
                }

                //Écran 5 : Déconnexion
                composable("sign_out_confirm") {
                    SignOutScreen(
                        onConfirm = {
                            authViewModel.logout {
                                navController.navigate("signIn") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}