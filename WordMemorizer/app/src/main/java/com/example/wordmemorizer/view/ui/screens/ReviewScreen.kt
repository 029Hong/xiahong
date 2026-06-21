package com.example.wordmemorizer.view.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

/**
 * 单词复习界面
 * 基于艾宾浩斯遗忘曲线，以卡片翻页形式进行复习
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    words: List<Word>,
    currentIndex: Int,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    onCorrect: () -> Unit,
    onIncorrect: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("单词复习", fontWeight = FontWeight.Bold)
                },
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
        if (words.isEmpty()) {
            // 复习完成状态
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(BackgroundLight),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Celebration,
                        contentDescription = null,
                        tint = AccentGreen,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "今日复习已完成！",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "继续保持，每天坚持复习效果更好",
                        fontSize = 16.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(BackgroundLight)
            ) {
                // 进度指示
                ReviewProgressBar(
                    current = currentIndex + 1,
                    total = words.size,
                    modifier = Modifier.padding(16.dp)
                )

                // 单词卡片
                val currentWord = words.getOrNull(currentIndex)
                if (currentWord != null) {
                    FlashCard(
                        word = currentWord,
                        isFlipped = isFlipped,
                        onFlip = onFlip,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                    )

                    // 操作按钮
                    if (isFlipped) {
                        ReviewActionButtons(
                            onCorrect = onCorrect,
                            onIncorrect = onIncorrect,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ReviewProgressBar(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LinearProgressIndicator(
            progress = { current.toFloat() / total },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = PrimaryBlue,
            trackColor = PrimaryBlueLight,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "$current / $total",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
    }
}

@Composable
fun FlashCard(
    word: Word,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onFlip),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isFlipped,
                transitionSpec = {
                    if (targetState) {
                        (fadeIn() + scaleIn()) togetherWith
                                (fadeOut() + scaleOut())
                    } else {
                        (fadeIn() + scaleIn()) togetherWith
                                (fadeOut() + scaleOut())
                    }
                },
                label = "card_flip"
            ) { flipped ->
                if (!flipped) {
                    // 正面：显示英文
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = word.english,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlueDark,
                            textAlign = TextAlign.Center
                        )
                        if (word.phonetic.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = word.phonetic,
                                fontSize = 18.sp,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "点击翻转查看释义",
                            fontSize = 14.sp,
                            color = TextHint
                        )
                    }
                } else {
                    // 背面：显示中文释义和例句
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = word.chinese,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentOrange,
                            textAlign = TextAlign.Center
                        )
                        if (word.example.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(32.dp))
                            HorizontalDivider(color = PrimaryBlueLight)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "例句",
                                fontSize = 13.sp,
                                color = TextHint,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = word.example,
                                fontSize = 16.sp,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            if (word.exampleTranslation.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = word.exampleTranslation,
                                    fontSize = 14.sp,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "复习阶段: ${word.reviewStage}/5",
                            fontSize = 12.sp,
                            color = TextHint
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewActionButtons(
    onCorrect: () -> Unit,
    onIncorrect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 不认识按钮
        Button(
            onClick = onIncorrect,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
        ) {
            Icon(Icons.Default.Close, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("不认识", fontSize = 16.sp)
        }

        // 认识按钮
        Button(
            onClick = onCorrect,
            modifier = Modifier
                .weight(1f)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
        ) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("认识了", fontSize = 16.sp)
        }
    }
}
