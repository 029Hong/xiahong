package com.example.wordmemorizer.util

/**
 * 艾宾浩斯遗忘曲线复习算法
 *
 * 基于艾宾浩斯遗忘曲线理论，实现间隔重复（Spaced Repetition）算法：
 * - 人类记忆会随时间呈指数衰减
 * - 在遗忘临界点复习可以最大化记忆效果
 * - 每次正确复习后，下次复习间隔逐渐延长
 *
 * 复习阶段与间隔：
 *   阶段0（新词）:   1天（1440分钟）
 *   阶段1:           2天
 *   阶段2:           4天
 *   阶段3:           7天
 *   阶段4:          15天
 *   阶段5（已掌握）: 30天
 */
object EbbinghausAlgorithm {

    /**
     * 各阶段的复习间隔（毫秒）
     * 阶段0: 1天, 阶段1: 2天, 阶段2: 4天, 阶段3: 7天, 阶段4: 15天, 阶段5: 30天
     */
    private val INTERVALS = longArrayOf(
        1 * 24 * 60 * 60 * 1000L,   // 1天
        2 * 24 * 60 * 60 * 1000L,   // 2天
        4 * 24 * 60 * 60 * 1000L,   // 4天
        7 * 24 * 60 * 60 * 1000L,   // 7天
        15 * 24 * 60 * 60 * 1000L,  // 15天
        30 * 24 * 60 * 60 * 1000L   // 30天
    )

    /** 最大复习阶段 */
    const val MAX_STAGE = 5

    /**
     * 获取指定阶段的复习间隔
     * @param stage 当前复习阶段 (0-5)
     * @return 距离下次复习的毫秒数
     */
    fun getInterval(stage: Int): Long {
        return INTERVALS[stage.coerceIn(0, MAX_STAGE)]
    }

    /**
     * 获取下一复习阶段
     * 正确回答后阶段+1（最多到5），错误回答后重置为0
     * @param currentStage 当前阶段
     * @return 下一阶段编号
     */
    fun getNextStage(currentStage: Int): Int {
        return (currentStage + 1).coerceAtMost(MAX_STAGE)
    }

    /**
     * 判断单词是否已掌握
     * @param stage 当前复习阶段
     * @return 阶段>=5即为已掌握
     */
    fun isMastered(stage: Int): Boolean {
        return stage >= MAX_STAGE
    }

    /**
     * 根据阶段获取状态描述
     */
    fun getStageDescription(stage: Int): String {
        return when (stage) {
            0 -> "新词"
            1 -> "初次复习"
            2 -> "短期记忆"
            3 -> "中期记忆"
            4 -> "长期记忆"
            5 -> "已掌握"
            else -> "未知"
        }
    }
}
