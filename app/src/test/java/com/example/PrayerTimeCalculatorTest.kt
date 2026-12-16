package com.example

import com.example.domain.PrayerTimeCalculator
import com.example.model.CalculationMethod
import com.example.model.PrayerName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrayerTimeCalculatorTest {

    @Test
    fun jakartaPrayerTimesAreAstronomicallyValid() {
        val hours = PrayerTimeCalculator.calculateRawHours(
            year = 2026,
            month = 12,
            day = 15,
            latitude = -6.2615,
            longitude = 106.8106,
            timeZoneHours = 7.0,
            method = CalculationMethod.KEMENAG_RI,
            ihtiyatMinutes = 2
        )

        val imsak = hours.getValue(PrayerName.IMSAK)
        val subuh = hours.getValue(PrayerName.SUBUH)
        val syuruq = hours.getValue(PrayerName.SYURUQ)
        val dzuhur = hours.getValue(PrayerName.DZUHUR)
        val ashar = hours.getValue(PrayerName.ASHAR)
        val maghrib = hours.getValue(PrayerName.MAGHRIB)
        val isya = hours.getValue(PrayerName.ISYA)

        assertTrue("Imsak < Subuh", imsak < subuh)
        assertTrue("Subuh < Syuruq", subuh < syuruq)
        assertTrue("Syuruq < Dzuhur", syuruq < dzuhur)
        assertTrue("Dzuhur < Ashar", dzuhur < ashar)
        assertTrue("Ashar < Maghrib", ashar < maghrib)
        assertTrue("Maghrib < Isya", maghrib < isya)

        assertTrue("Subuh in expected Jakarta window (04:00 - 04:45)", subuh in 4.0..4.75)
        assertTrue("Dzuhur in expected Jakarta window (11:35 - 12:15)", dzuhur in 11.58..12.25)
        assertTrue("Maghrib in expected Jakarta window (17:40 - 18:20)", maghrib in 17.66..18.33)
    }

    @Test
    fun jakartaQiblaBearingPointsWestNorthwest() {
        val bearing = PrayerTimeCalculator.calculateQiblaBearing(-6.2615, 106.8106)
        assertEquals(295.1, bearing, 1.0)

        val distance = PrayerTimeCalculator.calculateDistanceToMakkahKm(-6.2615, 106.8106)
        assertTrue("Distance Jakarta to Makkah ~7900 km", distance in 7850..8000)
    }

    @Test
    fun scheduleCountdownWrapsAfterIsya() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+7")).apply {
            set(2026, Calendar.DECEMBER, 15, 22, 30, 0)
        }
        val schedule = PrayerTimeCalculator.buildScheduleForNow(
            calendar = cal,
            latitude = -6.2615,
            longitude = 106.8106,
            timeZoneHours = 7.0,
            locationLabel = "Jakarta Selatan",
            method = CalculationMethod.KEMENAG_RI,
            ihtiyatEnabled = true,
            reminders = emptyMap()
        )

        assertEquals(PrayerName.SUBUH, schedule.nextPrayer)
        assertTrue(schedule.progressToNextPrayer in 0f..1f)
        assertTrue(schedule.hijriDate.endsWith("H"))
    }
}
