# Wine Junction 架构说明

> 本文档面向开发队友 —— clone 仓库后请先读这一份，约 10 分钟即可理解整个骨架。
> 当前为 **Day 1 骨架**：所有 model 与 interface 已就绪，各模块的具体实现待开发。

---

## 1. 包结构与职责

所有代码位于 `com.example.a9003_wine_junction` 包下，按职责分 6 个子包：

| 包 | 职责 | 当前状态 |
|----|------|----------|
| `model` | 数据模型层：核心领域对象。**纯 Java，无 Android 依赖，可直接 JUnit 测试** | ✅ 已完成 |
| `service` | 服务接口层：4 个核心接口，定义"做什么"的契约 | ✅ 已完成 |
| `scanner` | Module 1：相机 + ML Kit OCR，实现 `OcrService` | ⬜ 待实现 |
| `data` | Module 2：本地酒库 + 三层匹配 + 相似度，实现 `WineRepository`/`SimilarityCalculator` | ⬜ 待实现 |
| `ai` | Module 3：Firebase AI Logic / Gemini，实现 `AiService` | ⬜ 待实现 |
| `ui` | Module 4：Activity 与自定义 View（含占位 `MainActivity`） | ⬜ 待实现 |

> 设计原则：`ui` 只依赖 `service` 接口与 `model`，不直接依赖 `scanner`/`data`/`ai` 的实现类。
> 这样各模块队友可并行开发、互不阻塞，也便于用 mock 实现做单元测试。

---

## 2. 类继承关系

### Wine 继承体系（核心 OOP 演示）

```
Wine (abstract)                     抽象基类：5 个公共属性 + 2 个抽象方法 + describe()
├── RedWine (abstract)              抽象中间层：override describe() 加"🍷 红葡萄酒"前缀
│   ├── Shiraz                      ★ demo 主线，实现最完整（3 个产区规则）
│   └── CabernetSauvignon           扩展品种，基础实现（2 个产区规则）
├── WhiteWine (abstract)            抽象中间层：override describe() 加"🥂 白葡萄酒"前缀
│   └── Chardonnay                  扩展品种，基础实现（1 个产区规则）
└── SparklingWine (abstract)        架构扩展点，暂无具体品种子类
```

两个抽象方法由具体品种实现：
- `FlavorProfile getBaselineFlavor()` —— 该品种的风味基线
- `FlavorProfile applyRegionAdjustment(String region)` —— 按产区在基线上调整

`describe()` 为非抽象方法，被 `RedWine`/`WhiteWine`/`SparklingWine` 与 `Shiraz` 等层层 override，
是**多态**的典型演示（调用 `Shiraz.describe()` 会串联三层实现）。

### 其它 model 类

```
FlavorProfile   implements Comparable<FlavorProfile>, Cloneable
                6 个 0~10 维度（果香/单宁/酸度/酒体/甜度/橡木）
                · 构造器 + setter 强制 clamp 到 [0,10]
                · distanceTo() 欧氏距离 · compareTo() 按酒体 · clone() 深拷贝

TrustLevel      enum { CURATED(5), AI_ENHANCED(4), RULE_BASED(3), USER_NOTE(2) }
                · canOverride(other)：rank 严格大于才返回 true

WineLabel       implements Comparable<WineLabel>
                组合 Wine + FlavorProfile + TrustLevel + 时间戳 + OCR 原文
                · compareTo() 按时间戳倒序（最新在前）
```

---

## 3. 接口契约（service 包）

| 接口 | 方法 | 契约 |
|------|------|------|
| `OcrService` | `recognize(Bitmap, OcrCallback)` | 异步识别图片文字；结果走 `OcrCallback.onSuccess/onError` |
| `AiService` | `enrich(String, WineLabel, AiCallback)` | 异步把 OCR 文本 + 草稿交 AI 增强；成功结果信任级别应为 `AI_ENHANCED` |
| `WineRepository` | `findExact / findSimilar / save / getAllHistory` | `findExact` 未命中返回 `null`；`findSimilar` 返回 Top-N（不为 null） |
| `SimilarityCalculator` | `distance(FlavorProfile, FlavorProfile)` | 返回值非负、越小越相似、满足对称性 |

