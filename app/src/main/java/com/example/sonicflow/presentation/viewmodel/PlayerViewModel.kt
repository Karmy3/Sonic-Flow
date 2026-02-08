package com.example.sonicflow.presentation.viewmodel

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.media3.exoplayer.ExoPlayer
import com.google.common.util.concurrent.ListenableFuture
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.service.MusicService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class PlayerViewModel @Inject constructor() : ViewModel() {
    private var browserFuture: ListenableFuture<MediaController>? = null
    private val mediaController: MediaController? get() = if (browserFuture?.isDone == true) browserFuture?.get() else null

    var isPlaying by mutableStateOf(false)
        private set

    var currentTitle by mutableStateOf("")
        private set
    var currentArtist by mutableStateOf("")
        private set

    fun setupController(context: Context) {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        browserFuture = MediaController.Builder(context, sessionToken).buildAsync()

        // On écoute les changements d'état du lecteur (Play/Pause/Next)
        browserFuture?.addListener({
            mediaController?.addListener(object : androidx.media3.common.Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }

                override fun onMediaMetadataChanged(metadata: androidx.media3.common.MediaMetadata) {
                    currentTitle = metadata.title?.toString() ?: "Inconnu"
                    currentArtist = metadata.artist?.toString() ?: "Artiste inconnu"
                }
            })
        }, { it.run() })
    }

    fun playTrack(track: Track, allTracks: List<Track>) {
        val controller = mediaController ?: return

        // 1. Convertir toute la liste de musique en MediaItems
        val mediaItems = allTracks.map { t ->
            MediaItem.Builder()
                .setMediaId(t.id.toString())
                .setUri(t.path)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.title)
                        .setArtist(t.artist)
                        .build()
                )
                .build()
        }

        // 2. Trouver l'index de la musique cliquée
        val startIndex = allTracks.indexOf(track)

        // 3. Charger TOUTE la liste et commencer à l'index choisi
        controller.setMediaItems(mediaItems, startIndex, 0L)
        controller.prepare()
        controller.play()
    }

    fun skipToPrevious() {
        mediaController?.seekToPrevious()
    }

    fun skipToNext() {
        mediaController?.seekToNext()
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            controller.play()
        }
    }
}