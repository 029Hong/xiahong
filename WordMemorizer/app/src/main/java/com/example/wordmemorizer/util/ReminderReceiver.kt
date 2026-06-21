package com.example.wordmemorizer.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * 复习提醒广播接收器
 * 接收AlarmManager的定时广播并发送通知
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // 检查今日是否有待复习单词（简化实现）
        sendNotification(context)
    }

    private fun sendNotification(context: Context) {
        val notification = NotificationCompat.Builder(context, "review_reminder")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("📚 单词复习时间到了！")
            .setContentText("今天还有单词需要复习，坚持就是胜利")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(1001, notification)
        } catch (e: SecurityException) {
            // 未获得通知权限时静默处理
        }
    }
}
