package com.example.dream_list.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Lớp Dữ Liệu Task (Data Class) đại diện cho một công việc trong ứng dụng
 * - @Entity: Đánh dấu đây là một Thực thể (Bảng) trong cấu trúc Room Database offline.
 * - tableName = "task_table": Định nghĩa tên bảng tương ứng trong cơ sở dữ liệu SQLite là 'task_table'.
 */
@Entity(tableName = "task_table")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    // Mô tả chi tiết về công việc (Mặc định là chuỗi rỗng nếu người dùng không nhập)
    val description: String = "",

    // Thời hạn hoàn thành công việc (Lưu dưới dạng chuỗi định dạng Ngày/Tháng/Năm Giờ:Phút)
    val dueDate: String,

    // Trạng thái hiện tại của công việc (Liên kết với lớp dữ liệu Enum TaskStatus, mặc định là PENDING)
    val status: TaskStatus = TaskStatus.PENDING,

    // Địa điểm thực hiện công việc (Tính năng mở rộng nếu có, mặc định là rỗng)
    val location: String = "",

    // Đường dẫn liên kết tài liệu đính kèm phục vụ công việc (Mặc định là rỗng)
    val documentLink: String = ""
)