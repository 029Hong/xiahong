package com.example.wordmemorizer.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 单词实体类
 * 对应数据库中的 words 表
 */
@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 英文单词 */
    val english: String,

    /** 中文释义 */
    val chinese: String,

    /** 音标 */
    val phonetic: String = "",

    /** 例句 */
    val example: String = "",

    /** 例句翻译 */
    val exampleTranslation: String = "",

    /** 单词分类 (如: CET-4, CET-6, IELTS, TOEFL, 自定义) */
    val category: String = "自定义",

    /** 艾宾浩斯复习阶段 (0-5)，0表示新词，5表示已掌握 */
    val reviewStage: Int = 0,

    /** 下次复习时间（毫秒时间戳） */
    val nextReviewTime: Long = System.currentTimeMillis(),

    /** 创建时间 */
    val createdAt: Long = System.currentTimeMillis(),

    /** 复习次数 */
    val reviewCount: Int = 0,

    /** 正确次数 */
    val correctCount: Int = 0,

    /** 是否已掌握 */
    val isMastered: Boolean = false
)
