# PLAN — 发现漫画 UI/UX 大厂化改版（方案 v1）

> 本文件合并 Product Brief、Design Directions 与 Architecture；通用质量基线见 /pa skill 的 `references/QUALITY_STANDARD.md` 与 `references/platforms/mobile-app.md`，项目级 Token / 组件规范见 `docs/DESIGN_SYSTEM.md`，任务拆分见 `docs/IMPLEMENTATION_PLAN.md`，验收见 `docs/ACCEPTANCE_CHECKLIST.md`。

## 1. 目标与成功标准

- 产品目标：让「发现漫画」从功能齐全的工具型客户端，变成**一眼像成熟大厂内容 App** 的产品——导航可预期、卡片与状态一致、层级与留白有节奏、深浅色都成立。
- 用户任务（按优先级）：① 打开 App 快速找到想看的漫画并继续读；② 浏览发现新作品（首页分类 / 搜索 / 榜单 / 每周推荐）；③ 进详情确认信息并收藏、下载、评论；④ 管理收藏与阅读记录；⑤ 调整阅读与网络设置。
- 成功标准（可观察）：
  - 一级导航固定、可预期，任何 Tab 页内容不被底栏遮挡，宽屏有侧栏；
  - 首页 / 详情 / 搜索 / 榜单 / 收藏 / 我的 使用同一套卡片、组件与状态规范，不再出现四种样式的「漫画卡片」；
  - 加载、空、错误（含重试）三态在每个列表页齐备且布局稳定；
  - 既有功能零回退：分页、下拉刷新、屏蔽标签、收藏夹、章节缓存、登录校验、阅读器手势与亮度全部保持；
  - `:app:compileDebugKotlin`、`:app:testDebugUnitTest` 通过（本次不新增纯逻辑，单测用于回归保护）。

## 2. 需求基线

| 项 | 结论 |
|---|---|
| 产品与平台 | Android 原生漫画客户端（Kotlin + Jetpack Compose + Material 3），minSdk 23 / targetSdk 35 |
| 目标用户 | 已安装的普通读者 + 重度追更用户；偏竖屏单手操作，夜间使用比例高 |
| 核心内容 | 首页分类流、漫画详情、章节目录、阅读器、搜索、榜单（标签/分类 + 日/周/月）、每周推荐、收藏夹、下载、历史、评论、签到、AI 聊天（可选入口）、设置 |
| 数据来源 | 现有 Retrofit 接口 + Room + SharedPreferences；**本次不新增接口**。首页精选与「本周推荐」运营位由现有数据派生（见 DEC-08） |
| 范围 | 壳层 + 核心路径（DEC-01）；信息架构可重排（DEC-02）；阅读器保持原项目实现（DEC-09） |
| 模拟数据边界 | `design-previews/*.html` 中封面、漫画页、作者、数据均为模拟占位；真实字段见 `data/models/Comic.kt`（id/name/authorList/description/readCount/likeCount/commentCount/tagList/price/comicChapterList…）与 `User.kt` |
| 关键约束 | 不新增依赖、不换 Scaffold/主题/Toast、不改 `applicationId`、保留调色板机制；阅读器保持原项目实现（DEC-09） |

**现状问题（证据）**
- 壳层：`TabScreen.kt` 使用悬浮胶囊底栏（`BottomNavigationBarComponent.kt` + `TabChrome.kt`），随上滑收起，页面各自用 `LocalTabFloatingChrome` 计算底部留白；底部导航只有 首页 / AI(可选) / 收藏 / 我的，下载、历史等内容入口藏在二级页。
- 首页：`HomeScreen.kt` 的头部是 primaryContainer 大 Surface（标题 + 搜索），分类用实底胶囊 Chip，漫画用 `Comic.kt` 的 Card（边框 + 封面 + 标题 + 作者/ID），与详情、搜索、榜单各有一套卡片外观。
- 字体与尺寸：`Type.kt` 仍是默认 `Typography()`；间距与触控尺寸散落在各页面常量；`Shape.kt` 为 6/10/16/24/32。
- 状态：`HomeScreen.kt` 自带空/错/载段落，`ComicRankingScreen.kt` 有另一套，`UserScreen.kt` 无空态；骨架屏组件风格未统一。
- 结论：需要一套「Token + 组件 + 页面骨架」的统一改造，而不是逐页换色。

## 3. 视觉方向对比与推荐

