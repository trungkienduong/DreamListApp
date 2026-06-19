package com.example.dream_list.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.dream_list.R
import com.example.dream_list.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        createNotificationChannel(context)

        // Đổi text mặc định từ "Dream List" sang "Nhắc nhở công việc" phù hợp app mới
        val notificationTitle = intent?.getStringExtra("notification_title") ?: "Nhắc nhở công việc 🔔"
        val notificationText = intent?.getStringExtra("notification_text")
            ?: "Sắp đến thời gian thực hiện công việc. Kiểm tra lịch ngay nhé!"
        val notificationId = intent?.getIntExtra("notification_id", NOTIFICATION_ID) ?: NOTIFICATION_ID

        // Kiểm tra quyền POST_NOTIFICATIONS cho Android 13 trở lên để tránh crash app offline
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return // Nếu người dùng tắt quyền thông báo ở Settings, không cố bắn thông báo nữa
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo)
            .setContentTitle(notificationTitle)
            .setContentText(notificationText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ToDoList Reminders", // Cập nhật tên Channel hệ thống
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo nhắc nhở lịch hẹn và công việc sắp đến hạn"
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "todolist_reminder_channel"
        const val NOTIFICATION_ID = 1001

        fun rescheduleAllNotifications(context: Context) {
            GlobalScope.launch(Dispatchers.IO) {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val tasks = db.taskDao().getAllTasks().first() // Flow<List<Task>> -> lấy first emission
                    if (tasks.isNotEmpty()) {
                        NotificationScheduler.scheduleTaskReminders(context, tasks)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        fun sendNotification(context: Context, intent: Intent) {
            val notificationTitle = intent.getStringExtra("notification_title") ?: "Nhắc nhở công việc 🔔"
            val notificationText = intent.getStringExtra("notification_text")
                ?: "Sắp đến thời gian thực hiện công việc. Kiểm tra lịch ngay nhé!"
            val notificationId = intent.getIntExtra("notification_id", NOTIFICATION_ID)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo)
                .setContentTitle(notificationTitle)
                .setContentText(notificationText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}

/**
 * BootReceiver: Reschedule tất cả notifications khi device reboot
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED && context != null) {
            NotificationReceiver.rescheduleAllNotifications(context)
        }
    }
}