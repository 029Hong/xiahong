package com.example.wordmemorizer.view.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wordmemorizer.view.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * 学习统计界面
 * 以可视化图表展示学习数据，包括复习趋势、掌握率、分类分布等
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    totalWords: Int,
    masteredWords: Int,
    todayReviewCount: Int,
    todayCorrectCount: Int,
    categoryStats: List<Pair<String, Int>>,
    dailyReviewData: List<Pair<String, Int>>,
    reviewStreak: Int,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("学习统计", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = SurfaceWhite,
                    navigationIconContentColor = SurfaceWhite
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundLight)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 今日概览
            Text(
                "今日概览",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "已复习",
                    value = "$todayReviewCount",
                    icon = Icons.Default.School,
                    color = PrimaryBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "正确率",
                    value = if (todayReviewCount > 0)
                        "${todayCorrectCount * 100 / todayReviewCount}%"
                    else "--",
                    icon = Icons.Default.CheckCircle,
                    color = AccentGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "连续打卡",
                    value = "$reviewStreak 天",
                    icon = Icons.Default.LocalFireDepartment,
                    color = AccentOrange,
                    modifier = Modifier.weight(1f)
                )
            }

            // 学习进度
            Text(
                "学习进度",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("掌握进度", fontSize = 15.sp, color = TextSecondary)
                        Text(
                            "$masteredWords / $totalWords",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (totalWords > 0) masteredWords.toFloat() / totalWords else 0f
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        color = AccentGreen,
                        trackColor = PrimaryBlueLight,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "已掌握 ${if (totalWords > 0) masteredWords * 100 / totalWords else 0}% 的单词",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }

            // 分类分布
            if (categoryStats.isNotEmpty()) {
                Text(
                    "单词分类分布",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        categoryStats.forEach { (category, count) ->
                            CategoryStatRow(
                                category = category,
                                count = count,
                                total = totalWords,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 每日复习趋势
            if (dailyReviewData.isNotEmpty()) {
                Text(
                    "最近7天复习趋势",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        // 简易柱状图
                        val maxCount = dailyReviewData.maxOfOrNull { it.second } ?: 1
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            dailyReviewData.forEach { (date, count) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        "$count",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(24.dp)
                                            .height(
                                                if (maxCount > 0)
                                                    (count.toFloat() / maxCount * 100).dp
                                                else 0.dp
                                            )
                                            .background(
                                                PrimaryBlue,
                                                RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        date.takeLast(2),
                                        fontSize = 10.sp,
                                        color = TextHint
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun CategoryStatRow(
    category: String,
    count: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = category,
            fontSize = 14.sp,
            color = TextPrimary,
            modifier = Modifier.width(60.dp)
        )
        LinearProgressIndicator(
            progress = { if (total > 0) count.toFloat() / total else 0f },
            modifier = Modifier
                .weight(1f)
                .height(8.dp),
            color = PrimaryBlue,
            trackColor = PrimaryBlueLight,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "$count 个",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.width(40.dp)
        )
    }
}
