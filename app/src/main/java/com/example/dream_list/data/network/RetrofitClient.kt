package com.example.dream_list.data.network

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// 1. ĐỊA CHỈ IP DUY NHẤT TẠI ĐÂY
const val BASE_URL = "http://192.168.2.19/dream_list_api/"

// 2. CÁC ĐƯỜNG DẪN GỐC (BASE PATH)
const val AUDIO_BASE_URL = BASE_URL // Vì path trong DB đã có sẵn 'profile/uploads/mp3/...'


// --- THÊM MỚI: Hàm xử lý URL Nhạc Podcast ---
fun resolveAudioUrl(path: String?): String {
    if (path.isNullOrBlank()) return ""
    // Nếu path trong DB đã là đường dẫn đầy đủ từ root (ví dụ: profile/uploads/mp3/nhac.mp3)
    return if (path.startsWith("http")) path else AUDIO_BASE_URL + path
}

object RetrofitClient {
    private var retrofit: Retrofit? = null

    fun getClient(): ApiService {
        if (retrofit == null) {
            val gson = GsonBuilder()
                .setLenient()
                .create()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }
}