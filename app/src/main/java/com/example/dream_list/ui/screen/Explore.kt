package com.example.dream_list.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.data.model.ExploreContent
import com.example.dream_list.ui.component.LocalWindowSizeClass
import com.example.dream_list.ui.component.SquaredBottomNav
import com.example.dream_list.ui.component.ThemeColors
import com.example.dream_list.viewmodel.ExploreViewModel

/**
 * Hàm chuyển đổi màu an toàn tuyệt đối từ DB.
 * Nếu chuỗi màu null, rỗng, hoặc viết sai định dạng, hàm sẽ tự trả về màu mặc định cao cấp.
 */
fun String?.toComposeColor(fallbackColor: Color): Color {
    if (this.isNullOrBlank()) return fallbackColor
    return try {
        Color(android.graphics.Color.parseColor(this.trim()))
    } catch (e: Exception) {
        fallbackColor
    }
}

@Composable
fun Explore(
    navController: NavHostController,
    viewModel: ExploreViewModel = viewModel()
) {
    val windowSize = LocalWindowSizeClass.current
    val widthClass = windowSize.widthSizeClass
    val exploreList by viewModel.exploreList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val groupedContents = remember(exploreList) {
        exploreList.groupBy { it.content_type }
    }

    val horizontalPadding = if (widthClass == WindowWidthSizeClass.Compact) 24.dp else 45.dp
    val headerSize = if (widthClass == WindowWidthSizeClass.Compact) 32.sp else 42.sp

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.bg_h),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.6f)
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
            Column(modifier = Modifier.statusBarsPadding().padding(start = horizontalPadding, top = 20.dp, bottom = 10.dp)) {
                Text(text = "Khám phá ✨", fontSize = headerSize, fontWeight = FontWeight.ExtraBold, color = ThemeColors.TextTitle)
                Text(text = "Cảm hứng mỗi ngày cho bạn.", fontSize = 15.sp, color = ThemeColors.TextSecondary)
            }

            ExploreSectionHeader("Chủ đề nổi bật", textColor = ThemeColors.TextTitle, hPadding = horizontalPadding)

            FeaturedTopicsHomeStyle(exploreList, widthClass, horizontalPadding, navController)

            Spacer(modifier = Modifier.height(20.dp))

            ExploreSectionHeader("Dành cho bạn", textColor = ThemeColors.TextTitle, hPadding = horizontalPadding)

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 8.dp)
            ) {
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ThemeColors.DeepPurple, modifier = Modifier.padding(top = 20.dp))
                    }
                } else {
                    groupedContents.forEach { (type, items) ->
                        val firstItem = items.firstOrNull()
                        val sectionHeader = "${firstItem?.icon_name ?: "✨"} $type dành cho bạn"

                        Text(
                            text = sectionHeader,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ThemeColors.TextSecondary,
                            modifier = Modifier.padding(start = horizontalPadding, top = 20.dp, bottom = 8.dp)
                        )

                        // Sử dụng .take(3) để ép hệ thống CHỈ HIỂN THỊ TỐI ĐA 3 BÀI VIẾT, lướt siêu mượt!
                        items.take(3).forEach { item ->
                            ExploreItemCard(item = item) {
                                navController.navigate("ArticleDetail/${item.content_id}")
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.background(ThemeColors.Transparent)) {
                ModernThinBanner(widthClass)
                SquaredBottomNav(navController = navController)
            }
        }
    }
}

@Composable
fun FeaturedTopicsHomeStyle(
    exploreList: List<ExploreContent>,
    widthClass: WindowWidthSizeClass,
    hPadding: Dp,
    navController: NavHostController
) {
    val cardWidth = if (widthClass == WindowWidthSizeClass.Compact) 160.dp else 210.dp

    val topics = remember(exploreList) {
        exploreList.distinctBy { it.content_type }.take(5)
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = hPadding),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(topics) { topic ->
            // Tích hợp logic kiểm tra màu lỗi/null cho Header danh mục
            val startColor = topic.gradient_start.toComposeColor(fallbackColor = Color(0xFF8E24AA))
            val endColor = topic.gradient_end.toComposeColor(fallbackColor = Color(0xFFFF4081))
            val gradient = listOf(startColor, endColor)

            Box(
                modifier = Modifier
                    .width(cardWidth).height(85.dp).clip(RoundedCornerShape(24.dp))
                    .background(ThemeColors.BlackAlpha40)
                    .border(1.5.dp, ThemeColors.WhiteAlpha20, RoundedCornerShape(24.dp))
                    .clickable { navController.navigate("CategoryArticles/${topic.content_type}") }
            ) {
                Row(modifier = Modifier.fillMaxSize().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(gradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (!topic.icon_name.isNullOrBlank()) topic.icon_name else "✨",
                            fontSize = 20.sp
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(text = topic.content_type, color = ThemeColors.PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)

                        Text(
                            text = topic.content_type_label ?: "",
                            color = ThemeColors.WhiteAlpha80,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExploreItemCard(item: ExploreContent, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ThemeColors.PureWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Tích hợp logic kiểm tra màu lỗi/null cho từng thẻ bài viết
            val startColor = item.gradient_start.toComposeColor(fallbackColor = Color(0xFF3949AB))
            val endColor = item.gradient_end.toComposeColor(fallbackColor = Color(0xFF00BCD4))
            val gradient = listOf(startColor, endColor)

            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (!item.icon_name.isNullOrBlank()) item.icon_name else "✨",
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.title, color = ThemeColors.TextItemTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)

                Text(
                    text = item.short_description ?: "Xem chi tiết...",
                    color = ThemeColors.TextGray,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ExploreSectionHeader(title: String, textColor: Color, hPadding: Dp) {
    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = textColor,
        modifier = Modifier.padding(start = hPadding, end = hPadding, top = 16.dp, bottom = 8.dp))
}

@Composable
fun ModernThinBanner(widthClass: WindowWidthSizeClass) {
    val hPadding = if (widthClass == WindowWidthSizeClass.Compact) 20.dp else 45.dp
    val bannerHeight = if (widthClass == WindowWidthSizeClass.Compact) 85.dp else 110.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .padding(horizontal = hPadding, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(painter = painterResource(id = R.drawable.banner), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())

        Box(modifier = Modifier.fillMaxSize().background(
            Brush.horizontalGradient(
                colors = listOf(ThemeColors.PureBlack.copy(alpha = 0.3f), ThemeColors.Transparent)
            )
        ))

        Text(
            text = "Kiến thức là sức mạnh ✨",
            color = ThemeColors.PureWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(start = 24.dp).align(Alignment.CenterStart)
        )
    }
}