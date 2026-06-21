package com.example.wordmemorizer.database

import androidx.room.*
import com.example.wordmemorizer.model.Word
import kotlinx.coroutines.flow.Flow

/**
 * 单词数据访问对象
 * 定义所有对 words 表的数据库操作
 */
@Dao
interface WordDao {

    /** 获取所有单词，按创建时间降序排列 */
    @Query("SELECT * FROM words ORDER BY createdAt DESC")
    fun getAllWords(): Flow<List<Word>>

    /** 根据分类筛选单词 */
    @Query("SELECT * FROM words WHERE category = :category ORDER BY createdAt DESC")
    fun getWordsByCategory(category: String): Flow<List<Word>>

    /** 获取今日需要复习的单词（下次复习时间 <= 当前时间 且 未掌握） */
    @Query("SELECT * FROM words WHERE nextReviewTime <= :currentTime AND isMastered = 0 ORDER BY nextReviewTime ASC")
    fun getWordsForReview(currentTime: Long): Flow<List<Word>>

    /** 获取今日待复习单词的数量 */
    @Query("SELECT COUNT(*) FROM words WHERE nextReviewTime <= :currentTime AND isMastered = 0")
    fun getReviewCount(currentTime: Long): Flow<Int>

    /** 获取单词总数 */
    @Query("SELECT COUNT(*) FROM words")
    fun getTotalCount(): Flow<Int>

    /** 获取已掌握单词数 */
    @Query("SELECT COUNT(*) FROM words WHERE isMastered = 1")
    fun getMasteredCount(): Flow<Int>

    /** 按分类统计单词数量 */
    @Query("SELECT category, COUNT(*) as count FROM words GROUP BY category")
    fun getWordCountByCategory(): Flow<List<CategoryCount>>

    /** 根据ID获取单个单词 */
    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun getWordById(id: Long): Word?

    /** 搜索单词（英文或中文模糊匹配） */
    @Query("SELECT * FROM words WHERE english LIKE '%' || :query || '%' OR chinese LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchWords(query: String): Flow<List<Word>>

    /** 插入单词，返回生成的ID */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: Word): Long

    /** 更新单词 */
    @Update
    suspend fun updateWord(word: Word)

    /** 删除单词 */
    @Delete
    suspend fun deleteWord(word: Word)

    /** 批量插入 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<Word>)
}

/** 分类统计的数据类 */
data class CategoryCount(
    val category: String,
    val count: Int
)
