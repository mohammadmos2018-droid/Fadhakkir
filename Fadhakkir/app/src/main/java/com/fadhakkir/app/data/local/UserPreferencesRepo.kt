package com.fadhakkir.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fadhakkir.app.domain.prayer.PrayerOffsets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "fadhakkir_prefs")

data class UserSettings(
    val remindersEnabled: Boolean = true,
    val intervalMinutes: Long = 60L,
    val focusDhikrId: Long? = null,
    val focusDateEpochDay: Long = -1L,
    val hijriOffsetDays: Int = 0,
    val latitude: Double = 21.4225,   // Default: Makkah
    val longitude: Double = 39.8262,
    val prayerOffsets: PrayerOffsets = PrayerOffsets()
)

class UserPreferencesRepo(private val context: Context) {

    private object Keys {
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val INTERVAL_MINUTES = longPreferencesKey("interval_minutes")
        val FOCUS_DHIKR_ID = longPreferencesKey("focus_dhikr_id")
        val FOCUS_DATE_EPOCH = longPreferencesKey("focus_date_epoch")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val OFFSET_FAJR = intPreferencesKey("offset_fajr")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val rawFocusId = prefs[Keys.FOCUS_DHIKR_ID] ?: -1L
        UserSettings(
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            intervalMinutes = prefs[Keys.INTERVAL_MINUTES] ?: 60L,
            focusDhikrId = if (rawFocusId > 0L) rawFocusId else null,
            focusDateEpochDay = prefs[Keys.FOCUS_DATE_EPOCH] ?: -1L,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-3, 3),
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262,
            prayerOffsets = PrayerOffsets(
                fajr = prefs[Keys.OFFSET_FAJR] ?: 0,
                dhuhr = prefs[Keys.OFFSET_DHUHR] ?: 0,
                asr = prefs[Keys.OFFSET_ASR] ?: 0,
                maghrib = prefs[Keys.OFFSET_MAGHRIB] ?: 0,
                isha = prefs[Keys.OFFSET_ISHA] ?: 0
            )
        )
    }

    suspend fun getSnapshot(): UserSettings = settingsFlow.first()

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setIntervalMinutes(minutes: Long) {
        context.dataStore.edit { it[Keys.INTERVAL_MINUTES] = minutes.coerceAtLeast(5L) }
    }

    suspend fun setFocusDhikrForToday(dhikrId: Long?, epochDay: Long) {
        context.dataStore.edit {
            it[Keys.FOCUS_DHIKR_ID] = dhikrId ?: -1L
            it[Keys.FOCUS_DATE_EPOCH] = if (dhikrId != null) epochDay else -1L
        }
    }

    suspend fun setHijriOffsetDays(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-3, 3) }
    }

    suspend fun setCoordinates(lat: Double, lon: Double) {
        context.dataStore.edit {
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
        }
    }

    suspend fun updatePrayerOffset(prayer: String, deltaMinutes: Int) {
        context.dataStore.edit { prefs ->
            val key = when (prayer) {
                "fajr" -> Keys.OFFSET_FAJR
                "dhuhr" -> Keys.OFFSET_DHUHR
                "asr" -> Keys.OFFSET_ASR
                "maghrib" -> Keys.OFFSET_MAGHRIB
                "isha" -> Keys.OFFSET_ISHA
                else -> return@edit
            }
            val current = prefs[key] ?: 0
            prefs[key] = (current + deltaMinutes).coerceIn(-30, 30)
        }
    }
}
