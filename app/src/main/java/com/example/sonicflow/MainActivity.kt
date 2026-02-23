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
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sonicflow.presentation.screen.*
import com.example.sonicflow.presentation.viewmodel.*
import com.example.sonicflow.ui.theme.SonicFlowTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // On ne garde que le HomeViewModel au niveau global pour la gestion des permissions
    // et l'état de l'utilisateur (utilisé pour la redirection du Splash)
    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. Splash API officielle (évite l'écran blanc)
        installSplashScreen()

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
            SonicFlowTheme {
                val navController = rememberNavController()
                val user by homeViewModel.currentUser.collectAsState()

                // Gestionnaire de permissions
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val audioGranted = permissions[Manifest.permission.READ_MEDIA_AUDIO] ?: false
                    val storageGranted =
                        permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false

                    if (audioGranted || storageGranted) {
                        homeViewModel.loadMusic()
                    }
                }

                LaunchedEffect(Unit) {
                    permissionLauncher.launch(permissionsToRequest)
                }

                NavHost(
                    navController = navController,
                    startDestination = "splash_screen"
                ) {
                    // --- SPLASH ---
                    composable("splash_screen") {
                        CustomSplashScreen(onFinished = {
                            val route = if (user == null) "signIn" else "library"
                            navController.navigate(route) {
                                popUpTo("splash_screen") { inclusive = true }
                            }
                        })
                    }

                    // --- AUTHENTIFICATION ---
                    composable("signIn") {
                        val authViewModel: AuthViewModel = hiltViewModel()
                        SignInScreen(
                            onAuthSuccess = {
                                navController.navigate("library") {
                                    popUpTo("signIn") { inclusive = true }
                                }
                            },
                            onNavigateToSignUp = { navController.navigate("signUp") }
                        )
                    }

                    composable("signUp") {
                        val authViewModel: AuthViewModel = hiltViewModel()
                        SignUpScreen(
                            onAuthSuccess = {
                                navController.navigate("library") {
                                    popUpTo("signUp") { inclusive = true }
                                }
                            },
                            onNavigateToSignIn = { navController.popBackStack() }
                        )
                    }

                    // --- MAIN APP ---
                    composable("library") {
                        val playerViewModel: PlayerViewModel = hiltViewModel()
                        val playlistViewModel: PlaylistViewModel = hiltViewModel()

                        val currentTrack by playerViewModel.currentTrack.collectAsState(initial = null)
                        val isPlaying by playerViewModel.isPlaying.collectAsState(initial = false)

                        HomeScreen(
                            navController = navController,
                            viewModel = homeViewModel,
                            playerViewModel = playerViewModel,
                            playlistViewModel = playlistViewModel,
                            currentTrack = currentTrack,
                            isPlaying = isPlaying,
                            onTrackClick = { track ->
                                homeViewModel.playTrack(track)
                                navController.navigate("player")
                            },
                            onMiniPlayerClick = { navController.navigate("player") },
                            onSortSelected = { homeViewModel.setSortOrder(it) }
                        )
                    }

                    composable("player") {
                        val playerViewModel: PlayerViewModel = hiltViewModel()
                        val currentTrack by playerViewModel.currentTrack.collectAsState(initial = null)

                        currentTrack?.let { track ->
                            PlayerScreen(
                                track = track,
                                viewModel = playerViewModel,
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                    }

                    // --- PLAYLISTS ---
                    composable(
                        route = "playlist_detail/{id}/{name}",
                        arguments = listOf(
                            navArgument("id") { type = NavType.LongType },
                            navArgument("name") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val playlistViewModel: PlaylistViewModel = hiltViewModel()
                        val id = backStackEntry.arguments?.getLong("id") ?: 0L
                        val name = backStackEntry.arguments?.getString("name") ?: ""

                        PlaylistDetailScreen(id, name, navController, playlistViewModel)
                    }

                    composable(
                        route = "add_tracks_to_playlist/{playlistId}",
                        arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val playlistViewModel: PlaylistViewModel = hiltViewModel()
                        val id = backStackEntry.arguments?.getLong("playlistId") ?: 0L

                        AddTracksScreen(id, navController, homeViewModel, playlistViewModel)
                    }

                    // --- LOGOUT ---
                    composable("sign_out_confirm") {
                        val authViewModel: AuthViewModel = hiltViewModel()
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
                }
            }
        }
    }
}