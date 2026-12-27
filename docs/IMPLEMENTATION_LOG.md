# IMPLEMENTATION LOG — 发现漫画 UI/UX 改版（Direction A）

> 执行入口：/PADO（2026-12-27）。方案包：docs/PROJECT_PLAN_INDEX.md（Plan version 2，Status approved）。
> 环境：JAVA_HOME=F:\Android\jbr、ANDROID_HOME=F:\androidsdk、GRADLE_USER_HOME=F:\Android\gradle-home、ANDROID_AVD_HOME=F:\AVD；AVD Pixel_7a（1080×2400）。

## 1. 开始状态

- 基线编译：`gradlew.bat :app:compileDebugKotlin --console=plain` → BUILD SUCCESSFUL（38s，FROM-CACHE）。
- 工作区干净（HEAD `0fad8c2 docs(pa): 落地 UI/UX 改版方案包 v2（Direction A）`），分支 `pi-desktop/0436a42f0c9f`。

## 2. 实施摘要

| 任务 | 状态 | 摘要 |
|---|---|---|
| T-01 Token | 已完成 | Color.kt 重定暖纸/近黑中性面与默认品牌色（浅 #C0442D / 深 #F0A594）；Type.kt 显式字阶 + `TextStyle.tabular`；Shape.kt 6/10/16/20/28；新增 Spacing.kt（AppSpacing/AppSizes/AppRadius/AppBottomBarHeight）；GTheme 默认预设主色同步；ExtendedColorScheme 增加 success/textTertiary/textDisabled 字段（带默认值，API 兼容）。 |
| T-02 状态组件 | 已完成 | 新增 StateViews.kt（EmptyState/ErrorState/ComicGridSkeleton）；ComicSkeleton/TabSkeleton 重绘为同高骨架；shimmer 尊重 LocalAppMotion（关闭时静态）；LoadMore 统一文案与重试按钮。 |
| T-03 卡片组件 | 已完成 | 新增 cards/ComicPosterCard、ComicRowCard、RankRow；Comic.kt 变为 ComicPosterCard 薄包装（签名不变）；新增 SectionHeader、CategoryTabs、AppSearchField（只读 + 输入两种）、PrimaryCtaButton、IconActionButton、BottomActionBar、ChapterTile；ComicCoverImage 增加 cornerRadius 参数（默认 10dp）。 |
| T-04 CommonScaffold | 已完成 | 自定义 56dp 顶栏（statusBarsPadding）、48dp 返回按钮、titleLarge、surface 背景、Scaffold background 容器色。 |
| T-05 Tab 壳 | 已完成 | BottomNavigationBarComponent 改固定 4 项底栏（首页/收藏/下载/我的；showAiEntry 时 AI 为第 2 项），选中 pill + 加粗标签；TabScreen 新增 download destination，DownloadScreen 新增 `useScaffold: Boolean = true`；新增 `LocalTabBottomContentPadding` 取代 `LocalTabFloatingChrome`；删除 TabChrome.kt；TabHeader 改为 24sp w800 大标题。 |
| T-06 宽屏 | 已完成 | ≥700dp 走 NavigationRailComponent（新增下载项、primaryContainer 指示器、选中加粗标签、无底栏），Tab 页面底部留白为 0。 |
| T-07 首页 | 已完成 | 页头（发现 + 签到/下载图标）、46dp 搜索栏 + 提取码、吸顶分类文字 Tab + 排序、200dp 精选大卡、3 列海报网格、本周推荐横轨（首屏 6 张后插入，无数据收起）、空/错/载统一；保留分类滑动/排序/屏蔽过滤/分页/下拉刷新/回到顶部/showComicIdAsSubtitle。 |
| T-08 详情 | 已完成 | 104×140 封面头部 + 三组等宽统计、全宽主 CTA（开始/继续阅读 · 第 N 话）、标签分组 +N 展开、简介 2 行折叠、2 列话数卡（当前话高亮/已读）、相关推荐横轨、固定底部操作条（喜欢/收藏/缓存/评论 + 主按钮）；保留收藏夹弹窗、章节多选缓存弹窗、登录校验、下拉刷新、≥600dp 双栏。 |
| T-09 章节/相关 | 已完成 | ComicChapterScreen 使用 ChapterTile（4 列）、EmptyState/ErrorState，新增 comicId 参数用于重试；ComicRelateListScreen 使用新卡片与三态。 |
| T-10 搜索 | 已完成 | ComicSearchScreen 改用 CommonScaffold + AppSearchInputField + SectionHeader + EmptyState；ComicSearchResultScreen 汇总/筛选卡改 hairline 卡、错误/空态使用 ErrorState/EmptyState。 |
| T-11 榜单/每周 | 已完成 | ComicRankingScreen 改单列 RankRow（序号等宽、第 1 名 primary），周期 FilterChip 统一配色，骨架/错误态；ComicWeekRecommendScreen 使用 ComicGridSkeleton/ErrorState/EmptyState，网格间距统一。 |
| T-12 收藏 | 已完成 | 底部留白改 LocalTabBottomContentPadding；标题「收藏」；网格 16dp 边距 + 10dp gutter + 14dp 行距；空态文案；CollectToolbar 搜索框/背景/图标样式统一。 |
| T-13 我的 | 已完成 | 大标题「我的」、个人卡（64 头像 + 等级/经验条 + 四格等宽数据）、分组卡（surface + hairline）、未登录卡、退出登录 error 色、底部留白。 |
| T-14 下载 | 已完成 | Tab 内嵌形态（useScaffold=false 时自带「下载」大标题）、底部留白、EmptyState；下载行改 surface + hairline、44×58 封面、完成标签用 success 语义色。 |
| T-15 其他页面套壳 | 部分完成 | CommonScaffold 升级自动覆盖 20+ 二级页；Login/SignIn/Welcome/DownloadComicDetail 仍保留各自 Scaffold（仅继承新 Token），未逐一重排。 |
| T-16 设置行样式 | 部分完成 | LocalSettingScreen 分组标题/卡片/行/图标底/分割样式统一（不改回调）；其余设置页仅继承新 Token。 |
| T-17 阅读器回归 | 已验证零改动 | `git diff --stat -- ui/screens/readScreen` 为空；AVD 从详情进入阅读器无崩溃；未逐项手测缩放/亮度/自动翻页/章节切换。 |
| T-18 AI 壳层 | 已完成（代码） | TabScreen 在 AI 页且底栏显示时为输入区预留底栏高度；键盘弹出隐藏底栏逻辑保留；未在 AVD 开启 AI 入口验证。 |
| T-19 色值清理 | 部分完成 | ui/screens 下仅剩 ColorPaletteScreen 的 RGB 滑块语义色（红/绿/蓝，保留理由）；对比度与 1.3× 字体未实测。 |
| T-20 AVD 截图 | 受阻 | AVD 已启动并安装 Debug APK；uiautomator 层级验证通过；`adb screencap` 在 swiftshader 模拟器下输出全黑 PNG（15580 B），未获得可用像素截图。 |
| T-21 构建与提交 | 构建通过 / 未提交 | compileDebugKotlin、testDebugUnitTest、assembleDebug 均退出码 0；按 /PADO 安全边界未自动提交，等待用户确认。 |

