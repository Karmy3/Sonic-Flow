package com.example.sonicflow.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MusicRepository
) : ViewModel() {

    private val _tracks = MutableLiveData(emptyList<Track>())
    val tracks: LiveData<List<Track>> = _tracks

    init {
        loadMusic()
    }

    fun loadMusic() {
        viewModelScope.launch {
            _tracks.value = repository.getAllAudioFiles()
        }
    }
}