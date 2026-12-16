package com.example.domain

import com.example.model.CalculationMethod
import com.example.model.PrayerName
import com.example.model.PrayerScheduleDay
import com.example.model.PrayerTimeItem
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    fun calculateRawHours(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double,
        method: CalculationMethod,
        ihtiyatMinutes: Int = 2
    ): Map<PrayerName, Double> {
        val jd = julianDay(year, month, day) - longitude / (15.0 * 24.0)
        val (decl, eqT) = sunPosition(jd + 0.5)

        val dhuhr = fixHour(12.0 + timeZoneHours - longitude / 15.0 - eqT)
        val sunrise = dhuhr - sunAngleTime(0.833, latitude, decl)
        val sunset = dhuhr + sunAngleTime(0.833, latitude, decl)
        val fajr = dhuhr - sunAngleTime(method.fajrAngle, latitude, decl)
        val asr = dhuhr + asrTime(1.0, latitude, decl)
        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            sunset + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhr + sunAngleTime(method.ishaAngle, latitude, decl)
        }

        val ihtiyatHours = ihtiyatMinutes / 60.0
        val subuhAdjusted = fajr + ihtiyatHours
        val imsakAdjusted = subuhAdjusted - (10.0 / 60.0)
        val syuruqAdjusted = sunrise - (ihtiyatHours / 2.0)
        val dzuhurAdjusted = dhuhr + ihtiyatHours
        val asharAdjusted = asr + ihtiyatHours
        val maghribAdjusted = sunset + ihtiyatHours
        val isyaAdjusted = isha + ihtiyatHours

        return mapOf(
            PrayerName.IMSAK to imsakAdjusted,
            PrayerName.SUBUH to subuhAdjusted,
            PrayerName.SYURUQ to syuruqAdjusted,
            PrayerName.DZUHUR to dzuhurAdjusted,
            PrayerName.ASHAR to asharAdjusted,
            PrayerName.MAGHRIB to maghribAdjusted,
            PrayerName.ISYA to isyaAdjusted
        )
    }

    fun buildScheduleForNow(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double,
        locationLabel: String,
        method: CalculationMethod,
        ihtiyatEnabled: Boolean,
        reminders: Map<PrayerName, Boolean>
    ): PrayerScheduleDay {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val ihtiyatMinutes = if (ihtiyatEnabled) 2 else 0

        val hoursMap = calculateRawHours(
            year = year,
            month = month,
            day = day,
            latitude = latitude,
            longitude = longitude,
            timeZoneHours = timeZoneHours,
            method = method,
            ihtiyatMinutes = ihtiyatMinutes
        )

        val nowSeconds = calendar.get(Calendar.HOUR_OF_DAY) * 3600 +
            calendar.get(Calendar.MINUTE) * 60 +
            calendar.get(Calendar.SECOND)

        val orderedPrayers = PrayerName.entries
        val minutesMap = orderedPrayers.associateWith { prayer ->
            hoursToMinuteOfDay(hoursMap.getValue(prayer))
        }

        // Next fardhu/main prayer (exclude Imsak and Syuruq from primary countdown if desired, or include Syuruq?
        // Standard Indonesian mosque schedule highlights Subuh, Dzuhur, Ashar, Maghrib, Isya — and Syuruq when after Subuh)
        val trackable = listOf(
            PrayerName.SUBUH,
            PrayerName.SYURUQ,
            PrayerName.DZUHUR,
            PrayerName.ASHAR,
            PrayerName.MAGHRIB,
            PrayerName.ISYA
        )

        var nextPrayer = trackable.firstOrNull { prayer ->
            minutesMap.getValue(prayer) * 60 > nowSeconds
        }

        val targetSeconds: Int
        val prevSeconds: Int
        if (nextPrayer != null) {
            targetSeconds = minutesMap.getValue(nextPrayer) * 60
            val idx = trackable.indexOf(nextPrayer)
            prevSeconds = if (idx > 0) {
                minutesMap.getValue(trackable[idx - 1]) * 60
            } else {
                // Before Subuh: previous was yesterday's Isya
                minutesMap.getValue(PrayerName.ISYA) * 60 - 24 * 3600
            }
        } else {
            // After Isya -> countdown to tomorrow's Subuh
            val tomorrow = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tomorrowHours = calculateRawHours(
                year = tomorrow.get(Calendar.YEAR),
                month = tomorrow.get(Calendar.MONTH) + 1,
                day = tomorrow.get(Calendar.DAY_OF_MONTH),
                latitude = latitude,
                longitude = longitude,
                timeZoneHours = timeZoneHours,
                method = method,
                ihtiyatMinutes = ihtiyatMinutes
            )
            nextPrayer = PrayerName.SUBUH
            targetSeconds = hoursToMinuteOfDay(tomorrowHours.getValue(PrayerName.SUBUH)) * 60 + 24 * 3600
            prevSeconds = minutesMap.getValue(PrayerName.ISYA) * 60
        }

        val remainingSec = (targetSeconds - nowSeconds).coerceAtLeast(0)
        val totalSpanSec = (targetSeconds - prevSeconds).coerceAtLeast(1)
        val progress = ((nowSeconds - prevSeconds).toFloat() / totalSpanSec.toFloat()).coerceIn(0f, 1f)

        val items = orderedPrayers.map { prayer ->
            val mod = minutesMap.getValue(prayer)
            PrayerTimeItem(
                prayer = prayer,
                formattedTime = formatMinutes(mod),
                minuteOfDay = mod,
                isNext = prayer == nextPrayer && targetSeconds <= 24 * 3600,
                isPassed = mod * 60 <= nowSeconds,
                reminderEnabled = reminders[prayer] ?: false
            )
        }

        return PrayerScheduleDay(
            gregorianDate = formatIndonesianGregorian(calendar),
            hijriDate = formatHijriDate(year, month, day),
            locationLabel = locationLabel,
            methodLabel = method.displayName,
            qiblaBearingDegrees = calculateQiblaBearing(latitude, longitude),
            distanceToMakkahKm = calculateDistanceToMakkahKm(latitude, longitude),
            items = items,
            nextPrayer = nextPrayer,
            nextPrayerTimeFormatted = formatMinutes(
                if (targetSeconds >= 24 * 3600) (targetSeconds - 24 * 3600) / 60 else targetSeconds / 60
            ),
            countdownFormatted = formatCountdown(remainingSec),
            progressToNextPrayer = progress
        )
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - longitude)
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return ((bearing % 360.0) + 360.0) % 360.0
    }

    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Int {
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return (EARTH_RADIUS_KM * c).roundToInt()
    }

    fun formatHijriDate(year: Int, month: Int, day: Int): String {
        val jd = floor(julianDay(year, month, day) + 0.5).toLong()
        var l = jd - 1948440L + 10632L
        val n = floor((l - 1.0) / 10631.0).toLong()
        l = l - 10631L * n + 354L
        val j = (floor((10985.0 - l) / 5316.0).toLong()) * (floor((50.0 * l) / 17719.0).toLong()) +
            (floor(l / 5670.0).toLong()) * (floor((43.0 * l) / 15238.0).toLong())
        l = l - (floor((30.0 - j) / 15.0).toLong()) * (floor((17719.0 * j) / 50.0).toLong()) -
            (floor(j / 16.0).toLong()) * (floor((15238.0 * j) / 43.0).toLong()) + 29L
        val hijriMonth = floor((24.0 * l) / 709.0).toInt()
        val hijriDay = (l - floor((709.0 * hijriMonth) / 24.0).toLong()).toInt()
        val hijriYear = (30L * n + j - 30L).toInt()

        val months = listOf(
            "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
            "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
            "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
        )
        val monthName = months.getOrElse(hijriMonth - 1) { "Muharram" }
        return "$hijriDay $monthName $hijriYear H"
    }

    fun formatIndonesianGregorian(calendar: Calendar): String {
        val days = listOf("Ahad", "Senin", "Selasa", "Rabu", "Kamis", "Jum'at", "Sabtu")
        val months = listOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val dayName = days[calendar.get(Calendar.DAY_OF_WEEK) - 1]
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthName = months[calendar.get(Calendar.MONTH)]
        val year = calendar.get(Calendar.YEAR)
        return "$dayName, $day $monthName $year"
    }

    private fun hoursToMinuteOfDay(hours: Double): Int {
        val normalized = fixHour(hours)
        return (normalized * 60.0).roundToInt().coerceIn(0, 24 * 60 - 1)
    }

    private fun formatMinutes(minuteOfDay: Int): String {
        val h = (minuteOfDay / 60) % 24
        val m = minuteOfDay % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private fun formatCountdown(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return decl to eqT
    }

    private fun sunAngleTime(angle: Double, latitude: Double, decl: Double): Double {
        val cosHA = (-sinDeg(angle) - sinDeg(latitude) * sinDeg(decl)) /
            (cosDeg(latitude) * cosDeg(decl))
        return acosDeg(cosHA.coerceIn(-1.0, 1.0)) / 15.0
    }

    private fun asrTime(shadowFactor: Double, latitude: Double, decl: Double): Double {
        val angle = -acotDeg(shadowFactor + tanDeg(abs(latitude - decl)))
        return sunAngleTime(angle, latitude, decl)
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun acosDeg(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun acotDeg(x: Double) = atan(1.0 / x) * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        val res = a % 360.0
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a % 24.0
        return if (res < 0) res + 24.0 else res
    }
}
