package com.example.dream_list.ui.component

import androidx.compose.ui.graphics.Color

/**
 * Đối tượng ThemeColors (Design System Color Palette)
 * - Đóng vai trò là Hệ thống Quản lý Màu sắc Tập trung cho toàn bộ ứng dụng Jetpack Compose.
 * - Mục đích: Định nghĩa tất cả mã màu tại một nơi duy nhất để tái sử dụng, đảm bảo tính nhất quán (Consistency)
 * về mặt giao diện UI/UX và giúp việc thay đổi giao diện (Dark/Light mode) sau này cực kỳ dễ dàng.
 */
object ThemeColors {
    // --- MÀU CHỦ ĐẠO / UI ELEMENTS (BRAND COLORS) ---
    val Primary = Color(0xFF6B62D9)      // Màu thương hiệu chính (Nút bấm, thanh điều hướng, icon chủ đạo)
    val PrimaryLight = Color(0xFF9D89F3) // Màu tím sáng bổ trợ (Thường phối hợp để vẽ dải màu chuyển sắc Gradient)

    // --- MÀU CHỮ (TYPOGRAPHY COLORS) ---
    val TextTitle = Color(0xFF4A3DA1)     // Tím đậm hoàng gia dành cho các tiêu đề lớn, cần độ tương phản cao
    val TextSecondary = Color(0xFF5E549E) // Tím vừa dành cho văn bản mô tả, phụ chú
    val TextGray = Color(0xFF808080)      // Màu xám tiêu chuẩn cho văn bản gợi ý (Placeholder)
    val TextDarkGray = Color(0xFF5C577A)  // Tím xám đậm, tối ưu hóa công năng đọc (Readability) trên nền sáng

    // --- MÀU TRẠNG THÁI HỆ THỐNG (SYSTEM STATUS COLORS) ---
    val Success = Color(0xFF2E7D32) // Xanh lá đậm thanh lịch báo hiệu tác vụ thành công
    val Error = Color(0xFFC62828)   // Đỏ đô sang trọng, dễ đọc, dùng cho các thông báo lỗi nghiêm trọng

    // --- MÀU CHO CÁC TÍNH NĂNG ĐẶC THÙ (FEATURE COLORS) ---
    val FeaturePlan = Color(0xFF7E72D6)     // Sắc tím đại diện cho tính năng Lên kế hoạch
    val FeatureProgress = Color(0xFFFFD54F) // Sắc vàng đại diện cho tiến độ thực hiện
    val FeatureDream = Color(0xFF90CAF9)    // Sắc xanh da trời đại diện cho danh sách ước mơ

    // --- QUY HOẠCH MÀU NỀN HỆ THỐNG (BACKGROUND COLORS) ---
    val PurpleBg = Color(0xFF1D1B26)          // Nền tối huyền bí cho các phân đoạn đặc biệt hoặc chế độ tối
    val HomeBackground = Color(0xFFF6EFFB)    // Tím hồng siêu nhạt làm màu nền loang đáy, giảm mỏi mắt cho người dùng

    // --- HỆ MÀU CƠ BẢN VÀ BỘ LỌC (CORE & FILTER COLORS) ---
    val PureWhite = Color(0xFFFFFFFF)         // Màu trắng nguyên bản
    val PureBlack = Color(0xFF000000)         // Màu đen nguyên bản
    val LightGray = Color(0xFFD3D3D3)         // Màu xám nhạt làm các đường kẻ mảnh, dấu chấm phân cách
    val FilterSelectedYellow = Color(0xFFFFEB3B) // Màu vàng nổi bật khi một mục bộ lọc (Filter) được người dùng chọn

