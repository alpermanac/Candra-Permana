package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MosqueContentRepository
import com.example.data.UserPreferences
import com.example.data.UserPreferencesRepository
import com.example.domain.CompassReading
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QiblaSensorHelper
import com.example.model.AnnouncementCategory
import com.example.model.CalculationMethod
import com.example.model.CityPreset
import com.example.model.DzikirPreset
import com.example.model.InfaqProgram
import com.example.model.MosqueAnnouncement
import com.example.model.PrayerName
import com.example.model.PrayerScheduleDay
import com.example.model.ThemePreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

data class DaarutTazkiaUiState(
    val schedule: PrayerScheduleDay,
    val preferences: UserPreferences,
    val cities: List<CityPreset>,
    val selectedCity: CityPreset,
    val allAnnouncements: List<MosqueAnnouncement>,
    val filteredAnnouncements: List<MosqueAnnouncement>,
    val selectedCategory: AnnouncementCategory,
    val searchQuery: String,
    val showBookmarksOnly: Boolean,
    val selectedAnnouncement: MosqueAnnouncement?,
    val infaqPrograms: List<InfaqProgram>,
    val dzikirPresets: List<DzikirPreset>,
    val activeDzikir: DzikirPreset,
    val compassReading: CompassReading,
    val showCityPickerSheet: Boolean,
    val showSettingsSheet: Boolean,
    val isDetectingLocation: Boolean,
    val snackbarMessage: String?
)

class DaarutTazkiaViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val qiblaSensorHelper = QiblaSensorHelper(application)

    private val selectedCategory = MutableStateFlow(AnnouncementCategory.SEMUA)
    private val searchQuery = MutableStateFlow("")
    private val showBookmarksOnly = MutableStateFlow(false)
    private val selectedAnnouncement = MutableStateFlow<MosqueAnnouncement?>(null)
    private val showCityPickerSheet = MutableStateFlow(false)
    private val showSettingsSheet = MutableStateFlow(false)
    private val isDetectingLocation = MutableStateFlow(false)
    private val snackbarMessage = MutableStateFlow<String?>(null)

    private val tickerFlow = flow {
        while (true) {
            emit(Calendar.getInstance())
            delay(1000L)
        }
    }

    private data class FilterState(
        val category: AnnouncementCategory,
        val query: String,
        val bookmarksOnly: Boolean,
        val detail: MosqueAnnouncement?
    )

    private data class ModalState(
        val citySheet: Boolean,
        val settingsSheet: Boolean,
        val detecting: Boolean,
        val snackbar: String?
    )

    private val filterFlow = combine(
        selectedCategory,
        searchQuery,
        showBookmarksOnly,
        selectedAnnouncement
    ) { category, query, bookmarksOnly, detail ->
        FilterState(category, query, bookmarksOnly, detail)
    }

    private val modalFlow = combine(
        showCityPickerSheet,
        showSettingsSheet,
        isDetectingLocation,
        snackbarMessage
    ) { citySheet, settingsSheet, detecting, snackbar ->
        ModalState(citySheet, settingsSheet, detecting, snackbar)
    }

    val uiState: StateFlow<DaarutTazkiaUiState> = combine(
        prefsRepo.preferencesFlow,
        tickerFlow,
        filterFlow,
        modalFlow,
        qiblaSensorHelper.observeAzimuth()
    ) { prefs, nowCal, filter, modal, compass ->
        val cities = MosqueContentRepository.indonesianCities
        val selectedCity = cities.firstOrNull { it.id == prefs.selectedCityId } ?: cities.first()

        val lat = if (prefs.useCustomGps) prefs.customLat else selectedCity.latitude
        val lon = if (prefs.useCustomGps) prefs.customLon else selectedCity.longitude
        val tzHours = if (prefs.useCustomGps) {
            TimeZone.getDefault().rawOffset / 3600000.0
        } else {
            selectedCity.timeZoneHours
        }
        val locationLabel = if (prefs.useCustomGps) {
            prefs.customCityName
        } else {
            "${selectedCity.name}, ${selectedCity.province}"
        }

        val schedule = PrayerTimeCalculator.buildScheduleForNow(
            calendar = nowCal,
            latitude = lat,
            longitude = lon,
            timeZoneHours = tzHours,
            locationLabel = locationLabel,
            method = prefs.calculationMethod,
            ihtiyatEnabled = prefs.ihtiyatEnabled,
            reminders = prefs.prayerReminders
        )

        val allAnnouncements = MosqueContentRepository.announcements
        val filtered = allAnnouncements.filter { item ->
            val matchesCat = filter.category == AnnouncementCategory.SEMUA || item.category == filter.category
            val matchesBookmark = !filter.bookmarksOnly || item.id in prefs.bookmarkedAnnouncementIds
            val q = filter.query.trim()
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.summary.contains(q, ignoreCase = true) ||
                (item.speaker?.contains(q, ignoreCase = true) == true)
            matchesCat && matchesBookmark && matchesQuery
        }

        val dzikirs = MosqueContentRepository.dzikirPresets
        val activeDzikir = dzikirs.firstOrNull { it.id == prefs.selectedDzikirId } ?: dzikirs.first()

        DaarutTazkiaUiState(
            schedule = schedule,
            preferences = prefs,
            cities = cities,
            selectedCity = selectedCity,
            allAnnouncements = allAnnouncements,
            filteredAnnouncements = filtered,
            selectedCategory = filter.category,
            searchQuery = filter.query,
            showBookmarksOnly = filter.bookmarksOnly,
            selectedAnnouncement = filter.detail,
            infaqPrograms = MosqueContentRepository.infaqPrograms,
            dzikirPresets = dzikirs,
            activeDzikir = activeDzikir,
            compassReading = compass,
            showCityPickerSheet = modal.citySheet,
            showSettingsSheet = modal.settingsSheet,
            isDetectingLocation = modal.detecting,
            snackbarMessage = modal.snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = buildInitialState()
    )

    private fun buildInitialState(): DaarutTazkiaUiState {
        val prefs = UserPreferences()
        val cities = MosqueContentRepository.indonesianCities
        val city = cities.first()
        val schedule = PrayerTimeCalculator.buildScheduleForNow(
            calendar = Calendar.getInstance(),
            latitude = city.latitude,
            longitude = city.longitude,
            timeZoneHours = city.timeZoneHours,
            locationLabel = "${city.name}, ${city.province}",
            method = prefs.calculationMethod,
            ihtiyatEnabled = prefs.ihtiyatEnabled,
            reminders = prefs.prayerReminders
        )
        return DaarutTazkiaUiState(
            schedule = schedule,
            preferences = prefs,
            cities = cities,
            selectedCity = city,
            allAnnouncements = MosqueContentRepository.announcements,
            filteredAnnouncements = MosqueContentRepository.announcements,
            selectedCategory = AnnouncementCategory.SEMUA,
            searchQuery = "",
            showBookmarksOnly = false,
            selectedAnnouncement = null,
            infaqPrograms = MosqueContentRepository.infaqPrograms,
            dzikirPresets = MosqueContentRepository.dzikirPresets,
            activeDzikir = MosqueContentRepository.dzikirPresets.first(),
            compassReading = CompassReading(0f, hasSensor = false, accuracy = 0),
            showCityPickerSheet = false,
            showSettingsSheet = false,
            isDetectingLocation = false,
            snackbarMessage = null
        )
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch {
            prefsRepo.selectCity(cityId)
            showCityPickerSheet.value = false
            val cityName = MosqueContentRepository.indonesianCities.firstOrNull { it.id == cityId }?.name ?: "Kota"
            snackbarMessage.value = "Lokasi jadwal diperbarui ke $cityName"
        }
    }

    fun setGpsLocation(lat: Double, lon: Double, resolvedLabel: String?) {
        viewModelScope.launch {
            val label = resolvedLabel ?: "GPS (${(lat * 100).roundToInt() / 100.0}, ${(lon * 100).roundToInt() / 100.0})"
            prefsRepo.setCustomGpsLocation(lat, lon, label)
            isDetectingLocation.value = false
            showCityPickerSheet.value = false
            snackbarMessage.value = "Lokasi GPS diterapkan: $label"
        }
    }

    fun setDetectingLocation(detecting: Boolean) {
        isDetectingLocation.value = detecting
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { prefsRepo.setCalculationMethod(method) }
    }

    fun setIhtiyatEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setIhtiyatEnabled(enabled) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { prefsRepo.setThemePreference(theme) }
    }

    fun togglePrayerReminder(prayer: PrayerName) {
        viewModelScope.launch {
            prefsRepo.togglePrayerReminder(prayer)
            val current = uiState.value.preferences.prayerReminders[prayer] ?: false
            val status = if (!current) "diaktifkan" else "dinonaktifkan"
            snackbarMessage.value = "Pengingat ${prayer.displayName} $status"
        }
    }

    fun selectCategory(category: AnnouncementCategory) {
        selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleBookmarksOnly() {
        showBookmarksOnly.value = !showBookmarksOnly.value
    }

    fun openAnnouncement(announcement: MosqueAnnouncement) {
        selectedAnnouncement.value = announcement
    }

    fun dismissAnnouncement() {
        selectedAnnouncement.value = null
    }

    fun toggleBookmark(id: String) {
        viewModelScope.launch { prefsRepo.toggleBookmarkAnnouncement(id) }
    }

    fun incrementTasbih() {
        val current = uiState.value.preferences.tasbihCount
        viewModelScope.launch {
            prefsRepo.updateTasbihState(count = current + 1)
        }
    }

    fun resetTasbih() {
        viewModelScope.launch {
            prefsRepo.updateTasbihState(count = 0)
        }
    }

    fun selectDzikir(preset: DzikirPreset) {
        viewModelScope.launch {
            prefsRepo.updateTasbihState(
                count = 0,
                target = preset.defaultTarget,
                dzikirId = preset.id
            )
        }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch {
            prefsRepo.updateTasbihState(count = uiState.value.preferences.tasbihCount, target = target)
        }
    }

    fun openCityPickerSheet(open: Boolean) {
        showCityPickerSheet.value = open
    }

    fun openSettingsSheet(open: Boolean) {
        showSettingsSheet.value = open
    }

    fun showMessage(msg: String) {
        snackbarMessage.value = msg
    }

    fun clearMessage() {
        snackbarMessage.value = null
    }
}
