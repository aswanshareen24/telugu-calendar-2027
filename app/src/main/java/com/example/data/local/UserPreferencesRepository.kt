package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.TextSizePreset
import com.example.model.ThemeMode
import com.example.model.TimeFormatMode
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "telugu_calendar_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val TIME_FORMAT = stringPreferencesKey("time_format")
        val CITY_ID = stringPreferencesKey("city_id")
        val USE_CUSTOM_LOCATION = booleanPreferencesKey("use_custom_location")
        val CUSTOM_LOC_NAME = stringPreferencesKey("custom_loc_name")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_IS_GPS = booleanPreferencesKey("custom_is_gps")
    }

    val preferences: Flow<UserPreferences> = context.userPrefsDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.entries.firstOrNull { it.code == prefs[Keys.LANGUAGE] } ?: AppLanguage.TELUGU,
            themeMode = ThemeMode.entries.firstOrNull { it.key == prefs[Keys.THEME_MODE] } ?: ThemeMode.LIGHT,
            textSize = TextSizePreset.entries.firstOrNull { it.key == prefs[Keys.TEXT_SIZE] } ?: TextSizePreset.NORMAL,
            timeFormat = TimeFormatMode.entries.firstOrNull { it.key == prefs[Keys.TIME_FORMAT] } ?: TimeFormatMode.TRADITIONAL,
            cityId = prefs[Keys.CITY_ID] ?: "hyderabad",
            useCustomLocation = prefs[Keys.USE_CUSTOM_LOCATION] ?: false,
            customLocationName = prefs[Keys.CUSTOM_LOC_NAME] ?: "",
            customLat = prefs[Keys.CUSTOM_LAT] ?: 17.3850,
            customLon = prefs[Keys.CUSTOM_LON] ?: 78.4867,
            customIsGps = prefs[Keys.CUSTOM_IS_GPS] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.userPrefsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setTextSize(preset: TextSizePreset) {
        context.userPrefsDataStore.edit { it[Keys.TEXT_SIZE] = preset.key }
    }

    suspend fun setTimeFormat(format: TimeFormatMode) {
        context.userPrefsDataStore.edit { it[Keys.TIME_FORMAT] = format.key }
    }

    suspend fun setCityId(cityId: String) {
        context.userPrefsDataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.USE_CUSTOM_LOCATION] = false
        }
    }

    suspend fun setCustomLocation(name: String, lat: Double, lon: Double, isGps: Boolean) {
        context.userPrefsDataStore.edit {
            it[Keys.USE_CUSTOM_LOCATION] = true
            it[Keys.CUSTOM_LOC_NAME] = name
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LON] = lon
            it[Keys.CUSTOM_IS_GPS] = isGps
        }
    }
}
