package com.example.sonicflow.presentation.viewmodel

import android.app.Application
import android.content.ContentUris
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sonicflow.domain.model.Album
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import androidx.lifecycle.map
import com.example.sonicflow.data.MusicControllerHandler
import com.example.sonicflow.data.UserPreferences
import com.example.sonicflow.domain.model.User
import com.example.sonicflow.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import javax.inject.Inject


enum class SortOrder {
    ARTIST_AZ,      // Artiste A-Z, puis Titre A-Z
    ARTIST_ZA,      // Artiste Z-A, puis Titre A-Z
    DATE_NEWEST,    // Plus récent en premier
    DATE_OLDEST     // Plus ancien en premier
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val userPreferences: UserPreferences,
    private val authRepository: AuthRepository,
    private val musicHandler: MusicControllerHandler,
    application: Application // On injecte l'application pour avoir accès au contentResolver
) : AndroidViewModel(application) { // On hérite de AndroidViewModel
    private val _tracks = MutableLiveData<List<Track>>(emptyList())
    private val _selectedTab = MutableStateFlow("Tracks")
    val selectedTab = _selectedTab.asStateFlow()

    fun onTabSelected(tab: String) {
        _selectedTab.value = tab
    }
    var currentSortOrder by mutableStateOf(SortOrder.ARTIST_AZ)
        private set
    var searchQuery by mutableStateOf("")
        private set

    // La liste que l'UI affiche
    val tracks = MediatorLiveData<List<Track>>().apply {
        addSource(_tracks) { refreshList() }
    }

    fun playTrack(track: Track) {
        val allTracks = tracks.value ?: emptyList()
        val index = allTracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

        musicHandler.playTrackList(allTracks, index)
    }

    fun playTrackFromList(track: Track, allTracks: List<Track>) {
        // On trouve la position de la chanson cliquée
        val index = allTracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

        // On envoie TOUTE la liste au MusicControllerHandler
        musicHandler.playTrackList(allTracks, index)
    }

    // 1. Définir l'espion (l'observateur)
    private val observer = object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            super.onChange(selfChange)
            // Dès que le téléphone détecte un changement, on recharge la liste
            loadMusic()
        }
    }

    //2.
    init {
        // 1. Garde ta gestion du MediaStore (Indispensable pour voir tes fichiers)
        application.contentResolver.registerContentObserver(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            true,
            observer
        )

        // 2. Garde ta gestion du tri (Indispensable pour l'affichage de la liste)
        viewModelScope.launch {
            userPreferences.sortOrder.collect { savedOrder ->
                currentSortOrder = savedOrder
                if (_tracks.value?.isEmpty() == true) {
                    loadMusic()
                } else {
                    refreshList()
                }
            }
        }

        // 3. AJOUTE cette partie pour la persistance de la chanson
        viewModelScope.launch {
            userPreferences.lastTrackId.collect { savedTrackId ->
                if (savedTrackId != null) {
                    val track = repository.getTrackById(savedTrackId)

                    musicHandler.setInitialTrack(track)
                }
            }
        }
    }

    // 3. Pour nettoyer quand on ferme l'écran
    override fun onCleared() {
        super.onCleared()
        getApplication<Application>().contentResolver.unregisterContentObserver(observer)
    }

    // Fonction pour changer le tri depuis l'UI
    fun setSortOrder(order: SortOrder) {
        currentSortOrder = order
        refreshList()

        viewModelScope.launch {
            userPreferences.saveSortOrder(order)
        }
    }

    fun loadMusic() {
        viewModelScope.launch(Dispatchers.IO) {
            val rawTracks = repository.getAllAudioFiles()
            withContext(Dispatchers.Main) {
                _tracks.value = rawTracks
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

    val albums: LiveData<List<Album>> = tracks.map { filteredTracks ->
        val albumList = filteredTracks.groupBy { it.album }
            .map { (albumName, trackList) ->
                Album(
                    name = albumName,
                    artist = trackList.firstOrNull()?.artist ?: "Unknown Artist",
                    trackCount = trackList.size,
                    tracks = trackList
                )
            }

        when (currentSortOrder) {
            SortOrder.ARTIST_AZ -> albumList.sortedBy { it.artist.lowercase() }
            SortOrder.ARTIST_ZA -> albumList.sortedByDescending { it.artist.lowercase() }
            SortOrder.DATE_NEWEST -> albumList.sortedByDescending { album ->
                album.tracks.firstOrNull()?.id ?: 0L
            }
            SortOrder.DATE_OLDEST -> albumList.sortedBy { album ->
                album.tracks.firstOrNull()?.id ?: 0L
            }
        }
    }

    private fun refreshList() {
        val baseList = _tracks.value ?: emptyList()
        val query = searchQuery

        val filteredList = if (searchQuery.isEmpty()) {
            baseList
        } else {
            baseList.filter { track ->
                track.title.contains(searchQuery, ignoreCase = true) ||
                        track.artist.contains(searchQuery, ignoreCase = true)
            }
        }

        tracks.value = when (currentSortOrder) {
            SortOrder.ARTIST_AZ -> {
                filteredList.sortedWith(compareBy({ it.artist.lowercase() }, { it.title.lowercase() }))
            }
            SortOrder.ARTIST_ZA -> {
                // Trie l'artiste en descendant, mais garde les titres de l'artiste en A-Z
                filteredList.sortedWith(compareByDescending<Track> { it.artist.lowercase() }.thenBy { it.title.lowercase() })
            }
            SortOrder.DATE_NEWEST -> {
                filteredList.sortedByDescending { it.id } // Supposant que l'ID augmente avec le temps
            }
            SortOrder.DATE_OLDEST -> {
                filteredList.sortedBy { it.id } // Du plus ancien (petit ID) au plus récent
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        refreshList() // On relance le filtrage/tri immédiatement
    }
    val currentUser: StateFlow<User?> = authRepository.getLoggedInUser()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
}