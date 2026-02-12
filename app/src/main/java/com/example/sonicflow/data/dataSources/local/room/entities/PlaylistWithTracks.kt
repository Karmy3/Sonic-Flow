package com.example.sonicflow.data.dataSources.local.room.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Junction
import androidx.room.Relation

@Entity(
    tableName = "playlist_track_cross_ref",
    primaryKeys = ["playlistId", "trackId"], // Clé composée pour éviter les doublons
    indices = [Index("trackId")] // Index pour accélérer les recherches
)
data class PlaylistTrackCrossRef(
    val playlistId: Long,
    val trackId: Long
)

data class PlaylistWithTracks(
    @Embedded
    val playlist: PlaylistEntity,

    @Relation(
        parentColumn = "playlistId", // Clé dans PlaylistEntity
        entityColumn = "id",         // Clé dans TrackEntity
        associateBy = Junction(
            value = PlaylistTrackCrossRef::class,
            parentColumn = "playlistId", // Colonne dans la CrossRef qui pointe vers la Playlist
            entityColumn = "trackId"     // Colonne dans la CrossRef qui pointe vers le Track
        )
    )
    val tracks: List<TrackEntity>
)