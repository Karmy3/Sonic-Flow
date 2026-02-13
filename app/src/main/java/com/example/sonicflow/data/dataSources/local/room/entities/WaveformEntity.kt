package com.example.sonicflow.data.dataSources.local.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "waveform_table")
data class WaveformEntity(
    @PrimaryKey val trackId: Long,
    val amplitudesJson: String
)