package com.example.dream_list.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.ui.component.ThemeColors
import com.example.dream_list.viewmodel.ExploreViewModel

@Composable
fun CategoryArticles(
    navController: NavHostController,
    category: String,
    viewModel: ExploreViewModel = viewModel()
) {
    LaunchedEffect(category) {
        viewModel.fetchContentsByCategory(category)
    }

    val filteredArticles by viewModel.categoryList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val firstItem = remember(filteredArticles) { filteredArticles.firstOrNull() }
    val displayTitle = firstItem?.content_type ?: category

    // 🛠️ ĐÃ SỬA: Ép màu an toàn tuyệt đối từ DB cho Header (Dùng hàm mở rộng giống Explore)
    val startColor = firstItem?.gradient_start.toComposeColor(fallbackColor = Color(0xFF8E24AA))
    val endColor = firstItem?.gradient_end.toComposeColor(fallbackColor = Color(0xFFFF4081))
    val dynamicGradient = listOf(startColor, endColor)

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        // --- 1. PHẦN HEADER & ẢNH NỀN MỜ DẦN ---
        Box(modifier = Modifier.fillMaxWidth().height(240.dp)) {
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

            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(12.dp, CircleShape, spotColor = startColor)
                        .background(Brush.linearGradient(dynamicGradient), CircleShape)
                        .border(2.dp, ThemeColors.PureWhite.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // 🛠️ ĐÃ SỬA: Hiển thị Emoji động siêu to ở Header vòng tròn lớn
                    Text(
                        text = if (!firstItem?.icon_name.isNullOrBlank()) firstItem!!.icon_name!! else "✨",
                        fontSize = 28.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = displayTitle,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = ThemeColors.TextTitle
                )
            }
        }

        // --- 2. DANH SÁCH BÀI VIẾT ĐỘNG (CRUD 100%) ---
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 240.dp, bottom = 30.dp)
        ) {
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = startColor)
                    }
                }
            } else if (filteredArticles.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Chưa có bài viết nào cho chủ đề này.",
                            color = ThemeColors.TextSecondary.copy(alpha = 0.6f),
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                items(filteredArticles) { item ->
                    // 🛠️ ĐÃ SỬA: Ép màu an toàn tuyệt đối cho từng dòng Item bài viết
                    val itemStartColor = item.gradient_start.toComposeColor(fallbackColor = Color(0xFF3949AB))
                    val itemEndColor = item.gradient_end.toComposeColor(fallbackColor = Color(0xFF00BCD4))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                            .shadow(4.dp, RoundedCornerShape(24.dp), spotColor = ThemeColors.PureBlack.copy(alpha = 0.05f))
                            .clickable { navController.navigate("ArticleDetail/${item.content_id}") },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = ThemeColors.PureWhite)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(itemStartColor, itemEndColor))),
                                contentAlignment = Alignment.Center
                            ) {
                                // 🛠️ ĐÃ SỬA: Hiển thị Emoji động từ Database cho ô vuông đại diện dòng bài viết
                                Text(
                                    text = if (!item.icon_name.isNullOrBlank()) item.icon_name else "✨",
                                    fontSize = 22.sp
                                )
                            }

                            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                                Text(
                                    text = "${item.content_type_label ?: "✨"} ${item.content_type.uppercase()}",
                                    color = ThemeColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ThemeColors.TextItemTitle,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 3. NÚT QUAY LẠI (STYLE TRONG SUỐT CAO CẤP) ---
        Box(modifier = Modifier.statusBarsPadding().padding(16.dp)) {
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
    }
}