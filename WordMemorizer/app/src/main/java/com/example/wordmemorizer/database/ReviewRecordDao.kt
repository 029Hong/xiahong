package com.example.wordmemorizer.database

import androidx.room.*
import com.example.wordmemorizer.model.ReviewRecord
import kotlinx.coroutines.flow.Flow

/**
 * 复习记录数据访问对象
 */
@Dao
interface ReviewRecordDao {

    /** 获取所有复习记录，按时间降序 */
    @Query("SELECT * FROM review_records ORDER BY reviewTime DESC")
    fun getAllRecords(): Flow<List<ReviewRecord>>

    /** 获取指定单词的复习记录 */
    @Query("SELECT * FROM review_records WHERE wordId = :wordId ORDER BY reviewTime DESC")
    fun getRecordsByWordId(wordId: Long): Flow<List<ReviewRecord>>

    /** 获取今日复习统计 */
    @Query("SELECT COUNT(*) FROM review_records WHERE reviewTime >= :todayStart AND reviewTime < :todayEnd")
    fun getTodayReviewCount(todayStart: Long, todayEnd: Long): Flow<Int>

    /** 获取今日正确率 */
    @Query("SELECT COUNT(*) FROM review_records WHERE reviewTime >= :todayStart AND reviewTime < :todayEnd AND isCorrect = 1")
    fun getTodayCorrectCount(todayStart: Long, todayEnd: Long): Flow<Int>

    /** 获取最近N天的每日复习数量 */
    @Query("SELECT reviewTime, COUNT(*) as count FROM review_records WHERE reviewTime >= :sinceTime GROUP BY strftime('%Y-%m-%d', reviewTime/1000, 'unixepoch') ORDER BY reviewTime ASC")
    fun getDailyReviewCountSince(sinceTime: Long): Flow<List<DailyCount>>

    /** 插入复习记录 */
    @Insert
    suspend fun insertRecord(record: ReviewRecord): Long
}

data class DailyCount(
    val reviewTime: Long,
    val count: Int
)
