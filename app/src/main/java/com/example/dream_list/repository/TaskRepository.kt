package com.example.dream_list.repository

import com.example.dream_list.data.local.TaskDao
import com.example.dream_list.data.model.Task

/**
 * Lớp TaskRepository (Tầng Repository)
 * - Đóng vai trò là "Kho chứa dữ liệu trung gian" trong mô hình kiến trúc MVVM.
 * - Nhiệm vụ: Làm cầu nối duy nhất giữa tầng xử lý nghiệp vụ (ViewModel) và tầng truy vấn cơ sở dữ liệu (TaskDao).
 * - Giúp che giấu cơ chế xử lý dữ liệu chi tiết ở bên dưới, tăng tính đóng gói (Encapsulation) của mã nguồn.
 */
class TaskRepository(
    // Tiêm phụ thuộc (Dependency Injection) đối tượng TaskDao vào để thực hiện các câu lệnh SQL Offline
    private val taskDao: TaskDao
) {

    // Lấy luồng dữ liệu của toàn bộ danh sách công việc (Trả về dưới dạng Flow hoặc LiveData từ Room)
    val allTasks = taskDao.getAllTasks()

    /**
     * Hàm thêm mới một công việc vào cơ sở dữ liệu
     * - suspend fun: Chạy bất đồng bộ trên luồng nền thông qua Coroutines để tránh gây đơ giao diện chính.
     */
    suspend fun insert(task: Task) {
        taskDao.insertTask(task)
    }

    /**
     * Hàm cập nhật/chỉnh sửa thông tin công việc hiện có
     */
    suspend fun update(task: Task) {
        taskDao.updateTask(task)
    }

    /**
     * Hàm xóa một công việc ra khỏi hệ thống
     */
    suspend fun delete(task: Task) {
        taskDao.deleteTask(task)
    }

    /**
     * Hàm tìm kiếm và lấy thông tin chi tiết của một công việc dựa vào ID cụ thể
     * - Trả về một đối tượng Task hoặc trả về null nếu không tìm thấy công việc nào khớp với ID.
     */
    suspend fun getTaskById(id: Int): Task? {
        return taskDao.getTaskById(id)
    }
}