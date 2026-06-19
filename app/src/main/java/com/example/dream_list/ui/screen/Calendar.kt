package com.example.todolistapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.data.model.Task
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.ui.component.NavigationRoutes
import com.example.dream_list.ui.component.SquaredBottomNav
import com.example.dream_list.ui.component.ThemeColors
import com.example.dream_list.ui.screen.FinalTaskItem
import com.example.dream_list.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun Calendar(
    navController: NavHostController
) {
    val windowSize = LocalWindowSizeClass.current
    val widthClass = windowSize.widthSizeClass

    // --- CẤU HÌNH THÔNG SỐ ADAPTIVE ---
    val horizontalPadding = if (widthClass == WindowWidthSizeClass.Compact) 20.dp else 45.dp
    val headerFontSize = if (widthClass == WindowWidthSizeClass.Compact) 26.sp else 36.sp
    val sectionTitleSize = if (widthClass == WindowWidthSizeClass.Compact) 17.sp else 22.sp

    val taskViewModel: TaskViewModel = viewModel()

    // ĐÃ CHUYỂN SANG ROOM: Lắng nghe luồng dữ liệu offline tự động đồng bộ liên tục
    val tasks by taskViewModel.tasks.collectAsState()

    val today = remember { Calendar.getInstance() }

    // GIẢI PHÁP SẠCH SẼ: Lưu trữ thời gian dưới dạng Long Milliseconds thông qua rememberSaveable.
    var currentMonthTimeMillis by rememberSaveable { mutableStateOf(Calendar.getInstance().timeInMillis) }
    var selectedDateTimeMillis by rememberSaveable { mutableStateOf(Calendar.getInstance().timeInMillis) }

    // Phục hồi đối tượng Calendar động dựa trên số Long được lưu trữ
    val currentMonth = remember(currentMonthTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = currentMonthTimeMillis }
    }
    val selectedDate = remember(selectedDateTimeMillis) {
        Calendar.getInstance().apply { timeInMillis = selectedDateTimeMillis }
    }

    val selectedDateLabel = remember(selectedDateTimeMillis) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(selectedDate.time)
    }

    // Tính toán tiến độ tháng từ dữ liệu Room mẫu mã mới (task.dueDate)
    val currentMonthTasks = tasks.filter { task -> taskInMonth(task, currentMonth) }
    val totalTasks = currentMonthTasks.size
    val doneTasks = currentMonthTasks.count {
        it.status.equals("completed", true) || it.status.contains("hoàn", true)
    }
    val progress = if (totalTasks == 0) 0f else doneTasks.toFloat() / totalTasks

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        // Giữ nguyên thiết kế ảnh nền loang mờ đều xuống đáy
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.bg_h),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.6f)
            )
            Box(modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(
                        ThemeColors.Transparent,
                        ThemeColors.HomeBgAlpha40,
                        ThemeColors.HomeBackground
                    )
                )
            ))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(start = horizontalPadding, end = horizontalPadding, top = 20.dp, bottom = 10.dp)
                    .statusBarsPadding()
            ) {
                Text("Lịch ước mơ ✨", fontSize = headerFontSize, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle)
            }

            Column {
                Surface(
                    modifier = Modifier
                        .padding(horizontal = horizontalPadding)
                        .shadow(6.dp, RoundedCornerShape(24.dp)),
                    color = ThemeColors.PureWhite
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        MonthSelectorMini(
                            widthClass = widthClass,
                            currentMonth = currentMonth,
                            onPrevMonth = {
                                val nextMonthCal = (currentMonth.clone() as Calendar).apply {
                                    add(Calendar.MONTH, -1)
                                    set(Calendar.DAY_OF_MONTH, 1)
                                }
                                currentMonthTimeMillis = nextMonthCal.timeInMillis
                                selectedDateTimeMillis = nextMonthCal.timeInMillis
                            },
                            onNextMonth = {
                                val nextMonthCal = (currentMonth.clone() as Calendar).apply {
                                    add(Calendar.MONTH, 1)
                                    set(Calendar.DAY_OF_MONTH, 1)
                                }
                                currentMonthTimeMillis = nextMonthCal.timeInMillis
                                selectedDateTimeMillis = nextMonthCal.timeInMillis
                            },
                            onToday = {
                                currentMonthTimeMillis = today.timeInMillis
                                selectedDateTimeMillis = today.timeInMillis
                            }
                        )
                        WeekHeaderMini(widthClass)
                        CalendarGridMini(
                            widthClass = widthClass,
                            currentMonth = currentMonth,
                            selectedDate = selectedDate,
                            onSelectDay = { day ->
                                val updatedSelectedCal = (currentMonth.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
                                selectedDateTimeMillis = updatedSelectedCal.timeInMillis
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding + 8.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactStatCard(totalTasks.toString(), "Tổng CV tháng", Icons.Default.MenuBook, ThemeColors.DeepPurple, widthClass)
                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(ThemeColors.LightGrayAlpha50))
                    CompactProgressCard(progress, "Tiến độ tháng", ThemeColors.CalendarCyan, widthClass)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Sửa lại thành như thế này:
                Text(
                    "Kế hoạch ngày $selectedDateLabel",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = sectionTitleSize,
                    color = ThemeColors.TextTitle,
                    modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 8.dp)
                )

                // Lọc danh sách công việc trong ngày từ dữ liệu Room cục bộ (Đã sửa đổi task.dueDate)
                val taskItems = tasks.filter { task ->
                    val taskDate = parseTaskDate(task.dueDate)
                    taskDate != null && taskDate == selectedDateLabel
                }

                if (taskItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = 24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Không có công việc trong ngày này.",
                            color = ThemeColors.TextSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(0.8f)
                        )
                    }
                } else {
                    taskItems.forEach { task ->
                        // Sử dụng đúng Component FinalTaskItem dùng chung giống như Home
                        FinalTaskItem(
                            task = task,
                            hPadding = horizontalPadding,
                            onTaskClick = { taskId ->
                                // ĐÃ GỠ BỎ accountId khi mở từ thẻ màn hình lịch
                                navController.navigate(NavigationRoutes.updateDreamRoute(taskId))                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            Column(modifier = Modifier.background(ThemeColors.Transparent)) {
                CalendarModernBanner(widthClass, horizontalPadding)
                // ĐÃ GỠ BỎ accountId ra khỏi Thanh Bottom Nav
                SquaredBottomNav(navController = navController)
            }
        }
    }
}

// --- CÁC COMPONENT CON ĐÃ ĐƯỢC CHUẨN HÓA MÀU TẬP TRUNG ---

@Composable
fun CalendarModernBanner(widthClass: WindowWidthSizeClass, hPadding: androidx.compose.ui.unit.Dp) {
    val bannerHeight = when (widthClass) {
        WindowWidthSizeClass.Compact -> 85.dp
        WindowWidthSizeClass.Medium -> 105.dp
        else -> 125.dp
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .padding(horizontal = hPadding, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(painter = painterResource(id = R.drawable.banner), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(ThemeColors.PureBlack.copy(alpha = 0.3f), ThemeColors.Transparent))))
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.CenterStart) {
            Column {
                Text(
                    "Lập kế hoạch thông minh",
                    color = ThemeColors.PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (widthClass == WindowWidthSizeClass.Compact) 15.sp else 20.sp
                )
                Text(
                    "Sắp xếp thời gian, gặt hái thành công ✨",
                    color = ThemeColors.WhiteAlpha85,
                    fontSize = if (widthClass == WindowWidthSizeClass.Compact) 11.sp else 14.sp
                )
            }
        }
    }
}

