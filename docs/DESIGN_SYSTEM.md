# DESIGN SYSTEM — 发现漫画改版（已选定 Direction A）

> 通用质量基线以 /pa skill 的 `references/QUALITY_STANDARD.md` 与 `references/platforms/mobile-app.md` 为准，本文件只定义**项目级 Token、组件与页面规范**以及**对基线的增量/例外**。已选定 Direction A（2026-12-27）；若后续改选 B/C，需要重出颜色与密度两节，其余（间距、动效、状态、无障碍）通用。阅读器保持原项目实现，不在本规范范围内（DEC-09）。

## 1. 设计原则

1. **内容优先**：封面与标题是主体，界面 chrome 克制；强调色只给主操作、选中态与关键数字（60-30-10）。
2. **一套组件**：全应用只有一种海报卡（`ComicPosterCard`）、一种列表行（`ComicRowCard`）、一套状态视图。
3. **层级靠留白与字重，而非阴影**：内容卡 0 阴影 + 1dp hairline；只有浮层（底栏、操作条、Snackbar）允许 elevation。
4. **可点即可达**：所有触控目标 ≥48dp；拇指区放置主 CTA；状态不只靠颜色。
5. **动效有因**：只表达状态变化、层级与因果，统一从 `LocalAppMotion` 取值，系统关闭动画时立即切换。

## 2. 颜色 Token

### 2.1 语义表（浅色 / 深色）

| 语义 | 浅色 | 深色 | 用途 |
|---|---|---|---|
| background | `#F5F4F0` | `#0E0F11` | 页面底色（暖纸 / 近黑） |
| surface | `#FFFFFF` | `#14161A` | 卡片、底栏、操作条 |
| surfaceContainerLow | `#FBFAF8` | `#191C21` | 次级卡片/输入框 |
| surfaceContainer | `#F0EFEA` | `#1E2127` | 未选中 Chip、图标底 |
| surfaceContainerHigh | `#EAE8E2` | `#262A31` | 浮层/Hover |
| surfaceContainerHighest | `#E3E1DB` | `#303540` | 骨架、禁用底 |
| onSurface (ink) | `#14161A` | `#ECEDEF` | 主文字、图标 |
| onSurfaceVariant (ink2) | `#4C525B` | `#A7AEBA` | 正文次要、作者 |
| textTertiary（扩展） | `#666C76` | `#8A919D` | 11–12sp 元信息（≥4.5:1） |
| textDisabled（扩展） | `#9AA0A6` | `#5C636E` | 仅禁用态/装饰 |
| outline | `#8A9099` | `#8B909B` | 有意义的边界（≥3:1） |
| outlineVariant (line) | `#E3E1DA` | `#3A3F49`（≈白 12%） | 分隔线、卡片描边（浅色可用 28% alpha） |
| primary (brand) | `#C0442D` | `#F0A594` | 主按钮、选中态、强调数字 |
| onPrimary | `#FFFFFF` | `#4A1409` | 主色上的文字 |
| primaryContainer | `#F8E2DC` | `#5E2A1F` | 选中药丸底、空态插画底 |
| onPrimaryContainer | `#3A120B` | `#FFDAD2` | 容器上的文字/图标 |
| secondary | `#5A5D66` | `#C3C5CC` | 次强调 |
| secondaryContainer | `#E6E4E0` | `#3C3F46` | 次级按钮底 |
| tertiary | `#7A5B2E` | `#E2C38C` | 等级/金币等第三语义 |
| tertiaryContainer | `#F2E3C8` | `#57431F` | 等级徽标底 |
| error | `#B3261E` | `#F2B8B5` | 错误、退出登录 |
| errorContainer | `#F9DEDC` | `#8C1D18` | 错误底/图标底 |
| success（扩展，仅状态标签） | `#1D7A4C` / 底 `#E2F4EA` | `#7ED6A6` / 底 `#1B3A2A` | 下载完成等 |

- **对比度**：正文与小字用 onSurface / onSurfaceVariant / textTertiary，均 ≥4.5:1；`textDisabled` 不可承载关键信息；边框 ≥3:1 用 outline。
- **深色独立调校**：深色不复用浅色值，主色降饱和提亮到 `#F0A594`，禁用近黑 `#0E0F11` 而非纯黑 `#000`。

