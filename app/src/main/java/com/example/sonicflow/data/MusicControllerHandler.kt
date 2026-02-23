package com.example.sonicflow.data

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.MusicRepository
import com.example.sonicflow.domain.repository.WaveformRepository
import com.example.sonicflow.service.MusicService
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

@Singleton
class MusicControllerHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MusicRepository,
    private val userPreferences: UserPreferences,
    private val waveformRepository: WaveformRepository
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var controller: MediaController? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack = _currentTrack.asStateFlow()

    private val _currentWaveform = MutableStateFlow<List<Float>>(emptyList())
    val currentWaveform = _currentWaveform.asStateFlow()

    // --- LA PIÈCE MANQUANTE : PROGRESSION ---
    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition = _currentPosition.asStateFlow()

    init {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

        controllerFuture.addListener({
            controller = controllerFuture.get()
            setupController()
            startProgressUpdate()

            // COROUTINE POUR CHARGER LE MINI-PLAYER AU DÉMARRAGE
            scope.launch {
                userPreferences.lastTrackId.collect { id ->
                    if (id != null && _currentTrack.value == null) {
                        val trackFromDb = repository.getTrackById(id)
                        trackFromDb?.let { track ->
                            _currentTrack.value = track
                            setInitialTrack(track)
                            // Charger aussi la waveform pour que le mini-player soit complet
                            _currentWaveform.value = waveformRepository.getWaveform(track)
                        }
                    }
                }
            }
        }, MoreExecutors.directExecutor())
    }

    private fun setupController() {
        controller?.repeatMode = Player.REPEAT_MODE_ALL
        controller?.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                _isPlaying.value = playing
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                mediaItem?.let { item ->
                    val trackId = item.mediaId.toLongOrNull() ?: return@let
                    scope.launch {
                        userPreferences.saveLastTrack(trackId)
                        val trackFromDb = repository.getTrackById(trackId)
                        trackFromDb?.let { updatedTrack ->
                            _currentTrack.value = updatedTrack
                            _currentWaveform.value = emptyList()
                            _currentWaveform.value = waveformRepository.getWaveform(updatedTrack)
                        }
                    }
                }
            }
        })
    }

    private fun startProgressUpdate() {
        scope.launch {
            while (true) {
                controller?.let {
                    if (it.isPlaying) {
                        _currentPosition.value = it.currentPosition
                    }
                }
                delay(500) // Mise à jour 2 fois par seconde pour la fluidité
            }
        }
    }
    private fun createMediaItem(track: Track): MediaItem {
        return MediaItem.Builder()
            .setMediaId(track.id.toString())
            .setUri(track.path)
            .setMediaMetadata(MediaMetadata.Builder()
                .setTitle(track.title)
                .setArtist(track.artist)
                .setAlbumTitle(track.album)
                .build())
            .build()
    }

    fun pause() {
        controller?.pause()
        _isPlaying.value = false
    }
    fun skipNext() { controller?.seekToNext() }

    fun skipPrev() { controller?.seekToPrevious() }

    fun seekTo(position: Long) {
        controller?.seekTo(position)
    }

    fun addToQueue(track: Track) {
        controller?.addMediaItem(createMediaItem(track))
    }

    // 1. On simplifie pour charger la liste et c'est tout
    fun playTrackList(tracks: List<Track>, startIndex: Int) {
        val pc = controller ?: return
        val items = tracks.map { createMediaItem(it) }

        pc.setMediaItems(items, startIndex, 0L) // Charge TOUT et va à l'INDEX
        pc.prepare()
        pc.play()

        _currentTrack.value = tracks[startIndex]
    }

    // 2. On empêche resume d'écraser la liste existante
    fun resume() {
        val pc = controller ?: return

        // Si on a déjà des morceaux dans le lecteur, on fait juste Play
        if (pc.mediaItemCount > 0) {
            if (pc.playbackState == Player.STATE_IDLE) pc.prepare()
            pc.play()
        } else if (_currentTrack.value != null) {
            // Seulement si le lecteur est vide on lui donne un morceau
            val item = createMediaItem(_currentTrack.value!!)
            pc.setMediaItem(item)
            pc.prepare()
            pc.play()
        }
    }

    // 3. On sécurise l'initialisation pour ne pas bloquer le Next/Prev
    fun setInitialTrack(track: Track?) {
        if (track == null || controller == null) return
        val pc = controller!!

        // Si on a déjà une liste chargée, on ne touche à rien pour ne pas la casser
        if (pc.mediaItemCount > 0) return

        _currentTrack.value = track
        val mediaItem = createMediaItem(track)
        pc.setMediaItem(mediaItem)
        pc.prepare()
    }
}