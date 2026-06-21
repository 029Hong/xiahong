package com.example.wordmemorizer.view.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

/**
 * 应用导航图
 * 定义所有页面路由和导航参数
 */
object Routes {
    const val HOME = "home"
    const val WORD_LIST = "word_list"
    const val ADD_WORD = "add_word"
    const val REVIEW = "review"
    const val STATISTICS = "statistics"
    const val WORD_DETAIL = "word_detail/{wordId}"

    fun wordDetail(wordId: Long) = "word_detail/$wordId"
}

@Composable
fun NavGraph(
    navController: NavHostController,
    onNavigateToWordList: () -> Unit,
    onNavigateToAddWord: () -> Unit,
    onNavigateToReview: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToWordDetail: (Long) -> Unit
) {
    // Navigation host with all routes
    // In a real app, each route would host its corresponding screen composable
    // The actual screen content is managed by the ViewModel state in MainActivity
}
