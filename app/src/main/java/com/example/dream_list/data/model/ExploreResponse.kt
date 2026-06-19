package com.example.dream_list.data.model

data class ExploreResponse<T>(
    val success: Boolean,
    val count: Int? = null, // Thêm trường này vì file PHP danh sách có trả về count
    val message: String? = null,
    val data: T // T có thể là List<ExploreContent> hoặc ExploreContent đơn lẻ
)