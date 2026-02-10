package com.example.sonicflow.presentation.viewmodel

import android.app.Application
import android.content.ContentUris
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sonicflow.domain.model.Album
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import androidx.lifecycle.map
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MusicRepository,
    application: Application // On injecte l'application pour avoir accès au contentResolver
) : AndroidViewModel(application) { // On hérite de AndroidViewModel

    private val _tracks = MutableLiveData<List<Track>>(emptyList())
    val tracks: LiveData<List<Track>> = _tracks

    // 1. Définir l'espion (l'observateur)
    private val observer = object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            super.onChange(selfChange)
            // Dès que le téléphone détecte un changement, on recharge la liste
            loadMusic()
        }
    }

    init {
        // 2. Pour enregistrer l'espion au démarrage
        application.contentResolver.registerContentObserver(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            true,
            observer
        )
        loadMusic()
    }

    // 3. Pour ettoyer quand on ferme l'écran
    override fun onCleared() {
        super.onCleared()
        getApplication<Application>().contentResolver.unregisterContentObserver(observer)
    }

    fun loadMusic() {
        viewModelScope.launch(Dispatchers.IO) {
            val rawTracks = repository.getAllAudioFiles()

            val enrichedTracks = rawTracks.map { track ->
                // CORRECTION : On passe l'ID et non le PATH
                val bitmap = getAlbumArt(track.id)
                track.copy(artwork = bitmap)
            }

            withContext(Dispatchers.Main) {
                _tracks.value = enrichedTracks
            }
        }
    }

    private fun getAlbumArt(trackId: Long): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    trackId
                )
                // On demande une miniature de 300x300 (suffisant et léger)
                getApplication<Application>().contentResolver.loadThumbnail(uri, Size(300, 300), null)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    val albums = tracks.map { allTracks ->
        allTracks?.groupBy { it.album }?.map { (albumName, trackList) ->
            Album(
                name = albumName ?: "Unknown Album",
                artist = trackList.firstOrNull()?.artist ?: "Unknown Artist",
                trackCount = trackList.size,
                tracks = trackList
            )
        }?.sortedBy { it.name } ?: emptyList()
    }

}