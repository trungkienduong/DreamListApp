package com.example.dream_list.repository

import android.util.Log
import com.example.dream_list.data.model.ExploreContent
import com.example.dream_list.data.model.ExploreResponse
import com.example.dream_list.data.network.RetrofitClient

/**
 * Lớp ExploreRepository (Tầng Quản lý dữ liệu trực tuyến)
 * - Đóng vai trò là Repository quản lý các nguồn dữ liệu từ xa (Remote Data Source).
 * - Nhiệm vụ: Triệu gọi các hàm từ ApiService, thực hiện bắt lỗi ngoại lệ (Try-Catch)
 * để đảm bảo ứng dụng không bị crash khi gặp sự cố về đường truyền mạng.
 */
class ExploreRepository {

    // Khởi tạo và lấy đối tượng cấu hình mạng ApiService từ RetrofitClient
    private val api = RetrofitClient.getClient()

    /**
     * Hàm lấy danh sách toàn bộ bài viết khám phá từ Server PHP
     * - Tại đây, tham số Generic <T> của ExploreResponse chính thức được định hình cụ thể thành 'List<ExploreContent>'
     * - Sử dụng khối try-catch để chủ động bẫy các lỗi mất mạng, lỗi máy chủ sập.
     */
    suspend fun getExploreContents(): ExploreResponse<List<ExploreContent>>? {
        return try {
            val response = api.getExploreContents()
            if (response.success) {
                response // Trả về toàn bộ gói dữ liệu chứa danh sách thành công
            } else {
                Log.e("ExploreRepository", "Lỗi từ Server khi lấy danh sách: ${response.message}")
                response
            }
        } catch (e: Exception) {
            // Ghi nhận lỗi hệ thống (Ví dụ: điện thoại mất kết nối Internet, sai địa chỉ IP BASE_URL)
            Log.e("ExploreRepository", "Lỗi đường truyền mạng (Danh sách): ${e.message}")
            null // Trả về null để phía ViewModel biết và xử lý hiển thị giao diện báo lỗi
        }
    }

    /**
     * Hàm lấy thông tin chi tiết của một bài viết cụ thể dựa vào ID bài viết
     * - Tại đây, tham số Generic <T> của ExploreResponse được định hình thành đối tượng đơn lẻ 'ExploreContent'
     */
    suspend fun getExploreDetail(contentId: Int): ExploreResponse<ExploreContent>? {
        return try {
            val response = api.getExploreDetail(contentId)
            if (response.success) {
                response // Trả về gói dữ liệu chứa chi tiết bài viết
            } else {
                Log.e("ExploreRepository", "Lỗi từ Server khi lấy chi tiết: ${response.message}")
                response
            }
        } catch (e: Exception) {
            Log.e("ExploreRepository", "Lỗi đường truyền mạng (Chi tiết): ${e.message}")
            null
        }
    }
}