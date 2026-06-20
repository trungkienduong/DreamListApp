package com.example.dream_list.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dream_list.data.model.ExploreContent
import com.example.dream_list.repository.ExploreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Lớp ExploreViewModel (Tầng ViewModel trong mô hình MVVM)
 * - Kế thừa từ lớp 'ViewModel' của Android Architecture Components.
 * - Nhiệm vụ: Đứng trung gian quản lý và lưu giữ trạng thái giao diện (UI State) không bị mất đi khi thiết bị xoay màn hình,
 * đồng thời chịu trách nhiệm xử lý logic nghiệp vụ (Business Logic) và điều phối luồng dữ liệu từ Repository lên UI.
 */
class ExploreViewModel(
    // Tiêm phụ thuộc lớp ExploreRepository vào để tương tác với các nguồn dữ liệu mạng
    private val repository: ExploreRepository = ExploreRepository()
) : ViewModel() {

    // --- QUẢN LÝ TRẠNG THÁI GIAO DIỆN (UI STATE) BẰNG STATEFLOW ---
    // Sử dụng cơ chế Encapsulation (Đóng gói):
    // - Biến '_xxx' dạng MutableStateFlow: Cho phép thay đổi giá trị nội bộ bên trong ViewModel.
    // - Biến 'xxx' dạng StateFlow công khai: Chỉ cho phép tầng UI đọc dữ liệu (Read-only), ngăn chặn UI chỉnh sửa sai lệch dữ liệu gốc.

    // Lưu trữ toàn bộ danh sách nội dung khám phá
    private val _exploreList = MutableStateFlow<List<ExploreContent>>(emptyList())
    val exploreList: StateFlow<List<ExploreContent>> = _exploreList

    // Lưu trữ danh sách nội dung sau khi đã lọc theo Từng danh mục (Category)
    private val _categoryList = MutableStateFlow<List<ExploreContent>>(emptyList())
    val categoryList: StateFlow<List<ExploreContent>> = _categoryList

    // Lưu trữ thông tin chi tiết của một bài viết đang được người dùng bấm vào xem
    private val _selectedContent = MutableStateFlow<ExploreContent?>(null)
    val selectedContent: StateFlow<ExploreContent?> = _selectedContent

    // Quản lý trạng thái đang tải dữ liệu (Hiển thị thanh tiến trình loading ProgressBar trên UI)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Lưu trữ chuỗi thông báo lỗi khi có sự cố (Dùng để hiển thị Toast hoặc Dialog cảnh báo trên UI)
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    // Khối khởi tạo: Tự động chạy hàm tải dữ liệu ngay khi ViewModel được sinh ra
    init {
        fetchContents()
    }

    /**
     * Hàm lấy toàn bộ danh sách bài viết từ Repository
     * - viewModelScope.launch: Kích hoạt một Coroutine gắn liền với vòng đời của ViewModel, tự động hủy tác vụ nếu ViewModel bị hủy, tránh rò rỉ bộ nhớ (Memory Leak).
     */
    fun fetchContents() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null // Đặt lại trạng thái lỗi trước khi tải mới

            // Gọi xuống tầng Repository để xin dữ liệu mạng
            val response = repository.getExploreContents()

            if (response != null && response.success) {
                // Tại đây, response.data chính là List<ExploreContent> (Chữ T đã được hiện thực hóa)
                _exploreList.value = response.data ?: emptyList()
            } else {
                _errorMessage.value = response?.message ?: "Không thể kết nối máy chủ"
            }
            _isLoading.value = false // Tắt trạng thái Loading trên giao diện
        }
    }

    /**
     * Hàm lấy danh sách bài viết và lọc theo danh mục cụ thể (Ví dụ: "Học tập", "Thư giãn")
     */
    fun fetchContentsByCategory(type: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getExploreContents()
            if (response != null && response.success) {
                // Sử dụng hàm filter để lọc các phần tử có thuộc tính content_type khớp với tham số truyền vào
                _categoryList.value = response.data?.filter {
                    it.content_type.equals(type, ignoreCase = true)
                } ?: emptyList()
            }
            _isLoading.value = false
        }
    }

    /**
     * Hàm lấy chi tiết của một bài viết theo ID cụ thể
     */
    fun fetchDetail(contentId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _selectedContent.value = null // Reset dữ liệu cũ để tránh nháy giao diện bài viết trước đó
            _errorMessage.value = null

            // Gọi API lấy chi tiết từ Repository
            val response = repository.getExploreDetail(contentId)
            if (response != null && response.success) {
                // Tại đây, response.data chính là một đối tượng ExploreContent đơn lẻ (Chữ T đã hóa thân)
                _selectedContent.value = response.data
            } else {
                _errorMessage.value = response?.message ?: "Không tìm thấy nội dung bài viết"
            }
            _isLoading.value = false
        }
    }
}