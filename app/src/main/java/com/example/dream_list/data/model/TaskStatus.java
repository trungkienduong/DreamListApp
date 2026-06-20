package com.example.dream_list.data.model;

/**
 * Kiểu dữ liệu Liệt kê (Enum Class) định nghĩa các trạng thái của một công việc
 * - Giúp quản lý các trạng thái cố định trong hệ thống một cách tường minh.
 * - Tránh việc dùng chuỗi String hoặc số Int thông thường dễ gây sai sót chính tả khi lập trình.
 */
public enum TaskStatus {
    PENDING,       // Trạng thái: Chờ thực hiện (Mặc định khi mới tạo công việc)
    IN_PROGRESS,   // Trạng thái: Đang trong quá trình thực hiện
    COMPLETED,     // Trạng thái: Đã hoàn thành công việc
    OVERDUE        // Trạng thái: Đã quá hạn so với thời gian định mức (due_date)
}