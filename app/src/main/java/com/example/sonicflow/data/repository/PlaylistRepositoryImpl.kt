package com.example.sonicflow.data.repository

import com.example.sonicflow.data.dataSources.local.room.dao.PlaylistDao
import com.example.sonicflow.data.dataSources.local.room.entities.PlaylistEntity
import com.example.sonicflow.data.dataSources.local.room.entities.PlaylistTrackCrossRef
import com.example.sonicflow.data.dataSources.local.room.entities.PlaylistWithTracks
import com.example.sonicflow.domain.model.Playlist
import com.example.sonicflow.data.mapper.toDomain
import com.example.sonicflow.data.mapper.toEntity
import com.example.sonicflow.domain.model.Track
import com.example.sonicflow.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {
    // 1.
    override fun getPlaylists(userId: Long): Flow<List<Playlist>> {
        return playlistDao.getPlaylistsForUser(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    // 2. Implémente la création de playlist
    override suspend fun createPlaylist(name: String, userId: Long): Long {
        val entity = PlaylistEntity(playlistName = name, ownerId = userId)
        return playlistDao.createPlaylist(entity)
    }

    // 3. Implémente l'ajout de morceau
    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) {
        playlistDao.insertTrack(track.toEntity())

        val crossRef = PlaylistTrackCrossRef(playlistId = playlistId, trackId = track.id)
        playlistDao.addTrackToPlaylist(crossRef)
    }

    // 4.
    override fun getTracksForPlaylist(playlistId: Long): Flow<List<Track>> {
        return playlistDao.getPlaylistWithTracks(playlistId).map { playlistWithTracks ->
            playlistWithTracks?.tracks?.map { it.toDomain() } ?: emptyList()
        }
    }

    override suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) {
        val crossRef = PlaylistTrackCrossRef(
            playlistId = playlistId,
            trackId = trackId
        )
        playlistDao.removeTrackFromPlaylist(crossRef)
    }

    override suspend fun renamePlaylist(playlistId: Long, newName: String) {
        val playlist = playlistDao.getPlaylistById(playlistId)
        playlistDao.updatePlaylist(playlist.copy(playlistName = newName))
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        val playlist = playlistDao.getPlaylistById(playlistId)
        playlistDao.deletePlaylist(playlist)
    }

    override suspend fun updatePlaylistImage(playlistId: Long, playlistImageUri: String) {
        val playlistEntity = playlistDao.getPlaylistById(playlistId)
        val updatedPlaylist = playlistEntity.copy(playlistImageUri = playlistImageUri)
        playlistDao.updatePlaylist(updatedPlaylist)
    }

    override suspend fun getPlaylistById(playlistId: Long): PlaylistEntity {
        return playlistDao.getPlaylistById(playlistId)
    }

    override suspend fun updatePlaylist(playlist: PlaylistEntity) {
        playlistDao.updatePlaylist(playlist)
    }

    override fun getPlaylistWithTracks(playlistId: Long): Flow<PlaylistWithTracks> {
        return playlistDao.getPlaylistWithTracks(playlistId)
    }
}