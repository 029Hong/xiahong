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

/**
 * 添加单词界面
 * 提供表单输入，支持手动添加新单词到词库
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWordScreen(
    onSave: (english: String, chinese: String, phonetic: String,
             example: String, exampleTranslation: String, category: String) -> Unit,
    onNavigateBack: () -> Unit,
    initialEnglish: String = "",
    initialChinese: String = "",
    initialPhonetic: String = "",
    initialExample: String = "",
    initialExampleTranslation: String = "",
    initialCategory: String = "自定义"
) {
    var english by remember { mutableStateOf(initialEnglish) }
    var chinese by remember { mutableStateOf(initialChinese) }
    var phonetic by remember { mutableStateOf(initialPhonetic) }
    var example by remember { mutableStateOf(initialExample) }
    var exampleTranslation by remember { mutableStateOf(initialExampleTranslation) }
    var category by remember { mutableStateOf(initialCategory) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val categories = listOf("自定义", "CET-4", "CET-6", "IELTS", "TOEFL", "考研", "GRE")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("添加单词", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (english.isNotBlank() && chinese.isNotBlank()) {
                                onSave(english.trim(), chinese.trim(), phonetic.trim(),
                                    example.trim(), exampleTranslation.trim(), category)
                            }
                        },
                        enabled = english.isNotBlank() && chinese.isNotBlank()
                    ) {
                        Text("保存", color = SurfaceWhite, fontWeight = FontWeight.Bold)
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
            // 英文单词
            OutlinedTextField(
                value = english,
                onValueChange = { english = it },
                label = { Text("英文单词 *") },
                placeholder = { Text("请输入英文单词") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.Translate, contentDescription = null)
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // 中文释义
            OutlinedTextField(
                value = chinese,
                onValueChange = { chinese = it },
                label = { Text("中文释义 *") },
                placeholder = { Text("请输入中文释义") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.Translate, contentDescription = null)
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // 音标
            OutlinedTextField(
                value = phonetic,
                onValueChange = { phonetic = it },
                label = { Text("音标") },
                placeholder = { Text("如: /ˈeksəmpəl/") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null)
                },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // 例句
            OutlinedTextField(
                value = example,
                onValueChange = { example = it },
                label = { Text("例句") },
                placeholder = { Text("请输入英文例句") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.FormatQuote, contentDescription = null)
                },
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 3
            )

            // 例句翻译
            OutlinedTextField(
                value = exampleTranslation,
                onValueChange = { exampleTranslation = it },
                label = { Text("例句翻译") },
                placeholder = { Text("请输入例句翻译") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // 分类选择
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("单词分类") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 保存按钮
            Button(
                onClick = {
                    if (english.isNotBlank() && chinese.isNotBlank()) {
                        onSave(english.trim(), chinese.trim(), phonetic.trim(),
                            example.trim(), exampleTranslation.trim(), category)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = english.isNotBlank() && chinese.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("保存单词", fontSize = 16.sp)
            }
        }
    }
}
