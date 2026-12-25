package com.fadhakkir.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object DhikrCategory {
    const val PERIODIC = "PERIODIC"
    const val MORNING = "MORNING"
    const val EVENING = "EVENING"
    const val CUSTOM = "CUSTOM"
}

@Entity(tableName = "adhkar")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val arabicText: String,
    val category: String,
    val targetCount: Int = 1,
    val source: String,
    val isEnabled: Boolean = true,
    val isCustom: Boolean = false
)

@Entity(tableName = "gemini_cache")
data class GeminiCacheEntity(
    @PrimaryKey val promptKey: String,
    val responseText: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
