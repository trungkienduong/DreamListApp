package com.example.dream_list.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.data.model.Task
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.ui.component.ThemeColors
import com.example.dream_list.viewmodel.TaskViewModel
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTask(
    navController: NavHostController,
    taskId: Int
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val taskViewModel: TaskViewModel = viewModel()

    val windowSize = LocalWindowSizeClass.current
    val hPadding = if (windowSize.widthSizeClass == WindowWidthSizeClass.Compact) 20.dp else 45.dp

    // --- STATE DỮ LIỆU ---
    var dreamTitle by remember { mutableStateOf("") }
    var dreamDesc by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf("") }
    var dueDateForServer by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var documentLink by remember { mutableStateOf("") }
    var currentStatus by remember { mutableStateOf("pending") }

    var currentTaskObj by remember { mutableStateOf<Task?>(null) }

    // --- UI STATE ---
    var isLoading by remember { mutableStateOf(true) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var linkInput by remember { mutableStateOf("") }
    var currentLinkTarget by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var expandedStatus by remember { mutableStateOf(false) }

    // --- CHỌN NGÀY GIỜ ---
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()

    // --- TỰ ĐỘNG ĐỔ ĐẦY ĐỦ DỮ LIỆU TỪ ROOM LÊN UI ---
    LaunchedEffect(taskId) {
        // Collect Flow liên tục thay vì chỉ lấy .value một lần duy nhất
        taskViewModel.tasks.collect { tasksList ->
            if (tasksList.isNotEmpty()) {
                val task = tasksList.find { it.id == taskId }

                if (task != null) {
                    currentTaskObj = task
                    dreamTitle = task.title
                    dreamDesc = task.description
                    currentStatus = task.status
                    dueDateForServer = task.dueDate
                    location = task.location ?: ""
                    documentLink = task.documentLink ?: ""

                    try {
                        val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(task.dueDate)
                        selectedDateTime = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(date!!)
                    } catch (e: Exception) {
                        selectedDateTime = task.dueDate
                    }

                    // Chỉ tắt loading khi đã tìm thấy và nạp xong dữ liệu
                    isLoading = false
                }
            }
        }
    }

    // Picker Dialogs
    if (showDatePicker) {
        DatePickerDialog(onDismissRequest = { showDatePicker = false }, confirmButton = {
            TextButton(onClick = { showDatePicker = false; showTimePicker = true }) {
                Text("Tiếp theo", color = ThemeColors.DeepPurple, fontWeight = FontWeight.Bold)
            }
        }) { DatePicker(state = datePickerState) }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    // Nếu selectedDateMillis null, dùng ngày hôm nay làm mặc định
                    val selectedDateMillis = datePickerState.selectedDateMillis ?: Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis

                    val calendar = Calendar.getInstance().apply {
                        timeInMillis = selectedDateMillis
                        set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        set(Calendar.MINUTE, timePickerState.minute)
                        set(Calendar.SECOND, 0)
                    }
                    selectedDateTime = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(calendar.time)
                    dueDateForServer = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(calendar.time)
                    showTimePicker = false
                }) { Text("Xong", color = ThemeColors.DeepPurple, fontWeight = FontWeight.Bold) }
            },
            title = { Text("Chọn giờ hoàn thành", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle) },
            text = { TimePicker(state = timePickerState) }
        )
    }

    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Sửa $currentLinkTarget", color = ThemeColors.TextTitle, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = linkInput,
                    onValueChange = { linkInput = it },
                    placeholder = { Text("Nhập thông tin tại đây...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeColors.Primary,
                        unfocusedBorderColor = ThemeColors.LightGray
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentLinkTarget == "Vị trí") {
                            location = linkInput.trim()
                        } else {
                            documentLink = linkInput.trim()
                        }
                        showLinkDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(ThemeColors.DeepPurple)
                ) { Text("Lưu", color = ThemeColors.PureWhite) }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {
        // Lớp nền Header mờ ảo
        Box(modifier = Modifier.fillMaxWidth().height(280.dp)) {
            Image(
                painter = painterResource(id = R.drawable.bg_h),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.6f)
            )
            Box(modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(ThemeColors.Transparent, ThemeColors.HomeBgAlpha40, ThemeColors.HomeBackground)
                )
            ))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Nút Điều hướng Quay lại / Xóa
            Row(
                modifier = Modifier.statusBarsPadding().padding(horizontal = hPadding, vertical = 10.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.size(40.dp).background(color = ThemeColors.PureWhite.copy(alpha = 0.9f), shape = CircleShape).shadow(elevation = 4.dp, shape = CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = ThemeColors.DeepPurple, modifier = Modifier.size(18.dp))
                }

                IconButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.size(40.dp).background(color = ThemeColors.PureWhite.copy(alpha = 0.9f), shape = CircleShape).shadow(elevation = 4.dp, shape = CircleShape)
                ) {
                    Icon(imageVector = Icons.Rounded.Delete, contentDescription = "Delete", tint = ThemeColors.Error, modifier = Modifier.size(20.dp))
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ThemeColors.DeepPurple)
                }
            } else {
                // Toàn bộ vùng nội dung cuộn nhập liệu
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = hPadding)) {

                    Text("Cập nhật ước mơ ✨", fontSize = 28.sp, fontWeight = FontWeight.Black, color = ThemeColors.TextTitle, modifier = Modifier.padding(bottom = 15.dp))
                    Text("Trạng thái hiện tại", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle, modifier = Modifier.padding(bottom = 8.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedStatus,
                        onExpandedChange = { expandedStatus = !expandedStatus }
                    ) {
                        val (label, color) = when(currentStatus) {
                            "completed" -> "Hoàn thành 🎯" to ThemeColors.StatusCompleted
                            "in_progress" -> "Đang thực hiện 🌀" to ThemeColors.StatusInProgress
                            else -> "Chưa làm ⏳" to ThemeColors.StatusPending
                        }

                        OutlinedTextField(
                            value = label,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(color = color, fontWeight = FontWeight.Bold),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ThemeColors.PureWhite,
                                unfocusedContainerColor = ThemeColors.PureWhite,
                                focusedBorderColor = ThemeColors.DeepPurple,
                                unfocusedBorderColor = ThemeColors.DeepPurple.copy(alpha = 0.2f),
                                focusedTextColor = ThemeColors.TextItemTitle,
                                unfocusedTextColor = ThemeColors.TextItemTitle
                            )
                        )

                        MaterialTheme(
                            shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(16.dp)),
                            colorScheme = MaterialTheme.colorScheme.copy(surface = ThemeColors.PureWhite)
                        ) {
                            ExposedDropdownMenu(
                                expanded = expandedStatus,
                                onDismissRequest = { expandedStatus = false },
                                modifier = Modifier.background(ThemeColors.PureWhite).border(1.dp, ThemeColors.DeepPurple.copy(0.1f), RoundedCornerShape(16.dp))
                            ) {
                                val options = listOf(
                                    Triple("pending", "Chưa làm ⏳", ThemeColors.StatusPending),
                                    Triple("in_progress", "Đang thực hiện 🌀", ThemeColors.StatusInProgress),
                                    Triple("completed", "Hoàn thành 🎯", ThemeColors.StatusCompleted)
                                )

                                options.forEach { (status, text, statusColor) ->
                                    val isSelected = currentStatus == status
                                    DropdownMenuItem(
                                        text = { Text(text = text, color = statusColor, fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium) },
                                        onClick = { currentStatus = status; expandedStatus = false },
                                        modifier = Modifier.background(if (isSelected) statusColor.copy(alpha = 0.1f) else ThemeColors.Transparent)
                                    )
                                }
                            }
                        }
                    }

                    UpdateTaskInputWithIcon(
                        label = "Tên ước mơ",
                        value = dreamTitle,
                        onValueChange = { dreamTitle = it },
                        icon = Icons.Rounded.AutoAwesome,
                        gradient = listOf(ThemeColors.DeepPurple, ThemeColors.SoftPurple)
                    )

                    UpdateTaskInputWithIcon(
                        label = "Mô tả chi tiết",
                        value = dreamDesc,
                        onValueChange = { dreamDesc = it },
                        icon = Icons.Rounded.Description,
                        isLarge = true,
                        gradient = listOf(ThemeColors.SoftPurple, ThemeColors.PurpleCardTag)
                    )

                    UpdateTaskActionItem(
                        label = "Thời điểm hoàn thành",
                        value = selectedDateTime,
                        icon = Icons.Rounded.CalendarMonth,
                        gradient = listOf(ThemeColors.StatusCompleted, ThemeColors.FeatureDream),
                        onClick = { showDatePicker = true }
                    )

                    Text("Tiện ích mở rộng", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = ThemeColors.TextTitle, modifier = Modifier.padding(top = 24.dp, bottom = 12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        UpdateTaskLinkCardItem(
                            text = "Vị trí", value = location, icon = Icons.Rounded.LocationOn, gradient = listOf(ThemeColors.StatusInProgress, ThemeColors.FeatureDream), modifier = Modifier.weight(1f),
                            onOpen = {
                                smartOpenLink(context, location)
                            },
                            onEdit = { currentLinkTarget = "Vị trí"; linkInput = location; showLinkDialog = true }
                        )
                        UpdateTaskLinkCardItem(
                            text = "Tài liệu", value = documentLink, icon = Icons.Rounded.Language, gradient = listOf(ThemeColors.FeaturePlan, ThemeColors.PurpleCardTag), modifier = Modifier.weight(1f),
                            onOpen = {
                                smartOpenLink(context, documentLink)
                            },
                            onEdit = { currentLinkTarget = "Tài liệu"; linkInput = documentLink; showLinkDialog = true }
                        )
                    }

                    // Spacer đệm ở đáy vùng cuộn giúp các thẻ không bị khối panel cố định che khuất
                    Spacer(modifier = Modifier.height(180.dp))
                }
            }
        }

        // --- FIXED BOTTOM PANEL: CẢ NÚT VÀ BANNER ĐƯỢC GHÌM CỐ ĐỊNH, NÚT NẰM TRÊN BANNER ---
        if (!isLoading) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                color = ThemeColors.HomeBackground.copy(alpha = 0.96f), // Tạo nền phủ mờ sang trọng
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding() // Tránh dính dải điều hướng hệ thống Android
                        .padding(start = hPadding, end = hPadding, top = 14.dp, bottom = 14.dp)
                ) {
                    // 1. Nút "Cập nhật ước mơ" xếp lên trên
                    Button(
                        onClick = {
                            val updatedTask = Task(
                                id = taskId,
                                title = dreamTitle,
                                description = dreamDesc,
                                status = currentStatus,
                                dueDate = dueDateForServer,
                                location = location,
                                documentLink = documentLink
                            )
                            taskViewModel.updateTask(updatedTask)
                            navController.popBackStack()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeColors.DeepPurple)
                    ) {
                        Text("Cập nhật ước mơ ✨", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ThemeColors.PureWhite)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Banner Quote xếp cố định ngay bên dưới nút
                    UpdateDreamQuoteBanner(windowSize.widthSizeClass)
                }
            }
        }
    }

    // Delete Confirm Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Xác nhận xóa?", fontWeight = FontWeight.Bold, color = ThemeColors.Error) },
            text = { Text("Ước mơ này sẽ bị xóa khỏi hành trình của bạn.", color = ThemeColors.TextItemTitle) },
            confirmButton = {
                TextButton(
                    onClick = {
                        currentTaskObj?.let { taskToDelete ->
                            taskViewModel.deleteTask(taskToDelete)
                        }
                        showDeleteConfirm = false
                        navController.popBackStack()
                    }
                ) { Text("Xóa", color = ThemeColors.Error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Hủy", color = ThemeColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
fun UpdateDreamQuoteBanner(widthClass: WindowWidthSizeClass) {
    val bannerHeight = if (widthClass == WindowWidthSizeClass.Compact) 75.dp else 95.dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(painter = painterResource(id = R.drawable.banner), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(ThemeColors.BlackAlpha15))
        Text("Ước mơ không chỉ để mơ, mà để biến nó thành thực ✨", color = ThemeColors.PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.align(Alignment.Center).padding(horizontal = 20.dp), textAlign = TextAlign.Center)
    }
}

// =========================================================================
// TIỀN TỐ HÓA UPDATE TASK COMPONENTS ĐỘC LẬP
// =========================================================================

@Composable
fun UpdateTaskInputWithIcon(label: String, value: String, onValueChange: (String) -> Unit, icon: ImageVector, gradient: List<Color>, isLarge: Boolean = false) {
    Column(modifier = Modifier.padding(vertical = 10.dp)) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().then(if (isLarge) Modifier.height(105.dp) else Modifier.height(56.dp)),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = {
                Box(modifier = Modifier.padding(start = 12.dp, end = 4.dp).size(36.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(gradient)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = ThemeColors.PureWhite, modifier = Modifier.size(18.dp))
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ThemeColors.PureWhite,
                unfocusedContainerColor = ThemeColors.PureWhite,
                focusedBorderColor = ThemeColors.DeepPurple,
                unfocusedBorderColor = ThemeColors.DeepPurple.copy(alpha = 0.2f),
                focusedTextColor = ThemeColors.TextItemTitle,
                unfocusedTextColor = ThemeColors.TextItemTitle
            ),
            maxLines = if (isLarge) 3 else 1
        )
    }
}

@Composable
fun UpdateTaskActionItem(label: String, value: String, icon: ImageVector, gradient: List<Color>, onClick: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 10.dp)) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle, modifier = Modifier.padding(bottom = 8.dp))
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            color = ThemeColors.PureWhite,
            border = BorderStroke(1.dp, ThemeColors.DeepPurple.copy(alpha = 0.2f))
        ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(gradient)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = ThemeColors.PureWhite, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = if (value.isEmpty()) "Chọn ngày giờ" else value,
                    modifier = Modifier.padding(start = 12.dp).weight(1f),
                    fontSize = 14.sp,
                    color = ThemeColors.TextItemTitle
                )
                Icon(Icons.Rounded.ChevronRight, null, tint = ThemeColors.SoftPurple)
            }
        }
    }
}

