package com.example.dream_list.ui.component

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dream_list.ui.screen.AboutApp
import com.example.dream_list.ui.screen.AddTask
import com.example.dream_list.ui.screen.ArticleDetail
import com.example.dream_list.ui.screen.CategoryArticles
import com.example.dream_list.ui.screen.Explore
import com.example.dream_list.ui.screen.Home
import com.example.dream_list.ui.screen.Settings
import com.example.dream_list.ui.screen.SplashScreen
import com.example.dream_list.ui.screen.TermsOfService
import com.example.dream_list.ui.screen.UpdateTask
// Hãy bổ sung import đúng package chứa 2 màn hình mới của bạn:
import com.example.todolistapp.ui.Calendar

object NavigationRoutes {
    const val Splash = "splash"
    const val Home = "Home"
    const val Calendar = "Calendar"
    const val AddTask = "AddTask"
    const val Explore = "Explore"
    const val Settings = "Settings"
    const val TermsOfService = "TermsOfService"
    const val AboutApp = "AboutApp"

    // 🌟 ĐÃ FIX: Định nghĩa Base và Route có tham số cho Category & Article
    const val CategoryArticlesBase = "CategoryArticles"
    const val CategoryArticles = "$CategoryArticlesBase/{contentType}" // Nhận chuỗi tên danh mục

    const val ArticleDetailBase = "ArticleDetail"
    const val ArticleDetail = "$ArticleDetailBase/{contentId}" // Nhận ID bài viết kiểu Int

    const val UpdateTaskBase = "UpdateTask"
    const val UpdateTask = "$UpdateTaskBase/{taskId}"

    fun updateDreamRoute(taskId: Int): String {
        return "$UpdateTaskBase/$taskId"
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun NavigationRouter() {
    val activity = LocalActivity.current as? ComponentActivity
    val navController = rememberNavController()

    activity?.let { currentActivity ->
        val windowSizeClass = calculateWindowSizeClass(currentActivity)

        MaterialTheme {
            CompositionLocalProvider(LocalWindowSizeClass provides windowSizeClass) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    NavHost(
                        navController = navController,
                        startDestination = NavigationRoutes.Splash
                    ) {
                        composable(NavigationRoutes.Splash) {
                            SplashScreen(navController)
                        }

                        composable(NavigationRoutes.Home) {
                            Home(navController)
                        }

                        composable(
                            route = NavigationRoutes.UpdateTask,
                            arguments = listOf(
                                navArgument("taskId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
                            UpdateTask(
                                navController = navController,
                                taskId = taskId
                            )
                        }

                        composable(NavigationRoutes.AddTask) {
                            AddTask(navController)
                        }

                        composable(NavigationRoutes.Calendar) {
                            Calendar(navController)
                        }

                        composable(NavigationRoutes.Settings) {
                            Settings(navController)
                        }

                        composable(NavigationRoutes.Explore) {
                            Explore(navController)
                        }

                        // 🌟 1. CẤU HÌNH ROUTE CHO MÀN HÌNH DANH MỤC BÀI VIẾT (Tham số String)
                        composable(
                            route = NavigationRoutes.CategoryArticles,
                            arguments = listOf(
                                navArgument("contentType") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val contentType = backStackEntry.arguments?.getString("contentType") ?: ""
                            CategoryArticles(
                                navController = navController,
                                category = contentType // ✨ ĐÃ FIX: Đổi contentType thành category cho khớp với file gốc của bạn
                            )
                        }

                        // 🌟 2. CẤU HÌNH ROUTE CHO MÀN HÌNH CHI TIẾT BÀI VIẾT (Tham số Int)
                        composable(
                            route = NavigationRoutes.ArticleDetail,
                            arguments = listOf(
                                navArgument("contentId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val contentId = backStackEntry.arguments?.getInt("contentId") ?: 0
                            ArticleDetail(
                                navController = navController,
                                contentId = contentId
                            )
                        }

                        composable(NavigationRoutes.AboutApp) {
                            AboutApp(navController)
                        }

                        composable(NavigationRoutes.TermsOfService) {
                            TermsOfService(navController)
                        }
                    }
                }
            }
        }
    }
}