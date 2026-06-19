package com.example.dream_list.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun SquaredBottomNav(
    navController: NavHostController,
) {
    val windowSize = LocalWindowSizeClass.current
    val widthClass = windowSize.widthSizeClass

    // --- LOGIC NHẬN DIỆN TRANG HIỆN TẠI ---
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    // --------------------------------------

    val barHeight = when (widthClass) {
        WindowWidthSizeClass.Expanded -> 85.dp
        else -> 75.dp
    }

    Box(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        contentAlignment = Alignment.BottomCenter
    ) {
        NavigationBar(
            containerColor = ThemeColors.PureWhite,
            modifier = Modifier
                .height(barHeight)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            tonalElevation = 15.dp
        ) {
            // MỖI TAB MỘT MÀU RIÊNG BIỆT: Đã map sạch sẽ vào ThemeColors, không dùng biến cũ bị loạn màu
            val items = listOf(
                Triple(
                    "Trang chủ",
                    Icons.Default.Home,
                    ThemeColors.NavHome to "Home"
                ),

                Triple(
                    "Lịch",
                    Icons.Default.CalendarMonth,
                    ThemeColors.NavCalendar to "Calendar"
                ),

                Triple(
                    "",
                    Icons.Default.Add,
                    ThemeColors.Transparent to "AddTask"
                ),

                Triple(
                    "Khám phá",
                    Icons.Default.Explore,
                    ThemeColors.NavExplore to "Explore"
                ),

                Triple(
                    "Cài đặt",
                    Icons.Default.Settings,
                    ThemeColors.NavSettings to "Settings"
                )
            )

            items.forEachIndexed { i, item ->
                if (i == 2) {
                    Spacer(Modifier.width(if (widthClass == WindowWidthSizeClass.Expanded) 100.dp else 60.dp))
                } else {
                    val targetRoute = item.third.second
                    val isSelected =
                        currentRoute?.startsWith(
                            targetRoute.substringBefore("/")
                        ) == true
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != targetRoute) {
                                navController.navigate(targetRoute) {

                                    popUpTo(navController.graph.startDestinationId) {
                                        inclusive = false
                                    }

                                    launchSingleTop = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.second,
                                contentDescription = item.first,
                                // Tab được chọn sẽ sáng rực đúng màu cá tính của nó, tab không chọn mờ đi 35% tinh tế
                                tint = if (isSelected) item.third.first else item.third.first.copy(alpha = 0.35f),
                                modifier = Modifier.size(if (widthClass == WindowWidthSizeClass.Expanded) 30.dp else 26.dp)
                            )
                        },
                        label = {
                            Text(
                                text = item.first,
                                fontSize = if (widthClass == WindowWidthSizeClass.Expanded) 13.sp else 11.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) item.third.first else item.third.first.copy(alpha = 0.45f)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = ThemeColors.Transparent
                        )
                    )
                }
            }
        }

        // Nút FAB thêm ước mơ lớn ở chính giữa
        FloatingActionButton(
            onClick = {
                if (currentRoute?.startsWith("AddTask") != true) {
                    navController.navigate("AddTask")
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-15).dp)
                .size(if (widthClass == WindowWidthSizeClass.Expanded) 72.dp else 62.dp),
            shape = CircleShape,
            containerColor = ThemeColors.DeepPurple,
            contentColor = ThemeColors.PureWhite,
            elevation = FloatingActionButtonDefaults.elevation(4.dp)
        ) {
            Icon(Icons.Default.Add, null, modifier = Modifier.size(35.dp))
        }
    }
}