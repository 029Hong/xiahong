package com.example.wordmemorizer.util

import android.content.Context
import android.net.Uri
import com.example.wordmemorizer.model.Word
import org.json.JSONArray
import org.json.JSONObject
import java.io.*

/**
 * 数据导入导出工具类
 * 支持将单词数据导出为JSON文件或从JSON文件导入
 * 便于数据备份、迁移和跨设备同步
 */
object DataExportUtil {

    /**
     * 将单词列表导出为JSON文件
     * @param context 上下文，用于获取应用文件目录
     * @param words 需要导出的单词列表
     * @return 导出文件的URI，失败时返回null
     */
    fun exportToJson(context: Context, words: List<Word>): Uri? {
        return try {
            val jsonArray = JSONArray()
            words.forEach { word ->
                val jsonObj = JSONObject().apply {
                    put("english", word.english)
                    put("chinese", word.chinese)
                    put("phonetic", word.phonetic)
                    put("example", word.example)
                    put("exampleTranslation", word.exampleTranslation)
                    put("category", word.category)
                    put("reviewStage", word.reviewStage)
                    put("reviewCount", word.reviewCount)
                    put("correctCount", word.correctCount)
                    put("createdAt", word.createdAt)
                }
                jsonArray.put(jsonObj)
            }

            val fileName = "word_backup_${
                java.text.SimpleDateFormat(
                    "yyyyMMdd_HHmmss",
                    java.util.Locale.getDefault()
                ).format(java.util.Date())
            }.json"

            val file = File(context.getExternalFilesDir(null), fileName)
            file.writeText(jsonArray.toString(2))

            Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 从JSON文件导入单词
     * @param context 上下文
     * @param uri 导入文件的URI
     * @return 解析出的单词列表，失败时返回空列表
     */
    fun importFromJson(context: Context, uri: Uri): List<Word> {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val jsonString = inputStream?.bufferedReader()?.readText() ?: return emptyList()
            inputStream.close()

            val jsonArray = JSONArray(jsonString)
            val words = mutableListOf<Word>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                words.add(
                    Word(
                        english = obj.getString("english"),
                        chinese = obj.getString("chinese"),
                        phonetic = obj.optString("phonetic", ""),
                        example = obj.optString("example", ""),
                        exampleTranslation = obj.optString("exampleTranslation", ""),
                        category = obj.optString("category", "自定义"),
                        reviewStage = obj.optInt("reviewStage", 0),
                        reviewCount = obj.optInt("reviewCount", 0),
                        correctCount = obj.optInt("correctCount", 0),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
            words
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
