package com.example.sonicflow.service

import android.content.Intent
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MusicService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player?.playWhenReady == false || player?.mediaItemCount == 0) {
            stopSelf()
        }
    }

    // Cette méthode est appelée par Android quand le service démarre
    override fun onCreate() {
        super.onCreate()
        // On crée le lecteur audio (ExoPlayer)
        val player = ExoPlayer.Builder(this).build()
        // On lie le lecteur à une session (pour la notification et l'écran de verrouillage)
        mediaSession = MediaSession.Builder(this, player).build()
    }

    // Permet aux autres parties de l'app de contrôler la musique
    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    // On libère la mémoire quand on arrête l'app
    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }

        super.onDestroy()
    }
}