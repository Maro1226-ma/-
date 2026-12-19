package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

fun shareArabicText(context: Context, text: String, title: String = "مشاركة") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "$text\n\n— تطبيق نور")
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun shareApp(context: Context) {
    val message = buildString {
        appendLine("جرّب تطبيق «نور» — رفيقك الإسلامي اليومي 🌙")
        appendLine()
        appendLine("• مواقيت الصلاة بنظام 24 ساعة وبوصلة القبلة المباشرة")
        appendLine("• القرآن الكريم كاملاً مكتوباً مع التفسير الميسّر ومسموعاً بصوت 40 قارئاً")
        appendLine("• خاصية التحفيظ بالتكرار واختبار الحفظ")
        appendLine("• موسوعة 500 دعاء والأذكار اليومية والسبحة الإلكترونية")
        appendLine("• صحيح البخاري، فحص صحة الحديث، السيرة النبوية، الفقه والتجويد")
        appendLine("• ابني جنتك، حاسب نفسك، ذكّرني، التقويم الهجري، وأكثر من 400 سؤال وجواب")
        appendLine()
        append("الدالّ على الخير كفاعله، شاركه مع من تحب 🤍")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "تطبيق نور — رفيقك الإسلامي اليومي")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة تطبيق نور"))
}

@Suppress("DEPRECATION")
fun performGentleHaptic(context: Context, enabled: Boolean, strong: Boolean = false) {
    if (!enabled) return
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val duration = if (strong) 65L else 18L
                val amplitude = if (strong) 180 else 90
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                vibrator.vibrate(if (strong) 65L else 18L)
            }
        }
    } catch (_: Exception) {
        // Ignore gracefully on devices without vibrator support
    }
}
