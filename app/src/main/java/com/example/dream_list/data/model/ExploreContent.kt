package com.example.dream_list.data.model

/*package com.example.todolistapp.model
import com.google.gson.annotations.SerializedName

data class ExploreContent(
    @SerializedName("content_id")
    val contentId: Int,

    val title: String,

    val description: String?,

    @SerializedName("content_type")
    val contentType: String, // "article" hoặc "podcast"

    @SerializedName("file_path")
    val filePath: String?,

    @SerializedName("text_content")
    val textContent: String?
)*/

data class ExploreContent(
    val content_id: Int,
    val title: String,
    val short_description: String?,
    val description: String?,

    // Loại nội dung (Ví dụ: Học tập, Khám phá...)
    val content_type: String,

    // Nhãn hiển thị trên thẻ (Ví dụ: 📚 Kiến thức, 🎧 Nghe & học)
    val content_type_label: String?,


    val file_path: String?,
    val text_content: String?,

    // --- Các trường định dạng giao diện ---
    val icon_name: String = "description",
    val gradient_start: String = "#673AB7",
    val gradient_end: String = "#2196F3"
)