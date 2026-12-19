package com.example.data

import java.util.Locale

data class ReciterInfo(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val serverBaseUrl: String
) {
    /** Builds direct HTTPS MP3 URL for Surah number 1..114 (e.g., 001.mp3). */
    fun surahAudioUrl(surahNumber: Int): String {
        val base = if (serverBaseUrl.endsWith("/")) serverBaseUrl else "$serverBaseUrl/"
        return String.format(Locale.US, "%s%03d.mp3", base, surahNumber.coerceIn(1, 114))
    }
}

object RecitersData {
    /** 40 authentic renowned Quran reciters with real mp3quran.net HTTPS servers. */
    val reciters: List<ReciterInfo> = listOf(
        ReciterInfo("afs", "مشاري راشد العفاسي", "حفص عن عاصم", "https://server8.mp3quran.net/afs/"),
        ReciterInfo("abdulbasit_mujawwad", "عبد الباسط عبد الصمد", "مجود", "https://server7.mp3quran.net/basit/Almusshaf-Al-Mojawwad/"),
        ReciterInfo("abdulbasit_murattal", "عبد الباسط عبد الصمد", "مرتل", "https://server7.mp3quran.net/basit/"),
        ReciterInfo("sudais", "عبد الرحمن السديس", "حفص عن عاصم", "https://server11.mp3quran.net/sds/"),
        ReciterInfo("shuraim", "سعود الشريم", "حفص عن عاصم", "https://server7.mp3quran.net/shur/"),
        ReciterInfo("maher", "ماهر المعيقلي", "حفص عن عاصم", "https://server12.mp3quran.net/maher/"),
        ReciterInfo("dosari", "ياسر الدوسري", "حفص عن عاصم", "https://server11.mp3quran.net/yasser/"),
        ReciterInfo("minshawi_murattal", "محمد صديق المنشاوي", "مرتل", "https://server10.mp3quran.net/minsh/"),
        ReciterInfo("minshawi_mujawwad", "محمد صديق المنشاوي", "مجود", "https://server10.mp3quran.net/minsh/Almusshaf-Al-Mojawwad/"),
        ReciterInfo("hussary", "محمود خليل الحصري", "مرتل", "https://server13.mp3quran.net/husr/"),
        ReciterInfo("hussary_mujawwad", "محمود خليل الحصري", "مجود", "https://server13.mp3quran.net/husr/Almusshaf-Al-Mojawwad/"),
        ReciterInfo("ghamdi", "سعد الغامدي", "حفص عن عاصم", "https://server7.mp3quran.net/s_gmd/"),
        ReciterInfo("ajamy", "أحمد بن علي العجمي", "حفص عن عاصم", "https://server10.mp3quran.net/ajm/"),
        ReciterInfo("juhany", "عبد الله عواد الجهني", "حفص عن عاصم", "https://server13.mp3quran.net/jhn/"),
        ReciterInfo("qatami", "ناصر القطامي", "حفص عن عاصم", "https://server6.mp3quran.net/qtm/"),
        ReciterInfo("fares", "فارس عباد", "حفص عن عاصم", "https://server8.mp3quran.net/frs_a/"),
        ReciterInfo("islam_sobhi", "إسلام صبحي", "حفص عن عاصم", "https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem/"),
        ReciterInfo("idris_abkar", "إدريس أبكر", "حفص عن عاصم", "https://server6.mp3quran.net/abkr/"),
        ReciterInfo("muhaisny", "محمد المحيسني", "حفص عن عاصم", "https://server11.mp3quran.net/mhsny/"),
        ReciterInfo("shatri", "أبو بكر الشاطري", "حفص عن عاصم", "https://server11.mp3quran.net/shatri/"),
        ReciterInfo("ayoub", "محمد أيوب", "حفص عن عاصم", "https://server8.mp3quran.net/ayyub/"),
        ReciterInfo("jaber", "علي عبد الله جابر", "حفص عن عاصم", "https://server11.mp3quran.net/a_jbr/"),
        ReciterInfo("hudhaifi", "علي عبد الرحمن الحذيفي", "حفص عن عاصم", "https://server9.mp3quran.net/hthfi/"),
        ReciterInfo("matrood", "عبد الله المطرود", "حفص عن عاصم", "https://server8.mp3quran.net/mtrod/"),
        ReciterInfo("basfar", "عبد الله بصفر", "حفص عن عاصم", "https://server6.mp3quran.net/bsfr/"),
        ReciterInfo("banna", "محمود علي البنا", "مرتل", "https://server8.mp3quran.net/bna/"),
        ReciterInfo("tablawi", "محمد محمود الطبلاوي", "مرتل", "https://server12.mp3quran.net/tblawi/"),
        ReciterInfo("rifai", "هاني الرفاعي", "حفص عن عاصم", "https://server8.mp3quran.net/hani/"),
        ReciterInfo("budair", "صلاح البدير", "حفص عن عاصم", "https://server6.mp3quran.net/s_bud/"),
        ReciterInfo("bukhatir", "صلاح بو خاطر", "حفص عن عاصم", "https://server8.mp3quran.net/bu_khtr/"),
        ReciterInfo("luhaidan", "محمد اللحيدان", "حفص عن عاصم", "https://server8.mp3quran.net/lhdan/"),
        ReciterInfo("jibreen", "خالد الجليل", "حفص عن عاصم", "https://server10.mp3quran.net/jleel/"),
        ReciterInfo("salah_hashim", "صلاح الهاشم", "حفص عن عاصم", "https://server12.mp3quran.net/salah_hashim_m/"),
        ReciterInfo("zain", "الزين محمد أحمد", "حفص عن عاصم", "https://server9.mp3quran.net/alzain/"),
        ReciterInfo("omar_qazabri", "عمر القزابري", "ورش عن نافع", "https://server9.mp3quran.net/omar_warsh/"),
        ReciterInfo("yassin_warsh", "ياسين الجزائري", "ورش عن نافع", "https://server11.mp3quran.net/qari/"),
        ReciterInfo("nufais", "أحمد النفيس", "حفص عن عاصم", "https://server16.mp3quran.net/nufais/Rewayat-Hafs-A-n-Assem/"),
        ReciterInfo("hazaa_balushi", "هزاع البلوشي", "حفص عن عاصم", "https://server11.mp3quran.net/hazza/"),
        ReciterInfo("wadi_yamani", "وديع اليمني", "حفص عن عاصم", "https://server6.mp3quran.net/wdee3/"),
        ReciterInfo("raad_kurdi", "رعد محمد الكردي", "حفص عن عاصم", "https://server6.mp3quran.net/kurdi/")
    )

    fun findById(id: String): ReciterInfo =
        reciters.firstOrNull { it.id == id } ?: reciters.first()
}
