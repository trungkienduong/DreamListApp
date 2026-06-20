package com.example.dream_list.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.R
import com.example.dream_list.ui.component.SquaredBottomNav
import com.example.dream_list.ui.component.ThemeColors
import com.example.dream_list.utils.NotificationScheduler
import com.example.dream_list.viewmodel.TaskViewModel

@Composable
fun Settings(
    navController: NavHostController
) {
    val context = LocalContext.current

    val windowSize = LocalWindowSizeClass.current
    val widthClass = windowSize.widthSizeClass
    val horizontalPadding = if (widthClass == WindowWidthSizeClass.Compact) 20.dp else 45.dp

    // FIX 1: Đọc trạng thái đã lưu thực tế từ máy lên thay vì gán bừa = true
    var notificationEnabled by remember {
        mutableStateOf(NotificationScheduler.getNotificationSetting(context))
    }

    val taskViewModel: TaskViewModel = viewModel()
    val tasks by taskViewModel.tasks.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationEnabled = true
            NotificationScheduler.setNotificationSetting(context, true)
            Toast.makeText(context, "Đã bật thông báo nhắc nhở 🔔", Toast.LENGTH_SHORT).show()
            if (tasks.isNotEmpty()) {
                NotificationScheduler.scheduleTaskReminders(context, tasks)
            }
        } else {
            notificationEnabled = false
            NotificationScheduler.setNotificationSetting(context, false)
            Toast.makeText(context, "Quyền thông báo bị từ chối ❌", Toast.LENGTH_SHORT).show()
        }
    }

    fun updateNotificationState(enabled: Boolean) {
        // Luôn luôn lưu trạng thái mới vào SharedPreferences trước
        NotificationScheduler.setNotificationSetting(context, enabled)

        if (enabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
            notificationEnabled = true
            Toast.makeText(context, "Đã bật thông báo nhắc nhở 🔔", Toast.LENGTH_SHORT).show()
            if (tasks.isNotEmpty()) {
                NotificationScheduler.scheduleTaskReminders(context, tasks)
            }
        } else {
            notificationEnabled = false
            Toast.makeText(context, "Đã tắt thông báo nhắc nhở 🔕", Toast.LENGTH_SHORT).show()
            NotificationScheduler.cancelAllTaskReminders(context)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.45f)) {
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
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = horizontalPadding, vertical = 30.dp)) {
                Text(
                    "Cài đặt ✨",
                    style = TextStyle(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ThemeColors.TextTitle,
                        shadow = Shadow(color = ThemeColors.BlackAlpha15, blurRadius = 8f)
                    )
                )
                Text("Quản lý ứng dụng và trải nghiệm", fontSize = 15.sp, color = ThemeColors.TextSecondary, fontWeight = FontWeight.Bold)
            }

            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                SettingLabel("Cấu hình công việc", horizontalPadding)

                UserCardStatic(hPadding = horizontalPadding)

                // FIX 2: onSwitchChange đồng bộ gọi chung một hàm đảo trạng thái an toàn với onClick
                SettingItemCard(
                    title = "Thông báo nhắc nhở",
                    icon = Icons.Default.Notifications,
                    showSwitch = true,
                    switchState = notificationEnabled,
                    onSwitchChange = { updateNotificationState(it) },
                    hPadding = horizontalPadding,
                    onClick = { updateNotificationState(!notificationEnabled) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                SettingLabel("Thông tin thêm", horizontalPadding)

                SettingItemCard("Điều khoản sử dụng", Icons.Default.Description, hPadding = horizontalPadding, onClick = { navController.navigate("TermsOfService") })
                SettingItemCard("Giới thiệu ứng dụng", Icons.Default.Info, hPadding = horizontalPadding, onClick = { navController.navigate("AboutApp") })

                Spacer(modifier = Modifier.height(100.dp))
            }

            Column(modifier = Modifier.background(ThemeColors.Transparent)) {
                SettingsBanner(widthClass)
                SquaredBottomNav(navController = navController)
            }
        }
    }
}

@Composable
fun SettingLabel(text: String, hPadding: androidx.compose.ui.unit.Dp) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = ThemeColors.TextTitle,
        modifier = Modifier.padding(start = hPadding + 4.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun UserCardStatic(
    hPadding: androidx.compose.ui.unit.Dp
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = hPadding, vertical = 8.dp),
        shape = RoundedCornerShape(26.dp),
        color = ThemeColors.PureWhite,
        shadowElevation = 2.dp
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(58.dp).clip(CircleShape).background(ThemeColors.HomeBackground)
            )
            Column(modifier = Modifier.padding(start = 18.dp).weight(1f)) {
                Text(
                    text = "Không gian cá nhân ✨",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ThemeColors.TextTitle
                )
                Text(
                    text = "Dữ liệu được lưu trữ an toàn trên thiết bị",
                    fontSize = 13.sp,
                    color = ThemeColors.TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun SettingItemCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    showSwitch: Boolean = false,
    switchState: Boolean = false,
    onSwitchChange: (Boolean) -> Unit = {},
    isRed: Boolean = false,
    hPadding: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPadding, vertical = 6.dp)
            .clickable { onClick() }, // Vùng bấm bao gồm cả thẻ
        shape = RoundedCornerShape(20.dp),
        color = ThemeColors.PureWhite,
        shadowElevation = 1.dp
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isRed) ThemeColors.Error else ThemeColors.DeepPurple, modifier = Modifier.size(22.dp))
            Text(
                text = title,
                modifier = Modifier.weight(1f).padding(start = 16.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isRed) ThemeColors.Error else ThemeColors.TextItemTitle
            )
            if (showSwitch) {
                Switch(
                    checked = switchState,
                    onCheckedChange = null, // FIX 3: Gán null để Switch không tự bắt click riêng lẻ gây lỗi đúp sự kiện
                    colors = SwitchDefaults.colors(checkedTrackColor = ThemeColors.DeepPurple)
                )
            }
        }
    }
}

@Composable
fun SettingsBanner(widthClass: WindowWidthSizeClass) {
    val hPadding = if (widthClass == WindowWidthSizeClass.Compact) 20.dp else 45.dp
    val bannerHeight = if (widthClass == WindowWidthSizeClass.Compact) 85.dp else 110.dp

    Box(modifier = Modifier.fillMaxWidth().height(bannerHeight).padding(horizontal = hPadding, vertical = 6.dp).clip(RoundedCornerShape(24.dp))) {
        Image(painter = painterResource(id = R.drawable.banner), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())

        Box(modifier = Modifier.fillMaxSize().background(
            Brush.horizontalGradient(
                colors = listOf(ThemeColors.PureBlack.copy(alpha = 0.3f), ThemeColors.Transparent)
            )
        ))

        Text("Kỷ luật là sức mạnh ✨", color = ThemeColors.PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(start = 24.dp).align(Alignment.CenterStart))
    }
}