package com.example.dream_list.ui.component

import androidx.compose.ui.graphics.Color

object ThemeColors {
    // --- MÀU CHỦ ĐẠO / UI ELEMENTS ---
    val Primary = Color(0xFF6B62D9)      // Màu nút bấm chính, chữ điều hướng, icon chính
    val PrimaryLight = Color(0xFF9D89F3) // Màu tím sáng bổ trợ (dùng cho Gradient)

    // --- MÀU CHỮ (TEXT COLORS) ---
    val TextTitle = Color(0xFF4A3DA1)     // Màu tiêu đề app, text đậm
    val TextSecondary = Color(0xFF5E549E) // Màu text mô tả phụ
    val TextGray = Color(0xFF808080)      // Màu xám cho placeholder/text phụ
    val TextDarkGray = Color(0xFF5C577A)  // Tím xám đậm đọc trên nền sáng

    // --- MÀU TRẠNG THÁI / THÔNG BÁO (STATUS COLORS) ---
    val Success = Color(0xFF2E7D32) // Xanh lá đậm thanh lịch
    val Error = Color(0xFFC62828)   // Đỏ đô sang trọng, dễ đọc

    // --- MÀU CHO CÁC TÍNH NĂNG (FEATURE COLORS) ---
    val FeaturePlan = Color(0xFF7E72D6)
    val FeatureProgress = Color(0xFFFFD54F)
    val FeatureDream = Color(0xFF90CAF9)

    // --- QUY HOẠCH TOÀN BỘ MÀU TỪ HOMESCREEN (KHÔNG CÒN SET CỨNG) ---
    val PurpleBg = Color(0xFF1D1B26)          // Giữ nguyên để tránh lỗi file khác
    val HomeBackground = Color(0xFFF6EFFB)    // Tím hồng trắng siêu nhạt làm nền loang đáy

    // Hệ màu cơ bản dạng chuẩn của hệ thống màu tập trung
    val PureWhite = Color(0xFFFFFFFF)         // Màu trắng nguyên bản
    val PureBlack = Color(0xFF000000)         // Màu đen nguyên bản
    val LightGray = Color(0xFFD3D3D3)         // Màu xám nhạt cho dấu chấm phân cách
    val FilterSelectedYellow = Color(0xFFFFEB3B) // Màu vàng nổi bật khi item filter được chọn

    // Độ mờ alpha tập trung
    val Transparent = Color(0x00000000)       // Màu trong suốt hoàn toàn
    val WhiteAlpha20 = Color(0x33FFFFFF)      // Trắng 20% alpha cho viền/nền mờ
    val WhiteAlpha40 = Color(0x66FFFFFF)      // Trắng 40% alpha cho nền avatar
    val WhiteAlpha50 = Color(0x80FFFFFF)      // Trắng 50% alpha
    val WhiteAlpha60 = Color(0x99FFFFFF)      // Trắng 60% alpha cho viền thẻ sắp đến hạn
    val WhiteAlpha85 = Color(0xD9FFFFFF)      // Trắng 85% alpha cho text banner
    val WhiteAlpha80 = Color(0xCCFFFFFF)      // Trắng 80% alpha cho chữ "Xin chào"
    val BlackAlpha15 = Color(0x26000000)      // Đen 15% alpha
    val BlackAlpha40 = Color(0x66000000)      // Đen 40% alpha cho shadow text
    val BlackAlpha55 = Color(0x8C000000)      // Đen 55% alpha làm nền thẻ sắp đến hạn sẫm màu
    val HomeBgAlpha40 = Color(0x66F6EFFB)     // HomeBackground 40% alpha cho dải gradient
    val LightGrayAlpha50 = Color(0x80D3D3D3)  // Xám nhạt 50% alpha phân cách stat card
    val PurpleBgAlpha70 = Color(0xB31D1B26)   // Nền chính 70% alpha cho gradient che banner

    // Các màu chi tiết thành phần UI
    val DeepPurple = Color(0xFF6B62D9)        // Màu nền icon Sắp đến hạn
    val OrangeUpcoming = Color(0xFFFF9800)    // Màu cam ấm cho icon lịch sắp tới
    val PurpleCardTag = Color(0xFFE0B0FF)     // Màu nền tag "SẮP TỚI"
    val PurpleCardTagAlpha30 = Color(0x4DE0B0FF) // Tag "SẮP TỚI" 30% alpha

    // Trạng thái công việc trong list
    val StatusCompleted = Color(0xFF4CAF50)
    val StatusInProgress = Color(0xFF2196F3)
    val StatusPending = Color(0xFFFF9800)

    // Text & Thẻ bổ sung (BỔ SUNG CHO CALENDARSCREEN)
    val TextItemTitle = Color(0xFF1A1A1A)
    val PurpleTextDetail = Color(0xFF6200EE)
    val PurpleLightGrad = Color(0xFFBB86FC)
    val PurpleDarkGrad = Color(0xFF8A2BE2)
    val SoftPurple = Color(0xFF958BC2)        // Tím dịu cho text thông báo trống hoặc phụ
    val CalendarCyan = Color(0xFF03DAC6)      // Xanh cyan cho tiến độ vòng tròn lịch
    val CyanAlpha15 = Color(0x2603DAC6)       // Xanh cyan 15% alpha làm vòng nền progress

    // --- ĐỊNH NGHĨA MÀU SẮC ĐỒNG BỘ CHO BOTTOM NAV ITEMS ---
    val NavHome = Color(0xFF6B62D9)       // Tím DeepPurple cho trang chủ
    val NavCalendar = Color(0xFFFF9800)   // Cam ấm cho tab Lịch trình
    val NavExplore = Color(0xFF2196F3)    // Xanh dương cho tab Khám phá
    val NavSettings = Color(0xFF4CAF50)   // Xanh lá dịu cho tab Cài đặt
}