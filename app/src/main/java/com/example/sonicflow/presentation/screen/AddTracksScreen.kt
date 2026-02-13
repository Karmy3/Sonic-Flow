package com.example.sonicflow.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.presentation.viewmodel.HomeViewModel
import com.example.sonicflow.presentation.viewmodel.PlaylistViewModel
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext
@Composable
fun AddTracksScreen(
    playlistId: Long,
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    playlistViewModel: PlaylistViewModel
) {
    LaunchedEffect(playlistId) {
        playlistViewModel.loadTracks(playlistId)
    }
    val tracks by homeViewModel.tracks.observeAsState(emptyList())
    val currentPlaylistTracks by playlistViewModel.playlistTracks.collectAsState()
    val context = LocalContext.current
    val isPlaying by playlistViewModel.isPlaying.collectAsState()
    val playingTrack by playlistViewModel.currentTrack.collectAsState()
    var trackToDelete by remember { mutableStateOf<Track?>(null) }

    if (trackToDelete != null) {
        AlertDialog(
            onDismissRequest = { trackToDelete = null },
            title = { Text("Remove Track", color = Color.White) },
            text = { Text("Do you want to remove '${trackToDelete?.title}' from this playlist?", color = Color.Gray) },
            containerColor = SurfaceDark,
            confirmButton = {
                TextButton(onClick = {
                    trackToDelete?.let { track ->
                        playlistViewModel.removeTrackFromPlaylist(track, playlistId)
                    }
                    trackToDelete = null
                }) {
                    Text("Remove", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { trackToDelete = null }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            }

            Text("Add to playlist", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Barre de Recherche
        TextField(
            value = homeViewModel.searchQuery,
            onValueChange = { homeViewModel.onSearchQueryChange(it) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(8.dp)),
            placeholder = { Text("Search", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceDark,
                unfocusedContainerColor = SurfaceDark,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Text("Titres likés", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.padding(16.dp))
            }

            items(
                tracks,
                key = { it.id }
            ) { track ->
                val isActuallyInPlaylist = currentPlaylistTracks.any { it.id == track.id }
                val isThisSpecificTrackPlaying = isPlaying && track.id == playingTrack?.id

                TrackSelectionRow(
                    track = track,
                    isAdded = isActuallyInPlaylist,
                    isPlaying = isThisSpecificTrackPlaying,
                    onPlayClick = {
                        playlistViewModel.playTrack(track, tracks)
                    },
                    onAddClick = {
                        if (isActuallyInPlaylist) {
                            trackToDelete = track
                        } else {
                            playlistViewModel.addTrackToPlaylist(track, playlistId)
                            Toast.makeText(context, "Added to playlist", Toast.LENGTH_SHORT).show()
                        }
                    }
                )

            }
        }
    }
}

@Composable
fun TrackSelectionRow(
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    track: Track, isAdded: Boolean,onAddClick: () -> Unit) {

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Image Album (ou icône)
        Box(modifier = Modifier.size(50.dp).clip(RoundedCornerShape(4.dp)).background(SurfaceDark)) {
            TrackImage(track = track, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Transparent)
                    .clickable {
                        onPlayClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = track.title, color = Color.White, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(text = track.artist, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
        }

        // Bouton (+) Cercle
        IconButton(onClick = {
            onAddClick()
        }) {
            Icon(
                imageVector = if (isAdded) Icons.Default.CheckCircle else Icons.Default.AddCircleOutline,
                contentDescription = null,
                tint = if (isAdded) PurpleMain else Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}