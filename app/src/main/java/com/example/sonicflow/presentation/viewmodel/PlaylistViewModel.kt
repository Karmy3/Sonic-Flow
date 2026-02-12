package com.example.sonicflow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val repository: PlaylistRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _playlistTracks = MutableStateFlow<List<Track>>(emptyList())
    val playlistTracks = _playlistTracks.asStateFlow()
    private var loadJob: kotlinx.coroutines.Job? = null

    // On combine la recherche et les données de Room
    val allPlaylists = _searchQuery
        .combine(repository.getPlaylists()) { query, list ->
            if (query.isBlank()) list.sortedBy { it.name.lowercase() }
            else list.filter { it.name.contains(query, ignoreCase = true) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun createPlaylist(name: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val newId = repository.createPlaylist(name) // On récupère l'ID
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
        loadJob = viewModelScope.launch {
            repository.getTracksForPlaylist(playlistId).collect { tracks ->
                _playlistTracks.value = tracks
            }
        }
    }

}