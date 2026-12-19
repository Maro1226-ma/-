package com.example.data

import android.icu.util.IslamicCalendar
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object PrayerTimeCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    private val hijriMonths = listOf(
        "محرّم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوّال",
        "ذو القعدة",
        "ذو الحجة"
    )

    private val gregorianMonths = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val dayNames = mapOf(
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة",
        Calendar.SATURDAY to "السبت"
    )

    fun calculateDaySchedule(
        nowMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod,
        completedPrayers: Set<String>
    ): DaySchedule {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(nowMillis) / 3_600_000.0

        val todayTimes = computeRawPrayerHours(year, month, day, latitude, longitude, tzOffsetHours, method)
        val entriesBase = todayTimes.map { (type, hours) ->
            val millis = hoursToEpochMillis(year, month, day, tz, hours)
            Triple(type, millis, formatTimeArabic(millis, tz))
        }

        val nextIdx = entriesBase.indexOfFirst { (_, millis, _) ->
            millis > nowMillis
        }

        val nextPrayerType: PrayerType
        val nextPrayerMillis: Long
        val prevPrayerMillis: Long

        if (nextIdx >= 0) {
            nextPrayerType = entriesBase[nextIdx].first
            nextPrayerMillis = entriesBase[nextIdx].second
            prevPrayerMillis = if (nextIdx > 0) {
                entriesBase[nextIdx - 1].second
            } else {
                // Yesterday's Isha
                val yCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
                val yTimes = computeRawPrayerHours(
                    yCal.get(Calendar.YEAR),
                    yCal.get(Calendar.MONTH) + 1,
                    yCal.get(Calendar.DAY_OF_MONTH),
                    latitude,
                    longitude,
                    tzOffsetHours,
                    method
                )
                hoursToEpochMillis(
                    yCal.get(Calendar.YEAR),
                    yCal.get(Calendar.MONTH) + 1,
                    yCal.get(Calendar.DAY_OF_MONTH),
                    tz,
                    yTimes.last().second
                )
            }
        } else {
            // Next prayer is tomorrow's Fajr
            val tCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tTzOffset = tz.getOffset(tCal.timeInMillis) / 3_600_000.0
            val tTimes = computeRawPrayerHours(
                tCal.get(Calendar.YEAR),
                tCal.get(Calendar.MONTH) + 1,
                tCal.get(Calendar.DAY_OF_MONTH),
                latitude,
                longitude,
                tTzOffset,
                method
            )
            nextPrayerType = PrayerType.FAJR
            nextPrayerMillis = hoursToEpochMillis(
                tCal.get(Calendar.YEAR),
                tCal.get(Calendar.MONTH) + 1,
                tCal.get(Calendar.DAY_OF_MONTH),
                tz,
                tTimes.first().second
            )
            prevPrayerMillis = entriesBase.last().second
        }

        val remainingMillis = (nextPrayerMillis - nowMillis).coerceAtLeast(0L)
        val totalSpan = (nextPrayerMillis - prevPrayerMillis).coerceAtLeast(1L)
        val progress = ((nowMillis - prevPrayerMillis).toFloat() / totalSpan.toFloat()).coerceIn(0f, 1f)

        val entries = entriesBase.map { (type, millis, formatted) ->
            PrayerTimeEntry(
                type = type,
                epochMillis = millis,
                formattedTime = formatted,
                isNext = (nextIdx >= 0 && type == nextPrayerType) || (nextIdx < 0 && type == PrayerType.FAJR),
                isPassed = millis <= nowMillis,
                isCompleted = type.name in completedPrayers
            )
        }

        return DaySchedule(
            entries = entries,
            nextPrayer = nextPrayerType,
            nextPrayerEpochMillis = nextPrayerMillis,
            remainingMillis = remainingMillis,
            progressToNext = progress,
            hijriDateAr = formatHijriDate(nowMillis, tz),
            gregorianDateAr = formatGregorianDate(cal)
        )
    }

    fun getDateKey(nowMillis: Long, timeZoneId: String): String {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatCountdown(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    /** Returns Qibla bearing in degrees clockwise from True North [0, 360). */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lon1 = Math.toRadians(longitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val lon2 = Math.toRadians(KAABA_LON)
        val dLon = lon2 - lon1

        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    /** Returns great-circle distance to the Kaaba in kilometers. */
    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Double {
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)

        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    private fun computeRawPrayerHours(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double,
        tzOffset: Double,
        method: CalculationMethod
    ): List<Pair<PrayerType, Double>> {
        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)

        val sun0 = sunPosition(jd + 0.5)
        val transit = fixHour(12.0 + tzOffset - lon / 15.0 - sun0.equationOfTime)

        val fajr = transit - computeSunAngleOffset(lat, sun0.declination, method.fajrAngle)
        val sunrise = transit - computeSunAngleOffset(lat, sun0.declination, 0.833)
        val dhuhr = transit + (2.0 / 60.0) // small precautionary offset past zenith
        val asr = transit + computeAsrOffset(lat, sun0.declination, factor = 1.0)
        val maghrib = transit + computeSunAngleOffset(lat, sun0.declination, 0.833)
        val isha = if (method.ishaIntervalMinutes != null) {
            maghrib + method.ishaIntervalMinutes / 60.0
        } else {
            transit + computeSunAngleOffset(lat, sun0.declination, method.ishaAngle ?: 17.0)
        }

        return listOf(
            PrayerType.FAJR to fixHour(fajr),
            PrayerType.SUNRISE to fixHour(sunrise),
            PrayerType.DHUHR to fixHour(dhuhr),
            PrayerType.ASR to fixHour(asr),
            PrayerType.MAGHRIB to fixHour(maghrib),
            PrayerType.ISHA to fixHour(isha)
        )
    }

    private data class SunCoords(val declination: Double, val equationOfTime: Double)

    private fun sunPosition(jd: Double): SunCoords {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return SunCoords(declination = decl, equationOfTime = eqt)
    }

    private fun computeSunAngleOffset(lat: Double, decl: Double, angle: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val value = (numerator / denominator).coerceIn(-1.0, 1.0)
        return acosDeg(value) / 15.0
    }

    private fun computeAsrOffset(lat: Double, decl: Double, factor: Double): Double {
        val cotAngle = factor + tan(Math.toRadians(abs(lat - decl)))
        val angle = -Math.toDegrees(atan(1.0 / cotAngle))
        return computeSunAngleOffset(lat, decl, angle)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun hoursToEpochMillis(year: Int, month: Int, day: Int, tz: TimeZone, hoursFloat: Double): Long {
        val totalMinutes = (hoursFloat * 60.0).roundToInt().coerceIn(0, 24 * 60 - 1)
        val hour = totalMinutes / 60
        val minute = totalMinutes % 60
        val c = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return c.timeInMillis
    }

    private fun formatTimeArabic(epochMillis: Long, tz: TimeZone): String {
        val c = Calendar.getInstance(tz).apply { timeInMillis = epochMillis }
        val hour24 = c.get(Calendar.HOUR_OF_DAY)
        val minute = c.get(Calendar.MINUTE)
        return String.format(Locale.US, "%02d:%02d", hour24, minute)
    }

    private fun formatHijriDate(nowMillis: Long, tz: TimeZone): String {
        return try {
            val islamic = IslamicCalendar(android.icu.util.TimeZone.getTimeZone(tz.id)).apply {
                timeInMillis = nowMillis
            }
            val day = islamic.get(IslamicCalendar.DAY_OF_MONTH)
            val monthIdx = islamic.get(IslamicCalendar.MONTH).coerceIn(0, hijriMonths.lastIndex)
            val year = islamic.get(IslamicCalendar.YEAR)
            "$day ${hijriMonths[monthIdx]} $year هـ"
        } catch (_: Exception) {
            ""
        }
    }

    private fun formatGregorianDate(cal: Calendar): String {
        val dayName = dayNames[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val monthIdx = cal.get(Calendar.MONTH).coerceIn(0, gregorianMonths.lastIndex)
        val year = cal.get(Calendar.YEAR)
        return "$dayName، $day ${gregorianMonths[monthIdx]} $year"
    }

    private fun fixAngle(a: Double): Double = (a - 360.0 * floor(a / 360.0))
    private fun fixHour(h: Double): Double = (h - 24.0 * floor(h / 24.0))
    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
}
