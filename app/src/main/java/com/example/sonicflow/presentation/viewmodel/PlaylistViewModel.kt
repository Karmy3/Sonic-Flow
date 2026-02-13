package com.example.sonicflow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonicflow.data.MusicControllerHandler
import com.example.sonicflow.data.UserPreferences
import com.example.sonicflow.data.dataSources.local.room.entities.PlaylistWithTracks
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.AuthRepository
import com.example.sonicflow.domain.repository.MusicRepository
import com.example.sonicflow.domain.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val musicHandler: MusicControllerHandler,
    private val repository: PlaylistRepository,
    private val userRepository: AuthRepository,
    private val musicRepository: MusicRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _playlistTracks = MutableStateFlow<List<Track>>(emptyList())
    val playlistTracks = _playlistTracks.asStateFlow()
    private var loadJob: kotlinx.coroutines.Job? = null
    val isPlaying = musicHandler.isPlaying
    val currentTrack = musicHandler.currentTrack
    val currentUser = userRepository.getLoggedInUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    @OptIn(ExperimentalCoroutinesApi::class)
    val allPlaylists = currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getPlaylists(user.id.toLong())
            } else {
                flowOf(emptyList())
            }
        }
        .combine(_searchQuery) { playlists, query ->
            if (query.isBlank()) {
                playlists.sortedBy { it.name.lowercase() }
            } else {
                playlists.filter { it.name.contains(query, ignoreCase = true) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _allMusicTracks = MutableStateFlow<List<Track>>(emptyList())
    val allMusicTracks = _allMusicTracks.asStateFlow()

    init {
        loadAllMusic()
    }

    private fun loadAllMusic() {
        viewModelScope.launch {
            _allMusicTracks.value = musicRepository.getAllAudioFiles()
        }
    }
    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun createPlaylist(name: String, onCreated: (Long) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val newId = repository.createPlaylist(name,user.id.toLong()) // On récupère l'ID
            onCreated(newId)
        }
    }
    fun addTrackToPlaylist(track: Track, playlistId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.addTrackToPlaylist(track,playlistId )
                println("DEBUG: Track ${track.id} add to playlist $playlistId")
                loadTracks(playlistId)
            } catch (e: Exception) {
                println("DEBUG: Error while adding : ${e.message}")
            }
        }
    }

    fun loadTracks(playlistId: Long) {
        println("DEBUG: Chargement de la playlist ID: $playlistId")
        loadJob?.cancel()
        loadJob = viewModelScope.launch(Dispatchers.IO)  {
            repository.getTracksForPlaylist(playlistId).collect { tracks ->
                _playlistTracks.value = tracks
            }
        }
    }

    fun playTrack(track: Track, tracks: List<Track>) {
        val currentlyPlaying = currentTrack.value

        if (currentlyPlaying?.id == track.id && isPlaying.value) {
            musicHandler.pause()
        } else {
            musicHandler.playTrack(track, tracks)
        }
    }

    fun removeTrackFromPlaylist(track: Track, playlistId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.removeTrackFromPlaylist(track.id, playlistId)
                loadTracks(playlistId)
                println("DEBUG: Track ${track.id} removed from playlist $playlistId")
            } catch (e: Exception) {
                println("DEBUG: Error while removing: ${e.message}")
            }
        }
    }

    fun renamePlaylist(playlistId: Long, newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.renamePlaylist(playlistId, newName)
        }
    }

    fun deletePlaylist(playlistId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deletePlaylist(playlistId)
            withContext(Dispatchers.Main) {
                onSuccess()
            }
        }
    }

    fun updatePlaylistImage(playlistId: Long, uri: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val playlist = repository.getPlaylistById(playlistId)
            repository.updatePlaylist(playlist.copy(playlistImageUri = uri))
        }
    }

    fun getPlaylistDetails(playlistId: Long): Flow<PlaylistWithTracks> {
        return repository.getPlaylistWithTracks(playlistId)
    }

    fun playTrackFromPlaylist(track: Track) {
        val tracksInThisPlaylist = _playlistTracks.value
        // On envoie la liste restreinte au handler
        musicHandler.playTrack(track, tracksInThisPlaylist)
    }

    fun previewTrackBeforeAdding(track: Track, allAvailableTracks: List<Track>) {
        // Ici on envoie la liste complète car on est dans le mode "Recherche/Ajout"
        musicHandler.playTrack(track, allAvailableTracks)
    }

}