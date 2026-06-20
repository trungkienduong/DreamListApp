package com.example.dream_list.ui.screen

import androidx.annotation.OptIn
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavHostController
import com.example.dream_list.R
import com.example.dream_list.data.network.resolveAudioUrl
import com.example.dream_list.ui.component.ThemeColors
import com.example.dream_list.viewmodel.ExploreViewModel
import kotlinx.coroutines.delay

@Composable
fun ArticleDetail(
    navController: NavHostController,
    contentId: Int,
    viewModel: ExploreViewModel = viewModel()
) {
    val content by viewModel.selectedContent.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(contentId) {
        viewModel.fetchDetail(contentId)
    }

    val data = content
    val hasAudio = !data?.file_path.isNullOrBlank()

    // 🛠️ ĐÃ SỬA: Khởi tạo màu an toàn tuyệt đối từ DB. Tránh hoàn toàn crash lỗi null màu.
    val startColor = data?.gradient_start.toComposeColor(fallbackColor = Color(0xFF8E24AA))
    val endColor = data?.gradient_end.toComposeColor(fallbackColor = Color(0xFFFF4081))
    val dynamicGradient = listOf(startColor, endColor)

    Box(modifier = Modifier.fillMaxSize().background(ThemeColors.HomeBackground)) {

        // --- 1. NỀN ẢNH HEADER MỜ DẦN ---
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

        // --- 2. VÙNG NỘI DUNG CHÍNH ---
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = startColor)
            }
        } else {
            data?.let { item ->
                if (hasAudio) {
                    // --- LAYOUT PODCAST/AUDIO CAO CẤP ---
                    val audioUrl = remember(item) { resolveAudioUrl(item.file_path) }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 90.dp, bottom = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            Text(
                                text = item.title,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ThemeColors.TextTitle,
                                textAlign = TextAlign.Center,
                                lineHeight = 34.sp,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = item.short_description ?: "",
                                fontSize = 14.sp,
                                color = ThemeColors.TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            Spacer(Modifier.height(24.dp))
                        }

                        item {
                            if (audioUrl.isNotEmpty()) {
                                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                                    // Truyền trực tiếp chuỗi tên Emoji vào cụm chơi nhạc
                                    CompactPodcastPlayer(dynamicGradient, startColor, audioUrl, item.icon_name)
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                        }

                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 8.dp)
                                    .shadow(6.dp, RoundedCornerShape(24.dp), spotColor = startColor.copy(alpha = 0.1f)),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = ThemeColors.PureWhite.copy(alpha = 0.9f))
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Chi tiết nội dung",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ThemeColors.TextItemTitle,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = item.text_content ?: "Nội dung đang được cập nhật...",
                                        fontSize = 14.sp,
                                        color = ThemeColors.TextDarkGray,
                                        lineHeight = 24.sp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // --- LAYOUT BÀI VIẾT (ARTICLE) STYLE TẠP CHÍ ---
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 80.dp, bottom = 40.dp)
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp).clip(RoundedCornerShape(10.dp))
                                            .background(Brush.linearGradient(dynamicGradient)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // 🛠 *ĐÃ SỬA*: Hiển thị Emoji động từ DB cho ô vuông nhỏ đầu tiêu đề bài viết
                                        Text(
                                            text = if (!item.icon_name.isNullOrBlank()) item.icon_name else "✨",
                                            fontSize = 18.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))

                                    Text(
                                        text = "${item.content_type_label ?: "✨"} ${item.content_type.uppercase()}",
                                        color = ThemeColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = item.title,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ThemeColors.TextTitle,
                                    lineHeight = 38.sp
                                )
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .shadow(12.dp, RoundedCornerShape(32.dp), spotColor = startColor.copy(alpha = 0.1f)),
                                shape = RoundedCornerShape(32.dp),
                                colors = CardDefaults.cardColors(containerColor = ThemeColors.PureWhite)
                            ) {
                                Column(modifier = Modifier.padding(24.dp)) {
                                    Text(
                                        text = item.text_content ?: "Nội dung đang được cập nhật...",
                                        fontSize = 16.sp,
                                        color = ThemeColors.TextDarkGray,
                                        lineHeight = 28.sp,
                                        textAlign = TextAlign.Justify
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. NÚT BACK STYLE TRONG SUỐT ---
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

@OptIn(UnstableApi::class)
@Composable
fun CompactPodcastPlayer(
    gradientColors: List<Color>,
    mainThemeColor: Color,
    audioUrl: String,
    iconName: String?
) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(audioUrl))
            prepare()
        }
    }

    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosition = exoPlayer.currentPosition
            duration = exoPlayer.duration.coerceAtLeast(0L)
            delay(500)
        }
    }

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) duration = exoPlayer.duration.coerceAtLeast(0L)
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(ThemeColors.PureWhite.copy(alpha = 0.85f))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(130.dp)
                .shadow(16.dp, CircleShape, spotColor = mainThemeColor)
                .border(3.dp, Brush.linearGradient(gradientColors), CircleShape),
            shape = CircleShape,
            color = ThemeColors.PureWhite
        ) {
            Box(contentAlignment = Alignment.Center) {
                // 🛠 *ĐÃ SỬA*: Đổi Icon xoay ở giữa đĩa nhạc Podcast thành Text chứa Emoji siêu to
                Text(
                    text = if (!iconName.isNullOrBlank()) iconName else "✨",
                    fontSize = 46.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Slider(
            value = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
            onValueChange = { exoPlayer.seekTo((it * duration).toLong()) },
            colors = SliderDefaults.colors(
                thumbColor = mainThemeColor,
                activeTrackColor = mainThemeColor,
                inactiveTrackColor = mainThemeColor.copy(alpha = 0.2f)
            )
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(currentPosition), fontSize = 12.sp, color = ThemeColors.TextGray, fontWeight = FontWeight.Medium)
            Text(formatTime(duration), fontSize = 12.sp, color = ThemeColors.TextGray, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            IconButton(onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - 10000).coerceAtLeast(0)) }) {
                Icon(Icons.Default.Replay10, null, Modifier.size(34.dp), tint = mainThemeColor)
            }

            Surface(
                modifier = Modifier
                    .size(68.dp)
                    .clickable { if (isPlaying) exoPlayer.pause() else exoPlayer.play() }
                    .shadow(8.dp, CircleShape, spotColor = mainThemeColor),
                shape = CircleShape,
                color = mainThemeColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        Modifier.size(36.dp),
                        tint = ThemeColors.PureWhite
                    )
                }
            }

            IconButton(onClick = { exoPlayer.seekTo((exoPlayer.currentPosition + 10000).coerceAtMost(exoPlayer.duration)) }) {
                Icon(Icons.Default.Forward10, null, Modifier.size(34.dp), tint = mainThemeColor)
            }
        }
    }
}

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val seconds = totalSeconds % 60
    val minutes = totalSeconds / 60
    return String.format("%02d:%02d", minutes, seconds)
}