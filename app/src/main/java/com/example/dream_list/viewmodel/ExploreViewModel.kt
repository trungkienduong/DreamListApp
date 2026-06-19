package com.example.dream_list.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dream_list.data.model.ExploreContent
import com.example.dream_list.repository.ExploreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ExploreViewModel(private val repository: ExploreRepository = ExploreRepository()) : ViewModel() {

    private val _exploreList = MutableStateFlow<List<ExploreContent>>(emptyList())
    val exploreList: StateFlow<List<ExploreContent>> = _exploreList

    private val _categoryList = MutableStateFlow<List<ExploreContent>>(emptyList())
    val categoryList: StateFlow<List<ExploreContent>> = _categoryList

    private val _selectedContent = MutableStateFlow<ExploreContent?>(null)
    val selectedContent: StateFlow<ExploreContent?> = _selectedContent

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        fetchContents()
    }

    fun fetchContents() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null // Reset lỗi mỗi khi fetch
            val response = repository.getExploreContents()

            if (response != null && response.success) {
                // response.data ở đây là List<ExploreContent>
                _exploreList.value = response.data ?: emptyList()
            } else {
                _errorMessage.value = response?.message ?: "Không thể kết nối máy chủ"
            }
            _isLoading.value = false
        }
    }

    fun fetchContentsByCategory(type: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getExploreContents()
            if (response != null && response.success) {
                // Lọc theo content_type mới (VARCHAR thay vì ENUM)
                _categoryList.value = response.data?.filter {
                    it.content_type.equals(type, ignoreCase = true)
                } ?: emptyList()
            }
            _isLoading.value = false
        }
    }

    fun fetchDetail(contentId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _selectedContent.value = null
            _errorMessage.value = null

            val response = repository.getExploreDetail(contentId)
            if (response != null && response.success) {
                // response.data ở đây là một ExploreContent đơn lẻ
                _selectedContent.value = response.data
            } else {
                _errorMessage.value = response?.message ?: "Không tìm thấy nội dung bài viết"
            }
            _isLoading.value = false
        }
    }
}