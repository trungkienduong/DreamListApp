package com.example.dream_list.data.network

import com.example.dream_list.data.model.ExploreContent
import com.example.dream_list.data.model.ExploreResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Giao diện ApiService (Interface)
 * - Định nghĩa các phương thức (Endpoints) để tương tác mạng với Server thông qua thư viện Retrofit.
 * - Được viết theo chuẩn RESTful API phục vụ kết nối dữ liệu.
 */
interface ApiService {

    // ================= KHÔNG GIAN KHÁM PHÁ (EXPLORE) =================

    /**
     * Hàm lấy toàn bộ danh sách bài viết khám phá
     * - @GET: Sử dụng phương thức HTTP GET để truy xuất dữ liệu từ tệp tin 'get_explore_list.php'.
     * - suspend fun: Hàm bất đồng bộ (Kotlin Coroutines) giúp chạy tác vụ mạng ở luồng nền (Background Thread),
     * tránh việc gây đơ hoặc giật lag giao diện (Main Thread).
     * - Kiểu trả về: Bọc danh sách bài viết 'List<ExploreContent>' vào trong khuôn mẫu 'ExploreResponse'.
     */
    @GET("explore/get_explore_list.php")
    suspend fun getExploreContents(): ExploreResponse<List<ExploreContent>>

    /**
     * Hàm lấy thông tin chi tiết của một bài viết cụ thể dựa theo ID
     * - @Query("id"): Khai báo tham số truyền lên URL (Ví dụ: .../get_explore_detail.php?id=5).
     * Tham số này khớp hoàn toàn với biến '$_GET['id']' được xử lý trong mã nguồn PHP.
     * - Kiểu trả về: Tái sử dụng 'ExploreResponse' nhưng cấu hình Generic chỉ bọc duy nhất MỘT đối tượng 'ExploreContent'.
     */
    @GET("explore/get_explore_detail.php")
    suspend fun getExploreDetail(
        @Query("id") id: Int
    ): ExploreResponse<ExploreContent>

}