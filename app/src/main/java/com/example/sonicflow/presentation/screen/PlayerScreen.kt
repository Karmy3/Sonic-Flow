package com.example.sonicflow.presentation.screen

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.presentation.viewmodel.PlayerViewModel
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.QueueMusic

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    track: Track,
    viewModel: PlayerViewModel,
    onBackClick: () -> Unit
) {
    val isPlaying = viewModel.isPlaying

    val title = if (viewModel.currentTitle.isNotEmpty()) viewModel.currentTitle else track.title
    val artist = if (viewModel.currentArtist.isNotEmpty()) viewModel.currentArtist else track.artist

    // État pour afficher ou masquer le menu
    var showMenu by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { onBackClick() }) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Minimize",
                    tint = Color.White
                )
            }

            IconButton(onClick = { showMenu = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Options",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PurpleMain.copy(alpha = 0.5f), SurfaceDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            TrackImage(track = track, modifier = Modifier.fillMaxSize())
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(text = title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(text = artist, color = Color.Gray, fontSize = 16.sp)

        Spacer(modifier = Modifier.weight(1f))

        WaveformVisualizer(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            color = PurpleMain
        )

        Spacer(modifier = Modifier.height(40.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bouton Précédent
            IconButton(onClick = { viewModel.skipToPrevious() }) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Prev",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            FloatingActionButton(
                onClick = {viewModel.togglePlayPause()},
                containerColor = PurpleMain,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            // Bouton Suivant
            IconButton(onClick = { viewModel.skipToNext() }) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }

    if (showMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMenu = false },
            sheetState = sheetState,
            containerColor = SurfaceDark, // Utilise tes couleurs personnalisées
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
                    viewModel.addToQueue(track)
                    showMenu = false
                }

                OptionItem(Icons.Default.Favorite, "Ajouter aux favoris") { /* Action */ }
                OptionItem(Icons.Default.PlaylistAdd, "Ajouter à une playlist") { /* Action */ }
                OptionItem(Icons.Default.Share, "Partager le morceau") { /* Action */ }
                OptionItem(Icons.Default.Info, "Détails de la piste") { showMenu = false }
            }
        }
    }

}
@Composable
fun OptionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PurpleMain)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, color = Color.White, fontSize = 16.sp)
    }
}

@Composable
fun WaveformVisualizer(modifier: Modifier, color: Color) {
    val amplitudes = remember { List(40) { (10..100).random() } }

    Canvas(modifier = modifier) {
        //val width = size.width
        val height = size.height
        val barWidth = 8f
        val space = 10f

        amplitudes.forEachIndexed { index, amplitude ->
            val x = index * (barWidth + space)
            val barHeight = (amplitude.toFloat() / 100f) * height

            drawRoundRect(
                color = color,
                topLeft = Offset(x, (height - barHeight) / 2),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(10f, 10f)
            )
        }
    }
}