# IMPLEMENTATION PLAN — 发现漫画 UI/UX 改版

> 设计方向已确认：**Direction A · 刊物式书架**（DEC-03，2026-12-27）；**阅读器保持原项目实现**（DEC-09），不参与本次改版。以下按此编写；B/C 预览仅保留作历史参考。
> 每个任务完成后至少跑一次 `gradlew.bat :app:compileDebugKotlin --console=plain`（下文简称「编译通过」）。涉及纯逻辑才补单测——本次默认不新增逻辑，故单测只作回归。

## 执行顺序与关键路径

```text
T-01 令牌 → T-02 状态组件 / T-03 卡片组件 / T-04 CommonScaffold
T-01 + T-04 → T-05 Tab 壳 → T-06 宽屏侧栏
T-02 + T-03 + T-05 → T-07 首页 → T-08 详情 → T-09 章节
T-02 + T-03 → T-10 搜索 / T-11 榜单 / T-12 收藏 / T-13 我的（可并行）
T-05 → T-14 下载 / T-18 AI
T-04 → T-15 其他页面套壳 / T-16 设置行样式
T-01 → T-17 阅读器回归（无代码改动）
全部 → T-19 色值清理/对比度 → T-20 AVD 截图回归 → T-21 验证与提交
```
**Frontier ticket：T-01。关键路径：T-01 → T-03 → T-05 → T-07 → T-08。**
**拆分建议（供 /PATD）**：T-01~T-06 合成 1 个「基础切片」Ticket；T-07…T-18 每页一个纵向 Ticket（各自可独立交付并编译）；T-19~T-21 作为收尾 Ticket。全部 Ticket 的 `Source plan version = 1`。

## Phase 0 — 基础（Token 与公共组件）

| ID | 任务 | 涉及文件 | 依赖 | 优先级 | Definition of Done |
|---|---|---|---|---|---|
| T-01 | **Token 落地**：按 DESIGN_SYSTEM §2–4 重定 Color.kt 中性色与默认品牌色；更新 GTheme 默认预设色值；显式 AppTypography 字阶 + tabular 样式；Shape 改 6/10/16/20/28；新增 `Spacing.kt`（间距/尺寸/圆角常量） | `ui/theme/Color.kt`、`GTheme.kt`、`Type.kt`、`Shape.kt`、新增 `Spacing.kt` | DEC-03 | P0 | 编译通过；切换默认/莫奈/自定义色与深浅色后无崩溃；不改变 `ColorPalette.kt` 结构与 `GTheme` 对外 API |
| T-02 | **状态组件**：新增 `StateViews.kt`（EmptyState/ErrorState/LoadingSkeleton 封装）；重绘 `ComicSkeleton`/`TabSkeleton` 为同高 shimmer（`motion.enabled=false` 时静态）；`LoadMore` 统一文字与重试按钮 | `ui/components/StateViews.kt`（新）、`ComicSkeleton.kt`、`TabSkeleton.kt`、`LoadMore.kt` | T-01 | P0 | 编译通过；骨架高度与真实布局一致；空/错/载示例可在预览或临时页面验证（验证后移除临时页） |
| T-03 | **卡片与列表组件**：`Comic.kt` 重写为 `ComicPosterCard` 薄包装（保留 `Comic(comic, modifier, editing, selected, onLongClick, onToggleSelected)` 签名）；新增 `cards/ComicPosterCard.kt`、`cards/ComicRowCard.kt`、`cards/RankRow.kt`、`SectionHeader.kt`、`CategoryTabs.kt`、`AppSearchField.kt` | `ui/components/Comic.kt`、新增 `ui/components/cards/*`、`SectionHeader.kt`、`CategoryTabs.kt`、`AppSearchField.kt` | T-01 | P0 | 编译通过；现有调用点（首页/收藏/搜索/榜单/每周推荐）无需修改即可显示新卡片；长按与编辑多选仍工作 |
| T-04 | **CommonScaffold 升级**：顶栏 56dp、返回 IconButton 48dp、标题 titleLarge、背景与滚动容器色统一、`bottomBar` 内边距与 inset 处理 | `ui/components/CommonScaffold.kt` | T-01 | P0 | 编译通过；抽查 3 个二级页（设置/榜单/评论）顶栏样式与返回行为正常 |

## Phase 1 — 应用壳层

