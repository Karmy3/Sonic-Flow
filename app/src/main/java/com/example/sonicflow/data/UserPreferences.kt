package com.example.sonicflow.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.sonicflow.presentation.viewmodel.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
private val Context.dataStore by preferencesDataStore(name = "sonicflow_settings")

class UserPreferences(private val context: Context) {
    private val SORT_ORDER_KEY = stringPreferencesKey("sort_order")
    private val LAST_TRACK_ID_KEY = stringPreferencesKey("last_track_id")

    // Lire la dernière chanson
    val lastTrackId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[LAST_TRACK_ID_KEY]
    }

    // Sauvegarder la dernière chanson

    suspend fun saveLastTrack(trackId: String) {
        context.dataStore.edit { prefs ->
            prefs[LAST_TRACK_ID_KEY] = trackId
        }
    }
    val sortOrder: Flow<SortOrder> = context.dataStore.data.map { prefs ->
        val savedName = prefs[SORT_ORDER_KEY] ?: SortOrder.ARTIST_AZ.name
        try {
            SortOrder.valueOf(savedName)
        } catch (_: Exception) {
            SortOrder.ARTIST_AZ
        }
    }

    suspend fun saveSortOrder(order: SortOrder) {
        context.dataStore.edit { prefs ->
            prefs[SORT_ORDER_KEY] = order.name
        }
    }
}