package com.example.dream_list.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.ui.component.ThemeColors

@Composable
fun TermsOfService(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        // Tạo hiệu ứng lớp nền loang đồng bộ với màn Cài đặt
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
            // Header bar với nút back phong cách cao cấp đồng bộ
            Row(
                modifier = Modifier.statusBarsPadding().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(42.dp)
                        .background(ThemeColors.PureWhite.copy(alpha = 0.9f), CircleShape)
                        .shadow(3.dp, CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBackIosNew, null, tint = ThemeColors.TextTitle, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text("Điều khoản sử dụng", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle)
            }

            // Content Surface
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(24.dp),
                color = ThemeColors.PureWhite,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
                    TermSection("1. Quy định chung", "Bằng việc sử dụng ứng dụng Dream List, bạn đồng ý với các điều khoản và điều kiện sử dụng được nêu tại đây.")
                    TermSection("2. Quyền riêng tư", "Chúng tôi cam kết bảo mật thông tin cá nhân và dữ liệu ước mơ của bạn. Dữ liệu chỉ được lưu trữ nhằm phục vụ mục đích quản lý cá nhân.")
                    TermSection("3. Trách nhiệm người dùng", "Người dùng chịu trách nhiệm bảo mật tài khoản và mật khẩu của mình. Không sử dụng ứng dụng cho các mục đích vi phạm pháp luật.")
                    TermSection("4. Thay đổi điều khoản", "Chúng tôi có quyền cập nhật các điều khoản này bất cứ lúc nào để phù hợp với sự phát triển của ứng dụng.")

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Cập nhật lần cuối: 29/04/2026", fontSize = 12.sp, color = ThemeColors.TextGray)
                }
            }
        }
    }
}

@Composable
fun TermSection(title: String, content: String) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(title, fontWeight = FontWeight.Bold, color = ThemeColors.TextTitle, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(content, fontSize = 14.sp, color = ThemeColors.TextDarkGray, lineHeight = 22.sp)
    }
}