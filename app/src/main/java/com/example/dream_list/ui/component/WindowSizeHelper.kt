package com.example.dream_list.ui.component

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Khởi tạo một CompositionLocal để quản lý Kích thước màn hình tập trung
 * - staticCompositionLocalOf: Tạo ra một bộ lưu trữ trạng thái tĩnh, chia sẻ dữ liệu xuyên suốt cây thư mục UI (Composition Tree).
 * - Mục đích: Giúp bất kỳ màn hình hoặc Component con nào ở sâu bên trong ứng dụng đều có thể chủ động truy cập
 * và lấy ra thông số kích thước màn hình hiện tại (thông qua lệnh LocalWindowSizeClass.current) mà không cần phải truyền tham số (pass arguments) thủ công qua từng hàm.
 */
val LocalWindowSizeClass = staticCompositionLocalOf<WindowSizeClass> {
    // Ném ra ngoại lệ nếu lập trình viên quên chưa cấu hình (cung cấp) WindowSizeClass ở file MainActivity
    error("Không tìm thấy cấu hình WindowSizeClass được cung cấp!")
}