package com.example.sonicflow.data.mapper

import com.example.sonicflow.data.dataSources.local.room.entities.PlaylistWithTracks
import com.example.sonicflow.domain.model.Playlist

fun PlaylistWithTracks.toDomain(): Playlist {
    return Playlist(
        id = playlist.playlistId,
        name = playlist.playlistName,
        tracks = tracks.map { it.toDomain() } // On convertit chaque TrackEntity en Track
    )
}