### 2.2 与现有主题机制的关系（DEC-05）

| 现有文件 | 改动 | 说明 |
|---|---|---|
| `ui/theme/Color.kt` | 替换 `background*/surface*/onSurface*/outline*/inverse*` 为 2.1 中性色；`primaryLight/Dark` 与容器改为上表 brand 值 | 所有预设与自定义色共用这套中性面 |
| `ui/theme/ColorPalette.kt` | **不改结构**：`buildLightScheme/buildDarkScheme` 已引用 Color.kt 的中性色 | 预设只覆盖 primary/secondary/tertiary/error 及容器 |
| `ui/theme/GTheme.kt` | `PRESET_COLORS_LIGHT/DARK` 中 `default` 首色改为 `0xFFC0442D` / `0xFFF0A594`；其余四项保持；`applyPaletteOverride` 与 `extendedColorSchemeFor` 不变 | 选「默认」时得到新品牌色；选其它预设仍按用户偏好着色 |
| 莫奈取色 | 不干预（系统动态色自带中性面） | 例外：莫奈模式下页面底色随壁纸，不保证暖纸底 |

- 扩展语义（success、徽标底、卡片描边）优先用 `MaterialTheme.colorScheme` 派生（`surface`、`outlineVariant.copy(alpha=…)`），必要时给 `ExtendedColorScheme` 加字段，**禁止**在业务代码写死色值（实施时清理 `ComicDetailScreen.kt`、`UserScreen.kt` 等已有硬编码 `Color(0x…)`）。

## 3. 字体与字阶（`Type.kt`）

沿用系统默认无衬线（Android 上中文回退 Noto Sans CJK），不打包字体文件。显式定义 `AppTypography`：

| M3 角色 | 字号 / 行高 (sp) | 字重 | 典型用途 |
|---|---|---|---|
| displaySmall | 28 / 34 | 700 | 精选大卡标题、详情 H2（窄屏可降到 22） |
| headlineMedium | 24 / 30 | 700 | 页面大标题（发现 / 收藏 / 我的 / 书架） |
| headlineSmall | 22 / 28 | 700 | 详情页标题、大卡标题 |
| titleLarge | 20 / 26 | 700 | 二级页顶栏标题、搜索框当前词 |
| titleMedium | 17 / 24 | 700 | 区块标题（正在热更 / 本周推荐 / 话数） |
| titleSmall | 15 / 20 | 700 | 卡片标题、列表行标题 |
| bodyLarge | 15 / 22 | 400 | 正文、说明 |
| bodyMedium | 14 / 20 | 400 | 默认正文、行内文字 |
| bodySmall | 13 / 18 | 400 | 次要说明、简介 |
| labelLarge | 13 / 16 | 600 | 按钮、Chip、按钮内文字 |
| labelMedium | 12 / 16 | 500 | 元信息、统计标签 |
| labelSmall | 11 / 14 | 500 | 卡片作者、徽标 |

- **等宽数字**：统计数字、页码、进度、章节序号统一 `fontFeatureSettings = "tnum"`（提供 `TextStyle.tabular` 扩展或 `LocalTextStyle` 组合），防止切换时数字跳动。
- **单行策略**：卡片标题 1 行 + Ellipsis；作者 1 行；简介默认 2 行折叠；标签超出收口为 `+N`。
- **字体缩放**：所有固定高度容器（章节格、列表行）用 `heightIn(min = …)` 而非死高，1.3× 字体下不裁切主操作。

## 4. 形状、间距与尺寸（新增 `Spacing.kt`）

**形状（`Shape.kt`）**：extraSmall 6dp · small 10dp · medium 16dp · large 20dp · extraLarge 28dp。
专用圆角：封面 10dp（大封面 14–16dp）· 搜索框 12dp · 按钮 14dp · 主按钮（详情/卡片 CTA）14dp · Chip/药丸 999 · Sheet 顶部 28dp。

**间距（4 的倍数）**：`xs=4, sm=8, md=12, lg=16, xl=20, xxl=24, section=32`。
- 页面水平内边距 **16dp**；网格 gutter **12dp**（水平 10–12dp）；卡片内边距 14–16dp；区块之间 16–20dp；图标与文字间距 6–8dp。

