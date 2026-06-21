package com.example.wordmemorizer.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 复习记录实体类
 * 记录每次复习的详细信息，用于统计分析
 */
@Entity(tableName = "review_records")
data class ReviewRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 关联的单词ID */
    val wordId: Long,

    /** 英文单词（冗余字段，方便查询展示） */
    val english: String = "",

    /** 复习时间戳 */
    val reviewTime: Long = System.currentTimeMillis(),

    /** 是否回答正确 */
    val isCorrect: Boolean,

    /** 复习时所处的阶段 */
    val stage: Int = 0,

    /** 本次复习耗时（秒） */
    val durationSeconds: Int = 0
)
