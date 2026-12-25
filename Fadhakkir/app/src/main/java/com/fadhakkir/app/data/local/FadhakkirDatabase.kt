package com.fadhakkir.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [DhikrEntity::class, GeminiCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FadhakkirDatabase : RoomDatabase() {
    abstract fun dhikrDao(): DhikrDao
    abstract fun geminiCacheDao(): GeminiCacheDao

    companion object {
        @Volatile
        private var INSTANCE: FadhakkirDatabase? = null

        fun getInstance(context: Context): FadhakkirDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FadhakkirDatabase::class.java,
                    "fadhakkir.db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback(private val appContext: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                getInstance(appContext).dhikrDao().insertAll(AuthenticAdhkarSeed.items)
            }
        }
    }
}

object AuthenticAdhkarSeed {
    val items: List<DhikrEntity> = listOf(
        // --- Periodic Adhkar ---
        DhikrEntity(
            arabicText = "سُبْحَانَ اللَّهِ",
            category = DhikrCategory.PERIODIC,
            targetCount = 33,
            source = "صحيح مسلم (2695)"
        ),
        DhikrEntity(
            arabicText = "الْحَمْدُ لِلَّهِ",
            category = DhikrCategory.PERIODIC,
            targetCount = 33,
            source = "صحيح مسلم (223)"
        ),
        DhikrEntity(
            arabicText = "اللَّهُ أَكْبَرُ",
            category = DhikrCategory.PERIODIC,
            targetCount = 33,
            source = "صحيح مسلم (2695)"
        ),
        DhikrEntity(
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            category = DhikrCategory.PERIODIC,
            targetCount = 10,
            source = "متفق عليه — البخاري (3293) ومسلم (2691)"
        ),
        DhikrEntity(
            arabicText = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
            category = DhikrCategory.PERIODIC,
            targetCount = 100,
            source = "صحيح البخاري (6307)"
        ),
        DhikrEntity(
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            category = DhikrCategory.PERIODIC,
            targetCount = 10,
            source = "متفق عليه — البخاري (6406)"
        ),
        DhikrEntity(
            arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            category = DhikrCategory.PERIODIC,
            targetCount = 10,
            source = "متفق عليه — البخاري (4205)"
        ),

        // --- Morning Adhkar (أذكار الصباح) ---
        DhikrEntity(
            arabicText = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            category = DhikrCategory.MORNING,
            targetCount = 1,
            source = "الترمذي (3391) — صححه الألباني"
        ),
        DhikrEntity(
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            category = DhikrCategory.MORNING,
            targetCount = 1,
            source = "سيد الاستغفار — صحيح البخاري (6306)"
        ),
        DhikrEntity(
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            category = DhikrCategory.MORNING,
            targetCount = 3,
            source = "أبو داود (5088) والترمذي (3388) — صحيح"
        ),
        DhikrEntity(
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            category = DhikrCategory.MORNING,
            targetCount = 100,
            source = "صحيح مسلم (2692)"
        ),
        DhikrEntity(
            arabicText = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            category = DhikrCategory.MORNING,
            targetCount = 100,
            source = "صحيح مسلم (2702)"
        ),
        DhikrEntity(
            arabicText = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَىٰ نَفْسِي طَرْفَةَ عَيْنٍ",
            category = DhikrCategory.MORNING,
            targetCount = 1,
            source = "النسائي في السنن الكبرى — حسّنه الألباني"
        ),

        // --- Evening Adhkar (أذكار المساء) ---
        DhikrEntity(
            arabicText = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ",
            category = DhikrCategory.EVENING,
            targetCount = 1,
            source = "الترمذي (3391) — صححه الألباني"
        ),
        DhikrEntity(
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            category = DhikrCategory.EVENING,
            targetCount = 3,
            source = "أبو داود (5088) والترمذي (3388) — صحيح"
        ),
        DhikrEntity(
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            category = DhikrCategory.EVENING,
            targetCount = 3,
            source = "صحيح مسلم (2709)"
        ),
        DhikrEntity(
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            category = DhikrCategory.EVENING,
            targetCount = 100,
            source = "صحيح مسلم (2692)"
        )
    )
}
