package com.example.sonicflow.domain.repository

import com.example.sonicflow.domain.model.Playlist
import com.example.sonicflow.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    // Récupère toutes les playlists en temps réel via un Flow
    fun getPlaylists(): Flow<List<Playlist>>

    // Créer une nouvelle playlist
    suspend fun createPlaylist(name: String): Long

    // Ajouter un morceau à une playlist
    suspend fun addTrackToPlaylist(track : Track, playlistId: Long)
    fun getTracksForPlaylist(playlistId: Long): Flow<List<Track>>
}