| ID | 任务 | 涉及文件 | 依赖 | 优先级 | Definition of Done |
|---|---|---|---|---|---|
| T-05 | **Tab 壳重做**：`BottomNavigationBarComponent` 改固定 M3 NavigationBar（首页 / AI(可选) / 收藏 / 下载 / 我的）；`TabScreen` 增加 `composable("download")` 并给 `DownloadScreen` 加 `useScaffold: Boolean = true`；新增统一底部留白常量（`AppBottomBarHeight` + navigationBars inset）替换 `LocalTabFloatingChrome` 用法（`HomeScreen`/`UserScreen`/`UserCollectComicScreen`/`ScrollToTopButton` 调用点）；删除或停用 `TabChromeState` 的滚动收起联动；`TabHeader` 更新为新标题样式 | `tabScreen/TabScreen.kt`、`BottomNavigationBarComponent.kt`、`TabChrome.kt`、`TopBarComponent.kt`、`downloadScreen/DownloadScreen.kt`、`HomeScreen.kt`、`UserScreen.kt`、`UserCollectComicScreen.kt`、`ScrollToTopButton.kt` | T-01、T-04 | P0 | 编译通过；4/5 个 Tab 可切换、状态保持（saveState/restoreState）；未登录进收藏显示登录占位；键盘弹出时 AI 页底栏隐藏逻辑保留；无残留引用 `LocalTabFloatingChrome`（grep 为 0） |
| T-06 | **宽屏适配**：≥700dp 走 `NavigationRailComponent`（新选中样式，无底栏）；页面底部留白在宽屏为 0；检查横屏/折叠屏不重叠 | `BottomNavigationBarComponent.kt`（Rail 部分）、`TabScreen.kt` | T-05 | P1 | 编译通过；模拟宽屏（AVD 横屏或修改分辨率）截图：侧栏 + 内容无遮挡 |

## Phase 2 — 核心路径

| ID | 任务 | 涉及文件 | 依赖 | 优先级 | Definition of Done |
|---|---|---|---|---|---|
| T-07 | **首页改版**：按 DESIGN_SYSTEM §6.2 重组 `HomeScreen`（页头/搜索/吸顶分类 Tab/精选大卡/3 列海报/本周推荐横轨/到底）；空/错/载换公共组件；精选取当前分类首条；本周推荐调 `getWeekData()`（空则收起）；保留分类手势、排序弹窗、屏蔽过滤、分页、`showComicIdAsSubtitle` | `HomeScreen.kt`（+ `ComicViewModel` 只读复用 `weekDataState/getWeekData`，不改接口） | T-02、T-03、T-05 | P0 | 编译通过；首页 5 个状态（正常/加载/空/错/到底）可复现；分类切换与横滑正常；滚动到底自动加载且无重复 key 崩溃 |
| T-08 | **漫画详情改版**：新头部/主 CTA/标签/简介/话数卡/相关推荐/固定操作条；保留收藏夹弹窗、章节多选缓存弹窗、登录校验、下拉刷新、≥600dp 双栏 | `ComicDetailScreen.kt`（含 `ComicDetailBottomBar`、`ComicHeroCard`、`ComicChapterDirectoryCard`） | T-02、T-03、T-04 | P0 | 编译通过；详情页所有操作（喜欢/收藏/下载/评论/开始阅读/话数跳转）触发原有 ViewModel 方法；宽屏布局不破版 |
| T-09 | **章节目录与相关列表**：套新组件与 `CommonScaffold`，章节格用 `ChapterTile` | `ComicChapterScreen.kt`、`ComicRelateListScreen.kt` | T-03、T-04 | P1 | 编译通过；从详情进入章节页可阅读，返回栈正常 |
| T-10 | **搜索**：`AppSearchField` + 历史/热门胶囊 + 结果网格新卡片 + 空态 | `ComicSearchScreen.kt`、`ComicSearchResultScreen.kt` | T-02、T-03、T-04 | P1 | 编译通过；搜索、标签搜索、结果分页与重试正常 |
| T-11 | **榜单与每周推荐**：周期 FilterChip 统一样式、`RankRow`、骨架/错误 | `ComicRankingScreen.kt`、`ComicWeekRecommendScreen.kt` | T-02、T-03、T-04 | P1 | 编译通过；日/周/月切换与筛选正常 |
| T-12 | **收藏**：收藏夹胶囊、继续阅读条（若接入 `readHistory`）、3 列网格、编辑态、空态 | `UserCollectComicScreen.kt`、`collectScreen/CollectToolbar.kt` | T-02、T-03、T-05 | P1 | 编译通过；收藏夹增删改、批量取消收藏、取消收藏弹窗行为不变；未登录占位正常 |
| T-13 | **我的**：个人卡、四格数据、分组列表、未登录卡片 | `UserScreen.kt` | T-02、T-03、T-05 | P1 | 编译通过；登录/退出、各入口跳转正常；下拉刷新保留 |

## Phase 3 — 其余页面与阅读器

