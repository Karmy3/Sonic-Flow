package com.example.sonicflow.domain.repository

import com.example.sonicflow.domain.model.Playlist
import com.example.sonicflow.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    // Récupère toutes les playlists en temps réel via un Flow
    fun getPlaylists(userId: Long): Flow<List<Playlist>>

    // Créer une nouvelle playlist
    suspend fun createPlaylist(name: String, userId: Long): Long

    // Ajouter un morceau à une playlist
    suspend fun addTrackToPlaylist(track : Track, playlistId: Long)
    fun getTracksForPlaylist(playlistId: Long): Flow<List<Track>>
    suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long)

    suspend fun renamePlaylist(playlistId: Long, newName: String)

    suspend fun deletePlaylist(playlistId: Long)
}