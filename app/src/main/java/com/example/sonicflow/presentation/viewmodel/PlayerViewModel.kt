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
    var currentTrack by mutableStateOf<Track?>(null)
        private set
    private var musicListMemory: List<Track> = emptyList()

    fun setupController(context: Context) {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        browserFuture = MediaController.Builder(context, sessionToken).buildAsync()

        browserFuture?.addListener({
            val controller = mediaController ?: return@addListener

            // On synchronise l'état initial au cas où le service tourne déjà
            isPlaying = controller.isPlaying
            updateMetadata(controller.mediaMetadata, controller.currentMediaItem)

            controller.addListener(object : androidx.media3.common.Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    updateMetadata(controller.mediaMetadata, mediaItem)
                }

                override fun onMediaMetadataChanged(metadata: MediaMetadata) {
                    updateMetadata(metadata, controller.currentMediaItem)
                }
            })
        }, { it.run() })
    }

    // Fonction utilitaire pour tout mettre à jour d'un coup
    private fun updateMetadata(metadata: MediaMetadata, mediaItem: MediaItem?) {
        val idString = mediaItem?.mediaId
        val idLong = idString?.toLongOrNull() ?: -1L

        val trackExistante = musicListMemory.find { it.id == idLong }

        if (trackExistante != null) {
            currentTrack = trackExistante
            currentTitle = trackExistante.title
            currentArtist = trackExistante.artist
        } else {
            val albumIdFromMetadata = mediaItem?.mediaMetadata?.extras?.getLong("ALBUM_ID") ?: 0L

            currentTitle = metadata.title?.toString() ?: "Inconnu"
            currentArtist = metadata.artist?.toString() ?: "Artiste inconnu"

            currentTrack = Track(
                id = idLong,
                title = currentTitle,
                artist = currentArtist,
                albumId = albumIdFromMetadata,
                path = "",
                duration = 0L,
                album = metadata.albumTitle?.toString() ?: "Album inconnu"
            )
        }
    }

    fun playTrack(track: Track, allTracks: List<Track>) {
        musicListMemory = allTracks ?: listOf(track)
        currentTrack = track
        val controller = mediaController ?: return

        // 1. Convertir toute la liste de musique en MediaItems
        val mediaItems = allTracks.map { t ->
            val extras = android.os.Bundle().apply {
                putLong("ALBUM_ID", t.albumId)
            }
            MediaItem.Builder()
                .setMediaId(t.id.toString())
                .setUri(t.path)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.title)
                        .setArtist(t.artist)
                        .setExtras(extras)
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
    fun addToQueue(track: Track) {
        val controller = mediaController ?: return
        val extras = android.os.Bundle().apply {
            putLong("ALBUM_ID", track.albumId)
        }

        val mediaItem = MediaItem.Builder()
            .setMediaId(track.id.toString())
            .setUri(track.path)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setExtras(extras)
                    .build()
            )
            .build()

        controller.addMediaItem(mediaItem)
        println("DEBUG_SONIC: ${track.title} ajouté à la file d'attente !")
    }
}