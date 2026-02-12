package com.example.sonicflow.data.dataSources.local.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val path: String,
    val duration: Long,
    val album: String,
    val albumId: Long
)