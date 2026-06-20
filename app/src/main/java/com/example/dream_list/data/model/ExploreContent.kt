package com.example.dream_list.data.model

/**
 * Lớp Dữ Liệu (Data Class) định nghĩa cấu trúc đối tượng ExploreContent (Nội dung khám phá)
 * - Đóng vai trò là thành phần MODEL trong kiến trúc MVVM.
 * - Dùng để ánh xạ (Mapping) dữ liệu thô nhận về từ API (Chuỗi JSON của PHP) thành đối tượng có kiểu dữ liệu nghiêm ngặt trong Kotlin.
 */
data class ExploreContent(
    val content_id: Int,

    val title: String,

    val short_description: String?,

    val description: String?,

    // Phân loại nội dung (Ví dụ: "STUDY", "MINDFULNESS"...) dùng để xử lý logic trong App
    val content_type: String,

    // Nhãn hiển thị trực quan lên giao diện (Ví dụ: "📚 Kiến thức", "🎧 Thư giãn")
    val content_type_label: String?,

    val file_path: String?,

    // Nội dung văn bản chi tiết, đầy đủ của bài viết (Kiểu LongText từ MySQL truyền về)
    val text_content: String?,

    // --- Các trường định dạng cấu hình Giao diện (Jetpack Compose UI) ---
    // Tên của Icon hệ thống (Material Icon) sẽ hiển thị trên thẻ bài viết (Mặc định là "description")
    val icon_name: String = "description",

    // Mã màu HEX bắt đầu của dải màu chuyển sắc Gradient (Mặc định là màu Tím)
    val gradient_start: String = "#673AB7",

    // Mã màu HEX kết thúc của dải màu chuyển sắc Gradient (Mặc định là màu Xanh)
    val gradient_end: String = "#2196F3"
)