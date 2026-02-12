package com.example.sonicflow.data.dataSources.local.room.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.sonicflow.data.dataSources.local.room.dao.PlaylistDao
import com.example.sonicflow.data.dataSources.local.room.dao.UserDao
import com.example.sonicflow.data.dataSources.local.room.entities.UserEntity
import com.example.sonicflow.data.dataSources.local.room.entities.TrackEntity
import com.example.sonicflow.data.dataSources.local.room.entities.PlaylistEntity
import com.example.sonicflow.data.dataSources.local.room.entities.PlaylistTrackCrossRef

@Database(
    entities = [
        UserEntity::class,
        TrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SonicFlowDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun playlistDao(): PlaylistDao
}