三个方向都用同一套模拟业务内容（12 部作品、同一详情「深海图书馆」、同一阅读进度），均为独立 HTML 手机壳 + 可点通屏幕流，入口 `design-previews/index.html`。

| 维度 | **A · 刊物式书架**（推荐） | B · 沉浸式深色流 | C · 高效内容台 |
|---|---|---|---|
| 设计概念 | 暖纸底 + 墨色标题，朱砂只点主操作；像一本克制的漫画刊物 | 深色底 + 全幅 Hero + 毛玻璃，封面是绝对主角 | 冷灰底 + 靛蓝，列表优先，数据排开 |
| 导航 | 4 项固定底栏（首页/收藏/下载/我的），AI 开启时 5 项 | 3 项底栏（发现/书架/我的），书架内分段 收藏·下载·历史 | 4 项固定底栏（首页/书架/下载/我的） |
| 首页节奏 | 搜索 → 文字分类 Tab（吸顶）→ 精选大卡 → 3 列海报网格 → 本周推荐横轨（插在首屏后） | 全幅 Hero → 继续阅读 → 更新横轨 → 双列错落画廊 → TOP 3 | 搜索 → 胶囊分类（吸顶）→ 继续阅读条 → 热门三行 → 单列列表行 |
| 详情 | 封面并排信息 + 全宽主按钮 + 标签 + 简介 + 2 列话数卡 + 相关推荐 + **固定底部操作条** | 封面渐隐 Hero + 毛玻璃信息卡 + 话数两列 + **悬浮胶囊主按钮**，无底栏 | 紧凑头部 + **页内分段 Tab（详情/话数/评论）** + 固定底部操作条 |
| 排版与质感 | 17sp 区块标题 / 13sp 卡片标题 / 11sp 作者；hairline 描边、几乎无阴影 | 30sp Hero 标题；文字压在渐变遮罩上；深色 1px 亮描边 | 15sp 列表标题 + 3 组等宽数字；行高约 116dp |
| 密度 | 中（一屏约 9 张封面含大卡） | 低（封面主导） | 高（一屏约 5 行列表） |
| 优点 | 迁移成本最低；路由/数据一一对应；最贴近大厂内容 App 通用骨架；与现有调色板兼容 | 品牌感与运营感最强，详情首屏最抓人 | 扫描效率最高，重度用户友好 |
| 代价/风险 | 需要把非核心页也收进同一套规范 | 必须补等价浅色模式；底栏改 3 项 + 书架合并为结构性改动，回归面最大 | 封面吸引力弱；「今日热门/完整榜单」入口需映射 `comicRanking`（当前路由要求 `targetType/targetValue`）或降级隐藏 |
| 参考文件 | `design-previews/direction-a.html`（**已选定**，v2 阅读器屏为原实现复刻） | `design-previews/direction-b.html` | `design-previews/direction-c.html` |

**已选定：Direction A · 刊物式书架**（2026-12-27 用户确认，DEC-03 confirmed），并明确**阅读器保持原项目实现**（DEC-09）：`ComicReadScreen`、`ReadSideBar`、`ToolsBar`、`Tip` 等不改布局、不改交互、不改逻辑，仅因读取 `MaterialTheme` 而随新 Token 继承配色与字阶（DEC-13）。选 A 的理由：① 4 项底栏、分类数据、3 列网格、详情操作条都能直接映射现有页面与 ViewModel，不触碰数据层；② 成熟内容 App 的通用骨架，用户零学习成本；③ 中性色换成暖纸/墨黑后，5 套调色板预设与莫奈取色仍可继续工作。B/C 预览保留供历史参考，不作为实施依据。

## 4. 信息架构与页面地图

路由保持 `AppScreen.kt` 现有表不变；Tab 壳层的 `TabScreen.kt` 内部 NavHost 由 `home / user / ai / collect` 调整为：

```text
Tab 壳（固定 NavigationBar；≥700dp 改 NavigationRail）
├─ home      首页（HomeScreen）           ← 现有
├─ ai        AI 聊天（AiChatScreen）        ← 现有，仅 localSetting.showAiEntry 时插入
├─ collect   收藏（UserCollectComicScreen(useScaffold=false)）
├─ download  下载（DownloadScreen 新增 useScaffold=false 嵌入形态） ← 本次新增为 Tab，沿用现有页面与数据
└─ user      我的（UserScreen）
```
（未登录进入收藏 Tab 仍展示 `LoginRequiredPlaceholder`，逻辑不变。）

