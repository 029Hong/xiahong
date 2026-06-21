# 开发者文档 (Development Guide)

## 目录

1. [架构概述](#架构概述)
2. [环境搭建](#环境搭建)
3. [项目结构详解](#项目结构详解)
4. [核心模块说明](#核心模块说明)
5. [数据库设计](#数据库设计)
6. [API 接口规范](#api-接口规范)
7. [构建与部署](#构建与部署)
8. [测试](#测试)

---

## 架构概述

本项目采用**三层分离架构**：

```
┌──────────────────────┐
│   Android 客户端      │  ← Jetpack Compose + MVVM + Room
│   表示层 + 本地持久化  │
└──────────┬───────────┘
           │ HTTP/REST (JSON)
┌──────────┴───────────┐
│   Spring Boot 后端    │  ← Controller → Service → Repository
│   业务逻辑层           │
└──────────┬───────────┘
           │ JDBC
┌──────────┴───────────┐
│   MySQL 数据库        │  ← 主数据存储
│   数据持久层           │
└──────────────────────┘
```

### 设计原则

1. **本地优先（Local-First）**：写入操作先落 Room 本地库，再异步推送到远程 MySQL
2. **响应式数据流（Reactive Data Flow）**：Room Flow → ViewModel StateFlow → Compose UI 重组
3. **离线可用（Offline-First）**：核心功能全部基于本地数据库，网络失败不影响使用

---

## 环境搭建

### 1. 安装必要软件

| 软件 | 最低版本 | 下载地址 |
|------|---------|---------|
| JDK | 17 | https://adoptium.net/ |
| Android Studio | Hedgehog 2023.1.1 | https://developer.android.com/studio |
| MySQL | 8.0 | https://dev.mysql.com/downloads/ |
| Maven | 3.9 | https://maven.apache.org/download.cgi |
| Git | 2.x | https://git-scm.com/ |

### 2. 克隆项目

```bash
git clone <repo-url>
cd WordMemorizer
```

### 3. 初始化数据库

```bash
mysql -u root -p < database/schema.sql
```

脚本将自动创建：
- 数据库 `word_memorizer`
- 表 `words`（单词表，12 字段 + 4 索引）
- 表 `review_records`（复习记录表，7 字段 + 2 索引 + 外键）
- 5 条示例单词数据

### 4. 启动后端

```bash
cd backend

# 方法一：Maven 命令启动
mvn spring-boot:run

# 方法二：打包后运行
mvn clean package -DskipTests
java -jar target/word-memorizer-backend-1.0.0.jar
```

启动后访问 `http://localhost:8080/api/words/stats` 验证。

### 5. 启动 Android 客户端

1. 打开 Android Studio
2. File → Open → 选择 `WordMemorizer/` 目录
3. 等待 Gradle 同步完成
4. 选择运行设备：
   - **模拟器**：Create Device → Pixel 6 → API 34
   - **真机**：USB 连接 → 开启开发者模式 → USB 调试
5. 真机需修改 `RetrofitClient.kt` 中的 `BASE_URL` 为电脑 IP
6. 点击 ▶ Run

### 6. 生成 Gradle Wrapper（如缺失）

```bash
cd WordMemorizer

# 方法一：使用已安装的 Gradle
gradle wrapper --gradle-version 8.2

# 方法二：在 Android Studio 中
# File → Settings → Build → Build Tools → Gradle
# 选择 "Use Gradle wrapper task configuration"
```

---

## 项目结构详解

### Android 客户端 (`WordMemorizer/`)

```
com.example.wordmemorizer/
│
├── WordMemorizerApp.kt           # Application 入口
├── MainActivity.kt               # 主 Activity + 导航调度
│
├── model/                        # Room Entity 数据模型
│   ├── Word.kt                   # 单词实体（12 字段）
│   └── ReviewRecord.kt           # 复习记录实体（7 字段）
│
├── database/                     # Room 数据库层
│   ├── AppDatabase.kt            # 数据库单例，版本管理
│   ├── WordDao.kt                # 单词数据访问对象
│   └── ReviewRecordDao.kt        # 复习记录数据访问对象
│
├── repository/                   # 数据仓库（统一数据访问入口）
│   └── WordRepository.kt         # 协调 Room + Retrofit
│
├── network/                      # 网络通信层
│   ├── ApiService.kt             # Retrofit API 接口定义
│   └── RetrofitClient.kt         # Retrofit 单例配置
│
├── viewmodel/                    # MVVM ViewModel 层
│   └── WordViewModel.kt          # 主 ViewModel（UI 状态 + 业务调度）
│
├── view/ui/                      # Compose UI 层
│   ├── theme/Color.kt            # 色彩系统
│   ├── screens/                  # 页面组件
│   │   ├── SplashScreen.kt       # 启动闪屏
│   │   ├── HomeScreen.kt         # 首页
│   │   ├── WordListScreen.kt     # 单词列表
│   │   ├── AddWordScreen.kt      # 添加/编辑单词
│   │   ├── ReviewScreen.kt       # 复习卡片
│   │   ├── WordDetailScreen.kt   # 单词详情
│   │   └── StatisticsScreen.kt   # 学习统计
│   └── navigation/NavGraph.kt    # 导航路由定义
│
└── util/                         # 工具类
    ├── EbbinghausAlgorithm.kt    # 艾宾浩斯算法
    ├── NotificationHelper.kt     # 通知调度
    ├── ReminderReceiver.kt       # 提醒广播接收器
    └── DataExportUtil.kt         # 数据导入导出
```

### Spring Boot 后端 (`backend/`)

```
com.example.wordmemorizer/
│
├── WordMemorizerApplication.java  # 主启动类
│
├── controller/                    # REST 控制器层
│   └── WordController.java        # /api/words 接口
│
├── service/                       # 业务逻辑层
│   └── WordService.java           # 单词业务 + 艾宾浩斯算法
│
├── repository/                    # 数据访问层
│   └── WordRepository.java        # JPA Repository 接口
│
└── model/                         # JPA 实体
    └── Word.java                  # 单词实体
```

---

## 核心模块说明

### 1. 艾宾浩斯算法 (`EbbinghausAlgorithm.kt`)

```kotlin
object EbbinghausAlgorithm {
    // 6 个阶段的复习间隔（毫秒）
    private val INTERVALS = longArrayOf(
        1 * 24 * 60 * 60 * 1000L,   // 阶段 0: 1 天
        2 * 24 * 60 * 60 * 1000L,   // 阶段 1: 2 天
        4 * 24 * 60 * 60 * 1000L,   // 阶段 2: 4 天
        7 * 24 * 60 * 60 * 1000L,   // 阶段 3: 7 天
        15 * 24 * 60 * 60 * 1000L,  // 阶段 4: 15 天
        30 * 24 * 60 * 60 * 1000L   // 阶段 5: 30 天
    )
    const val MAX_STAGE = 5

    fun getInterval(stage: Int): Long = INTERVALS[stage.coerceIn(0, MAX_STAGE)]
    fun getNextStage(currentStage: Int): Int = (currentStage + 1).coerceAtMost(MAX_STAGE)
    fun isMastered(stage: Int): Boolean = stage >= MAX_STAGE
}
```

### 2. 数据仓库模式 (`WordRepository.kt`)

Repository 是本地数据（Room）和远程数据（Retrofit）的统一访问入口：

- **写入策略**：Room 写入 → 立即返回 → 异步同步至后端
- **读取策略**：始终从 Room 读取（Flow 响应式推送）
- **错误处理**：网络失败仅记录日志，不阻塞本地操作

### 3. MVVM 数据流 (`WordViewModel.kt`)

```
Room DB (Flow) → Repository → ViewModel (StateFlow) → Compose UI
```

使用 `combine` 操作符实现组合筛选：

```kotlin
val filteredWords = combine(
    allWords,
    searchQuery,
    selectedCategory
) { words, query, category ->
    words.filter { word ->
        (category == "全部" || word.category == category) &&
        (query.isEmpty() || word.english.contains(query, true) ||
         word.chinese.contains(query, true))
    }
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
```

### 4. 复习调度流程 (`WordRepository.submitReviewResult`)

```
用户反馈 → 判断正确/错误
    ├── 正确 → stage + 1（上限 5）→ stage ≥ 5 → 标记已掌握
    └── 错误 → stage 重置为 0 → 下次复习 = 1 天后
→ 更新 next_review_time
→ 写入 review_records 记录
→ Flow 推送 UI 更新
```

---

## 数据库设计

### words 表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键自增 |
| english | VARCHAR(200) | 英文单词 |
| chinese | VARCHAR(500) | 中文释义 |
| phonetic | VARCHAR(200) | 音标 |
| example | VARCHAR(1000) | 例句 |
| example_translation | VARCHAR(500) | 例句翻译 |
| category | VARCHAR(50) | 分类 |
| review_stage | INT | 复习阶段 0-5 |
| next_review_time | BIGINT | 下次复习时间戳 |
| created_at | BIGINT | 创建时间戳 |
| review_count | INT | 总复习次数 |
| correct_count | INT | 正确次数 |
| is_mastered | TINYINT(1) | 是否已掌握 |

### review_records 表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 主键自增 |
| word_id | BIGINT FK | 关联单词 |
| english | VARCHAR(200) | 单词冗余 |
| review_time | BIGINT | 复习时间戳 |
| is_correct | TINYINT(1) | 是否正确 |
| stage | INT | 所处阶段 |
| duration_seconds | INT | 答题耗时 |

### 索引策略

- `words`: `idx_category`, `idx_next_review`, `idx_english`, `idx_is_mastered`
- `review_records`: `idx_word_id`, `idx_review_time`
- 外键: `review_records.word_id → words.id` (CASCADE DELETE)

---

## API 接口规范

### 基础信息

- **Base URL**: `http://localhost:8080`
- **前缀**: `/api/words`
- **格式**: JSON
- **编码**: UTF-8

### 接口列表

#### 1. 获取全部单词
```
GET /api/words
Response: 200 OK
[
  {
    "id": 1,
    "english": "abandon",
    "chinese": "放弃；遗弃",
    "phonetic": "/əˈbændən/",
    "example": "They had to abandon the plan.",
    "exampleTranslation": "他们不得不放弃这个计划。",
    "category": "CET-4",
    "reviewStage": 0,
    "nextReviewTime": 1718640000000,
    "createdAt": 1718553600000,
    "reviewCount": 0,
    "correctCount": 0,
    "isMastered": false
  }
]
```

#### 2. 添加单词
```
POST /api/words
Content-Type: application/json

{
  "english": "example",
  "chinese": "例子；示例",
  "phonetic": "/ɪɡˈzæmpəl/",
  "category": "CET-4"
}

Response: 201 Created
```

#### 3. 提交复习结果
```
POST /api/words/{id}/review?correct=true
Response: 200 OK (返回更新后的单词)
```

#### 4. 搜索单词
```
GET /api/words/search?q=aban
Response: 200 OK (返回匹配的单词列表)
```

#### 5. 批量同步
```
POST /api/words/sync
Content-Type: application/json
[ {...}, {...} ]

Response: 200 OK
```

---

## 构建与部署

### Android APK 构建

```bash
cd WordMemorizer

# Debug 版本
./gradlew assembleDebug
# 输出: app/build/outputs/apk/debug/app-debug.apk

# Release 版本
./gradlew assembleRelease
# 输出: app/build/outputs/apk/release/app-release.apk
```

### 后端部署

```bash
cd backend

# 打包
mvn clean package -DskipTests

# 运行
java -jar target/word-memorizer-backend-1.0.0.jar

# 自定义端口
java -jar target/word-memorizer-backend-1.0.0.jar --server.port=9090
```

---

## 测试

### 功能测试用例

| 编号 | 测试项 | 预期结果 |
|------|--------|---------|
| T1 | 添加单词 | 单词出现在列表中 |
| T2 | 空值校验 | 保存按钮不可点击 |
| T3 | 搜索 | 实时显示匹配结果 |
| T4 | 分类筛选 | 仅显示选定分类 |
| T5 | 删除单词 | 单词从列表移除 |
| T6 | 卡片翻转 | 显示中文释义 |
| T7 | 标记认识 | 阶段+1，切换下一词 |
| T8 | 标记不认识 | 阶段重置，切换下一词 |
| T9 | 复习完成 | 显示完成庆祝页 |
| T10 | 统计查看 | 数据正确展示 |
| T11 | 数据导出 | 生成 JSON 文件 |
| T12 | 离线使用 | 核心功能正常 |

### 测试环境

- **模拟器**: Pixel 6, Android 14 (API 34), 1080×2400, 8GB RAM
- **真机**: Xiaomi 12, Android 13, 1080×2400, 8GB RAM
