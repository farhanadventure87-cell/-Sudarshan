package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sudarshanDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sudarshan_prefs"
)

data class AppPreferences(
    val activeUserId: String? = null,
    val useCandleChart: Boolean = true,
    val showMovingAverage: Boolean = true,
    val alertsEnabled: Boolean = true,
    val simulatedReplayEnabled: Boolean = false
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val USE_CANDLE_CHART = booleanPreferencesKey("use_candle_chart")
        val SHOW_MA = booleanPreferencesKey("show_moving_average")
        val ALERTS_ENABLED = booleanPreferencesKey("alerts_enabled")
        val SIMULATED_REPLAY = booleanPreferencesKey("simulated_replay_enabled")
    }

    val preferencesFlow: Flow<AppPreferences> = context.sudarshanDataStore.data.map { prefs ->
        AppPreferences(
            activeUserId = prefs[Keys.ACTIVE_USER_ID]?.takeIf { it.isNotBlank() },
            useCandleChart = prefs[Keys.USE_CANDLE_CHART] ?: true,
            showMovingAverage = prefs[Keys.SHOW_MA] ?: true,
            alertsEnabled = prefs[Keys.ALERTS_ENABLED] ?: true,
            simulatedReplayEnabled = prefs[Keys.SIMULATED_REPLAY] ?: false
        )
    }

    suspend fun setActiveUserId(uid: String?) {
        context.sudarshanDataStore.edit { prefs ->
            if (uid.isNullOrBlank()) prefs.remove(Keys.ACTIVE_USER_ID)
            else prefs[Keys.ACTIVE_USER_ID] = uid
        }
    }

    suspend fun setUseCandleChart(enabled: Boolean) {
        context.sudarshanDataStore.edit { it[Keys.USE_CANDLE_CHART] = enabled }
    }

    suspend fun setShowMovingAverage(enabled: Boolean) {
        context.sudarshanDataStore.edit { it[Keys.SHOW_MA] = enabled }
    }

    suspend fun setAlertsEnabled(enabled: Boolean) {
        context.sudarshanDataStore.edit { it[Keys.ALERTS_ENABLED] = enabled }
    }

    suspend fun setSimulatedReplay(enabled: Boolean) {
        context.sudarshanDataStore.edit { it[Keys.SIMULATED_REPLAY] = enabled }
    }
}