@Composable
fun UpdateTaskLinkCardItem(text: String, value: String, icon: ImageVector, gradient: List<Color>, modifier: Modifier, onOpen: () -> Unit, onEdit: () -> Unit) {
    val mainColor = gradient.first()
    Surface(
        modifier = modifier.height(105.dp),
        shape = RoundedCornerShape(20.dp),
        color = ThemeColors.PureWhite,
        border = BorderStroke(1.dp, ThemeColors.DeepPurple.copy(alpha = 0.1f))
    ) {
        Column {
            Row(modifier = Modifier.weight(1f).fillMaxWidth().clickable { onOpen() }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(gradient)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = ThemeColors.PureWhite, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.padding(start = 10.dp)) {
                    Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextItemTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (value.isNotBlank()) "Mở link" else "Trống", fontSize = 11.sp, color = mainColor, fontWeight = FontWeight.Bold)
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(36.dp).background(mainColor.copy(0.1f)).clickable { onEdit() }, contentAlignment = Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(14.dp), tint = mainColor)
                    Text(" Sửa", fontSize = 11.sp, color = mainColor, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun smartOpenLink(context: android.content.Context, input: String) {
    try {
        if (input.isBlank()) return

        val safeInput = input.trim()

        val uri = try {
            when {

                // web link chuẩn
                safeInput.startsWith("http://") ||
                        safeInput.startsWith("https://") ->
                    Uri.parse(safeInput)

                // geo link
                safeInput.startsWith("geo:") ->
                    Uri.parse(safeInput)

                // địa chỉ text → maps search
                safeInput.contains(",") ->
                    Uri.parse("geo:0,0?q=${Uri.encode(safeInput)}")

                // fallback → google search
                else ->
                    Uri.parse("https://www.google.com/search?q=${Uri.encode(safeInput)}")
            }
        } catch (e: Exception) {
            null
        }

        if (uri == null) {
            Toast.makeText(context, "Link không hợp lệ", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(Intent.ACTION_VIEW, uri)

        // ⚠️ QUAN TRỌNG: check trước khi mở
        val pm = context.packageManager
        if (intent.resolveActivity(pm) != null) {
            context.startActivity(intent)
        } else {
            Toast.makeText(context, "Không có ứng dụng để mở link này", Toast.LENGTH_SHORT).show()
        }

    } catch (e: Exception) {
        // 🔥 CHẶN TOÀN BỘ CRASH
        Toast.makeText(context, "Link lỗi hoặc không hỗ trợ", Toast.LENGTH_SHORT).show()
        e.printStackTrace()
    }
}