@Composable
fun CompactStatCard(value: String, label: String, icon: ImageVector, color: Color, widthClass: WindowWidthSizeClass) {
    val iconSize = if (widthClass == WindowWidthSizeClass.Compact) 30.dp else 38.dp
    val valSize = if (widthClass == WindowWidthSizeClass.Compact) 20.sp else 26.sp

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = color, modifier = Modifier.size(iconSize).graphicsLayer(alpha = 0.9f))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = value, fontSize = valSize, fontWeight = FontWeight.Black, color = ThemeColors.TextTitle, lineHeight = valSize)
            Text(text = label, fontSize = 11.sp, color = ThemeColors.TextSecondary.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CompactProgressCard(percentage: Float, label: String, color: Color, widthClass: WindowWidthSizeClass) {
    val indicatorSize = if (widthClass == WindowWidthSizeClass.Compact) 30.dp else 38.dp
    val valSize = if (widthClass == WindowWidthSizeClass.Compact) 20.sp else 26.sp

    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.End) {
            Text(text = "${(percentage * 100).toInt()}%", fontSize = valSize, fontWeight = FontWeight.Black, color = color, lineHeight = valSize)
            Text(text = label, fontSize = 11.sp, color = ThemeColors.TextSecondary.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(progress = 1f, modifier = Modifier.size(indicatorSize), color = ThemeColors.CyanAlpha15, strokeWidth = 3.5.dp)
            CircularProgressIndicator(progress = percentage, modifier = Modifier.size(indicatorSize), color = color, strokeWidth = 3.5.dp, strokeCap = StrokeCap.Round)
        }
    }
}

