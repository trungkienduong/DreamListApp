package com.example.dream_list.repository

import android.util.Log
import com.example.dream_list.data.model.ExploreContent
import com.example.dream_list.data.model.ExploreResponse
import com.example.dream_list.data.network.RetrofitClient

class ExploreRepository {

    private val api = RetrofitClient.getClient()

    // Lấy danh sách: T lúc này là List<ExploreContent>
    suspend fun getExploreContents(): ExploreResponse<List<ExploreContent>>? {
        return try {
            val response = api.getExploreContents()
            if (response.success) {
                response
            } else {
                Log.e("ExploreRepository", "Lỗi lấy danh sách: ${response.message}")
                response
            }
        } catch (e: Exception) {
            Log.e("ExploreRepository", "Network Error (List): ${e.message}")
            null
        }
    }

    // Lấy chi tiết: T lúc này là ExploreContent (đối tượng đơn lẻ)
    suspend fun getExploreDetail(contentId: Int): ExploreResponse<ExploreContent>? {
        return try {
            val response = api.getExploreDetail(contentId)
            if (response.success) {
                response
            } else {
                Log.e("ExploreRepository", "Lỗi lấy chi tiết: ${response.message}")
                response
            }
        } catch (e: Exception) {
            Log.e("ExploreRepository", "Network Error (Detail): ${e.message}")
            null
        }
    }
}