package com.fadhakkir.app.domain

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PrayerOffsets(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
)

data class CityPreset(
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val methodName: String
)

data class PrayerDisplayItem(
    val key: String,
    val arabicName: String,
    val formattedTime: String,
    val timeMillis: Long,
    val offsetMinutes: Int,
    val isNext: Boolean
)

data class NextPrayerSummary(
    val arabicName: String,
    val formattedTime: String,
    val remainingText: String
)

object PrayerTimesManager {

    val presetCities = listOf(
        CityPreset("مكة المكرمة", "السعودية", 21.4225, 39.8262, "UMM_AL_QURA"),
        CityPreset("المدينة المنورة", "السعودية", 24.4672, 39.6112, "UMM_AL_QURA"),
        CityPreset("الرياض", "السعودية", 24.7136, 46.6753, "UMM_AL_QURA"),
        CityPreset("جدة", "السعودية", 21.4858, 39.1925, "UMM_AL_QURA"),
        CityPreset("القاهرة", "مصر", 30.0444, 31.2357, "EGYPTIAN"),
        CityPreset("الإسكندرية", "مصر", 31.2001, 29.9187, "EGYPTIAN"),
        CityPreset("القدس الشريف", "فلسطين", 31.7683, 35.2137, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("عمّان", "الأردن", 31.9454, 35.9284, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("دمشق", "سوريا", 33.5138, 36.2765, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("بغداد", "العراق", 33.3152, 44.3661, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("الكويت", "الكويت", 29.3759, 47.9774, "KUWAIT"),
        CityPreset("الدوحة", "قطر", 25.2854, 51.5310, "QATAR"),
        CityPreset("دبي", "الإمارات", 25.2048, 55.2708, "DUBAI"),
        CityPreset("الرباط", "المغرب", 34.0209, -6.8416, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("الجزائر", "الجزائر", 36.7538, 3.0588, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("تونس", "تونس", 36.8065, 10.1815, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("إسطنبول", "تركيا", 41.0082, 28.9784, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("بوخارست", "رومانيا", 44.4268, 26.1025, "MUSLIM_WORLD_LEAGUE")
    )

    fun resolveMethod(name: String): CalculationMethod {
        return try {
            CalculationMethod.valueOf(name)
        } catch (_: Exception) {
            CalculationMethod.UMM_AL_QURA
        }
    }

    fun calculateForDate(
        latitude: Double,
        longitude: Double,
        offsets: PrayerOffsets,
        methodName: String = "UMM_AL_QURA",
        date: Date = Date()
    ): PrayerTimes {
        val coordinates = Coordinates(latitude, longitude)
        val components = DateComponents.from(date)
        val params = resolveMethod(methodName).parameters
        params.adjustments.fajr = offsets.fajr
        params.adjustments.dhuhr = offsets.dhuhr
        params.adjustments.asr = offsets.asr
        params.adjustments.maghrib = offsets.maghrib
        params.adjustments.isha = offsets.isha
        return PrayerTimes(coordinates, components, params)
    }

    fun getDisplayList(
        latitude: Double,
        longitude: Double,
        offsets: PrayerOffsets,
        methodName: String = "UMM_AL_QURA",
        date: Date = Date()
    ): List<PrayerDisplayItem> {
        val pt = calculateForDate(latitude, longitude, offsets, methodName, date)
        val next = pt.nextPrayer()
        val formatter = SimpleDateFormat("hh:mm a", Locale("ar"))

        return listOf(
            PrayerDisplayItem("fajr", "الفجر", formatter.format(pt.fajr), pt.fajr.time, offsets.fajr, next == Prayer.FAJR),
            PrayerDisplayItem("dhuhr", "الظهر", formatter.format(pt.dhuhr), pt.dhuhr.time, offsets.dhuhr, next == Prayer.DHUHR),
            PrayerDisplayItem("asr", "العصر", formatter.format(pt.asr), pt.asr.time, offsets.asr, next == Prayer.ASR),
            PrayerDisplayItem("maghrib", "المغرب", formatter.format(pt.maghrib), pt.maghrib.time, offsets.maghrib, next == Prayer.MAGHRIB),
            PrayerDisplayItem("isha", "العشاء", formatter.format(pt.isha), pt.isha.time, offsets.isha, next == Prayer.ISHA)
        )
    }

    fun getNextPrayerSummary(
        latitude: Double,
        longitude: Double,
        offsets: PrayerOffsets,
        methodName: String = "UMM_AL_QURA",
        nowMillis: Long = System.currentTimeMillis()
    ): NextPrayerSummary {
        val nowDate = Date(nowMillis)
        val todayList = getDisplayList(latitude, longitude, offsets, methodName, nowDate)
        val upcoming = todayList.firstOrNull { it.timeMillis > nowMillis }

        val targetName: String
        val targetFormatted: String
        val diffMs: Long

        if (upcoming != null) {
            targetName = upcoming.arabicName
            targetFormatted = upcoming.formattedTime
            diffMs = (upcoming.timeMillis - nowMillis).coerceAtLeast(0L)
        } else {
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrowFajr = getDisplayList(latitude, longitude, offsets, methodName, cal.time).first()
            targetName = tomorrowFajr.arabicName
            targetFormatted = tomorrowFajr.formattedTime
            diffMs = (tomorrowFajr.timeMillis - nowMillis).coerceAtLeast(0L)
        }

        val totalSec = diffMs / 1000L
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        val remaining = String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)

        return NextPrayerSummary(
            arabicName = targetName,
            formattedTime = targetFormatted,
            remainingText = remaining
        )
    }
}