| ID | 任务 | 涉及文件 | 依赖 | 优先级 | Definition of Done |
|---|---|---|---|---|---|
| T-14 | **下载**：Tab 内嵌形态视觉统一（行/进度/完成标签/空态）；下载详情页套壳 | `downloadScreen/DownloadScreen.kt`、`DownloadComicDetailScreen.kt`、`DownloadListItem.kt` | T-02、T-03、T-05 | P1 | 编译通过；下载/暂停/恢复/删除行为不变 |
| T-15 | **其他页面套壳**：历史观看、我的评论、漫画评论、签到、登录、提取码等套 `CommonScaffold` 与状态组件 | `UserHistoryComicScreen.kt`、`UserHistoryCommentScreen.kt`、`ComicCommentScreen.kt`、`SignInScreen.kt`、`LoginScreen.kt`、`ExtractCodeScreen.kt` | T-02、T-04 | P2 | 编译通过；各页可进可退、原有动作正常 |
| T-16 | **设置类页面行样式**：入口行/分组/开关外观统一，不改设置项与回调 | `LocalSettingScreen.kt`、`ColorPaletteScreen.kt`、`DohSettingScreen.kt`、`AppLockSettingScreen.kt`、`BlockedTagsScreen.kt`、`AccountBlockedTagsScreen.kt`、`CommentFilterSettingScreen.kt`、`CacheCleanupScreen.kt`、`BackupRestoreScreen.kt`、`AboutScreen.kt` | T-04 | P2 | 编译通过；抽查设置项切换生效且无 UI 错位 |
| T-17 | **阅读器回归验证（不改动）**：阅读器保持原项目实现，**零代码改动**；在 3.1 新 Token 下回归：在线/离线阅读、翻页（scroll / page / tap）、缩放与还原、亮度、章节切换、自动翻页、首次提示关闭；确认无功能回归、无布局错位，并记录配色继承结果（`surfaceContainerHigh`、`primary` 等） | 无（`readScreen/*` 不动；仅可能只读核对） | T-01 | P0 | 编译通过；上述场景全部手测通过；`git diff --stat` 中 `app/src/main/java/com/par9uet/jm/ui/screens/readScreen/` 无改动 |
| T-18 | **AI 聊天页壳层适配**：顶栏/输入区留白跟随新底栏与 inset；不改聊天逻辑 | `AiChatScreen.kt` | T-05 | P2 | 编译通过；键盘弹出/收起时底栏与输入框正常 |

## Phase 4 — 质量与回归

| ID | 任务 | 涉及文件 | 依赖 | 优先级 | Definition of Done |
|---|---|---|---|---|---|
| T-19 | **硬编码色值清理与对比度核查**：替换已摸到的 `Color(0x…)`；深浅色下正文 ≥4.5:1、边框 ≥3:1；字体缩放 1.3× 不裁切 | 各页面 | T-07…T-18 | P1 | 编译通过；对比度抽查记录（AVD 截图或计算）；`grep -R "Color(0x" ui/"` 结果逐条确认或保留理由 |
| T-20 | **AVD 截图回归**：`Pixel_7a` 跑主流程（首页→详情→阅读器→返回；搜索；收藏；我的；下载），叠加空/错/载、深/浅色、字体缩放、宽屏，截图归档 | 无代码（截图放会话 SCRATCH，不入库） | T-19 | P0 | 截图清单逐项通过；失败项回填并修复 |
| T-21 | **构建与提交**：`:app:compileDebugKotlin`、`:app:testDebugUnitTest`、`:app:lintDebug`（可选）、`:app:assembleDebug`；按 Conventional Commits 提交到当前 worktree 分支（不推送、不新建分支） | 仓库 | T-20 | P0 | 命令输出贴出退出码 0；`git status` 无 APK/临时文件；提交信息符合 AGENTS.md 第 7 节 |

## 环境与命令（来自 AGENTS.md）

```powershell
$env:JAVA_HOME='F:\Android\jbr'
$env:ANDROID_HOME='F:\androidsdk'
$env:ANDROID_SDK_ROOT='F:\androidsdk'
$env:GRADLE_USER_HOME='F:\Android\gradle-home'
$env:ANDROID_AVD_HOME='F:\AVD'

.\gradlew.bat :app:compileDebugKotlin --console=plain
.\gradlew.bat :app:testDebugUnitTest --console=plain
.\gradlew.bat :app:assembleDebug --console=plain
```

**未验证（方案阶段）**：真机观感、AVD 截图、构建与测试均未执行（本轮没有业务代码改动）。本轮只验证了预览的 HTML 结构、内联 JS 语法与文件链接。

## 实施进度（2026-12-27，/PADO）

- **T-01 ~ T-14、T-18**：已实现；其中 T-01~T-04 与 T-05~T-14 主体已通过 `:app:compileDebugKotlin`。
- **T-15、T-16、T-19**：部分实现（CommonScaffold 与 Token 自动覆盖 20+ 页面；LocalSettingScreen 行样式已统一；其余设置页/自定义 Scaffold 页未逐一改造；硬编码色值仅剩 ColorPaletteScreen 红/绿/蓝滑块）。
- **T-17**：`readScreen/` 零代码改动；AVD 从详情进入阅读器无崩溃；未逐项手测缩放/亮度/自动翻页/章节切换。
- **T-20**：AVD 已运行并以 uiautomator 层级验证首页/收藏/下载/我的/详情/阅读器入口/搜索/宽屏侧栏/深色启动；`adb screencap` 输出全黑，无可用像素截图。
- **T-21**：`:app:compileDebugKotlin`、`:app:testDebugUnitTest`、`:app:assembleDebug` 均退出码 0；未自动提交（等待用户确认）。
- 详细命令、证据与偏离见 `docs/IMPLEMENTATION_LOG.md`。
