package com.example.sonicflow.presentation.screen

import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.presentation.screen.components.OptionItem
import com.example.sonicflow.presentation.screen.components.SonicFlowWaveform
import com.example.sonicflow.presentation.viewmodel.PlayerViewModel
import okhttp3.internal.concurrent.formatDuration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    track: Track,
    viewModel: PlayerViewModel,
    onBackClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var selectedTrackForMenu by remember { mutableStateOf<Track?>(null) }
    val sheetState = rememberModalBottomSheetState()
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val amplitudes by viewModel.waveform.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()

    val totalDuration = currentTrack?.duration ?: track.duration
    val progressRatio = if (totalDuration > 0) currentPosition.toFloat() / totalDuration.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)) // Noir très profond
            .padding(horizontal = 28.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TOP BAR
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onBackClick) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.White) }
            IconButton(onClick = {
                selectedTrackForMenu = track
                showMenu = true
            }) {
                Icon(Icons.Default.MoreVert, null, tint = Color.White)
            }
        }

        if (showMenu) {
            ModalBottomSheet(
                onDismissRequest = { showMenu = false },
                sheetState = sheetState,
                containerColor = SurfaceDark,
                contentColor = Color.White
            ) {
                // Liste des actions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp, top = 8.dp)
                ) {
                    OptionItem(
                        icon = Icons.Default.QueueMusic,
                        label = "Ajouter à la file d'attente"
                    ) {
                        viewModel.addToQueue(selectedTrackForMenu!!)
                        showMenu = false
                    }

                    OptionItem(Icons.Default.Favorite, "Ajouter aux favoris") { /* Action */ }
                    OptionItem(Icons.Default.PlaylistAdd, "Ajouter à une playlist") { /* Action */ }
                    OptionItem(Icons.Default.Share, "Partager le morceau") { /* Action */ }
                    OptionItem(Icons.Default.Info, "Détails de la piste") { showMenu = false }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // IMAGE
        Box(
            modifier = Modifier
                .size(280.dp)
                .aspectRatio(1f)
                .shadow(elevation = 12.dp, shape = CircleShape)
                .clip(CircleShape)
        ) {
            TrackImage(
                track = currentTrack ?: track,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // INFOS TITRE
        Text(currentTrack?.title ?: track.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(currentTrack?.artist ?: track.artist, color = Color.White.copy(alpha = 0.6f), fontSize = 16.sp)

        Spacer(modifier = Modifier.weight(1f))

        // WAVEFORM (La pièce maîtresse)
        SonicFlowWaveform(
            amplitudes = amplitudes,
            progress = progressRatio,
            isPaused = !isPlaying,
            modifier = Modifier.fillMaxWidth().height(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Utilisation de la nouvelle fonction pour le temps actuel
            Text(
                text = formatToMinSec(currentPosition),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )

            // Utilisation de la nouvelle fonction pour la durée totale
            Text(
                text = formatToMinSec(totalDuration),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )
        }

        // BARRE HORIZONTALE FINE (Seeker)
        /*
        Slider(
            value = progressRatio,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp),
            // On la force à être ultra-fine
            thumb = {
                // Le petit cercle blanc qui bouge seconde par seconde
                Surface(
                    modifier = Modifier.size(10.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {}
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = PurpleMain,
                inactiveTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )


         */


        Spacer(modifier = Modifier.weight(1f))


        Spacer(modifier = Modifier.weight(1f))

        // CONTRÔLES PREMIUM
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.VolumeUp, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.skipToPrevious() }) { Icon(Icons.Default.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(36.dp)) }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    onClick = { viewModel.togglePlayPause() },
                    shape = CircleShape, color = Color.White, modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.Black, modifier = Modifier.size(34.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(onClick = { viewModel.skipToNext() }) { Icon(Icons.Default.SkipNext, null, tint = Color.White, modifier = Modifier.size(36.dp)) }
            }

            Icon(Icons.Default.FavoriteBorder, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(22.dp))
        }
    }
}

fun formatToMinSec(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    // %02d signifie : afficher 2 chiffres minimum, et ajouter un 0 si besoin
    return "%02d:%02d".format(minutes, seconds)
}