| 页面 / 路由 | 改动程度 | 改版要点 | 代码落点 |
|---|---|---|---|
| Tab 壳 / 底栏 / 顶栏 | 高 | 移除悬浮胶囊与 `TabChrome` 进度联动；固定 M3 NavigationBar（选中 pill、标签、48dp 触控）；`TabHeader` 改为「大标题/字标」样式；页面底部留白改由导航栏高度常量统一提供；宽屏 NavigationRail 同步新样式 | `tabScreen/TabScreen.kt`、`BottomNavigationBarComponent.kt`、`TabChrome.kt`（废弃或保留兼容）、`TopBarComponent.kt` |
| 首页 `tab/home` | 高 | 页头（「发现」字标 + 签到/下载入口）→ 搜索栏 46dp + 提取码 → 文字分类 Tab 吸顶（保留横滑切分类、排序弹窗手势）→ 精选大卡（取当前分类首条）→ 3 列海报网格（沿用 `homeGridColumns` 设置）→ 首屏后插入「本周推荐」横轨（复用 `weekData`，空则收起）→ 到底提示；空/错/载重绘 | `HomeScreen.kt`、`comic/ComicCard`、`comic/ComicSkeleton` |
| 漫画详情 `comicDetail/{id}` | 高 | 新头部（封面 104×140 + 标题 + 作者 + 阅读/喜欢/评论三组等宽数字）→ 全宽主按钮（开始/继续阅读）→ 标签（超出 +N）→ 简介（2 行折叠）→ 话数卡（2 列 + 全部话数进 `comicChapter`）→ 相关推荐（`comicRelate`）→ 固定底栏 喜欢/收藏/下载/评论 + 主按钮；≥600dp 保持双栏；保留收藏夹弹窗、章节多选缓存弹窗、登录校验 | `ComicDetailScreen.kt`（含 `ComicDetailBottomBar`、`ComicChapterDirectoryCard`） |
| 章节目录 `comicChapter/{id}` | 中 | 套新组件与 `CommonScaffold`，章节格与已读/当前态统一 | `ComicChapterScreen.kt` |
| 搜索 `comicSearch` / `comicSearchResult` | 中 | 统一搜索框组件、历史/热门词胶囊、结果网格换新卡片 | `ComicSearchScreen.kt`、`ComicSearchResultScreen.kt` |
| 榜单 `comicRanking/...` | 中 | 周期 FilterChip 样式统一、排行列表行（序号等宽）、骨架/错误用公共状态组件 | `ComicRankingScreen.kt` |
| 每周推荐 `comicRecommend` | 中 | 顶部筛选与封面卡片统一 | `ComicWeekRecommendScreen.kt` |
| 收藏 `tab/collect`、`userCollectComic` | 中 | 收藏夹胶囊、网格卡片、空态、编辑多选样式统一；批量删除/移动弹窗沿用现有 | `UserCollectComicScreen.kt`、`collectScreen/CollectToolbar.kt` |
| 我的 `tab/user` | 中 | 个人卡（头像 64 + 等级 + 经验条 + 四格数据）、分组列表（我的内容/应用）、未登录卡片；`LoginRequiredPlaceholder` 统一空态风格 | `UserScreen.kt` |
| 下载 `download`、`tab/download` | 中 | 以 Tab 内嵌形态展示（新增 `useScaffold: Boolean = true` 参数）；列表行、进度条、完成态标签统一 | `downloadScreen/DownloadScreen.kt` |
| 设置入口 `appLocalSetting` | 低 | 入口行、分组标题、开关/选择控件视觉对齐新规范；不改设置项与逻辑 | `LocalSettingScreen.kt` |
| 其余二级页（历史/评论/签到/关于/日志/备份/锁屏/AI 等） | 低 | 通过 `CommonScaffold` 升级自动获得新顶栏；仅修正明显的间距与按钮样式，不重排内容 | `CommonScaffold.kt` + 各页 |
| 阅读器 `comicRead` / `localComicRead` | **无（保持原项目实现）** | 不参与本次改版：`ComicReadScreen`、`ReadSideBar`、`ToolsBar`、`Tip` 等布局、交互、逻辑全部保持原样（DEC-09）；配色与字阶随 `MaterialTheme` 继承新 Token（DEC-13）。仅在回归阶段手测确认无功能回归 | 无代码改动（`readScreen/*` 不动） |

