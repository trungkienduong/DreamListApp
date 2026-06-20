package com.example.dream_list.data.local

import androidx.room.TypeConverter
import com.example.dream_list.data.model.TaskStatus

class Converters {
    @TypeConverter
    fun fromString(value: String?): TaskStatus {
        return value?.let { TaskStatus.valueOf(it) } ?: TaskStatus.PENDING
    }

    @TypeConverter
    fun fromTaskStatus(status: TaskStatus?): String {
        return status?.name ?: TaskStatus.PENDING.name
    }
}