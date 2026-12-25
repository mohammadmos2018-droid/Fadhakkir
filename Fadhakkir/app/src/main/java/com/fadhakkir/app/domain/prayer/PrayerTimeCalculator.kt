package com.fadhakkir.app.domain.prayer

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerAdjustments
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.time.LocalDate
import java.util.Date

data class PrayerOffsets(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
)

data class DailyPrayerSchedule(
    val fajr: Date,
    val dhuhr: Date,
    val asr: Date,
    val maghrib: Date,
    val isha: Date
)

class PrayerTimeCalculator {

    fun calculateForDate(
        latitude: Double,
        longitude: Double,
        date: LocalDate = LocalDate.now(),
        method: CalculationMethod = CalculationMethod.UMM_AL_QURA,
        madhab: Madhab = Madhab.SHAFI,
        offsets: PrayerOffsets = PrayerOffsets()
    ): DailyPrayerSchedule {
        val coordinates = Coordinates(latitude, longitude)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)

        val params = method.parameters.apply {
            this.madhab = madhab
            // Dynamic offset applied on top of astronomical calculation for every day of the year
            this.adjustments = PrayerAdjustments(
                offsets.fajr,
                0,
                offsets.dhuhr,
                offsets.asr,
                offsets.maghrib,
                offsets.isha
            )
        }

        val times = PrayerTimes(coordinates, dateComponents, params)
        return DailyPrayerSchedule(
            fajr = times.fajr,
            dhuhr = times.dhuhr,
            asr = times.asr,
            maghrib = times.maghrib,
            isha = times.isha
        )
    }
}
