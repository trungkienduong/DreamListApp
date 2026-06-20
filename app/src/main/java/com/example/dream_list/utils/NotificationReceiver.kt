package com.example.dream_list.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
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

/**
 * Lớp NotificationReceiver (Tầng Hệ thống - BroadcastReceiver)
 * - Nhiệm vụ: Lắng nghe các tín hiệu báo thức từ hệ điều hành phát ra,
 * phân tích dữ liệu đi kèm và phát thông báo (Push Notification) lên màn hình điện thoại.
 * - Tính năng đặc biệt: Hỗ trợ nhấn vào thông báo để mở ngược lại ứng dụng.
 */
class NotificationReceiver : BroadcastReceiver() {

    // Hàm tự động kích hoạt khi nhận được tín hiệu Intent từ AlarmManager gửi đến
    override fun onReceive(context: Context, intent: Intent?) {
        // Tạo kênh thông báo (Bắt buộc từ Android 8.0 trở lên)
        createNotificationChannel(context)

        // Trích xuất các tham số truyền kèm trong gói Intent
        val notificationTitle = intent?.getStringExtra("notification_title") ?: "Nhắc nhở công việc 🔔"
        val notificationText = intent?.getStringExtra("notification_text")
            ?: "Sắp đến thời gian thực hiện công việc. Kiểm tra lịch ngay nhé!"
        val notificationId = intent?.getIntExtra("notification_id", NOTIFICATION_ID) ?: NOTIFICATION_ID

        // ⚠️ KIỂM TRA QUYỀN TRÊN ANDROID 13 (API 33+) TRÁNH CRASH APP
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return // Nếu người dùng tắt quyền thông báo trong Settings, app sẽ dừng lại thay vì cố bắn gây lỗi hệ thống
        }

        // 🎯 THIẾT LẬP INTENT VÀ PENDINGINTENT ĐỂ MỞ APP KHI CLICK THÔNG BÁO
        // Tạo Intent trỏ thẳng tới MainActivity (Điểm khởi đầu của ứng dụng)
        val openAppIntent = Intent(context, Class.forName("com.example.dream_list.MainActivity")).apply {
            // Cờ quản lý Task: Đưa màn hình hiện tại lên Foreground, tránh tạo trùng lặp nhiều MainActivity làm tốn RAM
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        // Đóng gói thành PendingIntent giao cho hệ điều hành quản lý việc click mở app ngầm
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            notificationId, // Sử dụng ID thông báo làm requestCode để đồng bộ
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE // FLAG_IMMUTABLE: Bắt buộc từ Android 12 để bảo mật dữ liệu
        )

        // Xây dựng cấu trúc và giao diện cho thông báo bằng NotificationCompat.Builder
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo) // Biểu tượng nhỏ hiển thị trên thanh trạng thái
            .setContentTitle(notificationTitle) // Tiêu đề thông báo
            .setContentText(notificationText) // Nội dung thông báo chi tiết
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Đặt độ ưu tiên cao để hiển thị dạng pop-up nhảy lên màn hình
            .setContentIntent(openAppPendingIntent) // 🔥 KÍCH HOẠT TÍNH NĂNG: Click thông báo sẽ mở App
            .setAutoCancel(true) // Tự động xóa thông báo khỏi thanh trạng thái sau khi người dùng chạm vào
            .build()

        // Sử dụng NotificationManagerCompat để đẩy thông báo lên màn hình người dùng
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    /**
     * Hàm khởi tạo Kênh thông báo (Notification Channel)
     * - Bắt buộc từ Android 8.0 (API 26) trở lên để phân loại các luồng thông báo trong hệ thống.
     */
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ToDoList Reminders", // Tên hiển thị công khai của kênh thông báo trong phần Cài đặt hệ thống
                NotificationManager.IMPORTANCE_HIGH // Mức độ quan trọng cao (Bắn âm thanh và hiển thị pop-up)
            ).apply {
                description = "Thông báo nhắc nhở lịch hẹn và công việc sắp đến hạn"
            }

            // Đăng ký kênh thông báo này với dịch vụ hệ thống của Android
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "todolist_reminder_channel"
        const val NOTIFICATION_ID = 1001

        /**
         * Hàm khôi phục và đặt lịch lại toàn bộ thông báo (Dùng khi thiết bị khởi động lại)
         */
        fun rescheduleAllNotifications(context: Context) {
            // Sử dụng GlobalScope kết hợp luồng IO để đọc DB không gây đơ app
            GlobalScope.launch(Dispatchers.IO) {
                try {
                    val db = AppDatabase.getDatabase(context)
                    // .first() giúp lấy ra giá trị danh sách hiện tại của Flow rồi đóng luồng lắng nghe lại để tránh rò rỉ
                    val tasks = db.taskDao().getAllTasks().first()
                    if (tasks.isNotEmpty()) {
                        NotificationScheduler.scheduleTaskReminders(context, tasks)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        /**
         * Hàm bổ trợ bắn thông báo trực tiếp từ các Service hoặc luồng xử lý khác bên ngoài nếu cần
         */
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

            // Tạo Intent và PendingIntent mở App cho hàm sendNotification tĩnh
            val openAppIntent = Intent(context, Class.forName("com.example.dream_list.MainActivity")).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo)
                .setContentTitle(notificationTitle)
                .setContentText(notificationText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(openAppPendingIntent) // 🔥 Tích hợp mở app
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}

/**
 * BootReceiver: Tự động khởi động lại tất cả các lịch báo thức đã cài đặt khi thiết bị di động khởi động lại
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED && context != null) {
            NotificationReceiver.rescheduleAllNotifications(context)
        }
    }
}