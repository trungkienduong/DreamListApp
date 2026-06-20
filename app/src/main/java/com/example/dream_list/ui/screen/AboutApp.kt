package com.example.dream_list.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.ui.component.ThemeColors

@Composable
fun AboutApp(navController: NavHostController) {
    val windowSize = LocalWindowSizeClass.current
    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        // Tạo hiệu ứng lớp nền loang đồng bộ với toàn hệ thống app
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

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {

            // --- 1. NÚT BACK STYLE TRONG SUỐT CAO CẤP ---
            Box(modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(42.dp)
                        .background(ThemeColors.PureWhite.copy(alpha = 0.9f), CircleShape)
                        .shadow(3.dp, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = ThemeColors.TextTitle,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // --- 2. LOGO VÀ PHẦN ĐẦU LAYOUT ---
                Surface(
                    modifier = Modifier
                        .size(100.dp)
                        .shadow(16.dp, CircleShape, spotColor = ThemeColors.TextTitle),
                    shape = CircleShape,
                    color = ThemeColors.PureWhite
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Dream List", fontSize = 28.sp, fontWeight = FontWeight.Black, color = ThemeColors.TextTitle)
                Text(text = "Version 1.0.0", fontSize = 13.sp, color = ThemeColors.TextGray, fontWeight = FontWeight.Medium)

                Spacer(modifier = Modifier.height(28.dp))

                // --- 3. KHỐI NỘI DUNG LIỀN MẠCH THỂ PHẲNG ---
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    color = ThemeColors.PureWhite,
                    shadowElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {

                        Text(
                            text = "Về ứng dụng",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ThemeColors.TextTitle
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Dream List ra đời với sứ mệnh trở thành người bạn đồng hành tin cậy trên hành trình chinh phục mục tiêu của bạn. Không chỉ dừng lại ở việc quản lý công việc và theo dõi deadline, ứng dụng còn đem tới một không gian tràn đầy năng lượng giúp khơi nguồn cảm hứng làm việc mỗi ngày.",
                            textAlign = TextAlign.Justify,
                            lineHeight = 24.sp,
                            color = ThemeColors.TextDarkGray,
                            fontSize = 14.sp
                        )

                        // Sử dụng LightGrayAlpha50 hoặc LightGray mờ nhẹ để chia vạch tinh tế
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 20.dp),
                            color = ThemeColors.LightGray.copy(alpha = 0.3f),
                            thickness = 1.dp
                        )

                        Text(
                            text = "Điểm khác biệt ✨",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = ThemeColors.TextTitle
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val coreValues = listOf(
                            "📅 Nhắc nhở thông minh: Tự động tính toán và cảnh báo deadline linh hoạt.",
                            "✨ Khám phá cảm hứng: Cập nhật bài viết truyền động lực và tư duy tích cực.",
                            "🎧 Âm thanh tập trung: Tích hợp trình phát nhạc, podcast thư giãn khi làm việc.",
                            "🌈 Trải nghiệm tối giản: Giao diện chuẩn Pastel dịu mắt, thao tác mượt mà."
                        )

                        coreValues.forEach { value ->
                            Text(
                                text = value,
                                fontSize = 14.sp,
                                color = ThemeColors.TextDarkGray,
                                lineHeight = 24.sp,
                                modifier = Modifier.padding(vertical = 5.dp),
                                fontWeight = FontWeight.Normal
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 20.dp),
                            color = ThemeColors.LightGray.copy(alpha = 0.3f),
                            thickness = 1.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Phát triển bởi: ",
                                fontSize = 13.sp,
                                color = ThemeColors.TextGray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Dương Trung Kiên ✨",
                                fontWeight = FontWeight.Black,
                                color = ThemeColors.TextTitle,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}