package com.example.dream_list.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.dream_list.data.model.Task
import com.example.dream_list.data.model.TaskStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lớp Lập lịch Thông báo (NotificationScheduler)
 * - Nhiệm vụ: Tính toán mốc thời gian và đặt lịch báo thức chính xác (Exact Alarm) vào hệ thống Android
 * thông qua dịch vụ 'AlarmManager'.
 */
class NotificationScheduler {
    companion object {
        private const val ALARM_REQUEST_CODE = 12345
        private const val PREFS_NAME = "notification_scheduler_prefs"
        private const val PREF_KEY_SCHEDULED_ALARM_CODES = "scheduled_alarm_codes"
        private const val PREF_KEY_NOTI_ENABLED = "notification_enabled_key" // Khóa lưu trạng thái Bật/Tắt thông báo của App

        // Định nghĩa các loại mốc thời gian nhắc nhở (Mốc: Trước 24h, Trước 6h, Trước 1h)
        private const val REMINDER_TYPE_24H = 1
        private const val REMINDER_TYPE_6H = 2
        private const val REMINDER_TYPE_1H = 3

        /**
         * Lưu trạng thái Bật/Tắt nút Switch cài đặt thông báo vào bộ nhớ Shared Preferences nhẹ nhàng
         */
        fun setNotificationSetting(context: Context, enabled: Boolean) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(PREF_KEY_NOTI_ENABLED, enabled).apply()
        }

