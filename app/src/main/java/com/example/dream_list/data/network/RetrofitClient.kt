package com.example.dream_list.data.network

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Đường dẫn gốc của API Server (Trỏ tới thư mục chứa các file PHP trên XAMPP máy tính)
// Sử dụng IP nội bộ mạng Wi-Fi để máy ảo/điện thoại thật có thể kết nối được
const val BASE_URL = "http://192.168.43.87/dream_list/"

// Đường dẫn cấu hình để tải các tệp tin âm thanh (Podcast/Nhạc) từ Server
const val AUDIO_BASE_URL = BASE_URL


/**
 * Hàm tiện ích xử lý và chuẩn hóa đường dẫn URL của tệp tin âm thanh
 * - Nếu đường dẫn trong CSDL đã có sẵn "http" -> Giữ nguyên.
 * - Nếu là đường dẫn tương đối -> Tự động nối thêm BASE_URL vào phía trước để tạo URL tuyệt đối giúp App tải được file.
 */
fun resolveAudioUrl(path: String?): String {
    if (path.isNullOrBlank()) return ""
    return if (path.startsWith("http")) path else AUDIO_BASE_URL + path
}

/**
 * Đối tượng Singleton RetrofitClient
 * - Áp dụng Pattern Singleton để đảm bảo toàn ứng dụng chỉ khởi tạo duy nhất MỘT instance của Retrofit.
 * - Giúp tiết kiệm tài nguyên hệ thống và tối ưu bộ nhớ.
 */
object RetrofitClient {
    private var retrofit: Retrofit? = null

    // Hàm cung cấp đối tượng ApiService để các tầng khác (Repository) gọi API
    fun getClient(): ApiService {
        if (retrofit == null) {
            // Cấu hình Gson với thuộc tính setLenient() để chấp nhận chuỗi JSON có định dạng lỏng lẻo
            val gson = GsonBuilder()
                .setLenient()
                .create()

            // Tiến hành xây dựng cấu hình cho đối tượng Retrofit
            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL) // Đặt địa chỉ Server gốc
                .addConverterFactory(GsonConverterFactory.create(gson)) // Tích hợp bộ chuyển đổi định dạng từ JSON sang Object của Kotlin
                .build()
        }
        // Ép buộc trả về đối tượng ApiService (Sử dụng toán tử '!!' vì chắc chắn lúc này biến retrofit đã khác null)
        return retrofit!!.create(ApiService::class.java)
    }
}