package com.example.model

enum class PrayerName(
    val displayName: String,
    val arabicName: String,
    val isFardhu: Boolean
) {
    IMSAK("Imsak", "الإمساك", false),
    SUBUH("Subuh", "الفجر", true),
    SYURUQ("Syuruq", "الشروق", false),
    DZUHUR("Dzuhur", "الظهر", true),
    ASHAR("Ashar", "العصر", true),
    MAGHRIB("Maghrib", "المغرب", true),
    ISYA("Isya", "العشاء", true)
}

enum class CalculationMethod(
    val displayName: String,
    val subtitle: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    KEMENAG_RI(
        displayName = "Kemenag RI",
        subtitle = "Standar Kementerian Agama Indonesia (20° / 18°)",
        fajrAngle = 20.0,
        ishaAngle = 18.0
    ),
    MWL(
        displayName = "Muslim World League",
        subtitle = "Liga Dunia Islam (18° / 17°)",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    UMM_AL_QURA(
        displayName = "Umm al-Qura",
        subtitle = "Makkah Al-Mukarramah (18.5° / 90 menit)",
        fajrAngle = 18.5,
        ishaAngle = 0.0,
        ishaMinutesAfterMaghrib = 90
    ),
    EGYPTIAN(
        displayName = "Egyptian General Authority",
        subtitle = "Otoritas Survei Mesir (19.5° / 17.5°)",
        fajrAngle = 19.5,
        ishaAngle = 17.5
    )
}

data class CityPreset(
    val id: String,
    val name: String,
    val province: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneHours: Double
)

data class PrayerTimeItem(
    val prayer: PrayerName,
    val formattedTime: String,
    val minuteOfDay: Int,
    val isNext: Boolean,
    val isPassed: Boolean,
    val reminderEnabled: Boolean
)

data class PrayerScheduleDay(
    val gregorianDate: String,
    val hijriDate: String,
    val locationLabel: String,
    val methodLabel: String,
    val qiblaBearingDegrees: Double,
    val distanceToMakkahKm: Int,
    val items: List<PrayerTimeItem>,
    val nextPrayer: PrayerName,
    val nextPrayerTimeFormatted: String,
    val countdownFormatted: String,
    val progressToNextPrayer: Float
)
