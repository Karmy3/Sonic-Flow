package com.example.sonicflow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.sonicflow.data.MusicControllerHandler
import com.example.sonicflow.domain.model.Track
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val musicHandler: MusicControllerHandler
) : ViewModel() {

    val isPlaying = musicHandler.isPlaying
    val currentTrack = musicHandler.currentTrack
    val waveform = musicHandler.currentWaveform
    val currentPosition = musicHandler.currentPosition

    fun togglePlayPause() {
        if (isPlaying.value) {
            musicHandler.pause()
        } else {
            musicHandler.resume()
        }
    }

    fun skipToNext() = musicHandler.skipNext()
    fun skipToPrevious() = musicHandler.skipPrev()

    fun playTrack(track: Track, tracks: List<Track>) {
        val index = tracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        musicHandler.playTrackList(tracks, index)
    }
    fun addToQueue(track: Track) {
        musicHandler.addToQueue(track)
    }
}