@Composable
fun MonthSelectorMini(
    widthClass: WindowWidthSizeClass,
    currentMonth: Calendar,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit
) {
    val fontSize = if (widthClass == WindowWidthSizeClass.Compact) 16.sp else 20.sp
    val monthLabel = remember(currentMonth.timeInMillis) {
        "Tháng ${currentMonth.get(Calendar.MONTH) + 1}, ${currentMonth.get(Calendar.YEAR)}"
    }

    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(monthLabel, fontWeight = FontWeight.ExtraBold, fontSize = fontSize, color = ThemeColors.TextTitle)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevMonth, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.ChevronLeft, null, tint = ThemeColors.Primary)
            }
            Text(
                "Hôm nay",
                color = ThemeColors.Primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp).clickable { onToday() }
            )
            IconButton(onClick = onNextMonth, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.ChevronRight, null, tint = ThemeColors.Primary)
            }
        }
    }
}

@Composable
fun WeekHeaderMini(widthClass: WindowWidthSizeClass) {
    val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    val fontSize = if (widthClass == WindowWidthSizeClass.Compact) 11.sp else 13.sp
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        days.forEach { Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = fontSize, color = ThemeColors.TextDarkGray, fontWeight = FontWeight.Medium) }
    }
}

private fun parseTaskDate(dueDate: String): String? {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        parser.parse(dueDate)?.let { formatter.format(it) }
    } catch (e: Exception) {
        null
    }
}

private fun taskInMonth(task: Task, month: Calendar): Boolean {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        parser.parse(task.dueDate)?.let { // Đồng bộ sang task.dueDate mẫu Room mới
            val taskCal = Calendar.getInstance().apply { time = it }
            taskCal.get(Calendar.YEAR) == month.get(Calendar.YEAR) &&
                    taskCal.get(Calendar.MONTH) == month.get(Calendar.MONTH)
        } ?: false
    } catch (e: Exception) {
        false
    }
}

@Composable
fun CalendarGridMini(
    widthClass: WindowWidthSizeClass,
    currentMonth: Calendar,
    selectedDate: Calendar,
    onSelectDay: (Int) -> Unit
) {
    val dayCircleSize = if (widthClass == WindowWidthSizeClass.Expanded) 40.dp else 30.dp
    val fontSize = if (widthClass == WindowWidthSizeClass.Compact) 12.sp else 14.sp

    val firstDay = Calendar.getInstance().apply {
        time = currentMonth.time
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val monthDays = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val offset = (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7

    Column {
        for (row in 0 until 6) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayNumber = cellIndex - offset + 1
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (dayNumber in 1..monthDays) {
                            val isSelected = selectedDate.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
                                    selectedDate.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
                                    selectedDate.get(Calendar.DAY_OF_MONTH) == dayNumber
                            Surface(
                                modifier = Modifier
                                    .size(dayCircleSize)
                                    .clickable { onSelectDay(dayNumber) },
                                shape = CircleShape,
                                color = if (isSelected) ThemeColors.Primary else ThemeColors.Transparent
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "$dayNumber",
                                        color = if (isSelected) ThemeColors.PureWhite else ThemeColors.TextTitle,
                                        fontSize = fontSize,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}