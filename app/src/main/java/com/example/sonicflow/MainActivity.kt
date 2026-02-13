package com.example.sonicflow

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sonicflow.presentation.screen.AddTracksScreen
import com.example.sonicflow.presentation.screen.CustomSplashScreen
import com.example.sonicflow.presentation.screen.HomeScreen
import com.example.sonicflow.presentation.screen.PlayerScreen
import com.example.sonicflow.presentation.screen.PlaylistDetailScreen
import com.example.sonicflow.presentation.screen.SignInScreen
import com.example.sonicflow.presentation.screen.SignOutScreen
import com.example.sonicflow.presentation.screen.SignUpScreen
import com.example.sonicflow.presentation.viewmodel.AuthViewModel
import com.example.sonicflow.presentation.viewmodel.HomeViewModel
import com.example.sonicflow.presentation.viewmodel.PlayerViewModel
import com.example.sonicflow.presentation.viewmodel.PlaylistViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: HomeViewModel by viewModels()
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
            val user by viewModel.currentUser.collectAsState()
            val navController = rememberNavController()
            val viewModel: HomeViewModel = hiltViewModel()
            val authViewModel: AuthViewModel = hiltViewModel()
            val playerViewModel: PlayerViewModel = hiltViewModel()
            val playlistViewModel: PlaylistViewModel =hiltViewModel()
            val context = LocalContext.current

            val currentTrack by playerViewModel.currentTrack.collectAsState(initial = null)
            val isPlaying by playerViewModel.isPlaying.collectAsState(initial = false)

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
                //Le hilt le fait car il s'initialise tout seul via Hilt.

                // 2. On lance la demande groupée
                permissionLauncher.launch(permissionsToRequest)
            }

            NavHost(navController = navController, startDestination = "splash_screen")
            {
                composable("splash_screen") {
                    CustomSplashScreen(onFinished = {
                        // On vérifie l'utilisateur APRÈS le splash
                        val route = if (user == null) "signIn" else "home"
                        navController.navigate(route) {
                            popUpTo("splash_screen") { inclusive = true }
                        }
                    })
                }

                // Écran 1 : Sign In
                composable("signIn") {
                    SignInScreen(
                        onAuthSuccess = {
                            navController.navigate("library") {
                                popUpTo("signIn") { inclusive = true }
                            }
                        },
                        onNavigateToSignUp = {
                            navController.navigate("signUp")
                        }
                    )
                }

                // Écran 2 : La Bibliothèque
                composable("library") {
                    HomeScreen(
                        navController=navController,
                        viewModel = viewModel,
                        playerViewModel = playerViewModel,
                        playlistViewModel= playlistViewModel,
                        currentTrack = currentTrack,
                        isPlaying = isPlaying,
                        onTrackClick = { track ->
                            viewModel.playTrack(track)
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
                composable("signUp") {
                    SignUpScreen(
                        onAuthSuccess = {
                            navController.navigate("library") { popUpTo("signUp") { inclusive = true } }
                        },
                        onNavigateToSignIn = {
                            navController.popBackStack()
                        }
                    )
                }

                //Écran 5 : Déconnexion
                composable("sign_out_confirm") {
                    SignOutScreen(
                        onConfirm = {
                            authViewModel.logout {
                                navController.navigate("signIn") {
                                    popUpTo("library") { inclusive = true }
                                }
                            }
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }

                // Écran 6 : Détail de playlist
                composable(
                    route = "playlist_detail/{id}/{name}",
                    arguments = listOf(
                        navArgument("id") { type = NavType.LongType },
                        navArgument("name") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getLong("id") ?: 0L
                    val name = backStackEntry.arguments?.getString("name") ?: ""
                    PlaylistDetailScreen(id, name, navController, playlistViewModel)
                }

                // Écran 7 : Sélection de Morceaux de musique
                composable(
                    route = "add_tracks_to_playlist/{playlistId}",
                    arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getLong("playlistId") ?: 0L
                    AddTracksScreen(id, navController, viewModel, playlistViewModel)
                }
            }
        }
    }
}