    // --- ĐỘ MỜ ALPHA TẬP TRUNG (OPACITY & TRANSPARENCY MANAGEMENT) ---
    // Việc quản lý độ mờ giúp tạo chiều sâu kiến trúc giao diện (Glassmorphism / Shadowing)
    val Transparent = Color(0x00000000)       // Trong suốt hoàn toàn
    val WhiteAlpha20 = Color(0x33FFFFFF)      // Trắng 20% alpha tạo hiệu ứng viền mờ tinh tế
    val WhiteAlpha40 = Color(0x66FFFFFF)      // Trắng 40% alpha làm nền nhẹ cho khung Avatar
    val WhiteAlpha50 = Color(0x80FFFFFF)      // Trắng 50% alpha
    val WhiteAlpha60 = Color(0x99FFFFFF)      // Trắng 60% alpha bo viền thẻ (Card) sắp đến hạn nhằm tăng độ nổi bật
    val WhiteAlpha85 = Color(0xD9FFFFFF)      // Trắng 85% alpha cho chữ trên biểu ngữ (Banner)
    val WhiteAlpha80 = Color(0xCCFFFFFF)      // Trắng 80% alpha tạo nét thanh lịch cho chữ "Xin chào"
    val BlackAlpha15 = Color(0x26000000)      // Đen 15% alpha tạo bóng đổ nhẹ (Soft Drop Shadow) cho các thẻ
    val BlackAlpha40 = Color(0x66000000)      // Đen 40% alpha làm bóng chữ, giúp chữ đọc rõ hơn trên nền ảnh
    val BlackAlpha55 = Color(0x8C000000)      // Đen 55% alpha làm nền sẫm cho các khối thông báo thời hạn
    val HomeBgAlpha40 = Color(0x66F6EFFB)     // Nền Home 40% alpha phục vụ dải chuyển màu dịu mắt
    val LightGrayAlpha50 = Color(0x80D3D3D3)  // Xám nhạt 50% alpha phân cách các chỉ số thống kê (Stat Card)
    val PurpleBgAlpha70 = Color(0xB31D1B26)   // Nền chính 70% alpha che mờ hậu cảnh biểu ngữ

    // --- MÀU CHI TIẾT THÀNH PHẦN ĐỒ HỌA (UI COMPONENT SPECIFIC COLORS) ---
    val DeepPurple = Color(0xFF6B62D9)        // Nền icon phần việc Sắp đến hạn
    val OrangeUpcoming = Color(0xFFFF9800)    // Sắc cam ấm áp thúc giục hành động cho icon lịch trình sắp tới
    val PurpleCardTag = Color(0xFFE0B0FF)     // Màu sắc của nhãn (Tag) "SẮP TỚI"
    val PurpleCardTagAlpha30 = Color(0x4DE0B0FF) // Nhãn "SẮP TỚI" 30% độ mờ hòa vào nền

    // --- TRẠNG THÁI CÔNG VIỆC TRONG DANH SÁCH (TASK STATUS COLORS) ---
    val StatusCompleted = Color(0xFF4CAF50) // Xanh lá: Công việc đã hoàn thành
    val StatusInProgress = Color(0xFF2196F3) // Xanh dương: Công việc đang triển khai
    val StatusPending = Color(0xFFFF9800)    // Hổ phách/Cam: Công việc đang chờ thực hiện

    // --- THÀNH PHẦN UI MÀN HÌNH LỊCH TRÌNH (CALENDAR SCREEN SPECIFIC COLORS) ---
    val TextItemTitle = Color(0xFF1A1A1A)     // Màu đen mun cho tiêu đề nhiệm vụ trong ngày
    val PurpleTextDetail = Color(0xFF6200EE)  // Tím đậm nhấn mạnh nội dung chi tiết lịch trình
    val PurpleLightGrad = Color(0xFFBB86FC)   // Tím neon sáng phối Gradient màn hình lịch
    val PurpleDarkGrad = Color(0xFF8A2BE2)    // Tím đậm phối Gradient màn hình lịch
    val SoftPurple = Color(0xFF958BC2)        // Tím dịu dùng cho các thông báo danh sách trống (Empty State)
    val CalendarCyan = Color(0xFF03DAC6)      // Xanh Cyan (Ngọc bích) vẽ vòng tròn tiến độ lịch
    val CyanAlpha15 = Color(0x2603DAC6)       // Xanh Cyan 15% alpha làm màu nền lót cho thanh tiến độ

    // --- MÀU ĐỒNG BỘ ĐỊNH DANH CHO THANH ĐIỀU HƯỚNG BOTTOM NAVIGATION ---
    // Giúp người dùng nhận diện thị giác vị trí tab qua màu sắc (Color Coding Navigation)
    val NavHome = Color(0xFF6B62D9)       // Tím chủ đạo định vị Trang chủ
    val NavCalendar = Color(0xFFFF9800)   // Cam ấm áp định vị Lịch trình
    val NavExplore = Color(0xFF2196F3)    // Xanh dương nhạy bén định vị Khám phá
    val NavSettings = Color(0xFF4CAF50)   // Xanh lá an tâm định vị Cài đặt
}