        /**
         * Đọc trạng thái Bật/Tắt nút Switch từ Shared Preferences (Mặc định mở app lên là TRUE)
         */
        fun getNotificationSetting(context: Context): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(PREF_KEY_NOTI_ENABLED, true)
        }

        /**
         * Hàm đặt lịch nhắc nhở tổng quan lặp lại hàng ngày (Daily Reminder)
         */
        fun scheduleDailyReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = getReminderPendingIntent(context)
            val triggerAtMillis = System.currentTimeMillis() + AlarmManager.INTERVAL_DAY

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.setRepeating(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent
                    )
                }
            }
        }

        /**
         * 🔥 HÀM BỔ SUNG 1: Hủy lịch nhắc nhở tổng quan hàng ngày
         */
        fun cancelDailyReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = getReminderPendingIntent(context)
            alarmManager.cancel(pendingIntent)
        }

        /**
         * Hàm cốt lõi: Tính toán thời gian và đặt lịch nhắc nhở tự động cho toàn bộ danh sách công việc chưa làm
         */
        fun scheduleTaskReminders(context: Context, tasks: List<Task>) {
            // Bước 1: Kiểm tra xem người dùng có chủ động tắt nhận thông báo ở trang Cài đặt app không. Nếu tắt -> Dừng lại.
            if (!getNotificationSetting(context)) return

            // Bước 2: Hủy toàn bộ các lịch báo thức cũ đang chờ chạy để tránh việc trùng lặp, lặp lại thông báo
            cancelScheduledAlarms(context)

            val scheduledCodes = mutableSetOf<String>()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val now = Date().time // Lấy mốc thời gian hiện tại tính bằng mili-giây

            tasks.forEach { task ->
                // Bỏ qua không đặt lịch cho các công việc đã hoàn thành (COMPLETED)
                if (task.status == TaskStatus.COMPLETED) return@forEach

                // Chuyển đổi chuỗi String dueDate trong DB thành định dạng ngày tháng thực tế
                val dueDate = try {
                    dateFormat.parse(task.dueDate)
                } catch (e: Exception) {
                    null
                } ?: return@forEach

                val dueMillis = dueDate.time
                // Nếu công việc đã quá hạn so với thời gian hiện tại -> Không đặt lịch nhắc nhở nữa
                if (dueMillis <= now) return@forEach

                // ⚡ TÍNH TOÁN 3 MỐC THỜI GIAN NHẮC NHỞ THÔNG MINH ⚡
                val reminder24hAt = dueMillis - 24 * 60 * 60 * 1000 // Hạn định trừ đi 24 tiếng
                val reminder6hAt = dueMillis - 6 * 60 * 60 * 1000   // Hạn định trừ đi 6 tiếng
                val reminder1hAt = dueMillis - 1 * 60 * 60 * 1000   // Hạn định trừ đi 1 tiếng

                // Nếu mốc nhắc nhở trước 24h vẫn lớn hơn thời gian hiện tại -> Tiến hành đặt lịch báo thức
                if (reminder24hAt > now) {
                    scheduleReminderAlarm(context, task, reminder24hAt, REMINDER_TYPE_24H)
                    scheduledCodes.add(getRequestCode(task.id, REMINDER_TYPE_24H).toString())
                }

                if (reminder6hAt > now) {
                    scheduleReminderAlarm(context, task, reminder6hAt, REMINDER_TYPE_6H)
                    scheduledCodes.add(getRequestCode(task.id, REMINDER_TYPE_6H).toString())
                }

                if (reminder1hAt > now) {
                    scheduleReminderAlarm(context, task, reminder1hAt, REMINDER_TYPE_1H)
                    scheduledCodes.add(getRequestCode(task.id, REMINDER_TYPE_1H).toString())
                }
            }

            // Lưu trữ toàn bộ mã định danh RequestCode đã đặt lịch vào SharedPreferences để phục vụ việc xóa hủy lịch sau này
            saveScheduledAlarmCodes(context, scheduledCodes)
        }

        /**
         * 🔥 HÀM BỔ SUNG 2: Hàm tổng để xóa hết tất cả các mốc nhắc nhở (Giải quyết triệt để lỗi báo đỏ bên Settings UI)
         */
        fun cancelAllTaskReminders(context: Context) {
            cancelDailyReminder(context)
            cancelScheduledAlarms(context)
            clearDeliveredReminders(context)
        }

        /**
         * Hàm nạp lịch vào hệ thống dịch vụ AlarmManager của Android
         */
        private fun scheduleReminderAlarm(context: Context, task: Task, triggerAtMillis: Long, reminderType: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            // Tạo PendingIntent (Tấm vé thông hành gửi cho hệ điều hành giữ hộ)
            val pendingIntent = getTaskReminderPendingIntent(context, task.id, reminderType, task.title)

            // Kiểm tra phân đoạn phiên bản Android để dùng hàm đặt lịch chính xác tuyệt đối (Exact Alarm)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Android 12 trở lên: Yêu cầu dùng setExactAndAllowWhileIdle để xuyên qua chế độ tiết kiệm pin Doze Mode
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }

        /**
         * Hàm đóng gói thông điệp và tạo tấm vé thông hành PendingIntent gửi tới BroadcastReceiver
         */
        private fun getTaskReminderPendingIntent(context: Context, taskId: Int, reminderType: Int, taskTitle: String): PendingIntent {
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra("task_id", taskId)
                putExtra("reminder_type", reminderType)
                putExtra("notification_title", "Nhắc nhở công việc 🔔")
                // Tạo nội dung văn bản thông báo tương ứng với từng mốc thời gian
                putExtra(
                    "notification_text",
                    when (reminderType) {
                        REMINDER_TYPE_24H -> "Còn 24 giờ để hoàn thành \"$taskTitle\". Nhớ kiểm tra tiến độ nhé!"
                        REMINDER_TYPE_6H -> "Chỉ còn 6 giờ để hoàn thành \"$taskTitle\". Đừng quên hoàn thành đúng hạn!"
                        REMINDER_TYPE_1H -> "⏰ Chỉ còn 1 giờ! Hoàn thành \"$taskTitle\" ngay thôi!"
                        else -> "Nhắc nhở công việc \"$taskTitle\"!"
                    }
                )
                putExtra("notification_id", getRequestCode(taskId, reminderType))
            }

            // FLAG_IMMUTABLE: Đảm bảo dữ liệu trong intent được bảo mật, không thể chỉnh sửa bởi app khác
            return PendingIntent.getBroadcast(
                context,
                getRequestCode(taskId, reminderType), // Đảm bảo RequestCode là DUY NHẤT cho từng task và từng mốc giờ
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        /**
         * Hàm bổ trợ tạo PendingIntent cho lịch nhắc nhở lặp lại hàng ngày
         */
        private fun getReminderPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, NotificationReceiver::class.java)
            return PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        /**
         * Thuật toán tạo mã định danh duy nhất (Unique Request Code)
         * Công thức: ID công việc nhân với 10 rồi cộng với Loại mốc giờ (Tránh việc các task đè lịch báo thức của nhau)
         */
        private fun getRequestCode(taskId: Int, reminderType: Int): Int {
            return taskId * 10 + reminderType
        }

        /**
         * Hàm xóa/hủy toàn bộ các lịch báo thức đã cài đặt trong AlarmManager
         */
        private fun cancelScheduledAlarms(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            getScheduledAlarmCodes(context).forEach { codeString ->
                val requestCode = codeString.toIntOrNull() ?: return@forEach
                val intent = Intent(context, NotificationReceiver::class.java)
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                // Gọi lệnh hủy lịch báo thức dựa theo đúng RequestCode cũ
                alarmManager.cancel(pendingIntent)
            }
            clearScheduledAlarmCodes(context)
        }

        // --- CÁC HÀM TIỆN ÍCH ĐỌC/XÓA SHARED PREFERENCES NỘI BỘ ---
        private fun getScheduledAlarmCodes(context: Context): Set<String> =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getStringSet(PREF_KEY_SCHEDULED_ALARM_CODES, emptySet()) ?: emptySet()

        private fun saveScheduledAlarmCodes(context: Context, codes: Set<String>) =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putStringSet(PREF_KEY_SCHEDULED_ALARM_CODES, codes).apply()

        private fun clearScheduledAlarmCodes(context: Context) =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().remove(PREF_KEY_SCHEDULED_ALARM_CODES).apply()

        private fun clearDeliveredReminders(context: Context) =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }
}