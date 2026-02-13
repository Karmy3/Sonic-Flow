package com.example.sonicflow.domain.repository

import com.example.sonicflow.domain.model.Track

interface WaveformRepository {
    suspend fun getWaveform(track: Track): List<Float>
}