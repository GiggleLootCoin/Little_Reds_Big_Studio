package com.littleredbigstudio.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.littleredbigstudio.model.CreatorProfile
import com.littleredbigstudio.model.StudioPersistedState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "little_reds_studio_prefs",
)

class StudioRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateKey = stringPreferencesKey("studio_state_v1")

    val stateFlow: Flow<StudioPersistedState> = context.studioDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val raw = prefs[stateKey]
            if (raw.isNullOrBlank()) {
                StudioPersistedState()
            } else {
                runCatching { json.decodeFromString<StudioPersistedState>(raw) }
                    .getOrDefault(StudioPersistedState())
                    .let { state ->
                        if (state.profile.websiteUrl.isBlank()) {
                            state.copy(
                                profile = state.profile.copy(
                                    websiteUrl = CreatorProfile.DEFAULT_WEBSITE_URL,
                                ),
                            )
                        } else {
                            state
                        }
                    }
            }
        }

    suspend fun save(state: StudioPersistedState) {
        val encoded = json.encodeToString(state)
        context.studioDataStore.edit { prefs ->
            prefs[stateKey] = encoded
        }
    }
}
