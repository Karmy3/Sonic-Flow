package com.example.sonicflow.data.dataSources.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sonicflow.data.dataSources.local.room.entities.WaveformEntity

@Dao
interface WaveformDao {
    @Query("SELECT * FROM waveform_table WHERE trackId = :id")
    suspend fun getWaveform(id: Long): WaveformEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWaveform(entity: WaveformEntity)
}