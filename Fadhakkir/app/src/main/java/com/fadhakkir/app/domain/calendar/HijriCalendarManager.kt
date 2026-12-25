package com.fadhakkir.app.domain.calendar

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar
import java.util.Date

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val monthNameArabic: String,
    val year: Int,
    val isFriday: Boolean,
    val isArafah: Boolean
)

data class SpecialDayReminder(
    val title: String,
    val dhikrText: String,
    val source: String
)

class HijriCalendarManager {

    private val arabicMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun getCurrentHijriDate(
        now: Date = Date(),
        offsetDays: Int = 0
    ): HijriDateInfo {
        val clampedOffset = offsetDays.coerceIn(-3, 3)

        val hijriCal = IslamicCalendar().apply {
            calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            time = now
            if (clampedOffset != 0) {
                add(Calendar.DAY_OF_MONTH, clampedOffset)
            }
        }

        val gregorianCal = Calendar.getInstance().apply { time = now }
        val isFriday = gregorianCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

        val hijriDay = hijriCal.get(Calendar.DAY_OF_MONTH)
        val hijriMonthZeroBased = hijriCal.get(Calendar.MONTH)
        val hijriYear = hijriCal.get(Calendar.YEAR)

        val isArafah = (hijriMonthZeroBased == IslamicCalendar.DHU_AL_HIJJAH && hijriDay == 9)

        return HijriDateInfo(
            day = hijriDay,
            month = hijriMonthZeroBased + 1,
            monthNameArabic = arabicMonths.getOrElse(hijriMonthZeroBased) { "" },
            year = hijriYear,
            isFriday = isFriday,
            isArafah = isArafah
        )
    }

    fun detectSpecialDay(offsetDays: Int = 0): SpecialDayReminder? {
        val info = getCurrentHijriDate(offsetDays = offsetDays)
        return when {
            info.isArafah && info.isFriday -> SpecialDayReminder(
                title = "يوم عرفة ويوم الجمعة المبارك",
                dhikrText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ — وأكثروا من الصلاة على النبي ﷺ",
                source = "الترمذي (3585) وأبو داود (1047)"
            )
            info.isArafah -> SpecialDayReminder(
                title = "خير الدعاء دعاء يوم عرفة",
                dhikrText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                source = "رواه الترمذي — حسّنه الألباني"
            )
            info.isFriday -> SpecialDayReminder(
                title = "يوم الجمعة — أكثروا من الصلاة على النبي ﷺ",
                dhikrText = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ",
                source = "رواه أبو داود — صححه الألباني"
            )
            else -> null
        }
    }
}
