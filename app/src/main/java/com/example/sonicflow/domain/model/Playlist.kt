package com.example.sonicflow.domain.model

data class Playlist(
    val id: Long,
    val name: String,
    val tracks: List<Track> = emptyList()
)