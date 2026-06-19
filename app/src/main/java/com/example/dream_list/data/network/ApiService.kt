package com.example.dream_list.data.network



import com.example.dream_list.data.model.ExploreContent
import com.example.dream_list.data.model.ExploreResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {


    // ================= EXPLORE =================

    @GET("explore/get_explore_list.php")
    suspend fun getExploreContents(): ExploreResponse<List<ExploreContent>>

    // Sử dụng chung ExploreResponse nhưng truyền vào ExploreContent đơn lẻ
    @GET("explore/get_explore_detail.php")
    suspend fun getExploreDetail(
        @Query("id") id: Int // Khớp với tham số $_GET['id'] trong PHP
    ): ExploreResponse<ExploreContent>

}