**尺寸**
| 项 | 值 |
|---|---|
| 最小触控目标 | 48 × 48dp（含图标按钮的隐形点击区） |
| 图标 | 24（默认）· 22（底栏/工具栏/操作条）· 20（列表前导）· 18（按钮内）· 16（小指示/箭头） |
| 顶栏 | 56dp（大标题页可 64dp） |
| 搜索框 | 46dp（行内边距 12dp） |
| 主按钮 / 次按钮 | 48dp / 44dp（小号 38dp） |
| Chip | 34–36dp 高 |
| 底部导航 | 64dp + navigationBars inset；图标 22–24dp，标签 labelSmall |
| 列表行 | 56dp（设置/菜单）· 112–116dp（漫画行） |
| 章节格 | 42–44dp（2 列）· 40dp（3 列） |
| 封面比例 | 3:4（海报）· 68×92（列表行缩略图）· 104×140（详情封面） |

**海拔与描边**：内容卡 `elevation = 0` + 1dp 描边（浅色 `outlineVariant`，深色 8–12% 白）；底部导航/操作条 `surface` + 1dp 顶部分隔；仅浮层（Snackbar、Dialog、悬浮按钮）用 tonalElevation 3 + shadow 6。禁止给列表卡片加重阴影。

**动效（沿用 `AppMotion.kt`）**
| 场景 | 时长 / 曲线 | 来源 |
|---|---|---|
| 卡片按压反馈 | 100ms scale 0.975 | 现有 `Comic` 的 press 动画，保留 |
| 页面 push / pop | `AppMotionPolicy.push*/pop*` | 现有 |
| Tab 切换 | `tabEnter/tabExit`（Fade Through） | 现有 |
| 控件状态（选中、着色、页码） | `enterMs/exitMs`（240/140ms，随系统缩放） | 现有 `LocalAppMotion` |
| 阅读器工具栏显隐 | 180ms 透明度过渡 | 新增常量放 `AppMotion` |
| 浮层/Sheet | 进入 250ms / 退出 200ms | 新增常量放 `AppMotion` |
系统 `ANIMATOR_DURATION_SCALE == 0` 时全部立即切换（`motion.enabled = false` 分支）；禁止在业务页面写死时长。

## 5. 组件规范（`ui/components/`）

> 阅读器相关控件（`ReadSideBar`、`ReaderExitButton`、`ToolsBar`、`Tip` 等）保持原项目实现，不在本规范内（DEC-09）。

