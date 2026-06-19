package com.example.dream_list.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_table")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val description: String = "",

    val dueDate: String,

    // Trạng thái mặc định là "pending", nhưng bạn vẫn truyền "diary" hoặc "completed" vào bình thường nhé
    val status: String = "pending",

    // 👇 BỔ SUNG THÊM 2 TRƯỜNG NÀY ĐỂ LƯU ĐƯỢC VỊ TRÍ VÀ LINK HÌNH ẢNH/FILE
    val location: String = "",

    val documentLink: String = ""
)