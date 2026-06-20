package com.example.dream_list.ui.screen

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.data.model.Task
import com.example.dream_list.data.model.TaskStatus
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.ui.component.NavigationRoutes
import com.example.dream_list.ui.component.SquaredBottomNav
import com.example.dream_list.ui.component.ThemeColors
import com.example.dream_list.utils.NotificationScheduler
import com.example.dream_list.viewmodel.TaskViewModel

@Composable
fun Home(
    navController: NavHostController
) {
    val windowSize = LocalWindowSizeClass.current
    val widthClass = windowSize.widthSizeClass

    val taskViewModel: TaskViewModel = viewModel()
    val context = LocalContext.current

    // Lắng nghe dữ liệu Offline từ Room thông qua StateFlow
    val tasks by taskViewModel.tasks.collectAsState()

    // Cài đặt tên mặc định vì app chạy offline không cần Profile/Session
    val headerDisplayName = "Dreamer"

    // Quản lý thông báo tự động (Local) dựa trên trạng thái danh sách Task mới
    LaunchedEffect(tasks) {
        NotificationScheduler.scheduleTaskReminders(context, tasks)
    }

    var selectedFilter by remember { mutableStateOf("Tất cả") }

    // Cập nhật logic lọc theo Enum mới
    val filteredTasks = when (selectedFilter) {
        "Chưa làm" -> tasks.filter { it.status == TaskStatus.PENDING }
        "Đang làm" -> tasks.filter { it.status == TaskStatus.IN_PROGRESS }
        "Hoàn thành" -> tasks.filter { it.status == TaskStatus.COMPLETED }
        "Quá hạn" -> tasks.filter { it.status == TaskStatus.OVERDUE }
        else -> tasks
    }

    // 🎯 SẮP XẾP THEO HẠN CHÓT (DUE DATE): Việc nào đến hạn trước (ví dụ ngày 19) xếp TRÊN, việc đến hạn sau (ngày 20) xếp DƯỚI
    /*val filteredTasks = when (selectedFilter) {
        "Chưa làm" -> tasks.filter { it.status == TaskStatus.PENDING }.sortedBy { it.dueDate }
        "Đang làm" -> tasks.filter { it.status == TaskStatus.IN_PROGRESS }.sortedBy { it.dueDate }
        "Hoàn thành" -> tasks.filter { it.status == TaskStatus.COMPLETED }.sortedBy { it.dueDate }
        "Quá hạn" -> tasks.filter { it.status == TaskStatus.OVERDUE }.sortedBy { it.dueDate }
        else -> tasks.sortedBy { it.dueDate } // Trường hợp "Tất cả" cũng ưu tiên việc khẩn cấp/đến hạn trước lên đầu
    }*/

    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    val upcomingTasks = tasks.filter { task ->
        try {
            val dueDate = dateFormat.parse(task.dueDate)
            val currentDate = Date()
            val diffMillis = dueDate.time - currentDate.time
            val hours = TimeUnit.MILLISECONDS.toHours(diffMillis)
            hours in 0..24
        } catch (e: Exception) { false }
    }

    val hPadding = if (widthClass == WindowWidthSizeClass.Compact) 24.dp else 40.dp
    val headerFontSize = if (widthClass == WindowWidthSizeClass.Compact) 26.sp else 34.sp
    val upcomingHeight = if (widthClass == WindowWidthSizeClass.Expanded) 180.dp else 145.dp

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        // Ảnh nền tràn màn hình và loang mờ đều xuống đáy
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
            HeaderSection(hPadding = hPadding, fontSize = headerFontSize, displayName = headerDisplayName)

            // Section: Sắp đến hạn
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = hPadding, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier.size(34.dp).background(ThemeColors.DeepPurple, CircleShape).border(1.5.dp, ThemeColors.PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.HourglassEmpty, contentDescription = null, tint = ThemeColors.PureWhite, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Sắp đến hạn",
                    fontWeight = FontWeight.ExtraBold,
                    color = ThemeColors.TextTitle,
                    fontSize = if (widthClass == WindowWidthSizeClass.Compact) 20.sp else 24.sp
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = hPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.height(upcomingHeight)
            ) {
                items(upcomingTasks.take(5)) { task ->
                    MinimalUpcomingCard(
                        widthClass = widthClass,
                        task = task,
                        onTaskClick = { taskId ->
                            navController.navigate(NavigationRoutes.updateDreamRoute(taskId))
                        }
                    )
                }
            }

            SectionTitleWithSort(
                title = "Công việc",
                hPadding = hPadding,
                selectedFilter = selectedFilter,
                onFilterChange = { selectedFilter = it }
            )

            if (filteredTasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Chưa có công việc nào", color = ThemeColors.TextSecondary, fontSize = 16.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(bottom = 100.dp)) {
                    items(filteredTasks) { task ->
                        FinalTaskItem(
                            task = task,
                            hPadding = hPadding,
                            onTaskClick = { taskId ->
                                navController.navigate(NavigationRoutes.updateDreamRoute(taskId))
                            }
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            SquaredBottomNav(navController = navController)
        }
    }
}

@Composable
fun MinimalUpcomingCard(
    widthClass: WindowWidthSizeClass,
    task: Task,
    onTaskClick: (Int) -> Unit
) {
    val cardWidth = if (widthClass == WindowWidthSizeClass.Expanded) 220.dp else 160.dp

    Box(
        modifier = Modifier
            .width(cardWidth)
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(ThemeColors.BlackAlpha55)
            .clickable { onTaskClick(task.id) }
            .border(1.5.dp, ThemeColors.WhiteAlpha60, RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Surface(color = ThemeColors.PurpleCardTagAlpha30, shape = RoundedCornerShape(8.dp)) {
                Text(text = "SẮP TỚI", fontSize = 11.sp, fontWeight = FontWeight.Black, color = ThemeColors.PureWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
            Column {
                Text(text = task.title, fontWeight = FontWeight.ExtraBold, fontSize = if (widthClass == WindowWidthSizeClass.Expanded) 22.sp else 18.sp, color = ThemeColors.PureWhite, maxLines = 2)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Event, contentDescription = null, tint = ThemeColors.OrangeUpcoming, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = formatUiDateTime(task.dueDate), color = ThemeColors.PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FinalTaskItem(
    task: Task,
    hPadding: Dp,
    onTaskClick: (Int) -> Unit
) {
    // Mapping giao diện ứng với các trạng thái Enum mới
    val status = when (task.status) {
        TaskStatus.COMPLETED -> Triple("Hoàn thành", ThemeColors.StatusCompleted, Icons.Default.CheckCircle)
        TaskStatus.IN_PROGRESS -> Triple("Đang làm", ThemeColors.StatusInProgress, Icons.Default.Sync)

        // 👇 ĐÃ CẬP NHẬT: Đổi sang ThemeColors.Error để hiển thị màu đỏ đặc trưng cho Quá hạn
        TaskStatus.OVERDUE -> Triple("Quá hạn", ThemeColors.Error, Icons.Default.ErrorOutline)

        TaskStatus.PENDING -> Triple("Chưa làm", ThemeColors.StatusPending, Icons.Default.RadioButtonUnchecked)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPadding, vertical = 6.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
            .background(ThemeColors.PureWhite, shape = RoundedCornerShape(20.dp))
            .clickable { onTaskClick(task.id) }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = status.third, contentDescription = null, tint = status.second, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ThemeColors.TextItemTitle)
                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = task.description, fontSize = 12.sp, color = ThemeColors.TextGray)
                }
                Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = status.first, color = status.second, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = "  •  ", color = ThemeColors.LightGray)
                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, tint = ThemeColors.PurpleTextDetail, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = formatUiDateTime(task.dueDate), color = ThemeColors.PurpleTextDetail, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun HeaderSection(hPadding: Dp, fontSize: TextUnit, displayName: String) {
    Row(modifier = Modifier.padding(horizontal = hPadding, vertical = 24.dp).statusBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(ThemeColors.WhiteAlpha40).border(2.dp, ThemeColors.PureWhite, CircleShape)) {
            Image(painter = painterResource(id = R.drawable.logo), contentDescription = null, modifier = Modifier.fillMaxSize().padding(8.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = "Xin chào,", color = ThemeColors.TextDarkGray, fontSize = 14.sp)
            Text(text = "$displayName ✨", fontSize = fontSize, fontWeight = FontWeight.ExtraBold, color = ThemeColors.TextTitle)
        }
    }
}

@Composable
fun SectionTitleWithSort(title: String, hPadding: Dp, selectedFilter: String, onFilterChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val filters = listOf("Tất cả", "Chưa làm", "Đang làm", "Hoàn thành", "Quá hạn")
    val menuWidth = 110.dp

    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = hPadding, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = ThemeColors.TextTitle)
        Box {
            Row(
                modifier = Modifier.width(menuWidth).clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(ThemeColors.PurpleTextDetail, ThemeColors.PurpleLightGrad))).clickable { expanded = true }.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = selectedFilter, fontSize = 12.sp, color = ThemeColors.PureWhite, fontWeight = FontWeight.Bold, maxLines = 1)
                Icon(imageVector = Icons.Default.UnfoldMore, contentDescription = null, tint = ThemeColors.PureWhite, modifier = Modifier.size(16.dp))
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                offset = DpOffset(x = 0.dp, y = 4.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .width(menuWidth)
                    .background(Brush.verticalGradient(listOf(ThemeColors.PurpleTextDetail, ThemeColors.PurpleDarkGrad)))
                    .border(1.dp, ThemeColors.WhiteAlpha20, RoundedCornerShape(16.dp))
            ) {
                filters.forEach { filter ->
                    val isSelected = filter == selectedFilter
                    DropdownMenuItem(
                        text = { Text(text = filter, color = if (isSelected) ThemeColors.FilterSelectedYellow else ThemeColors.PureWhite, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium) },
                        onClick = { onFilterChange(filter); expanded = false },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp).clip(RoundedCornerShape(8.dp)).background(if (isSelected) ThemeColors.WhiteAlpha20 else ThemeColors.Transparent)
                    )
                }
            }
        }
    }
}

private fun formatUiDateTime(rawDateTime: String?): String {
    if (rawDateTime.isNullOrBlank()) return ""
    return try {
        val serverFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = serverFormat.parse(rawDateTime)
        if (date != null) {
            SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(date)
        } else {
            rawDateTime
        }
    } catch (e: Exception) {
        rawDateTime ?: ""
    }
}