| 组件 | 状态 | 规格要点 | 无障碍 |
|---|---|---|---|
| `AppBottomBar`（改 `BottomNavigationBarComponent`） | default / selected / pressed / disabled | 固定 M3 NavigationBar；4 项（AI 开启时 5 项）；选中 = 56×30dp 药丸 `primaryContainer` + `primary` 图标 + 加粗标签；labelSmall | 每项 `contentDescription`=标签；`selected` 语义；`role=Tab` |
| `AppTopBar`（`CommonScaffold` 内） | default / scrolled | 高 56dp；返回 IconButton 48dp；标题 titleLarge；背景 `surface`，滚动后 `surfaceContainer` | 返回 `contentDescription="返回上一页"` |
| `TabHeader`（首页/我的大字标题） | default | 发现（字标 24sp w800）或无标题；我的=「我的」24sp | 作为标题语义 `heading()` |
| `AppSearchField` | empty / focused / disabled | 46dp，圆角 12dp，`surface` + 1dp `outlineVariant`；左搜索图标 20dp；占位 `onSurfaceVariant` | 占位即无障碍标签；右侧独立按钮（提取码/筛选）各自 48dp |
| `CategoryTabs` | selected / unselected | 高 46dp；文字 15/16sp；选中加粗 + 3dp×18dp `primary` 指示条；横向滚动；尾部排序按钮 | `role=Tab`，`selected` |
| `SectionHeader` | default / with-count / with-action | titleMedium 17sp + 可选计数（labelMedium） + 右侧 13sp 动作 | 动作按钮 48dp 触控 |
| `ComicPosterCard`（重写 `Comic.kt`） | default / pressed / selected(编辑) / 缺图 | 3:4 封面 10dp 圆角；标题 titleSmall 13sp 1 行；作者 labelSmall 11sp；可选角标（热度/新）；按压 scale 0.975；无边线（网格间隙分组） | `contentDescription="作品名，作者"` |
| `ComicRowCard` | default / pressed | 68×92 封面 + 标题 15sp + 作者 12sp + ≤2 标签 + 一行等宽数字（阅读/喜欢/评论） | 合并语义为单按钮 |
| `RankRow` | 1st / default | 序号 24sp w800 等宽（第 1 名 `primary`）；46×60 封面；标题 + 小字；右侧阅读量 | `contentDescription="第 N 名，作品名"` |
| `PrimaryCtaButton` | default / pressed / disabled / loading | 高 48dp，圆角 14dp（详情底栏可 14dp，胶囊场景 999）；labelLarge 15sp w700；loading 时禁用点击并显示 `CircularProgressIndicator` 20dp | 禁用用 `disabled()` |
| `IconActionButton`（详情底栏） | default / selected（已收藏/已喜欢） / pressed / disabled | 52×48dp，图标 22dp + 10sp 标签；选中用 `primary` 图标 + 文案变「已收藏」 | `contentDescription` 随状态变 |
| `BottomActionBar` | 常驻 | 高 64dp + navigationBars inset；`surface` + 1dp 顶分隔；左侧 4 个 `IconActionButton`，右侧主按钮 `weight(1f)` | — |
| `ChapterTile` | default / read / current / disabled | 高 42–44dp，圆角 10dp；`surfaceContainer` 底；已读：勾号 + 文字降级；当前：`primaryContainer` 底 + `primary` 文字；格间距 8dp | `contentDescription="第 N 话，已读/当前"` |
| `StateViews`（新增） | Loading / Empty / Error | **Loading**：`ComicSkeleton`/`TabSkeleton` 重绘为 1.3s shimmer（`motion.enabled=false` 时静态 tonal 块），骨架与真实布局同高避免跳动；**Empty**：108dp 方底图标 + 标题 + 说明 + 可选按钮；**Error**：72dp 圆形 `errorContainer` 图标 + 文案 + 重试按钮 48dp | 错误态 `liveRegion()"Assertive"`；重试按钮 label 明确（「重新加载」） |
| `LoadMore` | loading / error+retry / end | 列表尾部；end 文案 12sp `textTertiary`；error 带重试按钮 | 重试按钮 48dp |
| `Toast` | — | 继续走 `ToastManager` / `AppToastHost`，只改配色与圆角，不新增第二套 | `liveRegion` 由现有实现负责 |
| Dialog / Sheet | — | 沿用 M3 `AlertDialog`/`ModalBottomSheet` 与现有 `SelectDialog`、`ChapterSelectionDialogs`、`FolderPickerSheet`；统一 28dp 顶部圆角、titleLarge 标题、48dp 按钮 | 保留现有语义 |

## 6. 页面级规范

### 6.1 Tab 壳（`TabScreen.kt`）
- 结构：`Box { NavHost(weight 1f) ; AppBottomBar(align BottomCenter) }`，宽屏 ≥700dp 改为 `Row { NavigationRail ; NavHost(weight 1f) }` 且不显示底栏。
- 底栏不参与内容布局，页面列表 `contentPadding.bottom = AppBottomBarHeight + navigationBars inset + 16dp`（用统一常量/CompositionLocal 提供，取代 `LocalTabFloatingChrome`）。
- 底栏在「AI 聊天键盘弹出」时按现有逻辑隐藏（沿用 `imeVisible` 判断）。
- 移除 `TabChromeState` 的滚动收起联动；相关常量（`ChromeCapsuleHeight`、`ChromeCapsuleBottomMargin`、`LocalTabFloatingChrome`）在全部引用清理后删除，避免双份留白计算。

