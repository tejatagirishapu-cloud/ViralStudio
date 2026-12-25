package com.viralstudio.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.viralstudio.app.domain.model.AppSettings
import com.viralstudio.app.domain.model.VideoLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "viral_studio_settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val EXPORT_RESOLUTION = stringPreferencesKey("export_resolution")
        val EXPORT_FPS = intPreferencesKey("export_fps")
        val LOCAL_ONLY = booleanPreferencesKey("local_only")
        val BACKEND_URL = stringPreferencesKey("backend_url")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.DEFAULT_LANGUAGE] ?: VideoLanguage.TELUGU.code
        val lang = VideoLanguage.entries.find { it.code == langCode } ?: VideoLanguage.TELUGU
        AppSettings(
            defaultLanguage = lang,
            exportResolution = prefs[Keys.EXPORT_RESOLUTION] ?: "1080x1920",
            exportFps = prefs[Keys.EXPORT_FPS] ?: 30,
            localOnlyMode = prefs[Keys.LOCAL_ONLY] ?: true,
            backendBaseUrl = prefs[Keys.BACKEND_URL] ?: ""
        )
    }

    suspend fun save(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_LANGUAGE] = settings.defaultLanguage.code
            prefs[Keys.EXPORT_RESOLUTION] = settings.exportResolution
            prefs[Keys.EXPORT_FPS] = settings.exportFps
            prefs[Keys.LOCAL_ONLY] = settings.localOnlyMode
            prefs[Keys.BACKEND_URL] = settings.backendBaseUrl
        }
    }
}
