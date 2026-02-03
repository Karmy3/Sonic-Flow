package com.example.sonicflow.data.dataSources.local.room.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.sonicflow.data.dataSources.local.room.dao.UserDao
import com.example.sonicflow.data.dataSources.local.room.entities.UserEntity

@Database(entities = [UserEntity::class], version = 1, exportSchema = false)
abstract class SonicFlowDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}