package com.example.wordmemorizer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.wordmemorizer.view.ui.screens.*
import com.example.wordmemorizer.view.ui.theme.*
import com.example.wordmemorizer.viewmodel.WordViewModel

/**
 * 主Activity
 * 应用的唯一Activity，使用Jetpack Compose构建UI
 * 通过ViewModel管理所有页面的状态切换
 */
class MainActivity : ComponentActivity() {

    private lateinit var viewModel: WordViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = ViewModelProvider(this)[WordViewModel::class.java]

        // 首次启动时加载示例数据
        viewModel.seedSampleData()

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = BackgroundLight
            ) {
                AppContent(viewModel = viewModel)
            }
        }
    }
}

/**
 * 应用主内容
 * 根据ViewModel中的当前屏幕状态切换显示不同页面
 */
@androidx.compose.runtime.Composable
fun AppContent(viewModel: WordViewModel) {
    val currentScreen = viewModel.currentScreen.collectAsState().value
    val allWords = viewModel.allWords.collectAsState().value
    val filteredWords = viewModel.filteredWords.collectAsState().value
    val reviewWords = viewModel.reviewWords.collectAsState().value
    val todayReviewCount = viewModel.todayReviewCount.collectAsState().value
    val totalWords = viewModel.totalWords.collectAsState().value
    val masteredWords = viewModel.masteredWords.collectAsState().value
    val categories = viewModel.categories.collectAsState().value
    val searchQuery = viewModel.searchQuery.collectAsState().value
    val selectedCategory = viewModel.selectedCategory.collectAsState().value
    val currentReviewIndex = viewModel.currentReviewIndex.collectAsState().value
    val isFlipped = viewModel.isFlipped.collectAsState().value
    val reviewStreak = viewModel.reviewStreak.collectAsState().value
    val todayCorrectCount = viewModel.todayCorrectCount.collectAsState().value
    val todayReviewTotal = viewModel.todayReviewTotal.collectAsState().value
    val categoryStats = viewModel.categoryStats.collectAsState().value
    val dailyReviewData = viewModel.dailyReviewData.collectAsState().value

    when (currentScreen) {
        "home" -> HomeScreen(
            todayReviewCount = todayReviewCount,
            totalWords = totalWords,
            masteredWords = masteredWords,
            reviewStreak = reviewStreak,
            recentWords = allWords.take(5),
            onNavigateToReview = { viewModel.startReview() },
            onNavigateToWordList = { viewModel.navigateTo("word_list") },
            onNavigateToAddWord = { viewModel.navigateTo("add_word") },
            onNavigateToStatistics = { viewModel.navigateTo("statistics") }
        )
        "word_list" -> WordListScreen(
            words = filteredWords,
            categories = categories,
            selectedCategory = selectedCategory,
            searchQuery = searchQuery,
            onSearchQueryChange = { viewModel.setSearchQuery(it) },
            onCategorySelected = { viewModel.setSelectedCategory(it) },
            onWordClick = { /* 查看详情 */ },
            onDeleteWord = { viewModel.deleteWord(it) },
            onNavigateBack = { viewModel.navigateBack() }
        )
        "add_word" -> AddWordScreen(
            onSave = { eng, chn, pho, ex, ext, cat ->
                viewModel.addWord(eng, chn, pho, ex, ext, cat)
            },
            onNavigateBack = { viewModel.navigateBack() }
        )
        "review" -> ReviewScreen(
            words = reviewWords,
            currentIndex = currentReviewIndex,
            isFlipped = isFlipped,
            onFlip = { viewModel.flipCard() },
            onCorrect = { viewModel.markCorrect() },
            onIncorrect = { viewModel.markIncorrect() },
            onNavigateBack = { viewModel.navigateBack() }
        )
        "statistics" -> StatisticsScreen(
            totalWords = totalWords,
            masteredWords = masteredWords,
            todayReviewCount = todayReviewTotal,
            todayCorrectCount = todayCorrectCount,
            categoryStats = categoryStats,
            dailyReviewData = dailyReviewData,
            reviewStreak = reviewStreak,
            onNavigateBack = { viewModel.navigateBack() }
        )
    }
}
