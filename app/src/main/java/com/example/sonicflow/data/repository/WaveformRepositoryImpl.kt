package com.example.sonicflow.data.repository

import com.example.sonicflow.data.dataSources.local.room.dao.WaveformDao
import com.example.sonicflow.data.dataSources.local.room.entities.WaveformEntity
import com.example.sonicflow.data.utils.AudioWaveformManager
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.WaveformRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WaveformRepositoryImpl @Inject constructor(
    private val waveformDao: WaveformDao,
    private val audioManager: AudioWaveformManager
) : WaveformRepository {

    override suspend fun getWaveform(track: Track): List<Float> = withContext(Dispatchers.IO) {
        // 1. Tenter de récupérer depuis le cache Room
        val cachedWaveform = waveformDao.getWaveform(track.id)

        if (cachedWaveform != null) {
            // Convertir la String "0.1,0.5..." en List<Float>
            return@withContext cachedWaveform.amplitudesJson
                .split(",")
                .filter { it.isNotEmpty() }
                .map { it.toFloat() }
        }

        // 2. Si pas en cache, extraire les amplitudes du fichier audio
        val extractedAmplitudes = audioManager.extractAmplitudes(track.path)

        // 3. Sauvegarder dans Room pour la prochaine fois
        val entity = WaveformEntity(
            trackId = track.id,
            amplitudesJson = extractedAmplitudes.joinToString(",")
        )
        waveformDao.saveWaveform(entity)

        return@withContext extractedAmplitudes
    }
}