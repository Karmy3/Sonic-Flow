package com.example.sonicflow.domain.model

import android.graphics.Bitmap

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val albumId: Long,
    val path: String,
    val duration: Long,
    val album: String
)