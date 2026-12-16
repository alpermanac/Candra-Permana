package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CalculationMethod
import com.example.model.PrayerName
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "daarut_tazkia_prefs")

data class UserPreferences(
    val selectedCityId: String = "jakarta_selatan",
    val useCustomGps: Boolean = false,
    val customLat: Double = -6.2615,
    val customLon: Double = 106.8106,
    val customCityName: String = "Lokasi GPS",
    val calculationMethod: CalculationMethod = CalculationMethod.KEMENAG_RI,
    val ihtiyatEnabled: Boolean = true,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val prayerReminders: Map<PrayerName, Boolean> = mapOf(
        PrayerName.SUBUH to true,
        PrayerName.DZUHUR to true,
        PrayerName.ASHAR to true,
        PrayerName.MAGHRIB to true,
        PrayerName.ISYA to true
    ),
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val selectedDzikirId: String = "subhanallah",
    val bookmarkedAnnouncementIds: Set<String> = emptySet()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val USE_CUSTOM_GPS = booleanPreferencesKey("use_custom_gps")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_CITY_NAME = stringPreferencesKey("custom_city_name")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val IHTIYAT_ENABLED = booleanPreferencesKey("ihtiyat_enabled")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val REMINDER_SUBUH = booleanPreferencesKey("reminder_subuh")
        val REMINDER_DZUHUR = booleanPreferencesKey("reminder_dzuhur")
        val REMINDER_ASHAR = booleanPreferencesKey("reminder_ashar")
        val REMINDER_MAGHRIB = booleanPreferencesKey("reminder_maghrib")
        val REMINDER_ISYA = booleanPreferencesKey("reminder_isya")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val SELECTED_DZIKIR_ID = stringPreferencesKey("selected_dzikir_id")
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_announcement_ids")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val methodName = prefs[Keys.CALCULATION_METHOD]
        val method = CalculationMethod.entries.firstOrNull { it.name == methodName }
            ?: CalculationMethod.KEMENAG_RI

        val themeName = prefs[Keys.THEME_PREFERENCE]
        val theme = ThemePreference.entries.firstOrNull { it.name == themeName }
            ?: ThemePreference.SYSTEM

        UserPreferences(
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "jakarta_selatan",
            useCustomGps = prefs[Keys.USE_CUSTOM_GPS] ?: false,
            customLat = prefs[Keys.CUSTOM_LAT] ?: -6.2615,
            customLon = prefs[Keys.CUSTOM_LON] ?: 106.8106,
            customCityName = prefs[Keys.CUSTOM_CITY_NAME] ?: "Lokasi Terdeteksi",
            calculationMethod = method,
            ihtiyatEnabled = prefs[Keys.IHTIYAT_ENABLED] ?: true,
            themePreference = theme,
            prayerReminders = mapOf(
                PrayerName.SUBUH to (prefs[Keys.REMINDER_SUBUH] ?: true),
                PrayerName.DZUHUR to (prefs[Keys.REMINDER_DZUHUR] ?: true),
                PrayerName.ASHAR to (prefs[Keys.REMINDER_ASHAR] ?: true),
                PrayerName.MAGHRIB to (prefs[Keys.REMINDER_MAGHRIB] ?: true),
                PrayerName.ISYA to (prefs[Keys.REMINDER_ISYA] ?: true)
            ),
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            selectedDzikirId = prefs[Keys.SELECTED_DZIKIR_ID] ?: "subhanallah",
            bookmarkedAnnouncementIds = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
        )
    }

    suspend fun selectCity(cityId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_CITY_ID] = cityId
            prefs[Keys.USE_CUSTOM_GPS] = false
        }
    }

    suspend fun setCustomGpsLocation(lat: Double, lon: Double, label: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_CUSTOM_GPS] = true
            prefs[Keys.CUSTOM_LAT] = lat
            prefs[Keys.CUSTOM_LON] = lon
            prefs[Keys.CUSTOM_CITY_NAME] = label
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CALCULATION_METHOD] = method.name
        }
    }

    suspend fun setIhtiyatEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IHTIYAT_ENABLED] = enabled
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PREFERENCE] = theme.name
        }
    }

    suspend fun togglePrayerReminder(prayer: PrayerName) {
        val key = when (prayer) {
            PrayerName.SUBUH -> Keys.REMINDER_SUBUH
            PrayerName.DZUHUR -> Keys.REMINDER_DZUHUR
            PrayerName.ASHAR -> Keys.REMINDER_ASHAR
            PrayerName.MAGHRIB -> Keys.REMINDER_MAGHRIB
            PrayerName.ISYA -> Keys.REMINDER_ISYA
            else -> return
        }
        context.dataStore.edit { prefs ->
            val current = prefs[key] ?: true
            prefs[key] = !current
        }
    }

    suspend fun updateTasbihState(count: Int, target: Int? = null, dzikirId: String? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBIH_COUNT] = count
            if (target != null) prefs[Keys.TASBIH_TARGET] = target
            if (dzikirId != null) prefs[Keys.SELECTED_DZIKIR_ID] = dzikirId
        }
    }

    suspend fun toggleBookmarkAnnouncement(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS] ?: emptySet()
            prefs[Keys.BOOKMARKED_IDS] = if (id in current) current - id else current + id
        }
    }
}
