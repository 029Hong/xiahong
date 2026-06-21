# 📚 单词记忆本 (WordMemorizer)

<div align="center">

![Platform](https://img.shields.io/badge/Platform-Android-brightgreen?style=flat-square&logo=android)
![Language](https://img.shields.io/badge/Language-Kotlin-purple?style=flat-square&logo=kotlin)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-blue?style=flat-square&logo=jetpackcompose)
![Backend](https://img.shields.io/badge/Backend-Spring%20Boot%203.2-green?style=flat-square&logo=springboot)
![Database](https://img.shields.io/badge/DB-MySQL%208%20%7C%20Room-orange?style=flat-square&logo=mysql)
![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)

**基于艾宾浩斯遗忘曲线理论的智能英语单词记忆 Android 应用**

*科学记忆，高效学习*

</div>

---

## 📖 项目简介

单词记忆本（WordMemorizer）是一款基于**艾宾浩斯遗忘曲线（Ebbinghaus Forgetting Curve）**的 Android 单词学习应用。它利用科学的**间隔重复（Spaced Repetition）**算法，在遗忘临界点自动安排复习计划，帮助用户以最小的时间成本实现最佳的词汇记忆效果。

本项目为《移动终端程序设计》课程结课设计，实现了完整的**Android 客户端 + Spring Boot 后端 + MySQL 数据库**三层架构，涵盖单词管理、智能复习调度、学习统计可视化、数据导入导出、云端同步等完整功能。

---

## ✨ 核心功能

| 模块 | 功能 |
|------|------|
| 📝 **词汇管理** | 单词增删改查、全字段模糊搜索、分类筛选（CET-4/CET-6/IELTS/TOEFL/考研/GRE/自定义） |
| 🧠 **智能复习** | 6 阶段艾宾浩斯间隔重复算法、3D 翻转卡片交互、正确/错误反馈驱动阶段进退 |
| 📊 **学习统计** | 今日复习概览、掌握进度条、分类分布柱状图、7 天复习趋势图、连续打卡追踪 |
| ☁️ **云端同步** | Room 本地优先 + Retrofit 异步同步至 Spring Boot 后端，离线可用 |
| 📦 **数据管理** | JSON 格式数据导出/导入，支持备份恢复和跨设备迁移 |
| 🔔 **每日提醒** | AlarmManager 定时推送复习提醒通知 |

---

## 🏗️ 技术架构

```
┌─────────────────────────────────────────────────────┐
│                  Android 客户端                       │
│  ┌───────────┐  ┌──────────┐  ┌──────────────────┐ │
│  │ Compose UI│←→│ViewModel │←→│   Repository     │ │
│  │  (View)   │  │(状态管理) │  │  ┌──────┬──────┐ │ │
│  └───────────┘  └──────────┘  │  │ Room │Retro-│ │ │
│                               │  │(本地)│ fit  │ │ │
│                               │  └──────┴──┬───┘ │ │
│                               └────────────┼─────┘ │
└─────────────────────────────────────────────┼──────┘
                                              │ HTTP/REST
┌─────────────────────────────────────────────┼──────┐
│                Spring Boot 后端              │      │
│  ┌──────────┐  ┌──────────┐  ┌───────────┐ │      │
│  │Controller│→│ Service  │→│ Repository │ │      │
│  │ (REST)   │  │ (业务逻辑)│  │  (JPA)    │─┼──────┼──→ MySQL
│  └──────────┘  └──────────┘  └───────────┘ │      │
└─────────────────────────────────────────────┘      │
```

### 技术栈

| 层次 | 技术 | 版本 |
|------|------|------|
| 移动端语言 | Kotlin | 1.9.20 |
| UI 框架 | Jetpack Compose (Material Design 3) | BOM 2023.10 |
| 架构模式 | MVVM (ViewModel + Flow) | - |
| 本地数据库 | Room (SQLite) | 2.6.1 |
| 网络通信 | Retrofit + OkHttp | 2.9.0 / 4.12 |
| 后端框架 | Spring Boot | 3.2.0 |
| ORM | Spring Data JPA (Hibernate) | 3.2.0 |
| 远程数据库 | MySQL | 8.0+ |
| 构建工具 | Gradle / Maven | 8.2 / 3.9 |
| 最低 SDK | Android API 26 (Android 8.0) | - |

---

## 🚀 快速开始

### 环境要求

- **JDK 17** 或更高版本
- **Android Studio Hedgehog (2023.1.1)** 或更高版本
- **MySQL 8.0** 或更高版本
- **Maven 3.9** 或更高版本
- Android 模拟器（推荐 Pixel 6, API 34）或 Android 真机（Android 8.0+）

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd WordMemorizer
```

### 2. 初始化数据库

在 MySQL 中执行数据库建表脚本：

```bash
mysql -u root -p < database/schema.sql
```

该脚本将自动创建 `word_memorizer` 数据库、`words` 和 `review_records` 两张表，并插入 5 个示例单词。

### 3. 配置后端

编辑 `backend/src/main/resources/application.properties`，修改数据库连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/word_memorizer?useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=你的MySQL用户名
spring.datasource.password=你的MySQL密码
```

### 4. 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

控制台输出 **"单词记忆本后端服务启动成功！"** 即表示服务就绪，默认监听 `http://localhost:8080`。

### 5. 配置 Gradle Wrapper（首次运行前）

由于 `gradle-wrapper.jar` 为二进制文件未包含在仓库中，首次构建前需要生成：

**推荐方式：使用 Android Studio 自动生成**
1. 在 Android Studio 中打开 `WordMemorizer/` 目录
2. Android Studio 会自动检测缺失的 Wrapper 并提示下载，点击确认即可

**备选方式：使用 Gradle 生成**
```bash
cd WordMemorizer
gradle wrapper --gradle-version 8.2
```

**备选方式：使用项目提供的脚本**
```bash
cd WordMemorizer
chmod +x setup-gradle.sh
./setup-gradle.sh
```

### 6. 运行 Android 客户端

1. 等待 Gradle 同步完成
2. **模拟器用户**：无需额外配置，应用默认连接 `http://10.0.2.2:8080`（Android 模拟器指向宿主机的特殊地址）
3. **真机用户**：需修改 `app/src/main/java/.../network/RetrofitClient.kt` 中的 `BASE_URL` 为电脑的局域网 IP
4. 点击 **Run** 运行应用

---

## 📂 项目结构

```
WordMemorizer/
├── WordMemorizer/                    # Android 客户端 (Gradle 项目)
│   ├── app/
│   │   ├── build.gradle.kts          # 应用级构建配置
│   │   ├── proguard-rules.pro        # 混淆规则
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       ├── res/values/           # 字符串、主题资源
│   │       └── java/.../wordmemorizer/
│   │           ├── MainActivity.kt   # 唯一 Activity
│   │           ├── model/            # Room 实体类
│   │           ├── database/         # Room DAO & Database
│   │           ├── repository/       # 数据仓库 (本地+远程)
│   │           ├── network/          # Retrofit API 接口
│   │           ├── viewmodel/        # MVVM ViewModel
│   │           ├── view/ui/          # Compose UI 界面
│   │           │   ├── screens/      # 7 个功能页面
│   │           │   ├── theme/        # 主题配色
│   │           │   └── navigation/   # 导航路由
│   │           └── util/             # 工具类 (算法/通知/导出)
│   ├── build.gradle.kts              # 根构建配置
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   └── gradle/wrapper/               # Gradle Wrapper
│
├── backend/                          # Spring Boot 后端 (Maven 项目)
│   ├── pom.xml
│   └── src/main/
│       ├── resources/application.properties
│       └── java/.../wordmemorizer/
│           ├── WordMemorizerApplication.java
│           ├── controller/           # REST 控制器
│           ├── service/              # 业务逻辑
│           ├── repository/           # JPA 数据访问
│           └── model/                # JPA 实体
│
├── database/                         # 数据库脚本
│   └── schema.sql
│                   
├── USER_MANUAL.md               # 用户使用手册
├── DEVELOPMENT.md               # 开发者文档
│
```

---

## 🧠 核心算法：艾宾浩斯间隔重复

本项目的核心是自主实现的 6 阶段艾宾浩斯间隔重复算法：

| 阶段 | 名称 | 间隔 | 说明 |
|:---:|------|------|------|
| 0 | 新词 | 1 天 | 首次添加，第二天复习 |
| 1 | 初次复习 | 2 天 | 第 1 次正确后 |
| 2 | 短期记忆 | 4 天 | 第 2 次正确后 |
| 3 | 中期记忆 | 7 天 | 第 3 次正确后 |
| 4 | 长期记忆 | 15 天 | 第 4 次正确后 |
| 5 | 已掌握 | 30 天 | 第 5 次正确，标记已掌握 |

- ✅ **正确回忆** → 阶段 +1，间隔递增
- ❌ **未能回忆** → 阶段重置为 0，从 1 天后重新开始

```kotlin
object EbbinghausAlgorithm {
    private val INTERVALS = longArrayOf(
        1 * 24 * 60 * 60 * 1000L,   // 1天
        2 * 24 * 60 * 60 * 1000L,   // 2天
        4 * 24 * 60 * 60 * 1000L,   // 4天
        7 * 24 * 60 * 60 * 1000L,   // 7天
        15 * 24 * 60 * 60 * 1000L,  // 15天
        30 * 24 * 60 * 60 * 1000L   // 30天
    )
    const val MAX_STAGE = 5

    fun getNextReviewTime(currentStage: Int, now: Long): Long =
        now + INTERVALS[currentStage.coerceIn(0, MAX_STAGE)]

    fun getNextStage(currentStage: Int): Int =
        (currentStage + 1).coerceAtMost(MAX_STAGE)
}
```

---

## 📡 API 接口

后端统一以 `/api/words` 为前缀，提供以下 RESTful API：

| 方法 | 端点 | 说明 |
|------|------|------|
| GET | `/api/words` | 获取全部单词列表 |
| GET | `/api/words/{id}` | 获取指定单词详情 |
| POST | `/api/words` | 添加新单词 |
| PUT | `/api/words/{id}` | 更新单词信息 |
| DELETE | `/api/words/{id}` | 删除单词 |
| GET | `/api/words/search?q=` | 模糊搜索单词 |
| GET | `/api/words/review` | 获取待复习单词列表 |
| POST | `/api/words/{id}/review?correct=` | 提交复习结果 |
| POST | `/api/words/sync` | 批量同步单词 |
| GET | `/api/words/stats` | 获取学习统计 |

---

## 📄 文档

- [用户使用手册](docs/USER_MANUAL.md) — 详细的功能使用说明
- [开发者文档](docs/DEVELOPMENT.md) — 架构设计、环境搭建与开发指南

