# Wine Junction 开发日志 — 2026-05-21（Day 2）

**负责人：** Zhan
**阶段：** Day 2 — Module 1 Scanner OCR Prototype
**目标：** 完成 CameraX + ML Kit OCR 基础扫描流程，实现扫描 Demo

---

## ✅ 今日完成

### A. Scanner 模块基础实现（Module 1）

* [x] 创建 `ScanActivity`
* [x] 配置 CameraX Camera Preview
* [x] 添加 Camera Permission（Manifest + Runtime Permission）
* [x] 完成 CameraX Lifecycle Binding
* [x] 实现 PreviewView 实时相机预览
* [x] 添加 SCAN / Choose Image / Back UI 控件
* [x] 集成 ML Kit Text Recognition OCR
* [x] 完成 drawable 测试图片 OCR 流程
* [x] 完成 Gallery Image Picker 基础逻辑
* [x] OCR 识别结果成功 Toast 输出

---

## ✅ 技术实现细节

### CameraX

已完成：

* `Preview`
* `ProcessCameraProvider`
* `CameraSelector.DEFAULT_BACK_CAMERA`
* Runtime Camera Permission
* `PreviewView` 绑定

### ML Kit OCR

已完成：

* `InputImage`
* `TextRecognition.getClient()`
* `TextRecognizerOptions.DEFAULT_OPTIONS`
* OCR Success / Failure Listener

### Gallery Import

已完成：

* `Intent.ACTION_PICK`
* `image/*`
* `onActivityResult()`
* `InputImage.fromFilePath()`

---

## ✅ 当前 Demo 能力

| 功能                  | 状态 |
| ------------------- | -- |
| Camera Preview      | ✅  |
| Camera Permission   | ✅  |
| CameraX Integration | ✅  |
| ML Kit OCR          | ✅  |
| Drawable OCR Test   | ✅  |
| Gallery Picker      | ✅  |
| OCR Result Display  | ✅  |

---

## 📌 今日关键决定

1. Scanner 模块优先实现“可运行 Demo”，后续再优化 UI/UX
2. OCR 测试优先使用 drawable resource，降低 Emulator 相册兼容问题
3. Emulator 默认使用 Virtual Scene Camera，仅用于 CameraX 测试
4. OCR 当前仅做文本识别，不做 wine parsing / AI analysis

---

## ⚠️ 当前问题 / 已知限制

| 问题                         | 状态                 |
| -------------------------- | ------------------ |
| Emulator Photos 不稳定        | 已绕过（drawable OCR）  |
| WebP 图片在 Emulator 媒体库兼容性较差 | 建议改用 PNG/JPG       |
| OCR 对艺术字体酒标识别率一般           | 后续优化               |
| 识别结果当前仅 Toast 输出           | 后续接 ResultActivity |

---

## 🔜 下一步计划（Day 3）

* [ ] Camera Capture → OCR 实拍流程
* [ ] OCR Result → ResultActivity 页面跳转
* [ ] WineLabel model 映射
* [ ] Repository 查询 wine 数据
* [ ] UI 美化（Scanner Overlay / Animation）
* [ ] OCR 结果结构化解析

---

## 📂 今日涉及文件

| 文件                             | 内容                            |
| ------------------------------ | ----------------------------- |
| `ui/ScanActivity.java`         | CameraX + OCR                 |
| `res/layout/activity_scan.xml` | Scanner UI                    |
| `AndroidManifest.xml`          | Camera Permission             |
| `app/build.gradle.kts`         | CameraX / ML Kit Dependencies |
| `drawable/wine_label.webp`     | OCR 测试图片                      |

---

## ✅ 验证结果

| 项              | 结果                  |
| -------------- | ------------------- |
| 编译             | BUILD SUCCESSFUL    |
| Emulator       | Pixel 7 API 36 正常运行 |
| Camera Preview | 正常                  |
| OCR            | 成功识别测试文本            |
| Gallery Import | 基础可用                |

---

*本日志由 Architect 维护，供团队同步开发进度。*
