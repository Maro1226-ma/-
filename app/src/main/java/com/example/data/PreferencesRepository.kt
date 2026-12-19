package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.noorDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_preferences")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val USE_CUSTOM_GPS = booleanPreferencesKey("use_custom_gps")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_LOCATION_NAME = stringPreferencesKey("custom_location_name")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val ADHKAR_FONT_SCALE = floatPreferencesKey("adhkar_font_scale")
        val FAVORITE_DHIKR_IDS = stringSetPreferencesKey("favorite_dhikr_ids")
        val FAVORITE_DUA_IDS = stringSetPreferencesKey("favorite_dua_ids")
        val PRAYER_DATE_KEY = stringPreferencesKey("prayer_date_key")
        val COMPLETED_PRAYERS = stringSetPreferencesKey("completed_prayers")
        val TASBIH_PHRASE_ID = stringPreferencesKey("tasbih_phrase_id")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_GOAL = intPreferencesKey("tasbih_goal")
        val TASBIH_ROUNDS = intPreferencesKey("tasbih_rounds")
        val TASBIH_LIFETIME = longPreferencesKey("tasbih_lifetime")
        val CUSTOM_TASBIH_PHRASES = stringPreferencesKey("custom_tasbih_phrases")

        // New keys
        val SELECTED_RECITER_ID = stringPreferencesKey("selected_reciter_id")
        val QURAN_FONT_SCALE = floatPreferencesKey("quran_font_scale")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val MEMORIZED_SURAHS = stringSetPreferencesKey("memorized_surahs")
        val HASANAAT_POINTS = longPreferencesKey("hasanaat_points")
        val LIFETIME_POINTS = longPreferencesKey("lifetime_points")
        val PARADISE_TREES = intPreferencesKey("paradise_trees")
        val PARADISE_PALMS = intPreferencesKey("paradise_palms")
        val PARADISE_HOUSES = intPreferencesKey("paradise_houses")
        val PARADISE_RIVERS = intPreferencesKey("paradise_rivers")
        val PARADISE_PALACES = intPreferencesKey("paradise_palaces")
        val QUIZ_ANSWERED = intPreferencesKey("quiz_answered")
        val QUIZ_CORRECT = intPreferencesKey("quiz_correct")
        val QUIZ_BEST_STREAK = intPreferencesKey("quiz_best_streak")
        val MUHASABAH_DATE_KEY = stringPreferencesKey("muhasabah_date_key")
        val MUHASABAH_CHECKED = stringSetPreferencesKey("muhasabah_checked")
        val MUHASABAH_TOTAL = intPreferencesKey("muhasabah_total")
        val MUHASABAH_NOTE = stringPreferencesKey("muhasabah_note")
        val ENABLED_REMINDERS = stringSetPreferencesKey("enabled_reminders")
        val SELECTED_MUEZZIN_ID = stringPreferencesKey("selected_muezzin_id")
        val ENABLED_ADHAN_PRAYERS = stringSetPreferencesKey("enabled_adhan_prayers")
        val VOICE_DHIKR_ENABLED = booleanPreferencesKey("voice_dhikr_enabled")
        val VOICE_DHIKR_INTERVAL = intPreferencesKey("voice_dhikr_interval")
        val VOICE_DHIKR_RANDOM = booleanPreferencesKey("voice_dhikr_random")
        val VOICE_DHIKR_SELECTED_IDS = stringSetPreferencesKey("voice_dhikr_selected_ids")
        val VOICE_DHIKR_CUSTOM_TEXT = stringPreferencesKey("voice_dhikr_custom_text")
        val VOICE_DHIKR_SPEECH_RATE = floatPreferencesKey("voice_dhikr_speech_rate")
        val VOICE_DHIKR_TOTAL_PLAYED = intPreferencesKey("voice_dhikr_total_played")
    }

    val preferencesFlow: Flow<AppPreferences> = context.noorDataStore.data.map { prefs ->
        val method = runCatching {
            CalculationMethod.valueOf(prefs[Keys.CALC_METHOD] ?: CalculationMethod.UMM_AL_QURA.name)
        }.getOrDefault(CalculationMethod.UMM_AL_QURA)

        val theme = runCatching {
            ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)

        val customRaw = prefs[Keys.CUSTOM_TASBIH_PHRASES].orEmpty()
        val customPhrases = if (customRaw.isBlank()) {
            emptyList()
        } else {
            customRaw.split("\n").mapNotNull { line ->
                val sep = line.indexOf('|')
                if (sep > 0 && sep < line.lastIndex) {
                    TasbihPhrase(
                        id = line.substring(0, sep),
                        text = line.substring(sep + 1),
                        isCustom = true
                    )
                } else null
            }
        }

        AppPreferences(
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "makkah",
            useCustomGps = prefs[Keys.USE_CUSTOM_GPS] ?: false,
            customLat = prefs[Keys.CUSTOM_LAT] ?: 21.4225,
            customLon = prefs[Keys.CUSTOM_LON] ?: 39.8262,
            customLocationName = prefs[Keys.CUSTOM_LOCATION_NAME] ?: "موقعي الحالي",
            calculationMethod = method,
            themeMode = theme,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            adhkarFontScale = (prefs[Keys.ADHKAR_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f),
            favoriteDhikrIds = prefs[Keys.FAVORITE_DHIKR_IDS] ?: emptySet(),
            favoriteDuaIds = prefs[Keys.FAVORITE_DUA_IDS] ?: emptySet(),
            prayerDateKey = prefs[Keys.PRAYER_DATE_KEY].orEmpty(),
            completedPrayers = prefs[Keys.COMPLETED_PRAYERS] ?: emptySet(),
            tasbihPhraseId = prefs[Keys.TASBIH_PHRASE_ID] ?: "subhanallah",
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihGoal = prefs[Keys.TASBIH_GOAL] ?: 33,
            tasbihRounds = prefs[Keys.TASBIH_ROUNDS] ?: 0,
            tasbihLifetime = prefs[Keys.TASBIH_LIFETIME] ?: 0L,
            customTasbihPhrases = customPhrases,
            selectedReciterId = prefs[Keys.SELECTED_RECITER_ID] ?: "afs",
            quranFontScale = (prefs[Keys.QURAN_FONT_SCALE] ?: 1.0f).coerceIn(0.8f, 1.5f),
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            memorizedSurahNumbers = prefs[Keys.MEMORIZED_SURAHS] ?: emptySet(),
            hasanaatPoints = prefs[Keys.HASANAAT_POINTS] ?: 100L,
            lifetimePoints = prefs[Keys.LIFETIME_POINTS] ?: 100L,
            paradiseTrees = prefs[Keys.PARADISE_TREES] ?: 0,
            paradisePalms = prefs[Keys.PARADISE_PALMS] ?: 0,
            paradiseHouses = prefs[Keys.PARADISE_HOUSES] ?: 0,
            paradiseRivers = prefs[Keys.PARADISE_RIVERS] ?: 0,
            paradisePalaces = prefs[Keys.PARADISE_PALACES] ?: 0,
            quizTotalAnswered = prefs[Keys.QUIZ_ANSWERED] ?: 0,
            quizCorrectAnswers = prefs[Keys.QUIZ_CORRECT] ?: 0,
            quizBestStreak = prefs[Keys.QUIZ_BEST_STREAK] ?: 0,
            muhasabahDateKey = prefs[Keys.MUHASABAH_DATE_KEY].orEmpty(),
            muhasabahCheckedIds = prefs[Keys.MUHASABAH_CHECKED] ?: emptySet(),
            muhasabahTotalCount = prefs[Keys.MUHASABAH_TOTAL] ?: 0,
            muhasabahNote = prefs[Keys.MUHASABAH_NOTE].orEmpty(),
            enabledReminderIds = prefs[Keys.ENABLED_REMINDERS] ?: emptySet(),
            selectedMuezzinId = prefs[Keys.SELECTED_MUEZZIN_ID] ?: "ic_1",
            enabledAdhanPrayers = prefs[Keys.ENABLED_ADHAN_PRAYERS] ?: emptySet(),
            voiceDhikrEnabled = prefs[Keys.VOICE_DHIKR_ENABLED] ?: false,
            voiceDhikrIntervalMinutes = (prefs[Keys.VOICE_DHIKR_INTERVAL] ?: 10).coerceIn(5, 60),
            voiceDhikrRandomMode = prefs[Keys.VOICE_DHIKR_RANDOM] ?: true,
            voiceDhikrSelectedIds = prefs[Keys.VOICE_DHIKR_SELECTED_IDS]
                ?: setOf("salawat", "istighfar", "hawqala", "subhanallah"),
            voiceDhikrCustomText = prefs[Keys.VOICE_DHIKR_CUSTOM_TEXT].orEmpty(),
            voiceDhikrSpeechRate = (prefs[Keys.VOICE_DHIKR_SPEECH_RATE] ?: 0.95f).coerceIn(0.65f, 1.35f),
            voiceDhikrTotalPlayed = prefs[Keys.VOICE_DHIKR_TOTAL_PLAYED] ?: 0
        )
    }

    suspend fun selectCity(cityId: String) {
        context.noorDataStore.edit {
            it[Keys.SELECTED_CITY_ID] = cityId
            it[Keys.USE_CUSTOM_GPS] = false
        }
    }

    suspend fun setCustomLocation(lat: Double, lon: Double, label: String) {
        context.noorDataStore.edit {
            it[Keys.USE_CUSTOM_GPS] = true
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LON] = lon
            it[Keys.CUSTOM_LOCATION_NAME] = label
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.noorDataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.noorDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setAdhkarFontScale(scale: Float) {
        context.noorDataStore.edit { it[Keys.ADHKAR_FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun setQuranFontScale(scale: Float) {
        context.noorDataStore.edit { it[Keys.QURAN_FONT_SCALE] = scale.coerceIn(0.8f, 1.5f) }
    }

    suspend fun selectReciter(id: String) {
        context.noorDataStore.edit { it[Keys.SELECTED_RECITER_ID] = id }
    }

    suspend fun setLastReadSurah(number: Int) {
        context.noorDataStore.edit { it[Keys.LAST_READ_SURAH] = number }
    }

    suspend fun toggleMemorizedSurah(number: Int) {
        context.noorDataStore.edit { prefs ->
            val key = number.toString()
            val cur = prefs[Keys.MEMORIZED_SURAHS] ?: emptySet()
            val adding = key !in cur
            prefs[Keys.MEMORIZED_SURAHS] = if (adding) cur + key else cur - key
            if (adding) {
                prefs[Keys.HASANAAT_POINTS] = (prefs[Keys.HASANAAT_POINTS] ?: 100L) + 50L
                prefs[Keys.LIFETIME_POINTS] = (prefs[Keys.LIFETIME_POINTS] ?: 100L) + 50L
            }
        }
    }

    suspend fun toggleFavoriteDhikr(id: String) {
        context.noorDataStore.edit { prefs ->
            val cur = prefs[Keys.FAVORITE_DHIKR_IDS] ?: emptySet()
            prefs[Keys.FAVORITE_DHIKR_IDS] = if (id in cur) cur - id else cur + id
        }
    }

    suspend fun toggleFavoriteDua(id: String) {
        context.noorDataStore.edit { prefs ->
            val cur = prefs[Keys.FAVORITE_DUA_IDS] ?: emptySet()
            prefs[Keys.FAVORITE_DUA_IDS] = if (id in cur) cur - id else cur + id
        }
    }

    suspend fun togglePrayerCompleted(dateKey: String, prayerType: PrayerType) {
        context.noorDataStore.edit { prefs ->
            val storedDate = prefs[Keys.PRAYER_DATE_KEY].orEmpty()
            val base = if (storedDate == dateKey) prefs[Keys.COMPLETED_PRAYERS] ?: emptySet() else emptySet()
            val key = prayerType.name
            val adding = key !in base
            prefs[Keys.PRAYER_DATE_KEY] = dateKey
            prefs[Keys.COMPLETED_PRAYERS] = if (adding) base + key else base - key
            if (adding) {
                prefs[Keys.HASANAAT_POINTS] = (prefs[Keys.HASANAAT_POINTS] ?: 100L) + 25L
                prefs[Keys.LIFETIME_POINTS] = (prefs[Keys.LIFETIME_POINTS] ?: 100L) + 25L
            }
        }
    }

    suspend fun awardPoints(points: Long) {
        if (points <= 0L) return
        context.noorDataStore.edit { prefs ->
            prefs[Keys.HASANAAT_POINTS] = (prefs[Keys.HASANAAT_POINTS] ?: 100L) + points
            prefs[Keys.LIFETIME_POINTS] = (prefs[Keys.LIFETIME_POINTS] ?: 100L) + points
        }
    }

    suspend fun purchaseParadiseItem(itemId: String, cost: Int): Boolean {
        var success = false
        context.noorDataStore.edit { prefs ->
            val currentPoints = prefs[Keys.HASANAAT_POINTS] ?: 100L
            if (currentPoints >= cost) {
                prefs[Keys.HASANAAT_POINTS] = currentPoints - cost
                when (itemId) {
                    "tree" -> prefs[Keys.PARADISE_TREES] = (prefs[Keys.PARADISE_TREES] ?: 0) + 1
                    "palm" -> prefs[Keys.PARADISE_PALMS] = (prefs[Keys.PARADISE_PALMS] ?: 0) + 1
                    "house" -> prefs[Keys.PARADISE_HOUSES] = (prefs[Keys.PARADISE_HOUSES] ?: 0) + 1
                    "river" -> prefs[Keys.PARADISE_RIVERS] = (prefs[Keys.PARADISE_RIVERS] ?: 0) + 1
                    "palace" -> prefs[Keys.PARADISE_PALACES] = (prefs[Keys.PARADISE_PALACES] ?: 0) + 1
                }
                success = true
            }
        }
        return success
    }

    suspend fun recordQuizAnswer(correct: Boolean, streak: Int) {
        context.noorDataStore.edit { prefs ->
            prefs[Keys.QUIZ_ANSWERED] = (prefs[Keys.QUIZ_ANSWERED] ?: 0) + 1
            if (correct) {
                prefs[Keys.QUIZ_CORRECT] = (prefs[Keys.QUIZ_CORRECT] ?: 0) + 1
                prefs[Keys.HASANAAT_POINTS] = (prefs[Keys.HASANAAT_POINTS] ?: 100L) + 10L
                prefs[Keys.LIFETIME_POINTS] = (prefs[Keys.LIFETIME_POINTS] ?: 100L) + 10L
                val best = prefs[Keys.QUIZ_BEST_STREAK] ?: 0
                if (streak > best) prefs[Keys.QUIZ_BEST_STREAK] = streak
            }
        }
    }

    suspend fun toggleMuhasabahItem(dateKey: String, id: String, points: Int) {
        context.noorDataStore.edit { prefs ->
            val storedDate = prefs[Keys.MUHASABAH_DATE_KEY].orEmpty()
            val base = if (storedDate == dateKey) prefs[Keys.MUHASABAH_CHECKED] ?: emptySet() else emptySet()
            val adding = id !in base
            prefs[Keys.MUHASABAH_DATE_KEY] = dateKey
            prefs[Keys.MUHASABAH_CHECKED] = if (adding) base + id else base - id
            if (adding) {
                prefs[Keys.MUHASABAH_TOTAL] = (prefs[Keys.MUHASABAH_TOTAL] ?: 0) + 1
                prefs[Keys.HASANAAT_POINTS] = (prefs[Keys.HASANAAT_POINTS] ?: 100L) + points
                prefs[Keys.LIFETIME_POINTS] = (prefs[Keys.LIFETIME_POINTS] ?: 100L) + points
            }
        }
    }

    suspend fun saveMuhasabahNote(note: String) {
        context.noorDataStore.edit { it[Keys.MUHASABAH_NOTE] = note }
    }

    suspend fun toggleReminderEnabled(id: String, enabled: Boolean) {
        context.noorDataStore.edit { prefs ->
            val cur = prefs[Keys.ENABLED_REMINDERS] ?: emptySet()
            prefs[Keys.ENABLED_REMINDERS] = if (enabled) cur + id else cur - id
        }
    }

    suspend fun updateTasbihState(
        phraseId: String,
        count: Int,
        goal: Int,
        rounds: Int,
        lifetime: Long
    ) {
        context.noorDataStore.edit { prefs ->
            prefs[Keys.TASBIH_PHRASE_ID] = phraseId
            prefs[Keys.TASBIH_COUNT] = count
            prefs[Keys.TASBIH_GOAL] = goal
            prefs[Keys.TASBIH_ROUNDS] = rounds
            prefs[Keys.TASBIH_LIFETIME] = lifetime
        }
    }

    suspend fun saveCustomTasbihPhrases(phrases: List<TasbihPhrase>) {
        val serialized = phrases.joinToString("\n") {
            "${it.id}|${it.text.replace("\n", " ").replace("|", "")}"
        }
        context.noorDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_TASBIH_PHRASES] = serialized
        }
    }

    suspend fun selectMuezzin(id: String) {
        context.noorDataStore.edit { it[Keys.SELECTED_MUEZZIN_ID] = id }
    }

    suspend fun toggleAdhanPrayer(prayerName: String, enabled: Boolean) {
        context.noorDataStore.edit { prefs ->
            val cur = prefs[Keys.ENABLED_ADHAN_PRAYERS] ?: emptySet()
            prefs[Keys.ENABLED_ADHAN_PRAYERS] = if (enabled) cur + prayerName else cur - prayerName
        }
    }

    suspend fun setVoiceDhikrEnabled(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.VOICE_DHIKR_ENABLED] = enabled }
    }

    suspend fun setVoiceDhikrInterval(minutes: Int) {
        context.noorDataStore.edit { it[Keys.VOICE_DHIKR_INTERVAL] = minutes.coerceIn(5, 60) }
    }

    suspend fun setVoiceDhikrRandomMode(random: Boolean) {
        context.noorDataStore.edit { it[Keys.VOICE_DHIKR_RANDOM] = random }
    }

    suspend fun toggleVoiceDhikrPhrase(phraseId: String) {
        context.noorDataStore.edit { prefs ->
            val cur = prefs[Keys.VOICE_DHIKR_SELECTED_IDS]
                ?: setOf("salawat", "istighfar", "hawqala", "subhanallah")
            prefs[Keys.VOICE_DHIKR_SELECTED_IDS] = if (phraseId in cur) {
                if (cur.size > 1) cur - phraseId else cur
            } else {
                cur + phraseId
            }
        }
    }

    suspend fun setVoiceDhikrCustomText(text: String) {
        context.noorDataStore.edit { it[Keys.VOICE_DHIKR_CUSTOM_TEXT] = text.trim() }
    }

    suspend fun setVoiceDhikrSpeechRate(rate: Float) {
        context.noorDataStore.edit { it[Keys.VOICE_DHIKR_SPEECH_RATE] = rate.coerceIn(0.65f, 1.35f) }
    }

    suspend fun recordVoiceDhikrPlayed() {
        context.noorDataStore.edit { prefs ->
            prefs[Keys.VOICE_DHIKR_TOTAL_PLAYED] = (prefs[Keys.VOICE_DHIKR_TOTAL_PLAYED] ?: 0) + 1
            prefs[Keys.HASANAAT_POINTS] = (prefs[Keys.HASANAAT_POINTS] ?: 100L) + 5L
            prefs[Keys.LIFETIME_POINTS] = (prefs[Keys.LIFETIME_POINTS] ?: 100L) + 5L
        }
    }
}
