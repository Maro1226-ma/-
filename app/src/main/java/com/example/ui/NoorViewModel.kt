package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdhanAudioPlayer
import com.example.data.AdhanData
import com.example.data.AdhanPlayerState
import com.example.data.AdhanScheduler
import com.example.data.AppPreferences
import com.example.data.AssetsLoader
import com.example.data.AudioPlayerState
import com.example.data.AyahItem
import com.example.data.BukhariHadith
import com.example.data.CalculationMethod
import com.example.data.CityInfo
import com.example.data.DailyHadith
import com.example.data.DailyVerse
import com.example.data.DaySchedule
import com.example.data.MuezzinInfo
import com.example.data.VoiceDhikrCatalog
import com.example.data.VoiceDhikrScheduler
import com.example.data.VoiceDhikrSpeaker
import com.example.data.VoiceTtsState
import com.example.data.DhikrCategory
import com.example.data.DuaEntry
import com.example.data.EncyclopediaContent
import com.example.data.IslamicApiRepository
import com.example.data.IslamicContent
import com.example.data.PrayerTimeCalculator
import com.example.data.PrayerType
import com.example.data.PreferencesRepository
import com.example.data.QuizQuestion
import com.example.data.QuranAudioPlayer
import com.example.data.RecitersData
import com.example.data.ReminderItem
import com.example.data.ReminderScheduler
import com.example.data.SurahDetail
import com.example.data.SurahMeta
import com.example.data.TasbihPhrase
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

enum class NoorTab {
    HOME, QURAN, ADHKAR, TASBIH, EXPLORE
}

enum class SubScreen {
    NONE,
    QIBLA,
    PARADISE,
    QUIZ_GAME,
    QUESTIONS_ENCYCLOPEDIA,
    MUHASABAH,
    REMINDERS,
    HADITH_CHECKER,
    BUKHARI,
    SEERAH,
    TAJWEED,
    HIJRI_CALENDAR,
    QURANIC_BOOKS,
    ACHIEVEMENTS,
    STORIES,
    FIQH_BOOK,
    ABOUT,
    ADHAN,
    VOICE_DHIKR
}

