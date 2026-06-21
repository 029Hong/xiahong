package com.example.wordmemorizer.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.wordmemorizer.model.Word
import com.example.wordmemorizer.model.ReviewRecord

/**
 * 应用主数据库类
 * 使用 Room 持久化库管理 SQLite 数据库
 * 包含单词表和复习记录表
 */
@Database(
    entities = [Word::class, ReviewRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /** 获取单词 DAO */
    abstract fun wordDao(): WordDao

    /** 获取复习记录 DAO */
    abstract fun reviewRecordDao(): ReviewRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * 获取数据库单例
         * 使用单例模式确保全局只有一个数据库实例，避免资源浪费
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "word_memorizer_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
