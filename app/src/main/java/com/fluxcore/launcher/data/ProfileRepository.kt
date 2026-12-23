package com.fluxcore.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore by preferencesDataStore(name = "flux_core_profile")

data class LauncherPreferences(
    val nickname: String = "",
    val graphics: String = "Balanced",
    val autoUpdate: Boolean = true,
    val serverAddress: String = "",
)

class ProfileRepository(private val context: Context) {
    private val nicknameKey = stringPreferencesKey("nickname")
    private val graphicsKey = stringPreferencesKey("graphics")
    private val autoUpdateKey = booleanPreferencesKey("auto_update")
    private val serverAddressKey = stringPreferencesKey("server_address")

    val preferences: Flow<LauncherPreferences> = context.profileDataStore.data.map { prefs ->
        LauncherPreferences(
            nickname = prefs[nicknameKey].orEmpty(),
            graphics = prefs[graphicsKey] ?: "Balanced",
            autoUpdate = prefs[autoUpdateKey] ?: true,
            serverAddress = prefs[serverAddressKey].orEmpty(),
        )
    }

    suspend fun saveNickname(nickname: String) {
        context.profileDataStore.edit { it[nicknameKey] = nickname.trim() }
    }

    suspend fun saveGraphics(profile: String) {
        context.profileDataStore.edit { it[graphicsKey] = profile }
    }

    suspend fun saveAutoUpdate(enabled: Boolean) {
        context.profileDataStore.edit { it[autoUpdateKey] = enabled }
    }

    suspend fun saveServerAddress(address: String) {
        context.profileDataStore.edit { it[serverAddressKey] = address.trim() }
    }
}
