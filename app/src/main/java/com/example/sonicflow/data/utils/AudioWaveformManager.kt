package com.example.sonicflow.data.utils

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.ByteBuffer
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

import javax.inject.Singleton

@Singleton
class AudioWaveformManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun extractAmplitudes(uriString: String, targetPoints: Int = 100): List<Float> = withContext(Dispatchers.Default) {
        val amplitudes = mutableListOf<Float>()
        val extractor = MediaExtractor()

        try {
            extractor.setDataSource(context, android.net.Uri.parse(uriString), null)
            val format = extractor.getTrackFormat(0)
            val duration = format.getLong(MediaFormat.KEY_DURATION)

            // Sélectionner la piste audio
            extractor.selectTrack(0)

            // Buffer pour lire les données PCM
            val buffer = ByteBuffer.allocate(1024 * 32)
            val sampleAmplitudes = mutableListOf<Float>()

            while (extractor.readSampleData(buffer, 0) >= 0) {
                // Calcul de l'amplitude simple (moyenne du buffer)
                var sum = 0f
                for (i in 0 until buffer.remaining() step 2) {
                    if (buffer.remaining() < 2) break
                    val sample = buffer.short.toFloat()
                    sum += abs(sample)
                }

                // Normalisation basique
                val avg = sum / (buffer.limit() / 2)
                sampleAmplitudes.add(avg)

                // Avancer l'extracteur (on saute des morceaux pour aller plus vite)
                extractor.advance()
                extractor.seekTo(extractor.sampleTime + (duration / targetPoints), MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                buffer.clear()
            }

            // Normalisation finale entre 0.1 et 1.0 pour le dessin
            val maxRaw = sampleAmplitudes.maxOrNull() ?: 1f
            amplitudes.addAll(sampleAmplitudes.map { (it / maxRaw).coerceAtLeast(0.1f) })

        } catch (e: Exception) {
            e.printStackTrace()
            // Retourne une liste par défaut en cas d'erreur
            return@withContext List(targetPoints) { 0.2f }
        } finally {
            extractor.release()
        }

        // Ajuster la taille pour correspondre exactement au targetPoints
        return@withContext if (amplitudes.size > targetPoints) {
            amplitudes.take(targetPoints)
        } else {
            amplitudes + List(targetPoints - amplitudes.size) { 0.1f }
        }
    }
}