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
import com.example.sonicflow.domain.model.toMediaItem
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

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack = _currentTrack.asStateFlow()

    init {
        controllerFuture.addListener({
            controller = controllerFuture.get()
            pendingInitialTrack?.let { track ->
                setInitialTrack(track)
                pendingInitialTrack = null
            }

            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                    _isPlaying.value = isPlayingNow
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    mediaItem?.let { item ->
                        _currentTrack.value = _currentTrack.value?.copy(
                            title = item.mediaMetadata.title.toString(),
                            artist = item.mediaMetadata.artist.toString()
                        )
                    }
                }
            })
        }, MoreExecutors.directExecutor())
    }

    fun pause() { controller?.pause() }
    fun stop() { controller?.stop() }

    // Le "= null" est la clé : il permet d'appeler la fonction avec 1 ou 2 arguments
    fun playTrack(track: Track, tracks: List<Track>? = null) {
        val pc = controller ?: return

        if (tracks != null) {
            // SCÉNARIO : On change de contexte (Playlist ou Home)
            // On remplace TOUTE la file d'attente par la nouvelle liste
            val mediaItems = tracks.map { t ->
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
            val startIndex = tracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

            pc.setMediaItems(mediaItems, startIndex, 0L)
        } else {
            // SCÉNARIO : On est dans le PlayerScreen (on ne veut pas changer la liste)
            // On cherche juste si le morceau existe déjà dans la file actuelle
            val currentQueueCount = pc.mediaItemCount
            var found = false
            for (i in 0 until currentQueueCount) {
                if (pc.getMediaItemAt(i).mediaId == track.id.toString()) {
                    pc.seekTo(i, 0L)
                    found = true
                    break
                }
            }

            if (!found) {
                pc.setMediaItem(track.toMediaItem())
            }
        }

        pc.prepare()
        pc.play()
        _currentTrack.value = track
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

    // Fonctions pour les boutons de l'interface
    fun skipToNext() { controller?.seekToNext() }
    fun skipToPrevious() { controller?.seekToPrevious() }
}