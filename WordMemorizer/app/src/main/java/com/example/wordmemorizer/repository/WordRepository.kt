package com.example.wordmemorizer.repository

import com.example.wordmemorizer.database.WordDao
import com.example.wordmemorizer.database.ReviewRecordDao
import com.example.wordmemorizer.database.CategoryCount
import com.example.wordmemorizer.database.DailyCount
import com.example.wordmemorizer.model.Word
import com.example.wordmemorizer.model.ReviewRecord
import com.example.wordmemorizer.network.ApiService
import com.example.wordmemorizer.util.EbbinghausAlgorithm
import kotlinx.coroutines.flow.Flow

/**
 * 单词数据仓库
 * 统一管理本地数据库和远程API的数据访问
 * 遵循"单一数据源"原则，以本地Room数据库为主数据源
 */
class WordRepository(
    private val wordDao: WordDao,
    private val reviewRecordDao: ReviewRecordDao,
    private val apiService: ApiService?
) {

    // ==================== 单词 CRUD 操作 ====================

    /** 获取所有单词 */
    fun getAllWords(): Flow<List<Word>> = wordDao.getAllWords()

    /** 按分类获取单词 */
    fun getWordsByCategory(category: String): Flow<List<Word>> =
        wordDao.getWordsByCategory(category)

    /** 搜索单词 */
    fun searchWords(query: String): Flow<List<Word>> = wordDao.searchWords(query)

    /** 获取今日待复习单词 */
    fun getWordsForReview(): Flow<List<Word>> =
        wordDao.getWordsForReview(System.currentTimeMillis())

    /** 获取待复习数量 */
    fun getReviewCount(): Flow<Int> =
        wordDao.getReviewCount(System.currentTimeMillis())

    /** 获取单词总数 */
    fun getTotalCount(): Flow<Int> = wordDao.getTotalCount()

    /** 获取已掌握数量 */
    fun getMasteredCount(): Flow<Int> = wordDao.getMasteredCount()

    /** 按分类统计 */
    fun getWordCountByCategory(): Flow<List<CategoryCount>> =
        wordDao.getWordCountByCategory()

    /** 根据ID获取单词 */
    suspend fun getWordById(id: Long): Word? = wordDao.getWordById(id)

    /** 添加新单词 */
    suspend fun insertWord(word: Word): Long {
        val id = wordDao.insertWord(word)
        // 同步到远程服务器
        try {
            apiService?.addWord(word)
        } catch (_: Exception) {
            // 网络失败不影响本地操作
        }
        return id
    }

    /** 更新单词 */
    suspend fun updateWord(word: Word) {
        wordDao.updateWord(word)
        try {
            apiService?.updateWord(word.id, word)
        } catch (_: Exception) { }
    }

    /** 删除单词 */
    suspend fun deleteWord(word: Word) {
        wordDao.deleteWord(word)
        try {
            apiService?.deleteWord(word.id)
        } catch (_: Exception) { }
    }

    // ==================== 复习逻辑 ====================

    /**
     * 提交复习结果
     * 根据艾宾浩斯遗忘曲线算法更新单词的复习阶段和下次复习时间
     */
    suspend fun submitReviewResult(
        word: Word,
        isCorrect: Boolean,
        durationSeconds: Int = 0
    ) {
        val updatedWord = if (isCorrect) {
            // 正确：进入下一复习阶段
            val nextStage = EbbinghausAlgorithm.getNextStage(word.reviewStage)
            val nextInterval = EbbinghausAlgorithm.getInterval(nextStage)
            word.copy(
                reviewStage = nextStage,
                nextReviewTime = System.currentTimeMillis() + nextInterval,
                reviewCount = word.reviewCount + 1,
                correctCount = word.correctCount + 1,
                isMastered = nextStage >= 5
            )
        } else {
            // 错误：重置到阶段0，明天再复习
            word.copy(
                reviewStage = 0,
                nextReviewTime = System.currentTimeMillis() + EbbinghausAlgorithm.getInterval(0),
                reviewCount = word.reviewCount + 1
            )
        }
        wordDao.updateWord(updatedWord)

        // 记录复习历史
        reviewRecordDao.insertRecord(
            ReviewRecord(
                wordId = word.id,
                english = word.english,
                isCorrect = isCorrect,
                stage = word.reviewStage,
                durationSeconds = durationSeconds
            )
        )
    }

    // ==================== 复习记录 ====================

    /** 获取今日复习数量 */
    fun getTodayReviewCount(todayStart: Long, todayEnd: Long): Flow<Int> =
        reviewRecordDao.getTodayReviewCount(todayStart, todayEnd)

    /** 获取今日正确数量 */
    fun getTodayCorrectCount(todayStart: Long, todayEnd: Long): Flow<Int> =
        reviewRecordDao.getTodayCorrectCount(todayStart, todayEnd)

    /** 获取每日复习统计 */
    fun getDailyReviewCountSince(sinceTime: Long): Flow<List<DailyCount>> =
        reviewRecordDao.getDailyReviewCountSince(sinceTime)

    /** 获取指定单词的复习记录 */
    fun getRecordsByWordId(wordId: Long): Flow<List<ReviewRecord>> =
        reviewRecordDao.getRecordsByWordId(wordId)

    /** 获取所有复习记录 */
    fun getAllRecords(): Flow<List<ReviewRecord>> =
        reviewRecordDao.getAllRecords()
}
