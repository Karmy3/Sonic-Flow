package com.example.sonicflow.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items // VERIFIE BIEN CET IMPORT
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Couleurs
val PlaylistSurface = Color(0xFF1C1B21)
val PlaylistAccent = Color(0xFF9D84FF)

@Composable
fun PlaylistsContent(
    onCreateClick: () -> Unit,
    onPlaylistClick: (String) -> Unit
) {
    // 1. Déclaration de la liste (Mock Data)
    val mockPlaylists = listOf("Favoris", "Sport Mix", "Chill 2026", "Soirée")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Bouton de création
        item {
            NewPlaylistButton(onClick = onCreateClick)
        }

        // 2. Section Liste des playlists
        // On précise explicitement le type pour éviter l'erreur "Argument type mismatch"
        items(items = mockPlaylists) { playlistName ->
            PlaylistItemView(
                name = playlistName,
                onClick = { onPlaylistClick(playlistName) }
            )
        }
    }
}

@Composable
fun NewPlaylistButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(PlaylistSurface)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(45.dp)
                .background(PlaylistAccent.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = PlaylistAccent)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "Create New Playlist",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
fun PlaylistItemView(name: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(65.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PlaylistSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.QueueMusic,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = name, // C'est ici que l'erreur "None of the following candidates" arrivait
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "0 tracks",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}