package com.example.wordmemorizer

import android.app.Application

/**
 * 应用程序入口类
 * 在应用启动时进行全局初始化
 */
class WordMemorizerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // 全局初始化工作（如日志框架、崩溃收集等）
        instance = this
    }

    companion object {
        lateinit var instance: WordMemorizerApp
            private set
    }
}