## 5. 前端架构方案

### 5.1 推荐方案（沿用现有架构，不迁移）

```text
ui/
├─ theme/
│  ├─ Color.kt            重定浅/深中性面 + default 预设主色（其余预设保持）
│  ├─ GTheme.kt           不动 API；仅同步 PRESET_COLORS_* 的 default 值
│  ├─ ColorPalette.kt     不动结构（复用 Color.kt 中性色）
│  ├─ Type.kt             显式 AppTypography 字阶 + 等宽数字样式
│  ├─ Shape.kt            6 / 10 / 16 / 20 / 28
│  ├─ Spacing.kt (新增)    AppSpacing / AppSizes / AppRadius 常量
│  └─ AppMotion.kt        不动；新增动效一律从 LocalAppMotion 取值
├─ components/
│  ├─ CommonScaffold.kt   顶栏/底栏统一（返回 48dp、titleLarge）
│  ├─ cards/ (新增)       ComicPosterCard / ComicRowCard / RankRow
│  ├─ AppBottomBar.kt     或直接改 BottomNavigationBarComponent
│  ├─ SectionHeader.kt / CategoryTabs.kt / AppSearchField.kt
│  ├─ StateViews.kt (新增) EmptyState / ErrorState / LoadingState
│  ├─ Comic.kt            重写为海报卡（保留 Comic(...) 调用签名与编辑态参数）
│  └─ ComicSkeleton.kt / TabSkeleton.kt / LoadMore.kt  重绘
└─ screens/…              按第 4 节逐页改
```

**组件职责**
- `AppBottomBar`：只负责导航项渲染与选中态；路由跳转仍由 `TabScreen`/`BottomNavigationBarComponent` 现有 `onNavigate` 逻辑负责（`popUpTo(findStartDestination) + saveState/restoreState` 保留）。
- `ComicPosterCard`（3:4 封面 + 标题 + 作者/ID + 可选徽标）与 `ComicRowCard`（68×92 封面 + 标题 + 标签 + 三组数字）二选一按页面密度使用；`Comic.kt` 的 `Comic()` 改为 `ComicPosterCard` 的薄包装，调用点（首页、收藏、搜索、榜单、每周推荐）零改动或只换 import。
- `StateViews`：`EmptyState(icon, title, description, action)`、`ErrorState(message, onRetry)`、`LoadingSkeleton`；各页只传文案与回调，空/错/载样式一处维护。
- `CommonScaffold`：所有二级页面的唯一顶栏；升级后自动统一 20+ 页面。

**状态与数据流**（不变）
`Service/DAO/Storage → Repository → ViewModel(StateFlow) → Composable`。首页新增的「本周推荐」使用 `ComicViewModel.getWeekData()` / `weekDataState`（已有）；精选大卡取当前分类 `comicList.firstOrNull()`；不新增接口、不改 Paging Source。

**Token 传播路径**
`Color.kt` 中性色 → `lightScheme/darkScheme` → `GTheme.applyPaletteOverride`（只覆盖 primary/secondary/tertiary/error 及容器）→ `MaterialTheme.colorScheme`；`ColorPalette.kt` 的 `buildLightScheme/buildDarkScheme` 复用同名中性色，改 `Color.kt` 即自动生效。新增语义值（如「卡片描边」「徽标底」）以组合函数或 `ExtendedColorScheme` 扩展字段暴露，不在业务代码写死色值。

### 5.2 备选方案与取舍

| 决策 | 选择 | 备选 | 理由 / 代价 |
|---|---|---|---|
| 导航 | 固定 M3 NavigationBar + 下载 Tab（DEC-04） | 保留悬浮胶囊只换皮 | 胶囊的自动收起带来每页不同的底部留白与遮挡；固定底栏可预期、实现简单，代价是 `TabChrome` 相关引用要清理且下载页要支持内嵌 |
| 设计系统 | 扩展现有 `MaterialTheme` + `Spacing.kt` | 引入第三方设计系统库 | 项目禁止无谓新依赖；现有形状/动效/调色板机制够用 |
| 卡片层 | 新增 `cards/` 组件，旧 `Comic.kt` 变薄包装 | 直接在 `Comic.kt` 里加分支 | 独立组件便于 Row/Poster 两形态并保持调用点稳定，代价是多两个文件 |
| 运营位 | 复用 `weekData` 派生（DEC-08） | 新增首页 banner 接口 | 零后端改动；视觉上限略低，后续可再演进 |
| 主题扩展 | 中性色写入 Color.kt；预设继续只覆盖主色 | 为每个预设定义独立中性色 | 工作量小、行为一致；莫奈取色仍跟随系统动态色（例外） |

