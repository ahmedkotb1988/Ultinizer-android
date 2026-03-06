package com.ultinizer.app.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.ultinizer.app.data.remote.dto.auth.HouseholdDto
import com.ultinizer.app.data.remote.dto.auth.UserDto
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ultinizer_prefs")

@Singleton
class PreferencesStorage @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
) {
    private val dataStore = context.dataStore

    val themeMode: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_THEME_MODE] ?: "system"
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode
        }
    }

    val biometricEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_BIOMETRIC_ENABLED] ?: false
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun getBiometricEnabled(): Boolean {
        return dataStore.data.first()[KEY_BIOMETRIC_ENABLED] ?: false
    }

    suspend fun getCachedUser(): UserDto? {
        val jsonStr = dataStore.data.first()[KEY_CACHED_USER] ?: return null
        return try {
            json.decodeFromString<UserDto>(jsonStr)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun setCachedUser(user: UserDto) {
        dataStore.edit { prefs ->
            prefs[KEY_CACHED_USER] = json.encodeToString(user)
        }
    }

    suspend fun clearCachedUser() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_CACHED_USER)
            prefs.remove(KEY_CACHED_HOUSEHOLD)
        }
    }

    suspend fun getCachedHousehold(): HouseholdDto? {
        val jsonStr = dataStore.data.first()[KEY_CACHED_HOUSEHOLD] ?: return null
        return try {
            json.decodeFromString<HouseholdDto>(jsonStr)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun setCachedHousehold(household: HouseholdDto) {
        dataStore.edit { prefs ->
            prefs[KEY_CACHED_HOUSEHOLD] = json.encodeToString(household)
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    companion object {
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        private val KEY_CACHED_USER = stringPreferencesKey("cached_user")
        private val KEY_CACHED_HOUSEHOLD = stringPreferencesKey("cached_household")
    }
}