## 3. 验证命令与结果

| 检查 | 命令 | 结果 |
|---|---|---|
| 编译 | `gradlew.bat :app:compileDebugKotlin --console=plain` | BUILD SUCCESSFUL（exit 0） |
| 单测 | `gradlew.bat :app:testDebugUnitTest --console=plain` | BUILD SUCCESSFUL（exit 0） |
| Debug APK | `gradlew.bat :app:assembleDebug --console=plain` | BUILD SUCCESSFUL（exit 0），安装成功 |
| 阅读器零改动 | `git diff --stat -- .../ui/screens/readScreen` | 空输出 |
| 残留引用 | grep `LocalTabFloatingChrome|ChromeCapsule|TabChromeState` | 0（TabChrome.kt 已删除） |
| 硬编码色值 | grep `Color(0x` in ui/screens | 仅 ColorPaletteScreen 红/绿/蓝滑块 |

## 4. AVD 运行验证（Pixel_7a，1080×2400）

- 首页：uiautomator 观察到「发现」「搜索作品、作者或标签」「提取码」「精选推荐 / 最新上架 / 本周热门 / 本月热门 / 最多喜欢」「本周精选」「正在热更」「本周推荐」「查看全部」及 3 列海报、底部「首页 / 收藏 / 下载 / 我的」。
- 底部导航：点击「收藏」显示未登录占位（「登录后可查看收藏、历史与签到」「去登录」）；点击「下载」显示 Tab 内嵌标题「下载」+「暂无缓存任务」；点击「我的」显示「我的」「我的内容」「应用」等分组。
- 详情：点击首页精选大卡进入详情，观察到封面 JM 标签、标题、阅读/喜欢/评论、主 CTA「开始阅读 · 第 1 话」、内容信息/标签 +22、简介/展开、底部收藏/缓存/开始阅读。
- 阅读器：点击主 CTA 进入阅读页，窗口焦点仍为 MainActivity，无 FATAL/AndroidRuntime 崩溃；阅读器页面为图片页，uiautomator 无文本属预期。
- 搜索：首页搜索栏进入「搜索」页，观察到输入框占位、搜索历史、清空与历史词胶囊。
- 宽屏：`wm size 1600x2560; wm density 320`（800dp）后重启，导航项纵向排列于 x≈58，内容从 x≈192 开始，无底部栏；随后恢复 `wm size reset; wm density reset`。
- 深色：`cmd uimode night yes` 重启后 MainActivity 保持前台、无崩溃；随后恢复 night no。
- 截图：`adb screencap` 输出全黑（像素采样 0,0,0），截图文件在会话 SCRATCH（home.png 等，均 15580 B），不作为视觉证据。

