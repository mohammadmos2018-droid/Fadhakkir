package com.fadhakkir.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM adhkar ORDER BY isCustom DESC, id ASC")
    fun observeAll(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE category = :category ORDER BY id ASC")
    fun observeByCategory(category: String): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM adhkar WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DhikrEntity?

    @Query("SELECT * FROM adhkar WHERE (category = 'PERIODIC' OR isCustom = 1) AND isEnabled = 1 ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomEnabledPeriodic(): DhikrEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dhikr: DhikrEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DhikrEntity>)

    @Delete
    suspend fun delete(dhikr: DhikrEntity)
}

@Dao
interface GeminiCacheDao {
    @Query("SELECT responseText FROM gemini_cache WHERE promptKey = :key LIMIT 1")
    suspend fun getResponse(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entry: GeminiCacheEntity)
}
