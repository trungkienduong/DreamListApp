package com.example.dream_list.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import com.example.dream_list.R
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.ui.component.NavigationRoutes
import com.example.dream_list.ui.component.ThemeColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavHostController
) {
    val windowWidthSize = LocalWindowSizeClass.current.widthSizeClass

    // 🌟 TỰ ĐỘNG CHUYỂN MÀN HÌNH SAU 1.5 GIÂY (1500ms)
    LaunchedEffect(key1 = true) {
        delay(1500) // Bạn có thể sửa thành 2000 nếu muốn giữ lại 2 giây nhe
        navController.navigate(NavigationRoutes.Home) {
            // Xóa sạch lịch sử màn hình Splash khỏi Stack để khi Back ở Home sẽ thoát App luôn
            popUpTo(NavigationRoutes.Splash) { inclusive = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.b_g),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.15f))

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(if (windowWidthSize == WindowWidthSizeClass.Expanded) 300.dp else 260.dp)
            )

            Text(
                text = "dream list",
                fontSize = 56.sp,
                color = ThemeColors.TextTitle,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.offset(y = (-10).dp)
            )

            Text(
                text = "Biến ước mơ của bạn\nhành những kế hoạch mỗi ngày ✨",
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                color = ThemeColors.TextSecondary.copy(alpha = 0.8f),
                lineHeight = 24.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.weight(0.12f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                FancyFeatureItem(
                    icon = Icons.Rounded.PlaylistAddCheck,
                    label = "Lập kế hoạch\ndễ dàng",
                    mainColor = ThemeColors.FeaturePlan
                )

                FancyFeatureItem(
                    icon = Icons.Rounded.Star,
                    label = "Theo dõi tiến độ\nmỗi ngày",
                    mainColor = ThemeColors.FeatureProgress
                )

                FancyFeatureItem(
                    icon = Icons.Rounded.WbCloudy,
                    label = "Biến ước mơ\nthành hiện thực",
                    mainColor = ThemeColors.FeatureDream
                )
            }

            // Đã căn chỉnh lại khoảng trống cân đối sau khi gỡ nút bấm
            Spacer(modifier = Modifier.weight(0.2f))
        }
    }
}

@Composable
private fun FancyFeatureItem(icon: ImageVector, label: String, mainColor: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(110.dp)
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = mainColor,
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            color = ThemeColors.TextTitle,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            lineHeight = 18.sp
        )
    }
}