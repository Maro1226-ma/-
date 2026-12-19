package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class SurahMeta(
    val number: Int,
    val nameAr: String,
    val revelationTypeAr: String,
    val ayahCount: Int
)

data class AyahItem(
    val numberInSurah: Int,
    val text: String
)

data class SurahDetail(
    val meta: SurahMeta,
    val ayahs: List<AyahItem>
)

data class BukhariHadith(
    val number: Int,
    val bookName: String,
    val arabicText: String
)

/**
 * Fetches real complete Quran text (114 surahs / 6,236 ayahs), Tafsir al-Muyassar,
 * and Sahih al-Bukhari sections over HTTPS with private disk caching for offline reuse.
 */
class IslamicApiRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val cacheDir: File by lazy {
        File(context.filesDir, "islamic_cache").apply { mkdirs() }
    }

    suspend fun getSurahList(): Result<List<SurahMeta>> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheFile = File(cacheDir, "surah_list.json")
            val body = if (cacheFile.exists() && cacheFile.length() > 100) {
                cacheFile.readText()
            } else {
                val downloaded = fetchString("https://api.alquran.cloud/v1/surah")
                cacheFile.writeText(downloaded)
                downloaded
            }
            val data = JSONObject(body).getJSONArray("data")
            buildList {
                for (i in 0 until data.length()) {
                    val obj = data.getJSONObject(i)
                    val rev = if (obj.optString("revelationType") == "Meccan") "مكية" else "مدنية"
                    add(
                        SurahMeta(
                            number = obj.getInt("number"),
                            nameAr = obj.getString("name"),
                            revelationTypeAr = rev,
                            ayahCount = obj.getInt("numberOfAyahs")
                        )
                    )
                }
            }
        }
    }

    suspend fun getSurahDetail(surahNumber: Int): Result<SurahDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheFile = File(cacheDir, "surah_$surahNumber.json")
            val body = if (cacheFile.exists() && cacheFile.length() > 100) {
                cacheFile.readText()
            } else {
                val downloaded = fetchString("https://api.alquran.cloud/v1/surah/$surahNumber/quran-uthmani")
                cacheFile.writeText(downloaded)
                downloaded
            }
            val data = JSONObject(body).getJSONObject("data")
            val rev = if (data.optString("revelationType") == "Meccan") "مكية" else "مدنية"
            val ayahsJson = data.getJSONArray("ayahs")
            val ayahs = buildList {
                for (i in 0 until ayahsJson.length()) {
                    val a = ayahsJson.getJSONObject(i)
                    add(
                        AyahItem(
                            numberInSurah = a.getInt("numberInSurah"),
                            text = a.getString("text")
                        )
                    )
                }
            }
            SurahDetail(
                meta = SurahMeta(
                    number = data.getInt("number"),
                    nameAr = data.getString("name"),
                    revelationTypeAr = rev,
                    ayahCount = data.getInt("numberOfAyahs")
                ),
                ayahs = ayahs
            )
        }
    }

    suspend fun getSurahTafsir(surahNumber: Int): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheFile = File(cacheDir, "tafsir_$surahNumber.json")
            val body = if (cacheFile.exists() && cacheFile.length() > 100) {
                cacheFile.readText()
            } else {
                val downloaded = fetchString("https://api.alquran.cloud/v1/surah/$surahNumber/ar.muyassar")
                cacheFile.writeText(downloaded)
                downloaded
            }
            val ayahsJson = JSONObject(body).getJSONObject("data").getJSONArray("ayahs")
            buildList {
                for (i in 0 until ayahsJson.length()) {
                    val a = ayahsJson.getJSONObject(i)
                    add(
                        AyahItem(
                            numberInSurah = a.getInt("numberInSurah"),
                            text = a.getString("text")
                        )
                    )
                }
            }
        }
    }

    suspend fun getBukhariSection(sectionNumber: Int, bookTitle: String): Result<List<BukhariHadith>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cacheFile = File(cacheDir, "bukhari_sec_$sectionNumber.json")
                val body = if (cacheFile.exists() && cacheFile.length() > 100) {
                    cacheFile.readText()
                } else {
                    val downloaded = fetchString(
                        "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-bukhari/sections/$sectionNumber.json"
                    )
                    cacheFile.writeText(downloaded)
                    downloaded
                }
                val hadithsJson = JSONObject(body).getJSONArray("hadiths")
                buildList {
                    val limit = minOf(hadithsJson.length(), 80)
                    for (i in 0 until limit) {
                        val h = hadithsJson.getJSONObject(i)
                        val text = h.optString("text").trim()
                        if (text.isNotEmpty()) {
                            add(
                                BukhariHadith(
                                    number = h.optInt("hadithnumber", i + 1),
                                    bookName = bookTitle,
                                    arabicText = text
                                )
                            )
                        }
                    }
                }
            }
        }

    suspend fun getAdhanCatalog(): Result<List<MuezzinInfo>> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheFile = File(cacheDir, "adhan_catalog.json")
            val bodyAndBranch: Pair<String, String> = if (cacheFile.exists() && cacheFile.length() > 200) {
                val cached = cacheFile.readText()
                val firstNl = cached.indexOf('\n')
                if (firstNl in 1..20 && (cached.startsWith("main\n") || cached.startsWith("master\n"))) {
                    cached.substring(firstNl + 1) to cached.substring(0, firstNl)
                } else {
                    cached to "main"
                }
            } else {
                val (raw, branch) = try {
                    fetchString("https://api.github.com/repos/Kiwifu/adhan-mp3/git/trees/main?recursive=1") to "main"
                } catch (_: Exception) {
                    fetchString("https://api.github.com/repos/Kiwifu/adhan-mp3/git/trees/master?recursive=1") to "master"
                }
                cacheFile.writeText("$branch\n$raw")
                raw to branch
            }
            val tree = JSONObject(bodyAndBranch.first).getJSONArray("tree")
            val remoteList = buildList {
                var idx = 0
                for (i in 0 until tree.length()) {
                    val item = tree.getJSONObject(i)
                    if (item.optString("type") == "blob") {
                        val path = item.optString("path")
                        if (path.endsWith(".mp3", ignoreCase = true)) {
                            add(AdhanData.buildMuezzinFromPath(idx++, bodyAndBranch.second, path))
                        }
                    }
                }
            }
            (AdhanData.starterMuezzins + remoteList).distinctBy { it.url }
        }
    }

    fun isSurahCached(surahNumber: Int): Boolean =
        File(cacheDir, "surah_$surahNumber.json").let { it.exists() && it.length() > 100 }

    private fun fetchString(url: String): String {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("تعذر الاتصال (${response.code})")
            }
            return response.body?.string() ?: throw IllegalStateException("استجابة فارغة")
        }
    }
}