---

## 4. 三层匹配机制（业务核心）

接口与 model 是为这套机制服务的，实现时请对照：

1. **Layer 1 精确匹配** → `WineRepository.findExact()`，命中即返回，信任级别 `CURATED`
2. **Layer 2 规则匹配** → `Wine.applyRegionAdjustment()` 推断风味，信任级别 `RULE_BASED`
3. **Layer 3 AI 增强** → `AiService.enrich()` 细化，信任级别 `AI_ENHANCED`

高层结果可否覆盖低层，由 `TrustLevel.canOverride()` 裁决。

---

## 5. 队友上手指引

| 你负责 | 先看 | 你要实现 | 放在 |
|--------|------|----------|------|
| Module 1 Scanner | `OcrService` | `OcrService` 的实现类 | `scanner/` |
| Module 2 Data | `WineRepository` / `SimilarityCalculator` | 两个接口的实现 + 规则引擎 | `data/` |
| Module 3 AI | `AiService` | `AiService` 的实现类 | `ai/` |
| Module 4 UI | `model` 全部 | 3 个 Activity + 风味轮 View | `ui/` |

**约定：**
- 不要修改 `model` 与 `service` 的公开签名；如需调整，先在群里和 Architect 确认
- 各自从 `develop` 切 `feature/xxx` 分支开发，commit 格式 `[Module] 简述`
- 本地需自建 `apikey.properties`（见 `README.md`）

---

## 6. Flavor Inference Data Files

`app/src/main/assets/` contains three JSON files that drive the Layer 1/2 flavor inference:

- **`grape_baseline.json`** — Layer 0 grape variety baseline flavor library. Keyed by
  grape variety (e.g. `Shiraz`, `Cabernet Sauvignon`, `Chardonnay`). Each entry carries
  `wineType`, `structure` (the same 6 dimensions as `FlavorProfile`:
  `fruitiness / tannin / acidity / body / sweetness / oak`, each 0–10) and
  `flavorKeywords`. Used as the **fallback** when no region match is found.
- **`region_overrides.json`** — Layer 1 region × variety precise flavor library. Keyed
  by region → grape variety (e.g. `Barossa Valley → Shiraz`). Each entry carries
  `structureDelta` (signed 6-dim offsets) and `flavorKeywords` (the full keyword list
  for that region × variety combination).
- **`wine_db.json`** — Layer 1 exact-match curated wine library. Top-level `wines`
  array of curated wine records (8 entries currently). Each entry has a stable `id`,
  the full Wine identification fields, a complete 6-dim `flavorProfile`, the curated
  `flavorKeywords`, a `tastingNote`, and `trustLevel = CURATED`. This is the
  "gold standard" source that overrides everything else.

**Composition logic** (implemented in `data/` package — Module 2):

- 6-dim `structure` = baseline `structure` + `structureDelta`, then clamp each dim to [0, 10]
- `flavorKeywords` = Layer 1's list **if a region × variety match exists**, otherwise
  fall back to Layer 0's list
- An exact match against `wine_db.json` takes priority over baseline+delta
- Composed results are **never persisted** — always computed on demand at runtime

**Region adjustment ownership change (2026-05-21):** the previous abstract method
`Wine.applyRegionAdjustment(String)` and its hardcoded implementations in
`Shiraz` / `CabernetSauvignon` / `Chardonnay` have been **removed**. Region-based
flavor adjustment is now exclusively data-driven via `data.RuleMatchEngine` reading
the JSON files above. This keeps the `model` package free of business rules and
avoids the dual-source-of-truth problem.

These files are maintained by the Coordinator (Kevin); Module 2 Dev B is
responsible for implementing the loading + composition logic in the `data` package.

---

*Architect 维护 · 与代码同步更新*