### 6.2 首页（`HomeScreen.kt`，LazyVerticalGrid）
```text
[全宽 item] 页头：发现(24sp w800)        [签到] [下载]        ← 随内容滚走
[全宽 item] 搜索栏 46dp + 提取码按钮                          ← 随内容滚走
[吸顶 item] 分类文字 Tab（横向滚动）+ 排序按钮                ← stickyHeader
[全宽 item] 精选大卡 200dp（当前分类首条；封面渐变 + 标题 + 开始按钮 + 分页点）
[网格 item] 3 列海报卡（受 localSetting.homeGridColumns 控制列数）
[全宽 item] 「本周推荐」横轨（首屏 6 张之后插入；weekData 有数据才显示，固定高度防跳动）
[网格 item] 后续分页海报
[全宽 item] 加载更多 / 到底文案
```
- 空态：`StateViews.Empty`（「当前分类暂无漫画」+ 过滤说明 + 「去设置看看」）；错误：`ErrorState`（重试 → `getHomeComic(forceRefresh = true)`）；骨架：搜索条 + Tab + 大卡 + 6 张卡。
- **保持不变**：分类横滑切页手势、分类排序弹窗、屏蔽标签过滤、下拉刷新、`ScrollToTopButton`、分页触发距离（`HOME_LOAD_MORE_DISTANCE`）、`showComicIdAsSubtitle`。

### 6.3 漫画详情（`ComicDetailScreen.kt`）
- 顶栏：返回 48dp + 标题（滚动后显示） + 下载图标；内容区 `padding(h=16)`。
- 头部：封面 104×140（圆角 12，点击可看大图，沿用 `ComicCoverImage` 长按复制）+ 标题 headlineSmall + 作者 bodyMedium + 三组等宽统计（阅读/喜欢/评论）。
- 主 CTA：全宽 48dp「开始阅读 · 第 1 话」/「继续阅读 · 第 N 话」（按 `readHistory` 记忆）。
- 标签：FlowRow，每枚 12sp，展示前 4–6 枚 + `+N`（点击进 `comicSearchResult` 或榜单）；长按屏蔽标签逻辑保留。
- 简介（2 行展开）、话数卡（2 列，当前话高亮，全部话数 → `comicChapter`）、相关推荐（`comicRelate`）。
- 底栏：喜欢 / 收藏 / 下载 / 评论 + 主按钮；保留收藏夹弹窗、章节多选缓存弹窗、登录校验、`PullToRefreshBox`；≥600dp 仍为双栏（左封面、右信息）。

### 6.4 收藏 / 我的 / 搜索 / 榜单 / 下载 / 设置
- **收藏**：大标题「收藏」+ 多选按钮 → 收藏夹胶囊（全部/各文件夹/新建）→「继续阅读」条（若接入 `readHistory`）→ 3 列海报网格 → 编辑态复选；空态 `StateViews.Empty`（去首页逛逛）。
- **我的**：个人卡（头像 64 + 用户名 + Lv/经验条 + 四格数据）；未登录卡（提示 + 「点击登录」按钮，同位置）；分组「我的内容」「应用」用 56dp 行 + 34dp 浅底图标 + 右侧箭头；退出登录用 `error` 色。
- **搜索**：`AppSearchField` 自动聚焦；历史/热门词胶囊；结果网格用 `ComicPosterCard`；空结果用 `EmptyState`（「没有找到相关作品」）。
- **榜单**：`CommonScaffold` + 周期 FilterChip（日/周/月）+ 排行行（`RankRow`）+ 骨架/错误。
- **下载（Tab 内嵌）**：顶部「下载」+ 批量按钮；行内封面 44×58 + 标题 + 进度说明 + 4dp 进度条 + 暂停/继续或完成标签；空态 `EmptyState`。
- **设置入口（`LocalSettingScreen`）**：分组标题 12sp w700 `textTertiary`；行高 56dp；不改任何设置项与回调。

### 6.5 阅读器（保持原项目实现，不改动 —— DEC-09）
- **范围**：`readScreen/` 下 `ComicReadScreen`、`ReadSideBar`、`ReaderExitButton`、`ToolsBar`、`Tip`/`TipCloseButton`、`ComicPageRead`/`ComicScrollRead`/`ComicSeam*`、`ReaderZoomState`、`ReaderBrightness`、`ReaderAutoPageTurn` 等全部保持现有实现，**不做布局、组件、样式或逻辑改动**（T-17 仅做回归验证）。
- **现有结构（供核对，非改版目标）**：页面区铺主题 `background`；左上角 24dp 圆角「退出阅读」按钮（`surfaceContainerHigh` 90%）；左侧 82dp 竖条（收藏 / 缓存 / 评论 / 自动翻页 / 章节，圆角 28dp、`surfaceContainerHigh` 92%、阴影 14dp）；底部工具卡片（圆角 28dp、`surfaceContainerHigh`、elevation 6dp，含 上一章 / 页码 / 百分比 / 下一章、亮度按钮与滑块、自绘 44dp 进度条）；工具栏显隐由 `isShowToolbar` 控制并联动状态栏显隐；首次阅读提示 `Tip`。
- **主题继承（DEC-13）**：阅读器现有实现全部读取 `MaterialTheme.colorScheme` / `typography`，因此新 Token 生效后颜色与字阶会自动跟随（如工具栏卡片底变成新 `surfaceContainerHigh`、进度条用新 `primary`）。这是全局主题传播结果，不需要也不应该为此修改阅读器代码。
- **验证**：回归阶段手测在线/离线阅读、翻页（scroll/page/tap）、缩放与还原、亮度、章节切换、自动翻页、首次提示关闭，确认与改动前一致。

