package com.example.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URLEncoder

data class MuezzinInfo(
    val id: String,
    val nameAr: String,
    val locationAr: String,
    val category: String,
    val url: String
)

data class AdhanPlayerState(
    val currentId: String? = null,
    val currentName: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val error: String? = null
)

object AdhanData {

    /**
     * Verified public starter Adhan recordings from IslamCan (21 distinct MP3 files).
     * Combined with live discovery from Kiwifu/adhan-mp3 (200+ MP3 recordings via jsDelivr CDN),
     * users get 50+ to 200+ distinct muezzins and mosques worldwide.
     */
    val starterMuezzins: List<MuezzinInfo> = listOf(
        MuezzinInfo("ic_1", "أذان المسجد الحرام - مكة (1)", "مكة المكرمة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan1.mp3"),
        MuezzinInfo("ic_2", "أذان المسجد النبوي - المدينة (2)", "المدينة المنورة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan2.mp3"),
        MuezzinInfo("ic_3", "أذان المسجد الأقصى المبارك (3)", "القدس الشريف", "الأقصى والقدس", "https://www.islamcan.com/audio/adhan/azan3.mp3"),
        MuezzinInfo("ic_4", "أذان مصري خاشع (4)", "القاهرة، مصر", "مصر", "https://www.islamcan.com/audio/adhan/azan4.mp3"),
        MuezzinInfo("ic_5", "أذان الحرم المكي - الفجر (5)", "مكة المكرمة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan5.mp3"),
        MuezzinInfo("ic_6", "أذان خليجي عذب (6)", "الخليج العربي", "الخليج", "https://www.islamcan.com/audio/adhan/azan6.mp3"),
        MuezzinInfo("ic_7", "أذان حجازي أصيل (7)", "الحجاز، السعودية", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan7.mp3"),
        MuezzinInfo("ic_8", "أذان الشيخ ناصر القطامي (8)", "الرياض، السعودية", "الخليج", "https://www.islamcan.com/audio/adhan/azan8.mp3"),
        MuezzinInfo("ic_9", "أذان مغاربي جميل (9)", "المغرب العربي", "المغرب العربي", "https://www.islamcan.com/audio/adhan/azan9.mp3"),
        MuezzinInfo("ic_10", "أذان مصري كلاسيكي (10)", "مصر", "مصر", "https://www.islamcan.com/audio/adhan/azan10.mp3"),
        MuezzinInfo("ic_11", "أذان تركي روحاني (11)", "إسطنبول، تركيا", "عالمي", "https://www.islamcan.com/audio/adhan/azan11.mp3"),
        MuezzinInfo("ic_12", "أذان الفجر الندي (12)", "مسجد قباء", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan12.mp3"),
        MuezzinInfo("ic_13", "أذان شامي عذب (13)", "بلاد الشام", "الأقصى والقدس", "https://www.islamcan.com/audio/adhan/azan13.mp3"),
        MuezzinInfo("ic_14", "أذان هادئ مؤثر (14)", "مختارات عالمية", "عالمي", "https://www.islamcan.com/audio/adhan/azan14.mp3"),
        MuezzinInfo("ic_15", "أذان الحرم النبوي الشريف (15)", "المدينة المنورة", "مكة والمدينة", "https://www.islamcan.com/audio/adhan/azan15.mp3"),
        MuezzinInfo("ic_16", "أذان كويتي خاشع (16)", "الكويت", "الخليج", "https://www.islamcan.com/audio/adhan/azan16.mp3"),
        MuezzinInfo("ic_17", "أذان جزائري أصيل (17)", "الجزائر", "المغرب العربي", "https://www.islamcan.com/audio/adhan/azan17.mp3"),
        MuezzinInfo("ic_18", "أذان قطري مميز (18)", "الدوحة، قطر", "الخليج", "https://www.islamcan.com/audio/adhan/azan18.mp3"),
        MuezzinInfo("ic_19", "أذان إماراتي ندي (19)", "الإمارات", "الخليج", "https://www.islamcan.com/audio/adhan/azan19.mp3"),
        MuezzinInfo("ic_20", "أذان أندلسي مؤثر (20)", "مختارات عالمية", "عالمي", "https://www.islamcan.com/audio/adhan/azan20.mp3"),
        MuezzinInfo("ic_21", "أذان عذب بصوت خاشع (21)", "مختارات عالمية", "عالمي", "https://www.islamcan.com/audio/adhan/azan21.mp3")
    )

    val categories: List<String> = listOf(
        "الكل",
        "مكة والمدينة",
        "الأقصى والقدس",
        "مصر",
        "الخليج",
        "المغرب العربي",
        "عالمي"
    )

    val adhanText: String = buildString {
        appendLine("اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ")
        appendLine("أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ")
        appendLine("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ")
        appendLine("حَيَّ عَلَى الصَّلَاةِ، حَيَّ عَلَى الصَّلَاةِ")
        appendLine("حَيَّ عَلَى الْفَلَاحِ، حَيَّ عَلَى الْفَلَاحِ")
        appendLine("(في أذان الفجر: الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ - مرتين)")
        appendLine("اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ")
        append("لَا إِلَهَ إِلَّا اللَّهُ")
    }

    const val duaAfterAdhan: String =
        "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ."

    fun buildMuezzinFromPath(index: Int, branch: String, rawPath: String): MuezzinInfo {
        val lower = rawPath.lowercase()
        val fileName = rawPath.substringAfterLast('/').removeSuffix(".mp3").removeSuffix(".MP3")
        val cleanName = fileName
            .replace('_', ' ')
            .replace('-', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()

        val (category, locationAr) = when {
            lower.contains("makk") || lower.contains("mecc") || lower.contains("haram") || lower.contains("mulla") ->
                "مكة والمدينة" to "مكة المكرمة"
            lower.contains("madin") || lower.contains("medin") || lower.contains("nabawi") || lower.contains("bukhari") || lower.contains("bokhari") ->
                "مكة والمدينة" to "المدينة المنورة"
            lower.contains("aqsa") || lower.contains("quds") || lower.contains("jerusal") || lower.contains("palest") || lower.contains("jordan") || lower.contains("syria") || lower.contains("lebanon") ->
                "الأقصى والقدس" to "القدس والشام"
            lower.contains("egypt") || lower.contains("misr") || lower.contains("cairo") || lower.contains("basit") || lower.contains("minsh") || lower.contains("husar") || lower.contains("naqsh") || lower.contains("refaat") || lower.contains("rifaat") || lower.contains("banna") || lower.contains("tobar") ->
                "مصر" to "جمهورية مصر"
            lower.contains("kuwait") || lower.contains("qatar") || lower.contains("uae") || lower.contains("dubai") || lower.contains("saudi") || lower.contains("afasy") || lower.contains("alafasy") || lower.contains("qatami") || lower.contains("dosari") || lower.contains("sudais") || lower.contains("shuraim") || lower.contains("maher") || lower.contains("bahrain") || lower.contains("oman") ->
                "الخليج" to "دول الخليج"
            lower.contains("morocc") || lower.contains("maroc") || lower.contains("alger") || lower.contains("tunis") || lower.contains("libya") || lower.contains("maghrib") ->
                "المغرب العربي" to "المغرب العربي"
            lower.contains("turk") || lower.contains("istanb") ->
                "عالمي" to "تركيا"
            lower.contains("indones") || lower.contains("malay") || lower.contains("brunei") ->
                "عالمي" to "جنوب شرق آسيا"
            else -> "عالمي" to "مؤذن عالمي"
        }

        val folderLabel = rawPath.substringBeforeLast('/', "").substringAfterLast('/').replace('_', ' ').replace('-', ' ').trim()
        val displayTitle = if (folderLabel.isNotBlank() && !cleanName.lowercase().contains(folderLabel.lowercase())) {
            "أذان: $cleanName ($folderLabel)"
        } else {
            "أذان: $cleanName"
        }

        val encodedPath = rawPath.split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        val url = "https://cdn.jsdelivr.net/gh/Kiwifu/adhan-mp3@$branch/$encodedPath"

        return MuezzinInfo(
            id = "gh_$index",
            nameAr = displayTitle,
            locationAr = locationAr,
            category = category,
            url = url
        )
    }

    fun findById(list: List<MuezzinInfo>, id: String): MuezzinInfo {
        return list.firstOrNull { it.id == id }
            ?: starterMuezzins.firstOrNull { it.id == id }
            ?: starterMuezzins.first()
    }
}

class AdhanAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private val _state = MutableStateFlow(AdhanPlayerState())
    val state: StateFlow<AdhanPlayerState> = _state.asStateFlow()

    fun play(muezzin: MuezzinInfo) {
        if (_state.value.currentId == muezzin.id && (_state.value.isPlaying || _state.value.isBuffering)) {
            stop()
            return
        }
        releaseInternal()
        _state.value = AdhanPlayerState(
            currentId = muezzin.id,
            currentName = muezzin.nameAr,
            isPlaying = false,
            isBuffering = true,
            error = null
        )

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { player ->
                player.start()
                _state.update { it.copy(isPlaying = true, isBuffering = false, error = null) }
            }
            setOnCompletionListener {
                _state.update { it.copy(isPlaying = false, isBuffering = false) }
            }
            setOnErrorListener { _, _, _ ->
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        error = "تعذّر تشغيل هذا الأذان الآن، جرّب مؤذناً آخر أو تحقق من الإنترنت."
                    )
                }
                true
            }
        }
        mediaPlayer = mp
        runCatching {
            mp.setDataSource(muezzin.url)
            mp.prepareAsync()
        }.onFailure {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    error = "تعذّر تحميل الملف الصوتي للأذان."
                )
            }
        }
    }

    fun stop() {
        releaseInternal()
        _state.value = AdhanPlayerState()
    }

    private fun releaseInternal() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() = releaseInternal()
}
