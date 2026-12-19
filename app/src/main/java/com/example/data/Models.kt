package com.example.data

import com.example.ui.theme.ThemeMode

data class CityInfo(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

enum class CalculationMethod(
    val displayNameAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int?
) {
    UMM_AL_QURA("أم القرى (مكة المكرمة)", 18.5, null, 90),
    MWL("رابطة العالم الإسلامي", 18.0, 17.0, null),
    EGYPT("الهيئة المصرية العامة للمساحة", 19.5, 17.5, null)
}

enum class PrayerType(
    val nameAr: String,
    val isObligatory: Boolean
) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true)
}

data class PrayerTimeEntry(
    val type: PrayerType,
    val epochMillis: Long,
    val formattedTime: String,
    val isNext: Boolean,
    val isPassed: Boolean,
    val isCompleted: Boolean
)

data class DaySchedule(
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerType,
    val nextPrayerEpochMillis: Long,
    val remainingMillis: Long,
    val progressToNext: Float,
    val hijriDateAr: String,
    val gregorianDateAr: String
)

enum class DhikrCategory(val titleAr: String) {
    MORNING("الصباح"),
    EVENING("المساء"),
    AFTER_PRAYER("بعد الصلاة"),
    SLEEP("النوم"),
    QURAN("أدعية قرآنية"),
    FAVORITES("المفضلة")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val text: String,
    val targetCount: Int,
    val source: String,
    val virtue: String = ""
)

data class DailyVerse(
    val id: String,
    val text: String,
    val surahRef: String
)

data class DailyHadith(
    val id: String,
    val text: String,
    val source: String
)

data class TasbihPhrase(
    val id: String,
    val text: String,
    val isCustom: Boolean = false
)

data class AppPreferences(
    val selectedCityId: String = "makkah",
    val useCustomGps: Boolean = false,
    val customLat: Double = 21.4225,
    val customLon: Double = 39.8262,
    val customLocationName: String = "موقعي الحالي",
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hapticsEnabled: Boolean = true,
    val adhkarFontScale: Float = 1.0f,
    val favoriteDhikrIds: Set<String> = emptySet(),
    val favoriteDuaIds: Set<String> = emptySet(),
    val prayerDateKey: String = "",
    val completedPrayers: Set<String> = emptySet(),
    val tasbihPhraseId: String = "subhanallah",
    val tasbihCount: Int = 0,
    val tasbihGoal: Int = 33,
    val tasbihRounds: Int = 0,
    val tasbihLifetime: Long = 0L,
    val customTasbihPhrases: List<TasbihPhrase> = emptyList(),
    // Expanded Islamic Companion state
    val selectedReciterId: String = "afs",
    val quranFontScale: Float = 1.0f,
    val lastReadSurah: Int = 1,
    val memorizedSurahNumbers: Set<String> = emptySet(),
    val hasanaatPoints: Long = 100L, // welcoming starter gift so user can immediately plant first tree!
    val lifetimePoints: Long = 100L,
    val paradiseTrees: Int = 0,
    val paradisePalms: Int = 0,
    val paradiseHouses: Int = 0,
    val paradiseRivers: Int = 0,
    val paradisePalaces: Int = 0,
    val quizTotalAnswered: Int = 0,
    val quizCorrectAnswers: Int = 0,
    val quizBestStreak: Int = 0,
    val muhasabahDateKey: String = "",
    val muhasabahCheckedIds: Set<String> = emptySet(),
    val muhasabahTotalCount: Int = 0,
    val muhasabahNote: String = "",
    val enabledReminderIds: Set<String> = emptySet(),
    val selectedMuezzinId: String = "ic_1",
    val enabledAdhanPrayers: Set<String> = emptySet(),
    val voiceDhikrEnabled: Boolean = false,
    val voiceDhikrIntervalMinutes: Int = 10,
    val voiceDhikrRandomMode: Boolean = true,
    val voiceDhikrSelectedIds: Set<String> = setOf("salawat", "istighfar", "hawqala", "subhanallah"),
    val voiceDhikrCustomText: String = "",
    val voiceDhikrSpeechRate: Float = 0.95f,
    val voiceDhikrTotalPlayed: Int = 0
) {
    val totalParadiseItems: Int
        get() = paradiseTrees + paradisePalms + paradiseHouses + paradiseRivers + paradisePalaces
}
