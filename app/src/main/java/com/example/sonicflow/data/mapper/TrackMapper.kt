package com.example.sonicflow.data.mapper

import com.example.sonicflow.data.dataSources.local.room.entities.TrackEntity
import com.example.sonicflow.domain.model.Track

// Convertit une Entité (Base de données) en modèle Domain (UI)
fun TrackEntity.toDomain(): Track {
    return Track(
        id = id,
        title = title,
        artist = artist,
        path = path,
        duration = duration,
        album = album,
        albumId = albumId
    )
}

// Convertir un modèle Domain en Entité (pour l'insérer dans la base)
fun Track.toEntity(): TrackEntity {
    return TrackEntity(
        id = id,
        title = title,
        artist = artist,
        path = path,
        duration = duration,
        album = album,
        albumId = albumId
    )
}