## 7. 对通用质量基线的增量与例外

**增量（项目特有要求）**
- 统计数字、页码、进度统一 `tnum` 等宽数字；
- 深色色板独立调校（2.1 表），不直接反转浅色；
- 底部导航/操作条统一加 `navigationBars` inset；所有页面底部内容不被底栏遮挡；
- 卡片统一「0 阴影 + hairline」；仅浮层用 elevation；
- 新增/修改的可见文案写入 `res/values/strings.xml`（DEC-11）。

**例外（基线要求在此项目不适用或偏离，附理由）**
1. **莫奈取色**：中性面跟随 Android 12+ 动态色，不保证暖纸底——用户主动选择的结果，记为例外而非缺陷。
2. **不新增 Compose UI 单测**：页面强依赖 Koin 与网络（AGENTS.md 第 6 节）；本次不改纯逻辑，验收以 AVD 截图 + 代码走查为主。
3. **既有硬编码文案不批量迁移**：改动面控制；仅新增/修改文案入 `strings.xml`。
4. **阅读器保持原项目实现**：不改布局与交互，仅随 `MaterialTheme` 继承新 Token（DEC-09 / DEC-13）；其配色不再按本规范的「新卡片/新工具栏」套用。
5. **宽屏沿用 NavigationRail**：≥700dp 用现有侧栏模式，不做双栏列表/平行窗格。
6. **HTML 预览与真机渲染差异**：预览用 CSS 模拟封面、字体为系统栈，真机字形与封面加载以实际截图为准。

## 8. 无障碍与边缘态清单（实现自检用）

- 可点元素 `contentDescription` 或合并语义；图标按钮必须有标签；Tab/导航项有 `selected` 语义。
- 空/错/载 / 无网络 / 屏蔽标签过滤全部 / 未登录 / 已读章节 / 缺图 均有明确状态与下一步动作。
- 字体缩放 1.3×：卡片标题 1 行省略、按钮不换行、列表行用 `heightIn`。
- 深/浅色下正文对比度 ≥4.5:1；选中态同时用形状/字重/图标染色表达，不仅靠颜色。

## 9. 实施后差异记录（2026-12-27，/PADO）

1. **底部导航实现**：使用自定义 64dp Row + M3 `NavigationBarItem`（而非 `NavigationBar` 容器，因其默认高度 80dp），保留 M3 选中药丸指示器、`Role.Tab` 语义与 48dp 触控；`NavigationBarItem` 默认药丸尺寸与设计 56×30dp 略有出入。
2. **顶部栏**：`CommonScaffold` 采用自定义 56dp Row（statusBarsPadding）而非 M3 `TopAppBar`，以满足 56dp 高度；详情页保留 M3 `TopAppBar` + scrollBehavior。
3. **本周推荐数据**：`WeekData` 不含漫画列表，首页横轨使用现有 `weekComicPager`（既有接口）；无数据/失败时整块收起；「每周推荐」入口保留在「正在热更」区块动作中。
4. **详情页**：底栏移除「相关」与「章节」按钮，分别由「相关推荐 · 更多」与话数卡「全部话数」承接；正文新增全宽主 CTA。
5. **阅读器**：零代码改动，颜色/字阶随 `MaterialTheme` 继承新 Token（DEC-13）。
6. **文案资源**：共享组件已接入 `strings.xml`；重写页面的内联文案沿用仓库既有硬编码风格，未全量迁移。
7. **未迁移页面**：Login/SignIn/Welcome/DownloadComicDetail 保留自定义 Scaffold，仅继承 Token。
