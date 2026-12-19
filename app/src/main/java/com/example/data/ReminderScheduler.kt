package com.example.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

data class ReminderItem(
    val id: String,
    val title: String,
    val message: String,
    val defaultHour: Int,
    val defaultMinute: Int,
    val requestCode: Int
)

object DefaultReminders {
    val items: List<ReminderItem> = listOf(
        ReminderItem(
            id = "morning_adhkar",
            title = "تذكير أذكار الصباح",
            message = "ابدأ يومك بذكر الله وطمأنينة القلب",
            defaultHour = 6,
            defaultMinute = 30,
            requestCode = 1001
        ),
        ReminderItem(
            id = "duha_prayer",
            title = "صلاة الضحى",
            message = "لا تنسَ ركعتي الضحى، صلاة الأوابين",
            defaultHour = 9,
            defaultMinute = 30,
            requestCode = 1002
        ),
        ReminderItem(
            id = "quran_wird",
            title = "ورد القرآن اليومي",
            message = "خصص دقائق لقراءة وردك من كتاب الله",
            defaultHour = 13,
            defaultMinute = 30,
            requestCode = 1003
        ),
        ReminderItem(
            id = "evening_adhkar",
            title = "تذكير أذكار المساء",
            message = "حصّن نفسك بأذكار المساء في هذا الوقت المبارك",
            defaultHour = 17,
            defaultMinute = 30,
            requestCode = 1004
        ),
        ReminderItem(
            id = "istighfar",
            title = "وقت الاستغفار والذكر",
            message = "ردّد: أستغفر الله العظيم وأتوب إليه",
            defaultHour = 20,
            defaultMinute = 0,
            requestCode = 1005
        ),
        ReminderItem(
            id = "sleep_adhkar",
            title = "أذكار النوم وسورة الملك",
            message = "اختم يومك بالذكر وحاسب نفسك قبل النوم",
            defaultHour = 22,
            defaultMinute = 0,
            requestCode = 1006
        ),
        ReminderItem(
            id = "friday_salawat",
            title = "الصلاة على النبي ﷺ",
            message = "اللهم صلِّ وسلِّم على نبينا محمد وعلى آله وصحبه",
            defaultHour = 11,
            defaultMinute = 0,
            requestCode = 1007
        )
    )
}

object ReminderScheduler {
    const val CHANNEL_ID = "noor_reminders_channel"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_ID = "extra_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تذكيرات نور",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكيرات الأذكار والقرآن والعبادات اليومية"
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        reminder: ReminderItem,
        hour: Int,
        minute: Int
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, reminder.title)
            putExtra(EXTRA_MESSAGE, reminder.message)
            putExtra(EXTRA_ID, reminder.requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminder.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun cancelReminder(context: Context, reminder: ReminderItem) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            reminder.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun sendTestNotification(context: Context, title: String, message: String, id: Int = 9999) {
        ensureChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        nm.notify(id, notification)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "نور"
        val message = intent.getStringExtra(ReminderScheduler.EXTRA_MESSAGE) ?: "اذكر الله يذكرك"
        val id = intent.getIntExtra(ReminderScheduler.EXTRA_ID, 1000)
        runCatching {
            ReminderScheduler.sendTestNotification(context, title, message, id)
        }
    }
}
