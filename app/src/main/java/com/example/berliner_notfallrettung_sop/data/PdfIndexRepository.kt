package com.example.berliner_notfallrettung_sop.data

import android.content.Context
import org.json.JSONArray

object PdfIndexRepository {
    fun loadPdfTextIndex(context: Context): List<PdfPageText> {
        return try {
            val jsonString = context.assets.open("pdf_text_index.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val result = mutableListOf<PdfPageText>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(PdfPageText(obj.getInt("page"), obj.getString("text")))
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun loadPdfWordsIndex(context: Context): Map<Int, List<WordBox>> {
        return try {
            val jsonString = context.assets.open("pdf_words_index.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val resultMap = mutableMapOf<Int, List<WordBox>>()
            for (i in 0 until jsonArray.length()) {
                val pageObj = jsonArray.getJSONObject(i)
                val pageNum = pageObj.getInt("page")
                val wordsArray = pageObj.getJSONArray("words")
                val wordList = mutableListOf<WordBox>()
                for (j in 0 until wordsArray.length()) {
                    val wObj = wordsArray.getJSONObject(j)
                    wordList.add(
                        WordBox(
                            word = wObj.getString("w"),
                            x = wObj.getDouble("x").toFloat(),
                            y = wObj.getDouble("y").toFloat(),
                            w = wObj.getDouble("w_").toFloat(),
                            h = wObj.getDouble("h").toFloat()
                        )
                    )
                }
                resultMap[pageNum] = wordList
            }
            resultMap
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun extractSnippet(fullText: String, query: String, maxLen: Int = 120): String {
        val lowerText = fullText.lowercase()
        val lowerQuery = query.lowercase()
        val idx = lowerText.indexOf(lowerQuery)
        if (idx == -1) return fullText.take(maxLen)

        val start = (idx - 35).coerceAtLeast(0)
        val end = (idx + query.length + 65).coerceAtMost(fullText.length)
        var snippet = fullText.substring(start, end)
        if (start > 0) snippet = "...$snippet"
        if (end < fullText.length) snippet = "$snippet..."
        return snippet
    }
}
