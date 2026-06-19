package com.example.dream_list.ui.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.data.model.Task
import com.example.dream_list.repository.TaskRepository
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.ui.component.SquaredBottomNav
import com.example.dream_list.ui.component.ThemeColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTask(
    navController: NavHostController
) {
    val windowSize = LocalWindowSizeClass.current
    val hPadding = if (windowSize.widthSizeClass == WindowWidthSizeClass.Compact) 20.dp else 45.dp
    val coroutineScope = rememberCoroutineScope()

    // Khởi tạo Room Database và Repository
    val context = LocalContext.current
    val database = remember { com.example.dream_list.data.local.AppDatabase.getDatabase(context) }
    val taskDao = remember { database.taskDao() }
    val repository = remember { TaskRepository(taskDao) }

    // --- STATE DỮ LIỆU ---
    var dreamTitle by remember { mutableStateOf("") }
    var dreamDesc by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf("") }
    var dueDateForServer by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var documentLink by remember { mutableStateOf("") }

    // Tự động lấy thời gian hiện tại làm mặc định khi mở màn hình
    LaunchedEffect(Unit) {
        val current = Calendar.getInstance().time
        selectedDateTime = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()).format(current)
        dueDateForServer = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(current)
    }

    // --- UI STATE ---
    var showLinkDialog by remember { mutableStateOf(false) }
    var linkInput by remember { mutableStateOf("") }
    var currentLinkTarget by remember { mutableStateOf("") }
    var showValidationDialog by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf("") }

    // --- DATE/TIME PICKER ---
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false; showTimePicker = true }) {
                    Text("Tiếp theo", color = ThemeColors.DeepPurple, fontWeight = FontWeight.Bold)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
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
                }) {
                    Text("Xong", color = ThemeColors.DeepPurple, fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Text("Chọn giờ hoàn thành", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle)
            },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }

    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Thêm $currentLinkTarget", color = ThemeColors.TextTitle, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = linkInput,
                    onValueChange = { linkInput = it },
                    placeholder = { Text("Dán liên kết URL (ví dụ: link bài báo, tin tức...)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeColors.Primary,
                        unfocusedBorderColor = ThemeColors.LightGray
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (currentLinkTarget == "Vị trí") location = linkInput else documentLink = linkInput
                        showLinkDialog = false
                        linkInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(ThemeColors.DeepPurple)
                ) {
                    Text("Lưu", color = ThemeColors.PureWhite)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {
        // Background Header mờ ảo theo chuẩn màn Home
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
            // Header Section
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = hPadding, vertical = 20.dp)) {
                Text("Thêm ước mơ ✨", fontSize = 32.sp, fontWeight = FontWeight.Black, color = ThemeColors.TextTitle)
                Text("Hãy viết nên câu chuyện của riêng bạn.", fontSize = 15.sp, color = ThemeColors.TextSecondary)
            }

            // Body Content (Cuộn nhập liệu)
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = hPadding)) {

                UpdateInputWithIcon(
                    label = "Tên ước mơ *",
                    value = dreamTitle,
                    onValueChange = { dreamTitle = it },
                    placeholder = "Hãy nhập ước mơ của bạn vào đây...",
                    icon = Icons.Rounded.AutoAwesome,
                    gradient = listOf(ThemeColors.DeepPurple, ThemeColors.SoftPurple)
                )

                UpdateInputWithIcon(
                    label = "Mô tả chi tiết",
                    value = dreamDesc,
                    onValueChange = { dreamDesc = it },
                    placeholder = "Viết thêm vài dòng tâm sự hay kế hoạch để biến ước mơ thành hiện thực nhé...",
                    icon = Icons.Rounded.Description,
                    isLarge = true,
                    gradient = listOf(ThemeColors.SoftPurple, ThemeColors.PurpleCardTag)
                )

                ProfessionalActionItem(
                    label = "Thời điểm hoàn thành *",
                    value = selectedDateTime,
                    icon = Icons.Rounded.CalendarMonth,
                    gradient = listOf(ThemeColors.StatusCompleted, ThemeColors.FeatureDream),
                    onClick = { showDatePicker = true }
                )

                Text(
                    "Tiện ích kèm theo",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ThemeColors.TextTitle,
                    modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    UpdateLinkCardItem(
                        text = "Vị trí",
                        value = location,
                        icon = Icons.Rounded.LocationOn,
                        gradient = listOf(ThemeColors.StatusInProgress, ThemeColors.FeatureDream),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            currentLinkTarget = "Vị trí"
                            linkInput = location
                            showLinkDialog = true
                        }
                    )
                    UpdateLinkCardItem(
                        text = "Tài liệu",
                        value = documentLink,
                        icon = Icons.Rounded.Language,
                        gradient = listOf(ThemeColors.FeaturePlan, ThemeColors.PurpleCardTag),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            currentLinkTarget = "Tài liệu"
                            linkInput = documentLink
                            showLinkDialog = true
                        }
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }

            // Chân trang (Nút Lưu, Banner, và Thanh điểu hướng Footer)
            Column(modifier = Modifier.background(ThemeColors.Transparent)) {
                Button(
                    onClick = {
                        if (dreamTitle.isBlank() || dueDateForServer.isBlank()) {
                            validationMessage = "Vui lòng nhập tên và thời gian hoàn thành!"
                            showValidationDialog = true
                        } else {
                            coroutineScope.launch {
                                try {
                                    // Đã loại bỏ hoàn toàn thuộc tính account_id thừa
                                    val task = Task(
                                        title = dreamTitle,
                                        description = dreamDesc,
                                        status = "diary",
                                        dueDate = dueDateForServer,
                                        documentLink = documentLink,
                                        location = location
                                    )
                                    repository.insert(task)
                                    navController.previousBackStackEntry?.savedStateHandle?.set("diaryAdded", true)
                                    navController.popBackStack()
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = hPadding, vertical = 10.dp).fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeColors.DeepPurple)
                ) {
                    Text("Lưu ước mơ ngay ✨", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ThemeColors.PureWhite)
                }

                DreamQuoteBannerFixed(windowSize.widthSizeClass, hPadding)

                // Đã loại bỏ accountId ở hàm gọi Footer
                SquaredBottomNav(navController = navController)
            }
        }
    }

    if (showValidationDialog) {
        AlertDialog(
            onDismissRequest = { showValidationDialog = false },
            title = { Text("Thông báo", fontWeight = FontWeight.Bold, color = ThemeColors.Error) },
            text = { Text(validationMessage, color = ThemeColors.TextItemTitle) },
            confirmButton = {
                TextButton(onClick = { showValidationDialog = false }) {
                    Text("Đóng", color = ThemeColors.DeepPurple)
                }
            }
        )
    }
}