### 5.3 目录结构与关键依赖
不新增任何依赖；不修改 `gradle/libs.versions.toml`、`build.gradle.kts`。新增文件仅限 `ui/theme/Spacing.kt`、`ui/components/StateViews.kt`、`ui/components/cards/*.kt`（或等价命名，实施时以代码评审为准）。

## 6. 验证与发版边界

- 必须执行：`gradlew.bat :app:compileDebugKotlin --console=plain`（每个实施阶段结束）。
- 建议执行：`:app:testDebugUnitTest`（回归保护）、`:app:assembleDebug`（产出可安装包）。
- 人工验证：AVD `Pixel_7a`（`ANDROID_AVD_HOME=F:\AVD`）跑主流程并截图：首页→详情→阅读器→返回；搜索；收藏；我的；空/错/载；深/浅色；宽屏（≥700dp，平板模拟或改 AVD 尺寸）。
- 环境变量按 AGENTS.md 第 2 节（`JAVA_HOME=F:\Android\jbr`、`ANDROID_HOME=F:\androidsdk`、`GRADLE_USER_HOME=F:\Android\gradle-home`）。
- 提交：严格遵守 AGENTS.md 第 7 节（Conventional Commits、`dev` 分支；本次隔离会话不新建分支、不推送，由用户在应用中合并）。发版时才递增 `version.properties` 并更新 `CHANGELOG.md`。
- 不在本次验证范围：真机特定厂商行为、Release R8（不改构建脚本，可选项）。

## 7. 假设、未决与风险

**假设**
- 用户已选定 Direction A（2026-12-27）；B/C 仅保留为预览历史，不再作为实施依据。阅读器保持原项目实现，其配色会随新主题 Token 变化（属预期继承）。
- `weekData` 在首页触发不会明显增加首屏耗时（若实测明显，可改为延后加载或仅下拉刷新时加载）。
- V4 设备（minSdk 23）不需要低端机特殊降级，仅保留 `AppMotionPolicy` 既有降级逻辑。

**未决**
- 无阻塞项；用户已于 2026-12-27 确认 v2 整包方案（`PROJECT_PLAN_INDEX` Status = `approved`）；
- 「本周推荐」运营位放在首屏第几张之后（默认 6 张，可在实现时微调）；
- 是否在收藏页保留「继续阅读」条（预览 A 里有，依赖 `readHistory` 数据可用性；若接入成本高可降为 Later）。

**风险登记**

| 风险 | 影响 | 缓解 |
|---|---|---|
| 移除 `TabChrome` 后 `LocalTabFloatingChrome` 引用遗漏 | 首页/收藏/我的 底部留白错误、`ScrollToTopButton` 被底栏遮挡 | T-05 同步清理 `HomeScreen.kt`、`UserScreen.kt`、`UserCollectComicScreen.kt` 的引用；统一用 `AppBottomBarHeight + navigationBars inset` 常量 |
| `DownloadScreen` 已有 `CommonScaffold(title="下载")` | 作为 Tab 内嵌会出现返回箭头 | 新增 `useScaffold: Boolean = true` 参数（参照 `UserCollectComicScreen`），仅内嵌时传 `false` |
| `LocalSettingScreen` 体量大（约 60KB） | 行样式统一的回归面大 | 只换行/分组/控件外观常量，不改任何设置项回调与单位换算 |
| 深色中性色变更为近黑 | 部分页面硬编码的 `Color(0x…)` 可能不协调 | 实施时搜索硬编码色值并替换为 `MaterialTheme.colorScheme`（清单见 T-19） |
| 阅读器零改动但继承新主题色 | 阅读器观感随暖纸/近黑中性色变化（如工具栏卡片底 `surfaceContainerHigh`） | 属预期主题继承（DEC-13）；回归阶段只确认无功能回归，不改阅读器代码；若用户希望保留旧观感再单独讨论 |
| 首页新增运营位导致首屏抖动 | 体验变差 | 运营位固定高度 + 骨架占位；无数据时整块收起 |
