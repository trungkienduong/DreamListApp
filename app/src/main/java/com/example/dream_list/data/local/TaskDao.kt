package com.example.dream_list.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.dream_list.data.model.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM task_table ORDER BY id DESC")
    fun getAllTasks(): Flow<List<Task>>

    // Thay vì để trống (Unit), bắt buộc trả về Long (ID của hàng vừa chèn) để KSP không bị lỗi signature
    @Insert
    suspend fun insertTask(task: Task): Long

    // Ép kiểu trả về là Int (Số lượng hàng bị ảnh hưởng bởi lệnh Update)
    @Update
    suspend fun updateTask(task: Task): Int

    // Ép kiểu trả về là Int (Số lượng hàng bị xóa thành công)
    @Delete
    suspend fun deleteTask(task: Task): Int

    @Query("SELECT * FROM task_table WHERE id = :id")
    suspend fun getTaskById(id: Int): Task?
}