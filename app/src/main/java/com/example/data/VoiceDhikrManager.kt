package com.example.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.Locale

data class VoiceDhikrPhrase(
    val id: String,
    val shortLabel: String,
    val spokenText: String
)

object VoiceDhikrCatalog {
    val phrases: List<VoiceDhikrPhrase> = listOf(
        VoiceDhikrPhrase("salawat", "صلِّ على النبي ﷺ", "اللهم صلِّ وسلِّم وبارك على نبينا محمد وعلى آله وصحبه أجمعين"),
        VoiceDhikrPhrase("istighfar", "أستغفر الله", "أستغفر الله العظيم وأتوب إليه"),
        VoiceDhikrPhrase("hawqala", "لا حول ولا قوة إلا بالله", "لا حول ولا قوة إلا بالله العلي العظيم"),
        VoiceDhikrPhrase("subhanallah", "سبحان الله وبحمده", "سبحان الله وبحمده، سبحان الله العظيم"),
        VoiceDhikrPhrase("alhamdulillah", "الحمد لله", "الحمد لله رب العالمين حمداً كثيراً طيباً مباركاً فيه"),
        VoiceDhikrPhrase("tahlil", "لا إله إلا الله", "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير"),
        VoiceDhikrPhrase("takbir", "الله أكبر", "الله أكبر كبيراً، والحمد لله كثيراً، وسبحان الله بكرة وأصيلاً"),
        VoiceDhikrPhrase("hasbi", "حسبي الله ونعم الوكيل", "حسبي الله لا إله إلا هو عليه توكلت وهو رب العرش العظيم"),
        VoiceDhikrPhrase("hayy", "يا حي يا قيوم", "يا حي يا قيوم برحمتك أستغيث"),
        VoiceDhikrPhrase("yunus", "دعاء ذي النون", "لا إله إلا أنت سبحانك إني كنت من الظالمين")
    )

    val intervalOptions: List<Int> = listOf(5, 10, 15, 30, 60)

    fun resolveActivePhrases(selectedIds: Set<String>, customText: String): List<String> {
        val list = phrases.filter { it.id in selectedIds }.map { it.spokenText }.toMutableList()
        val custom = customText.trim()
        if (custom.isNotEmpty()) {
            list.add(custom)
        }
        if (list.isEmpty()) {
            list.add(phrases.first().spokenText)
        }
        return list
    }
}

data class VoiceTtsState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val error: String? = null
)

class VoiceDhikrSpeaker(context: Context) {
    private val _state = MutableStateFlow(VoiceTtsState())
    val state: StateFlow<VoiceTtsState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var pendingText: String? = null
    private var pendingRate: Float = 0.95f

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    val arLocale = Locale.forLanguageTag("ar")
                    val res = engine.setLanguage(arLocale)
                    val available = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.update { it.copy(isSpeaking = true) }
                        }

                        override fun onDone(utteranceId: String?) {
                            _state.update { it.copy(isSpeaking = false) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _state.update { it.copy(isSpeaking = false) }
                        }
                    })
                    _state.value = VoiceTtsState(
                        isReady = true,
                        isSpeaking = false,
                        error = if (available) null else "صوت اللغة العربية غير مثبّت بالكامل على هذا الجهاز، سيحاول التطبيق القراءة بالصوت الافتراضي."
                    )
                    pendingText?.let { queued ->
                        pendingText = null
                        speak(queued, pendingRate)
                    }
                }
            } else {
                _state.value = VoiceTtsState(
                    isReady = false,
                    isSpeaking = false,
                    error = "محرك النطق الصوتي غير متوفر حالياً على هذا الجهاز."
                )
            }
        }
    }

    fun speak(text: String, rate: Float = 0.95f) {
        val engine = tts ?: return
        if (!_state.value.isReady) {
            pendingText = text
            pendingRate = rate
            return
        }
        runCatching {
            engine.setSpeechRate(rate.coerceIn(0.65f, 1.35f))
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dhikr_${System.currentTimeMillis()}")
        }.onFailure {
            _state.update { it.copy(error = "تعذّر تشغيل النطق الصوتي.") }
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        _state.update { it.copy(isSpeaking = false) }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}

object VoiceDhikrScheduler {
    const val CHANNEL_ID = "noor_voice_dhikr_channel"
    const val EXTRA_PHRASE = "extra_phrase"
    private const val REQUEST_CODE = 3001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "الذكر الصوتي الدوري",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الذكر الدورية كل 10 دقائق أو حسب اختيارك"
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleRepeating(context: Context, intervalMinutes: Int, phraseText: String) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, VoiceDhikrReceiver::class.java).apply {
            putExtra(EXTRA_PHRASE, phraseText)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val intervalMs = intervalMinutes.coerceAtLeast(5) * 60_000L
        val triggerAt = System.currentTimeMillis() + intervalMs
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            intervalMs,
            pi
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, VoiceDhikrReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}

class VoiceDhikrReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val phrase = intent.getStringExtra(VoiceDhikrScheduler.EXTRA_PHRASE)
            ?: VoiceDhikrCatalog.phrases.random().spokenText
        runCatching {
            VoiceDhikrScheduler.ensureChannel(context)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                3002,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, VoiceDhikrScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("تذكير بالذكر")
                .setContentText(phrase)
                .setStyle(NotificationCompat.BigTextStyle().bigText(phrase))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify(3002, notification)
        }
    }
}

object AdhanScheduler {
    const val CHANNEL_ID = "noor_adhan_channel"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_MUEZZIN_NAME = "extra_muezzin_name"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تنبيهات الأذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات دخول وقت الصلاة والأذان"
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun schedulePrayerAdhan(
        context: Context,
        prayerType: PrayerType,
        epochMillis: Long,
        muezzinName: String
    ) {
        if (!prayerType.isObligatory) return
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerType.nameAr)
            putExtra(EXTRA_MUEZZIN_NAME, muezzinName)
        }
        val reqCode = 2100 + prayerType.ordinal
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        var triggerAt = epochMillis
        if (triggerAt <= System.currentTimeMillis()) {
            triggerAt = Calendar.getInstance().apply {
                timeInMillis = epochMillis
                add(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun cancelPrayerAdhan(context: Context, prayerType: PrayerType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AdhanReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            2100 + prayerType.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = intent.getStringExtra(AdhanScheduler.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val muezzin = intent.getStringExtra(AdhanScheduler.EXTRA_MUEZZIN_NAME) ?: "نور"
        runCatching {
            AdhanScheduler.ensureChannel(context)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                2200,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val text = "حان الآن موعد أذان $prayer — $muezzin"
            val notification = NotificationCompat.Builder(context, AdhanScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("أذان $prayer")
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            nm.notify(2200 + prayer.hashCode().and(0xFF), notification)
        }
    }
}