data class NoorUiState(
    val prefs: AppPreferences = AppPreferences(),
    val activeTab: NoorTab = NoorTab.HOME,
    val activeSubScreen: SubScreen = SubScreen.NONE,
    val selectedCity: CityInfo = IslamicContent.cities.first(),
    val activeLat: Double = 21.4225,
    val activeLon: Double = 39.8262,
    val activeLocationName: String = "مكة المكرمة",
    val activeTimeZoneId: String = "Asia/Riyadh",
    val daySchedule: DaySchedule = PrayerTimeCalculator.calculateDaySchedule(
        nowMillis = System.currentTimeMillis(),
        latitude = 21.4225,
        longitude = 39.8262,
        timeZoneId = "Asia/Riyadh",
        method = CalculationMethod.UMM_AL_QURA,
        completedPrayers = emptySet()
    ),
    val qiblaBearing: Double = PrayerTimeCalculator.calculateQiblaBearing(21.4225, 39.8262),
    val distanceToMakkahKm: Double = PrayerTimeCalculator.calculateDistanceToMakkahKm(21.4225, 39.8262),
    val dailyVerse: DailyVerse = IslamicContent.dailyVerses.first(),
    val dailyHadith: DailyHadith = IslamicContent.dailyHadiths.first(),
    val selectedDhikrCategory: DhikrCategory = DhikrCategory.MORNING,
    val dhikrProgress: Map<String, Int> = emptyMap(),
    val showSettingsSheet: Boolean = false,
    // Assets data
    val allDuas: List<DuaEntry> = emptyList(),
    val allQuestions: List<QuizQuestion> = emptyList(),
    // Quran state
    val surahList: List<SurahMeta> = emptyList(),
    val isLoadingSurahList: Boolean = false,
    val surahListError: String? = null,
    val selectedSurah: SurahDetail? = null,
    val isLoadingSurah: Boolean = false,
    val surahError: String? = null,
    val selectedSurahTafsir: List<AyahItem> = emptyList(),
    val isLoadingTafsir: Boolean = false,
    val audioState: AudioPlayerState = AudioPlayerState(),
    // Bukhari state
    val selectedBukhariSection: Int = 0,
    val bukhariHadiths: List<BukhariHadith> = EncyclopediaContent.starterBukhariHadiths,
    val isLoadingBukhari: Boolean = false,
    val bukhariError: String? = null,
    val muezzins: List<MuezzinInfo> = AdhanData.starterMuezzins,
    val isLoadingMuezzins: Boolean = false,
    val muezzinsError: String? = null,
    val adhanPlayerState: AdhanPlayerState = AdhanPlayerState(),
    val voiceTtsState: VoiceTtsState = VoiceTtsState(),
    val voiceDhikrRemainingSec: Int = 600,
    val voiceDhikrLastSpoken: String = "",
    // Status banner toast message
    val statusMessage: String? = null
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application.applicationContext)
    private val apiRepository = IslamicApiRepository(application.applicationContext)
    private val audioPlayer = QuranAudioPlayer(viewModelScope)
    private val adhanPlayer = AdhanAudioPlayer()
    private val voiceSpeaker = VoiceDhikrSpeaker(application.applicationContext)
    private var voiceDhikrCycleIndex = 0
    private var voiceDhikrTimerInitialized = false

    private val _uiState = MutableStateFlow(NoorUiState())
    val uiState: StateFlow<NoorUiState> = _uiState.asStateFlow()

    init {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val verse = IslamicContent.dailyVerses[dayOfYear % IslamicContent.dailyVerses.size]
        val hadith = IslamicContent.dailyHadiths[dayOfYear % IslamicContent.dailyHadiths.size]
        _uiState.update { it.copy(dailyVerse = verse, dailyHadith = hadith) }

        viewModelScope.launch(Dispatchers.IO) {
            val duas = AssetsLoader.loadAllDuas(application.applicationContext)
            val questions = AssetsLoader.loadAllQuestions(application.applicationContext)
            _uiState.update { it.copy(allDuas = duas, allQuestions = questions) }
        }

        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                applyPreferences(prefs, System.currentTimeMillis())
            }
        }

        viewModelScope.launch {
            audioPlayer.state.collect { audio ->
                _uiState.update { it.copy(audioState = audio) }
            }
        }

        viewModelScope.launch {
            adhanPlayer.state.collect { adhan ->
                _uiState.update { it.copy(adhanPlayerState = adhan) }
            }
        }

        viewModelScope.launch {
            voiceSpeaker.state.collect { tts ->
                _uiState.update { it.copy(voiceTtsState = tts) }
            }
        }

        viewModelScope.launch {
            while (true) {
                delay(1000L)
                recalculateSchedule(System.currentTimeMillis())
                tickVoiceDhikr()
            }
        }

        loadSurahList()
        loadAdhanCatalog()
    }

    private fun applyPreferences(prefs: AppPreferences, nowMillis: Long) {
        val city = IslamicContent.findCityById(prefs.selectedCityId)
        val useGps = prefs.useCustomGps
        val lat = if (useGps) prefs.customLat else city.latitude
        val lon = if (useGps) prefs.customLon else city.longitude
        val locName = if (useGps) prefs.customLocationName else city.nameAr
        val tzId = if (useGps) TimeZone.getDefault().id else city.timeZoneId
        val todayKey = PrayerTimeCalculator.getDateKey(nowMillis, tzId)
        val completed = if (prefs.prayerDateKey == todayKey) prefs.completedPrayers else emptySet()

        val schedule = PrayerTimeCalculator.calculateDaySchedule(
            nowMillis = nowMillis,
            latitude = lat,
            longitude = lon,
            timeZoneId = tzId,
            method = prefs.calculationMethod,
            completedPrayers = completed
        )

        _uiState.update { current ->
            val nextRem = if (!voiceDhikrTimerInitialized) {
                voiceDhikrTimerInitialized = true
                prefs.voiceDhikrIntervalMinutes * 60
            } else {
                current.voiceDhikrRemainingSec
            }
            current.copy(
                prefs = prefs,
                selectedCity = city,
                activeLat = lat,
                activeLon = lon,
                activeLocationName = locName,
                activeTimeZoneId = tzId,
                daySchedule = schedule,
                qiblaBearing = PrayerTimeCalculator.calculateQiblaBearing(lat, lon),
                distanceToMakkahKm = PrayerTimeCalculator.calculateDistanceToMakkahKm(lat, lon),
                voiceDhikrRemainingSec = nextRem
            )
        }
    }

    private fun recalculateSchedule(nowMillis: Long) {
        val state = _uiState.value
        val todayKey = PrayerTimeCalculator.getDateKey(nowMillis, state.activeTimeZoneId)
        val completed = if (state.prefs.prayerDateKey == todayKey) state.prefs.completedPrayers else emptySet()
        val schedule = PrayerTimeCalculator.calculateDaySchedule(
            nowMillis = nowMillis,
            latitude = state.activeLat,
            longitude = state.activeLon,
            timeZoneId = state.activeTimeZoneId,
            method = state.prefs.calculationMethod,
            completedPrayers = completed
        )
        _uiState.update { it.copy(daySchedule = schedule) }
    }

    fun selectTab(tab: NoorTab) {
        _uiState.update { it.copy(activeTab = tab, activeSubScreen = SubScreen.NONE) }
    }

    fun openSubScreen(screen: SubScreen) {
        _uiState.update { it.copy(activeSubScreen = screen) }
    }

    fun closeSubScreen() {
        _uiState.update { it.copy(activeSubScreen = SubScreen.NONE) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = visible) }
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch { repository.selectCity(cityId) }
    }

    fun setGpsLocation(lat: Double, lon: Double, label: String = "موقعي الحالي") {
        viewModelScope.launch { repository.setCustomLocation(lat, lon, label) }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { repository.setCalculationMethod(method) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun togglePrayerCompleted(type: PrayerType) {
        if (!type.isObligatory) return
        val tzId = _uiState.value.activeTimeZoneId
        val dateKey = PrayerTimeCalculator.getDateKey(System.currentTimeMillis(), tzId)
        viewModelScope.launch { repository.togglePrayerCompleted(dateKey, type) }
    }

    // Adhkar & Duas
    fun selectDhikrCategory(category: DhikrCategory) {
        _uiState.update { it.copy(selectedDhikrCategory = category) }
    }

    fun incrementDhikr(id: String, target: Int) {
        val current = _uiState.value.dhikrProgress[id] ?: 0
        if (current >= target) return
        val next = current + 1
        _uiState.update { state ->
            state.copy(dhikrProgress = state.dhikrProgress + (id to next))
        }
        if (next >= target) {
            viewModelScope.launch { repository.awardPoints(5L) }
        }
    }

    fun resetDhikrCategory(category: DhikrCategory) {
        val idsInCategory = if (category == DhikrCategory.FAVORITES) {
            _uiState.value.prefs.favoriteDhikrIds
        } else {
            IslamicContent.adhkarList.filter { it.category == category }.map { it.id }.toSet()
        }
        _uiState.update { state ->
            state.copy(dhikrProgress = state.dhikrProgress.filterKeys { it !in idsInCategory })
        }
    }

    fun toggleFavoriteDhikr(id: String) {
        viewModelScope.launch { repository.toggleFavoriteDhikr(id) }
    }

    fun toggleFavoriteDua(id: String) {
        viewModelScope.launch { repository.toggleFavoriteDua(id) }
    }

    fun adjustAdhkarFontScale(delta: Float) {
        val next = (_uiState.value.prefs.adhkarFontScale + delta).coerceIn(0.85f, 1.45f)
        viewModelScope.launch { repository.setAdhkarFontScale(next) }
    }

    // Quran & Audio
    fun loadSurahList() {
        if (_uiState.value.surahList.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSurahList = true, surahListError = null) }
            apiRepository.getSurahList()
                .onSuccess { list ->
                    _uiState.update { it.copy(surahList = list, isLoadingSurahList = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingSurahList = false,
                            surahListError = err.message ?: "تعذّر تحميل قائمة السور، تحقق من اتصال الإنترنت."
                        )
                    }
                }
        }
    }

    fun openSurah(surahNumber: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingSurah = true, surahError = null, selectedSurahTafsir = emptyList())
            }
            repository.setLastReadSurah(surahNumber)
            apiRepository.getSurahDetail(surahNumber)
                .onSuccess { detail ->
                    _uiState.update { it.copy(selectedSurah = detail, isLoadingSurah = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingSurah = false,
                            surahError = err.message ?: "تعذّر تحميل آيات السورة."
                        )
                    }
                }
        }
    }

    fun closeSurahDetail() {
        _uiState.update { it.copy(selectedSurah = null, surahError = null) }
    }

    fun loadTafsirForSurah(surahNumber: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTafsir = true) }
            apiRepository.getSurahTafsir(surahNumber)
                .onSuccess { list ->
                    _uiState.update { it.copy(selectedSurahTafsir = list, isLoadingTafsir = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoadingTafsir = false, statusMessage = "تعذّر تحميل التفسير حالياً") }
                }
        }
    }

    fun adjustQuranFontScale(delta: Float) {
        val next = (_uiState.value.prefs.quranFontScale + delta).coerceIn(0.8f, 1.5f)
        viewModelScope.launch { repository.setQuranFontScale(next) }
    }

    fun selectReciter(reciterId: String) {
        viewModelScope.launch { repository.selectReciter(reciterId) }
        val cur = _uiState.value.audioState
        if (cur.isPlaying && cur.currentSurahNumber != null) {
            val reciter = RecitersData.findById(reciterId)
            audioPlayer.playSurah(cur.currentSurahNumber, cur.currentSurahName, reciter, cur.repeatTarget)
        }
    }

    fun playSurahAudio(surahNumber: Int, surahName: String, repeatTarget: Int = _uiState.value.audioState.repeatTarget) {
        val reciter = RecitersData.findById(_uiState.value.prefs.selectedReciterId)
        audioPlayer.playSurah(surahNumber, surahName, reciter, repeatTarget)
    }

    fun toggleAudioPlayPause() = audioPlayer.togglePlayPause()
    fun seekAudio(positionMs: Int) = audioPlayer.seekTo(positionMs)
    fun setAudioRepeat(target: Int) = audioPlayer.setRepeatTarget(target)
    fun setAudioSpeed(speed: Float) = audioPlayer.setPlaybackSpeed(speed)
    fun stopAudio() = audioPlayer.stop()

    fun toggleMemorizedSurah(surahNumber: Int) {
        viewModelScope.launch { repository.toggleMemorizedSurah(surahNumber) }
    }

    // Bukhari
    fun loadBukhariSection(sectionNumber: Int, bookTitle: String) {
        if (sectionNumber == 0) {
            _uiState.update {
                it.copy(
                    selectedBukhariSection = 0,
                    bukhariHadiths = EncyclopediaContent.starterBukhariHadiths,
                    bukhariError = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(selectedBukhariSection = sectionNumber, isLoadingBukhari = true, bukhariError = null)
            }
            apiRepository.getBukhariSection(sectionNumber, bookTitle)
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            bukhariHadiths = list.ifEmpty { EncyclopediaContent.starterBukhariHadiths },
                            isLoadingBukhari = false
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isLoadingBukhari = false,
                            bukhariError = "تعذّر تحميل الباب من الإنترنت. يمكنك قراءة الأحاديث المحفوظة."
                        )
                    }
                }
        }
    }

    // Paradise & Hasanaat
    fun buildParadiseItem(itemId: String, cost: Int) {
        viewModelScope.launch {
            val ok = repository.purchaseParadiseItem(itemId, cost)
            _uiState.update {
                it.copy(
                    statusMessage = if (ok) "مبارك! تم إضافة هذا الغِراس إلى جنتك بإذن الله" else "رصيد الحسنات غير كافٍ، اجمع مزيداً من الذكر والمسابقات!"
                )
            }
        }
    }

    fun awardQuickPoints(points: Long) {
        viewModelScope.launch { repository.awardPoints(points) }
    }

    // Quiz
    fun recordQuizAnswer(correct: Boolean, streak: Int) {
        viewModelScope.launch { repository.recordQuizAnswer(correct, streak) }
    }

    // Muhasabah
    fun toggleMuhasabahItem(id: String, points: Int) {
        val dateKey = PrayerTimeCalculator.getDateKey(System.currentTimeMillis(), _uiState.value.activeTimeZoneId)
        viewModelScope.launch { repository.toggleMuhasabahItem(dateKey, id, points) }
    }

    fun saveMuhasabahNote(note: String) {
        viewModelScope.launch {
            repository.saveMuhasabahNote(note)
            _uiState.update { it.copy(statusMessage = "تم حفظ تأملاتك اليومية") }
        }
    }

    // Reminders
    fun toggleReminder(reminder: ReminderItem, enabled: Boolean) {
        val ctx = getApplication<Application>().applicationContext
        if (enabled) {
            ReminderScheduler.scheduleDailyReminder(ctx, reminder, reminder.defaultHour, reminder.defaultMinute)
        } else {
            ReminderScheduler.cancelReminder(ctx, reminder)
        }
        viewModelScope.launch { repository.toggleReminderEnabled(reminder.id, enabled) }
    }

    // Tasbih
    fun selectTasbihPhrase(phraseId: String) {
        val prefs = _uiState.value.prefs
        viewModelScope.launch {
            repository.updateTasbihState(
                phraseId = phraseId,
                count = 0,
                goal = prefs.tasbihGoal,
                rounds = 0,
                lifetime = prefs.tasbihLifetime
            )
        }
    }

    fun setTasbihGoal(goal: Int) {
        val prefs = _uiState.value.prefs
        viewModelScope.launch {
            repository.updateTasbihState(
                phraseId = prefs.tasbihPhraseId,
                count = 0,
                goal = goal,
                rounds = 0,
                lifetime = prefs.tasbihLifetime
            )
        }
    }

    fun incrementTasbih(): Boolean {
        val prefs = _uiState.value.prefs
        val goal = prefs.tasbihGoal
        val nextRaw = prefs.tasbihCount + 1
        val completedRound = goal > 0 && nextRaw >= goal
        val newCount = if (completedRound) 0 else nextRaw
        val newRounds = if (completedRound) prefs.tasbihRounds + 1 else prefs.tasbihRounds
        val newLifetime = prefs.tasbihLifetime + 1L

        _uiState.update { state ->
            state.copy(
                prefs = state.prefs.copy(
                    tasbihCount = newCount,
                    tasbihRounds = newRounds,
                    tasbihLifetime = newLifetime
                )
            )
        }

        viewModelScope.launch {
            repository.updateTasbihState(
                phraseId = prefs.tasbihPhraseId,
                count = newCount,
                goal = goal,
                rounds = newRounds,
                lifetime = newLifetime
            )
            if (completedRound) {
                repository.awardPoints(15L)
            }
        }
        return completedRound
    }

    fun resetTasbihCounter() {
        val prefs = _uiState.value.prefs
        viewModelScope.launch {
            repository.updateTasbihState(
                phraseId = prefs.tasbihPhraseId,
                count = 0,
                goal = prefs.tasbihGoal,
                rounds = 0,
                lifetime = prefs.tasbihLifetime
            )
        }
    }

    fun addCustomTasbihPhrase(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        val newPhrase = TasbihPhrase(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            text = cleaned,
            isCustom = true
        )
        val prefs = _uiState.value.prefs
        val updated = prefs.customTasbihPhrases + newPhrase
        viewModelScope.launch {
            repository.saveCustomTasbihPhrases(updated)
            repository.updateTasbihState(
                phraseId = newPhrase.id,
                count = 0,
                goal = prefs.tasbihGoal,
                rounds = 0,
                lifetime = prefs.tasbihLifetime
            )
        }
    }

    fun removeCustomTasbihPhrase(id: String) {
        val prefs = _uiState.value.prefs
        val updated = prefs.customTasbihPhrases.filterNot { it.id == id }
        val nextPhraseId = if (prefs.tasbihPhraseId == id) "subhanallah" else prefs.tasbihPhraseId
        viewModelScope.launch {
            repository.saveCustomTasbihPhrases(updated)
            if (nextPhraseId != prefs.tasbihPhraseId) {
                repository.updateTasbihState(
                    phraseId = nextPhraseId,
                    count = 0,
                    goal = prefs.tasbihGoal,
                    rounds = 0,
                    lifetime = prefs.tasbihLifetime
                )
            }
        }
    }

    // Adhan (50+ / 200+ muezzins)
    fun loadAdhanCatalog(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.muezzins.size > AdhanData.starterMuezzins.size) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMuezzins = true, muezzinsError = null) }
            apiRepository.getAdhanCatalog()
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            muezzins = if (list.isNotEmpty()) list else AdhanData.starterMuezzins,
                            isLoadingMuezzins = false,
                            muezzinsError = null
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            isLoadingMuezzins = false,
                            muezzinsError = "تم عرض قائمة المؤذنين الأساسية (21 مؤذناً). اتصل بالإنترنت لتحميل أكثر من 200 أذان عالمي."
                        )
                    }
                }
        }
    }

    fun selectMuezzin(muezzin: MuezzinInfo) {
        viewModelScope.launch {
            repository.selectMuezzin(muezzin.id)
            _uiState.update { it.copy(statusMessage = "تم اختيار: ${muezzin.nameAr}") }
        }
    }

    fun playOrStopAdhan(muezzin: MuezzinInfo) {
        if (_uiState.value.audioState.isPlaying) {
            audioPlayer.togglePlayPause()
        }
        adhanPlayer.play(muezzin)
    }

    fun stopAdhan() = adhanPlayer.stop()

    fun toggleAdhanPrayer(prayerType: PrayerType, enabled: Boolean) {
        val ctx = getApplication<Application>().applicationContext
        val entry = _uiState.value.daySchedule.entries.firstOrNull { it.type == prayerType }
        val muezzin = AdhanData.findById(_uiState.value.muezzins, _uiState.value.prefs.selectedMuezzinId)
        if (enabled && entry != null) {
            AdhanScheduler.schedulePrayerAdhan(ctx, prayerType, entry.epochMillis, muezzin.nameAr)
        } else {
            AdhanScheduler.cancelPrayerAdhan(ctx, prayerType)
        }
        viewModelScope.launch { repository.toggleAdhanPrayer(prayerType.name, enabled) }
    }

    // Voice Dhikr (TTS every N minutes)
    private fun tickVoiceDhikr() {
        val state = _uiState.value
        if (!state.prefs.voiceDhikrEnabled) return
        val next = state.voiceDhikrRemainingSec - 1
        if (next <= 0) {
            triggerVoiceDhikrNow(record = true)
            _uiState.update { it.copy(voiceDhikrRemainingSec = state.prefs.voiceDhikrIntervalMinutes * 60) }
        } else {
            _uiState.update { it.copy(voiceDhikrRemainingSec = next) }
        }
    }

    private fun nextVoiceDhikrPhrase(): String {
        val prefs = _uiState.value.prefs
        val active = VoiceDhikrCatalog.resolveActivePhrases(
            prefs.voiceDhikrSelectedIds,
            prefs.voiceDhikrCustomText
        )
        return if (prefs.voiceDhikrRandomMode) {
            active.random()
        } else {
            val phrase = active[voiceDhikrCycleIndex % active.size]
            voiceDhikrCycleIndex = (voiceDhikrCycleIndex + 1) % active.size
            phrase
        }
    }

    fun triggerVoiceDhikrNow(record: Boolean = false, overrideText: String? = null) {
        val phrase = overrideText ?: nextVoiceDhikrPhrase()
        voiceSpeaker.speak(phrase, _uiState.value.prefs.voiceDhikrSpeechRate)
        _uiState.update { it.copy(voiceDhikrLastSpoken = phrase) }
        if (record) {
            viewModelScope.launch { repository.recordVoiceDhikrPlayed() }
        }
    }

    fun stopVoiceDhikrSpeaking() = voiceSpeaker.stop()

    fun setVoiceDhikrEnabled(enabled: Boolean) {
        val ctx = getApplication<Application>().applicationContext
        val prefs = _uiState.value.prefs
        if (enabled) {
            val sample = nextVoiceDhikrPhrase()
            VoiceDhikrScheduler.scheduleRepeating(ctx, prefs.voiceDhikrIntervalMinutes, sample)
            _uiState.update {
                it.copy(
                    voiceDhikrRemainingSec = prefs.voiceDhikrIntervalMinutes * 60,
                    statusMessage = "تم تفعيل الذكر الصوتي كل ${prefs.voiceDhikrIntervalMinutes} دقائق"
                )
            }
            voiceSpeaker.speak(sample, prefs.voiceDhikrSpeechRate)
            _uiState.update { it.copy(voiceDhikrLastSpoken = sample) }
        } else {
            VoiceDhikrScheduler.cancel(ctx)
            voiceSpeaker.stop()
            _uiState.update { it.copy(statusMessage = "تم إيقاف الذكر الصوتي التلقائي") }
        }
        viewModelScope.launch { repository.setVoiceDhikrEnabled(enabled) }
    }

    fun setVoiceDhikrInterval(minutes: Int) {
        val ctx = getApplication<Application>().applicationContext
        val prefs = _uiState.value.prefs
        _uiState.update { it.copy(voiceDhikrRemainingSec = minutes * 60) }
        if (prefs.voiceDhikrEnabled) {
            VoiceDhikrScheduler.scheduleRepeating(ctx, minutes, nextVoiceDhikrPhrase())
        }
        viewModelScope.launch { repository.setVoiceDhikrInterval(minutes) }
    }

    fun setVoiceDhikrRandomMode(random: Boolean) {
        viewModelScope.launch { repository.setVoiceDhikrRandomMode(random) }
    }

    fun toggleVoiceDhikrPhrase(phraseId: String) {
        viewModelScope.launch { repository.toggleVoiceDhikrPhrase(phraseId) }
    }

    fun setVoiceDhikrCustomText(text: String) {
        viewModelScope.launch {
            repository.setVoiceDhikrCustomText(text)
            _uiState.update { it.copy(statusMessage = "تم حفظ الذكر المخصّص") }
        }
    }

    fun setVoiceDhikrSpeechRate(rate: Float) {
        viewModelScope.launch { repository.setVoiceDhikrSpeechRate(rate) }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.releasePlayer()
        adhanPlayer.release()
        voiceSpeaker.shutdown()
    }
}
