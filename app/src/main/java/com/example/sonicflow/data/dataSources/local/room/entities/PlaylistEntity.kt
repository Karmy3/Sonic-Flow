package com.example.sonicflow.data.dataSources.local.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    val playlistId: Long = 0,
    val ownerId: Long,
    val playlistName: String,
    val playlistImageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)