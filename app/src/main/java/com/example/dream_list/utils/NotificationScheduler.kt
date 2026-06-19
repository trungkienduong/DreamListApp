package com.example.dream_list.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.dream_list.data.model.Task // Đã cập nhật import theo package mới của bạn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationScheduler {
    companion object {
        private const val ALARM_REQUEST_CODE = 12345
        private const val PREFS_NAME = "notification_scheduler_prefs"
        private const val PREF_KEY_SCHEDULED_ALARM_CODES = "scheduled_alarm_codes"
        private const val PREF_KEY_DELIVERED_REMINDERS = "delivered_reminders"
        private const val REMINDER_TYPE_24H = 1
        private const val REMINDER_TYPE_6H = 2
        private const val REMINDER_TYPE_1H = 3

        fun scheduleDailyReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = getReminderPendingIntent(context)
            val triggerAtMillis = System.currentTimeMillis() + AlarmManager.INTERVAL_DAY

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
            }
        }

        fun cancelDailyReminder(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = getReminderPendingIntent(context)
            alarmManager.cancel(pendingIntent)
        }

        fun scheduleTaskReminders(context: Context, tasks: List<Task>) {
            cancelScheduledAlarms(context)

            val scheduledCodes = mutableSetOf<String>()
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val now = Date().time

            tasks.forEach { task ->
                if (task.status == "completed") return@forEach

                val dueDate = try {
                    dateFormat.parse(task.dueDate) // Giữ nguyên task.dueDate vì Model của bạn đặt là dueDate
                } catch (e: Exception) {
                    null
                } ?: return@forEach

                val dueMillis = dueDate.time
                if (dueMillis <= now) return@forEach

                val reminder24hAt = dueMillis - 24 * 60 * 60 * 1000
                val reminder6hAt = dueMillis - 6 * 60 * 60 * 1000
                val reminder1hAt = dueMillis - 1 * 60 * 60 * 1000

                // 24 giờ trước
                if (reminder24hAt > now) {
                    scheduleReminderAlarm(context, task, reminder24hAt, REMINDER_TYPE_24H)
                    scheduledCodes.add(getRequestCode(task.id, REMINDER_TYPE_24H).toString())
                } else if (reminder24hAt <= now && reminder6hAt > now && !hasReminderDelivered(context, task.id, REMINDER_TYPE_24H)) {
                    sendImmediateReminder(context, task, REMINDER_TYPE_24H)
                    markReminderDelivered(context, task.id, REMINDER_TYPE_24H)
                }

                // 6 giờ trước
                if (reminder6hAt > now) {
                    scheduleReminderAlarm(context, task, reminder6hAt, REMINDER_TYPE_6H)
                    scheduledCodes.add(getRequestCode(task.id, REMINDER_TYPE_6H).toString())
                } else if (reminder6hAt <= now && reminder1hAt > now && !hasReminderDelivered(context, task.id, REMINDER_TYPE_6H)) {
                    sendImmediateReminder(context, task, REMINDER_TYPE_6H)
                    markReminderDelivered(context, task.id, REMINDER_TYPE_6H)
                }

                // 1 giờ trước
                if (reminder1hAt > now) {
                    scheduleReminderAlarm(context, task, reminder1hAt, REMINDER_TYPE_1H)
                    scheduledCodes.add(getRequestCode(task.id, REMINDER_TYPE_1H).toString())
                } else if (reminder1hAt <= now && !hasReminderDelivered(context, task.id, REMINDER_TYPE_1H)) {
                    sendImmediateReminder(context, task, REMINDER_TYPE_1H)
                    markReminderDelivered(context, task.id, REMINDER_TYPE_1H)
                }
            }

            saveScheduledAlarmCodes(context, scheduledCodes)
        }

        fun cancelAllTaskReminders(context: Context) {
            cancelDailyReminder(context)
            cancelScheduledAlarms(context)
            clearDeliveredReminders(context)
        }

        private fun scheduleReminderAlarm(context: Context, task: Task, triggerAtMillis: Long, reminderType: Int) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            // Đã FIX: task.taskId -> task.id
            val pendingIntent = getTaskReminderPendingIntent(context, task.id, reminderType, task.title)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }

        private fun sendImmediateReminder(context: Context, task: Task, reminderType: Int) {
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra("notification_title", "Nhắc nhở công việc 🔔")
                putExtra(
                    "notification_text",
                    when (reminderType) {
                        REMINDER_TYPE_24H -> "Còn 24 giờ để hoàn thành \"${task.title}\". Nhớ kiểm tra tiến độ nhé!"
                        REMINDER_TYPE_6H -> "Chỉ còn 6 giờ để hoàn thành \"${task.title}\". Đừng quên hoàn thành đúng hạn!"
                        REMINDER_TYPE_1H -> "⏰ Chỉ còn 1 giờ! Hoàn thành \"${task.title}\" ngay thôi!"
                        else -> "Nhắc nhở công việc \"${task.title}\"!"
                    }
                )
                putExtra("notification_id", getRequestCode(task.id, reminderType))
            }

            NotificationReceiver.sendNotification(context, intent)
        }

        private fun getTaskReminderPendingIntent(context: Context, taskId: Int, reminderType: Int, taskTitle: String): PendingIntent {
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra("task_id", taskId)
                putExtra("reminder_type", reminderType)
                putExtra("notification_title", "Nhắc nhở công việc 🔔")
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

            return PendingIntent.getBroadcast(
                context,
                getRequestCode(taskId, reminderType),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun getReminderPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, NotificationReceiver::class.java)
            return PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun getRequestCode(taskId: Int, reminderType: Int): Int {
            return taskId * 10 + reminderType
        }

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
                alarmManager.cancel(pendingIntent)
            }
            clearScheduledAlarmCodes(context)
        }

        private fun getScheduledAlarmCodes(context: Context): Set<String> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getStringSet(PREF_KEY_SCHEDULED_ALARM_CODES, emptySet()) ?: emptySet()
        }

        private fun saveScheduledAlarmCodes(context: Context, codes: Set<String>) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putStringSet(PREF_KEY_SCHEDULED_ALARM_CODES, codes).apply()
        }

        private fun clearScheduledAlarmCodes(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().remove(PREF_KEY_SCHEDULED_ALARM_CODES).apply()
        }

        private fun hasReminderDelivered(context: Context, taskId: Int, reminderType: Int): Boolean {
            val key = getReminderDeliveredKey(taskId, reminderType)
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(key, false)
        }

        private fun markReminderDelivered(context: Context, taskId: Int, reminderType: Int) {
            val key = getReminderDeliveredKey(taskId, reminderType)
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(key, true).apply()
        }

        private fun clearDeliveredReminders(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
        }

        private fun getReminderDeliveredKey(taskId: Int, reminderType: Int): String {
            return "reminder_${taskId}_$reminderType"
        }
    }
}