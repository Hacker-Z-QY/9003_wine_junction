# Wine Junction 🍷

> 扫一下酒标，看懂这瓶酒；告诉你下一瓶该买什么。

COMP9003 小组项目 —— 一个 Java Android app：扫描酒标 → 识别风味 → 推荐相似酒款。
核心机制为「三层匹配 + 信任级别」（精确匹配 → 规则推断 → AI 增强）。

---

## 技术栈

| 项 | 选择 |
|----|------|
| 语言 | Java |
| IDE | Android Studio |
| Min SDK | 26 (Android 8.0) |
| OCR | ML Kit Text Recognition |
| 相机 | CameraX |
| AI | Firebase AI Logic SDK（Gemini `gemini-2.5-flash`） |

---

## 本地配置（每位 dev clone 后必做）

### 1. 创建 `apikey.properties`

仓库**不包含** `apikey.properties`（已被 `.gitignore` 忽略）。在**项目根目录**新建该文件：

```properties
# Local API Key Configuration (DO NOT COMMIT)
GEMINI_API_KEY=your_gemini_api_key_here
```

在 [Google AI Studio](https://aistudio.google.com/apikey) 申请自己的 Gemini API Key 填入。
编译后可在 Java 代码中通过 `BuildConfig.GEMINI_API_KEY` 读取。

> 没有这个文件项目也能编译（Key 会 fallback 为空字符串），只是 AI 功能无法联网。

### 2. Firebase 配置（仅 Module 3 / AI 模块需要）

Firebase AI Logic SDK 需要 Firebase 项目配置：

1. 在 [Firebase 控制台](https://console.firebase.google.com/) 创建项目并启用 AI Logic
2. 下载 `google-services.json` 放入 `app/` 目录（该文件已被 `.gitignore` 忽略）
3. 在 `app/build.gradle` 的 `plugins` 块启用 `id 'com.google.gms.google-services'`，
   并在根 `build.gradle` / `settings.gradle` 声明对应插件

> Day 1 骨架阶段尚未接入，AI 模块开工时再配置。

---

## 运行

1. Android Studio 打开项目，等待 Gradle Sync 完成
2. 连接设备或启动 AVD（Android 8.0+）
3. 点击 Run ▶ ，或命令行：

```bash
./gradlew assembleDebug      # 编译 Debug APK
./gradlew installDebug       # 安装到已连接设备
```

---

## 协作规范

### Git 分支

| 分支 | 用途 |
|------|------|
| `main` | 保护分支，只接受经审核的合并，不直接提交 |
| `develop` | 集成分支，各模块完成后合并到此 |
| `feature/xxx` | 每位 dev 自己的开发分支（如 `feature/scanner`、`feature/ui`） |

工作流：从 `develop` 切出 `feature/xxx` → 开发 → PR 合回 `develop` → 阶段稳定后合入 `main`。

### Commit 规范

格式：`[Module] 简述`，使用**英文**。

```
[Scanner] add CameraX preview binding
[Data] implement euclidean similarity calculator
[Architecture] initial scaffolding with core models and interfaces
```

模块前缀：`Architecture` / `Scanner` / `Data` / `AI` / `UI`。

### 同步节奏

- 每天群里同步一次进度（一句话也行）
- 遇到卡点立刻说，不硬扛

---

## 项目结构

```
com.example.a9003_wine_junction/
├── model/      数据类（FlavorProfile、Wine 体系、WineLabel、TrustLevel）
├── service/    接口定义（OcrService、AiService、WineRepository、SimilarityCalculator）
├── data/       Repository 实现（Module 2）
├── ai/         AI 客户端实现（Module 3）
├── scanner/    OCR 实现（Module 1）
└── ui/         Activity（Module 4）
```

详见 [`ARCHITECTURE.md`](ARCHITECTURE.md)。
