package com.example.wordmemorizer.view.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordmemorizer.model.Word
import com.example.wordmemorizer.view.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * 首页界面
 * 展示今日复习概览、学习统计和快捷操作入口
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    todayReviewCount: Int,
    totalWords: Int,
    masteredWords: Int,
    reviewStreak: Int,
    recentWords: List<Word>,
    onNavigateToReview: () -> Unit,
    onNavigateToWordList: () -> Unit,
    onNavigateToAddWord: () -> Unit,
    onNavigateToStatistics: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "单词记忆本",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = SurfaceWhite
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddWord,
                containerColor = PrimaryBlue,
                contentColor = SurfaceWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加单词")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundLight),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 复习提醒卡片
            item {
                ReviewReminderCard(
                    reviewCount = todayReviewCount,
                    streak = reviewStreak,
                    onClick = onNavigateToReview
                )
            }

            // 统计概览卡片
            item {
                StatsOverviewCard(
                    totalWords = totalWords,
                    masteredWords = masteredWords,
                    onTotalClick = onNavigateToWordList,
                    onStatisticsClick = onNavigateToStatistics
                )
            }

            // 快捷操作
            item {
                QuickActionsRow(
                    onReview = onNavigateToReview,
                    onAddWord = onNavigateToAddWord,
                    onWordList = onNavigateToWordList,
                    onStatistics = onNavigateToStatistics
                )
            }

            // 最近添加的单词
            if (recentWords.isNotEmpty()) {
                item {
                    Text(
                        "最近添加",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(recentWords.take(5)) { word ->
                    RecentWordItem(word = word)
                }
            }
        }
    }
}

@Composable
fun ReviewReminderCard(
    reviewCount: Int,
    streak: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (reviewCount > 0) AccentOrange else AccentGreen
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (reviewCount > 0)
                    Icons.Default.School else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = SurfaceWhite,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (reviewCount > 0) "今日待复习" else "今日已完成",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SurfaceWhite
                )
                Text(
                    text = if (reviewCount > 0)
                        "$reviewCount 个单词等待复习"
                    else
                        "太棒了！继续加油！",
                    fontSize = 14.sp,
                    color = SurfaceWhite.copy(alpha = 0.9f)
                )
            }
            if (streak > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = "连续打卡",
                        tint = SurfaceWhite,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        "$streak 天",
                        color = SurfaceWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StatsOverviewCard(
    totalWords: Int,
    masteredWords: Int,
    onTotalClick: () -> Unit,
    onStatisticsClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                value = "$totalWords",
                label = "单词总数",
                icon = Icons.Default.MenuBook,
                color = PrimaryBlue,
                onClick = onTotalClick
            )
            StatItem(
                value = "$masteredWords",
                label = "已掌握",
                icon = Icons.Default.Stars,
                color = AccentGreen,
                onClick = onStatisticsClick
            )
            StatItem(
                value = "${if (totalWords > 0) (masteredWords * 100 / totalWords) else 0}%",
                label = "掌握率",
                icon = Icons.Default.TrendingUp,
                color = AccentOrange,
                onClick = onStatisticsClick
            )
        }
    }
}

@Composable
fun StatItem(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = label,
            fontSize = 13.sp,
            color = TextSecondary
        )
    }
}

@Composable
fun QuickActionsRow(
    onReview: () -> Unit,
    onAddWord: () -> Unit,
    onWordList: () -> Unit,
    onStatistics: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionButton(
            text = "开始复习",
            icon = Icons.Default.PlayArrow,
            color = AccentOrange,
            modifier = Modifier.weight(1f),
            onClick = onReview
        )
        QuickActionButton(
            text = "单词列表",
            icon = Icons.Default.ListAlt,
            color = PrimaryBlue,
            modifier = Modifier.weight(1f),
            onClick = onWordList
        )
        QuickActionButton(
            text = "学习统计",
            icon = Icons.Default.BarChart,
            color = AccentGreen,
            modifier = Modifier.weight(1f),
            onClick = onStatistics
        )
    }
}

@Composable
fun QuickActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = text, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text, fontSize = 13.sp)
        }
    }
}

@Composable
fun RecentWordItem(word: Word) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = word.english,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = word.chinese,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = PrimaryBlueLight
            ) {
                Text(
                    text = word.category,
                    fontSize = 12.sp,
                    color = PrimaryBlueDark,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
