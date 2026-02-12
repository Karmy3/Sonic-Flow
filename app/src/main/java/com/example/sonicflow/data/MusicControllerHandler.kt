package com.example.sonicflow.data

import android.content.ComponentName
import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.service.MusicService
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicControllerHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferences
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var pendingInitialTrack: Track? = null
    private var controller: MediaController? = null
    private val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
    private val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()
    // Dans MusicControllerHandler.kt
    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack = _currentTrack.asStateFlow()

    init {
        controllerFuture.addListener({
            // On récupère le contrôleur une fois qu'il est connecté au service
            controller = controllerFuture.get()

            pendingInitialTrack?.let { track ->
                setInitialTrack(track) // On charge le morceau qui attendait
                pendingInitialTrack = null // On vide la salle d'attente
            }

            // On écoute les changements d'état (Play/Pause) pour mettre à jour l'UI
            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                    _isPlaying.value = isPlayingNow
                }
            })
        }, MoreExecutors.directExecutor())
    }


    fun pause() {
        controller?.pause()
    }

    fun stop() {
        controller?.stop()
    }

    fun playTrack(track: Track) {
        val controller = controller ?: return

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

        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()

        // Sauvegarde automatique et persistante
        scope.launch {
            userPreferences.saveLastTrack(track.id.toString())
        }
    }

    fun setInitialTrack(track: Track) {
        _currentTrack.value = track

        val pc = controller
        if (pc == null) {
            pendingInitialTrack = track
            return
        }

        val mediaItem = MediaItem.Builder()
            .setMediaId(track.id.toString())
            .setUri(track.path)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .build()
            )
            .build()

        pc.setMediaItem(mediaItem)
        pc.prepare()
    }
}