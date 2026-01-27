package com.example.sonicflow.domain.model

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val path: String,
    val duration: Long
)