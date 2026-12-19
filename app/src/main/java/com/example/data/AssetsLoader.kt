package com.example.data

import android.content.Context
import org.json.JSONArray

data class DuaEntry(
    val id: String,
    val category: String,
    val text: String,
    val source: String
)

data class QuizQuestion(
    val id: String,
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object AssetsLoader {
    @Volatile
    private var cachedDuas: List<DuaEntry>? = null

    @Volatile
    private var cachedQuestions: List<QuizQuestion>? = null

    fun loadAllDuas(context: Context): List<DuaEntry> {
        cachedDuas?.let { return it }
        val files = listOf(
            "duas_1.json",
            "duas_2.json",
            "duas_3.json",
            "duas_4.json",
            "duas_5.json"
        )
        val result = mutableListOf<DuaEntry>()
        files.forEach { fileName ->
            runCatching {
                val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    result.add(
                        DuaEntry(
                            id = o.getString("id"),
                            category = o.getString("c"),
                            text = o.getString("t"),
                            source = o.optString("s", "دعاء مأثور")
                        )
                    )
                }
            }
        }
        cachedDuas = result
        return result
    }

    fun loadAllQuestions(context: Context): List<QuizQuestion> {
        cachedQuestions?.let { return it }
        val files = listOf(
            "questions_1.json",
            "questions_2.json",
            "questions_3.json",
            "questions_4.json"
        )
        val result = mutableListOf<QuizQuestion>()
        files.forEach { fileName ->
            runCatching {
                val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val optsJson = o.getJSONArray("o")
                    val opts = buildList {
                        for (j in 0 until optsJson.length()) add(optsJson.getString(j))
                    }
                    result.add(
                        QuizQuestion(
                            id = o.getString("id"),
                            category = o.getString("c"),
                            question = o.getString("q"),
                            options = opts,
                            correctIndex = o.getInt("a"),
                            explanation = o.optString("e", "")
                        )
                    )
                }
            }
        }
        cachedQuestions = result
        return result
    }
}