@Composable
fun DreamQuoteBannerFixed(widthClass: WindowWidthSizeClass, hPadding: androidx.compose.ui.unit.Dp) {
    val bannerHeight = if (widthClass == WindowWidthSizeClass.Compact) 85.dp else 110.dp
    Box(modifier = Modifier.fillMaxWidth().height(bannerHeight).padding(horizontal = hPadding, vertical = 6.dp).clip(RoundedCornerShape(22.dp))) {
        Image(painter = painterResource(id = R.drawable.banner), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(ThemeColors.BlackAlpha15))
        Text("Ước mơ không chỉ để mơ, mà để biến nó thành thực ✨", color = ThemeColors.PureWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp), textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateInputWithIcon(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    gradient: List<Color>,
    isLarge: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle, modifier = Modifier.padding(bottom = 6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(text = placeholder, color = ThemeColors.TextGray.copy(alpha = 0.6f), fontSize = 14.sp)
            },
            leadingIcon = {
                Box(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp).size(36.dp)
                        .background(Brush.linearGradient(gradient), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = ThemeColors.PureWhite, modifier = Modifier.size(18.dp))
                }
            },
            modifier = Modifier.fillMaxWidth().height(if (isLarge) 105.dp else 56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ThemeColors.DeepPurple,
                unfocusedBorderColor = ThemeColors.DeepPurple.copy(alpha = 0.2f),
                focusedContainerColor = ThemeColors.PureWhite,
                unfocusedContainerColor = ThemeColors.PureWhite,
                focusedTextColor = ThemeColors.TextItemTitle,
                unfocusedTextColor = ThemeColors.TextItemTitle
            ),
            maxLines = if (isLarge) 3 else 1
        )
    }
}

@Composable
fun ProfessionalActionItem(
    label: String,
    value: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle, modifier = Modifier.padding(bottom = 6.dp))
        Card(
            modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).clickable { onClick() },
            colors = CardDefaults.cardColors(containerColor = ThemeColors.PureWhite),
            border = BorderStroke(1.dp, ThemeColors.DeepPurple.copy(alpha = 0.2f))
        ) {
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(36.dp).background(Brush.linearGradient(gradient), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = ThemeColors.PureWhite, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = if (value.isBlank()) "Bấm để chọn thời gian..." else value, fontSize = 14.sp, color = if (value.isBlank()) ThemeColors.TextGray.copy(alpha = 0.6f) else ThemeColors.TextItemTitle)
            }
        }
    }
}

@Composable
fun UpdateLinkCardItem(
    text: String,
    value: String,
    icon: ImageVector,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(85.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = ThemeColors.PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(Brush.linearGradient(gradient), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = ThemeColors.PureWhite, modifier = Modifier.size(22.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (value.isBlank()) "Bấm để thêm..." else value,
                    fontSize = 12.sp,
                    color = if (value.isBlank()) ThemeColors.TextGray.copy(alpha = 0.6f) else ThemeColors.TextSecondary.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}