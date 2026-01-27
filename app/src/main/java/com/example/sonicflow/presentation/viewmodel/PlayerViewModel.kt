package com.example.sonicflow.presentation.viewmodel

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import android.content.ComponentName
import android.content.Context
import androidx.lifecycle.ViewModel
import com.google.common.util.concurrent.ListenableFuture
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.service.MusicService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class PlayerViewModel @Inject constructor() : ViewModel() {
    private var browserFuture: ListenableFuture<MediaController>? = null
    private val mediaController: MediaController? get() = if (browserFuture?.isDone == true) browserFuture?.get() else null

    fun setupController(context: Context) {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        browserFuture = MediaController.Builder(context, sessionToken).buildAsync()
    }

    fun playTrack(track: Track) {
        val controller = mediaController ?: return
        val mediaItem = MediaItem.Builder()
            .setMediaId(track.id.toString())
            .setUri(track.path) // Le chemin local du MP3
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .build()
            )
            .build()

        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
    }

    override fun onCleared() {
        super.onCleared()
        browserFuture?.let { MediaController.releaseFuture(it) }
    }
}