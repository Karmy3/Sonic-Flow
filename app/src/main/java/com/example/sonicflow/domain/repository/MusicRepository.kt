package com.example.sonicflow.domain.repository

import com.example.sonicflow.domain.model.Track

interface MusicRepository {
    suspend fun getAllAudioFiles(): List<Track>

    suspend fun getTrackById(trackId: String): Track
}