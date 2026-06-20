package com.example.dream_list.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dream_list.data.local.AppDatabase
import com.example.dream_list.data.model.Task
import com.example.dream_list.data.model.TaskStatus
import com.example.dream_list.repository.TaskRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lớp TaskViewModel (Tầng ViewModel quản lý dữ liệu Offline)
 * - Kế thừa từ lớp 'AndroidViewModel' (thay vì ViewModel thông thường) vì cần có biến 'application'
 * để làm ngữ cảnh (Context) khởi tạo cơ sở dữ liệu Room Database dưới máy.
 */
class TaskViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: TaskRepository

    // Luồng dữ liệu trạng thái (StateFlow) công khai chứa danh sách công việc để tầng UI lắng nghe
    val tasks: StateFlow<List<Task>>

    // Khối khởi tạo (Constructor) thiết lập hệ thống dữ liệu ngay khi ViewModel được sinh ra
    init {
        // 1. Khởi tạo Database và lấy đối tượng DAO trung gian
        val dao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(dao)

        // 2. Biến đổi luồng dữ liệu lạnh (Flow) từ Room thành luồng nóng (StateFlow) bằng toán tử stateIn
        // - SharingStarted.WhileSubscribed(5000): Giữ luồng sống thêm 5 giây khi UI thay đổi (xoay màn hình) giúp tối ưu bộ nhớ.
        tasks = repository.allTasks.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        // 3. KÍCH HOẠT HÀM KIỂM TRA QUÁ HẠN TỰ ĐỘNG THEO THỜI GIAN THỰC
        startRealtimeOverdueChecker()
    }

    /**
     * Hàm chạy ngầm tuần hoàn (Background Timer Worker) dựa trên Kotlin Coroutines
     * - Mục đích: Tự động rà soát thời hạn (dueDate) của các công việc để chuyển trạng thái sang OVERDUE (Quá hạn) một cách tự động.
     */
    private fun startRealtimeOverdueChecker() {
        viewModelScope.launch {
            // Định dạng chuỗi ngày tháng năm khớp với cấu trúc lưu trữ trong cơ sở dữ liệu
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            while (true) { // Vòng lặp vô hạn chạy ngầm song hành cùng vòng đời hoạt động của ViewModel
                val now = Date() // Lấy mốc thời gian hiện tại của hệ thống máy
                val currentTasks = tasks.value // Trích xuất giá trị mảng danh sách công việc hiện tại

                currentTasks.forEach { task ->
                    // Khối logic: Chỉ kiểm tra các công việc có trạng thái CHỜ (PENDING) hoặc ĐANG LÀM (IN_PROGRESS)
                    if (task.status == TaskStatus.PENDING || task.status == TaskStatus.IN_PROGRESS) {
                        try {
                            val dueDate = sdf.parse(task.dueDate)
                            // Nếu thời hạn hoàn thành (dueDate) nhỏ hơn thời gian hiện tại (now) -> Nghĩa là đã trễ hạn
                            if (dueDate != null && dueDate.before(now)) {
                                // Thực hiện sao chép đối tượng (immutability) và cập nhật trạng thái mới trực tiếp xuống DB
                                repository.update(task.copy(status = TaskStatus.OVERDUE))
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                // ⏱️ Cơ chế điều tiết luồng ngầm: Tạm dừng vòng lặp trong 30 giây rồi mới tiến hành quét tiếp
                // Giúp giải phóng tài nguyên CPU, tránh gây tình trạng nóng máy hoặc hao pin cho thiết bị
                delay(30000) // 30s * 1000
            }
        }
    }

    /**
     * Hàm thêm mới một công việc/ước mơ vào cơ sở dữ liệu offline
     */
    fun addTask(task: Task) {
        viewModelScope.launch {
            repository.insert(task)
        }
    }

    /**
     * Hàm cập nhật dữ liệu của một công việc (Ví dụ: Chuyển trạng thái từ Đang làm -> Hoàn thành)
     */
    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.update(task)
        }
    }

    /**
     * Hàm xóa bỏ hoàn toàn một công việc khỏi bảng dữ liệu
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }

    /**
     * Hàm truy vấn tìm kiếm công việc theo ID cụ thể
     * - Sử dụng hàm gọi ngược (Callback function: onResult) để trả kết quả về trực tiếp cho màn hình yêu cầu
     */
    fun getTaskById(id: Int, onResult: (Task?) -> Unit) {
        viewModelScope.launch {
            val task = repository.getTaskById(id)
            onResult(task) // Bắn kết quả tìm thấy ra bên ngoài
        }
    }
}