## 5. 方案偏离与说明

1. **本周推荐数据源**：`WeekData` 仅含期数/分栏元数据，不含漫画列表；首页横轨使用现有 `getWeekData()` + `weekComicPager`（既有接口），未新增接口；数据为空/失败时整块收起。
2. **每周推荐入口**：为在横轨收起时仍可达，首页「正在热更」区块右侧动作保留为「每周推荐」。
3. **详情底栏**：按设计移除「相关」图标与「章节」次按钮；相关入口由「相关推荐 · 更多」承接，章节入口由话数卡「全部话数」承接，功能不丢。
4. **TabChrome 删除**：`TabChrome.kt` 已删除，`LocalTabFloatingChrome` 全部替换为 `LocalTabBottomContentPadding`。
5. **文案资源**：新增共享组件（LoadMore/StateViews/CommonScaffold/AppSearchField/BottomNavigationBar/TabScreen）已接入 `strings.xml`；重写页面的内联文案仍沿用仓库既有硬编码风格，未全量迁移（AC-11 部分通过）。
6. **未迁移页面**：Login/SignIn/Welcome/DownloadComicDetail 等自定义 Scaffold 页面未改造成 CommonScaffold，仅随 Token 更新外观。
7. **截图受限**：模拟器 screencap 全黑，未完成像素级视觉审查；结构审查依赖 uiautomator 层级与代码走查。

## 6. 共存调试包（2026-12-27）

- 新增 `coexist` buildType（继承 debug）：`applicationIdSuffix = ".coexist"`、`versionNameSuffix = "-coexist"`、debug 签名；默认 debug/release 的 `applicationId` 保持 `jmcomicoi.net` 不变。
- 新增 `app/src/coexist/res/values/strings.xml`，应用名显示「发现漫画 · 共存调试」。
- 构建：`.\gradlew.bat :app:assembleCoexist --console=plain` → BUILD SUCCESSFUL；产物 `app/build/outputs/apk/coexist/jm-mobile_v1.3.0_0fad8c2_coexist.apk`（28.85 MB）。
- 校验：`aapt dump badging` 显示 `package: name='jmcomicoi.net.coexist' versionName='1.3.0-coexist'`、`application-label:'发现漫画 · 共存调试'`；apksigner 为 Android Debug 证书。
