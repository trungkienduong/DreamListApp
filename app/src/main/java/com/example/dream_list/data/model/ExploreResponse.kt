package com.example.dream_list.data.model

/**
 * Lớp Dữ Liệu ExploreResponse (Generic Class)
 * - Đóng vai trò là khuôn mẫu chuẩn để hứng toàn bộ cấu trúc phản hồi từ các file API PHP.
 * - Sử dụng kỹ thuật Generic loại <T> để có thể đại diện và tái sử dụng cho nhiều kiểu dữ liệu khác nhau.
 */
data class ExploreResponse<T>(
    // Cờ trạng thái: Đánh dấu phản hồi từ API thành công (true) hay thất bại (false)
    val success: Boolean,

    // Số lượng phần tử trả về (Dùng cho API lấy danh sách, mặc định bằng null nếu không truyền)
    val count: Int? = null,

    // Thông báo từ Server gửi về (Ví dụ: "Kết nối thành công", "ID không hợp lệ"...)
    val message: String? = null,

    // Dữ liệu thực tế được bọc bên trong (Payload).
    // - Khi lấy danh sách, T sẽ tự động hiểu là List<ExploreContent>
    // - Khi lấy chi tiết, T sẽ tự động hiểu là một đối tượng ExploreContent đơn lẻ
    val data: T
)