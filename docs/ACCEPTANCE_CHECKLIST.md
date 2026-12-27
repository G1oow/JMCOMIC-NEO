# ACCEPTANCE CHECKLIST — 发现漫画 UI/UX 改版

> 对照 /pa skill 的 `references/QUALITY_STANDARD.md` 与 `references/platforms/mobile-app.md` 逐项记录。方案交付时（2026-12-27）所有实现类验收项为「未验证」；/PADO 实施后已回填状态，详见 §3。

## 1. 验收项

| ID | 验收条件 | 可观察行为 / 证据 | 验证方式 | 对应任务 | 状态 |
|---|---|---|---|---|---|
| AC-01 | 壳层导航 | 固定底栏 4 项（AI 开启时 5 项），选中项有药丸指示与加粗标签；无悬浮胶囊遮挡；≥700dp 显示左侧 NavigationRail 且无底栏；所有 Tab 页滚动到底时最后一项不被底栏/手势区遮挡 | AVD 截图（首页/收藏/下载/我的 + 宽屏）+ 代码走查 `TabScreen.kt`/`BottomNavigationBarComponent.kt` | T-05、T-06 | Pass（窄屏 4 项底栏 + 宽屏侧栏 AVD 层级验证；AI 可选入口未开启验证） |
| AC-02 | 首页结构与三态 | 首页包含：页头（发现 + 签到/下载）、搜索栏 + 提取码、吸顶分类 Tab、精选大卡、3 列海报、本周推荐横轨（有数据才显示）、到底提示；加载（骨架与真实布局同高）、空（含说明与「去设置看看」）、错误（含「重新加载」按钮）均可复现且可重试 | AVD 截图 ×3 状态 + 点击重试 + 代码走查 `HomeScreen.kt` | T-07 | Partial（正常态结构 AVD 验证；空/错态代码实现，未在 AVD 强制复现） |
| AC-03 | 首页功能不回退 | 分类切换（点击与横向滑动）正常；分类排序弹窗可改顺序；屏蔽标签过滤生效；分页到底自动加载不重复不崩溃；下拉刷新与「回到顶部」按钮可用 | AVD 手测 + 对比改动前行为 | T-05、T-07 | Partial（分类/屏蔽过滤/分页代码保留，未逐项手测排序与滑动手势） |
| AC-04 | 漫画详情 | 头部（封面/标题/作者/三组统计）、主 CTA（开始/继续阅读）、标签、简介、话数卡（当前话高亮、全部话数进入章节页）、相关推荐、固定操作条（喜欢/收藏/下载/评论 + 主按钮）；收藏夹弹窗、章节多选缓存弹窗、登录校验均保持；≥600dp 双栏不破版 | AVD 截图（手机 + 宽屏）+ 逐项点击 + 代码走查 `ComicDetailScreen.kt` | T-08 | Partial（详情头部/CTA/标签/话数/操作条 AVD 验证；弹窗与宽屏未逐项手测） |
| AC-05 | 章节 / 搜索 / 榜单 | 章节页与相关列表套新组件；搜索输入、历史/热门词、结果分页与空结果态正常；榜单日/周/月切换与筛选正常；三页均有 加载 / 空 / 错 态 | AVD 手测 + 截图 + 代码走查 | T-09、T-10、T-11 | Partial（搜索页 AVD 验证；章节/相关/榜单代码完成未逐页手测） |
| AC-06 | 收藏 / 我的 | 收藏夹胶囊切换、新建/重命名/删除收藏夹、批量取消收藏、编辑多选正常；未登录进收藏显示登录占位；我的页个人卡显示真实字段（等级/经验/金币/收藏上限），分组入口全部可跳转；未登录卡片与已登录同位置 | AVD 手测（登录与未登录两种状态）+ 截图 | T-12、T-13 | Partial（收藏未登录占位 AVD 验证；登录态收藏夹/我的真实字段未手测） |
| AC-07 | 下载 | 下载以一级 Tab 展示（无返回箭头、底部留白正确）；行内进度、暂停/继续、完成标签正确；下载详情页与原有下载/删除行为不变 | AVD 手测 + 代码走查 `DownloadScreen.kt`（新增 `useScaffold`） | T-05、T-14 | Partial（下载 Tab 内嵌与空态 AVD 验证；进度/暂停/完成态未手测） |
| AC-08 | 主题兼容 | 浅色、深色、5 套预设、莫奈取色（Android 12+）、自定义色均可切换且不崩溃；默认预设呈现新品牌色；深色下正文对比度 ≥4.5:1、边框 ≥3:1 | AVD 逐项切换截图 + 抽查对比度 | T-01、T-19 | Partial（默认浅色 AVD 验证、深色启动无崩溃；5 预设/莫奈/自定义未逐项切换） |
| AC-09 | 字体缩放 | 系统字体 1.3× 时：卡片标题单行省略、按钮文字不换行、列表行不裁切主操作、章节格文字不溢出 | AVD 修改字体大小截图 | T-19 | 未验证（未做 1.3× 字体缩放测试） |
| AC-10 | 无障碍 | 底栏/导航项、图标按钮、卡片、章节格均有可读的 `contentDescription` 或合并语义；TalkBack 下可读出「首页/收藏」与选中态；错误态有可聚焦的重试按钮 | TalkBack 手测 + 代码走查 | T-05、T-07、T-08、T-19 | Partial（底栏/卡片/章节格已补语义与 contentDescription；TalkBack 未手测） |
| AC-11 | 文案资源 | 新增/修改的可见文案写入 `res/values/strings.xml`；未触碰的既有硬编码保持不变（例外记录在 DESIGN_SYSTEM §7） | `git diff` 走查 | T-07…T-18 | Partial（共享组件文案已入 strings.xml；重写页面内联文案沿用仓库既有硬编码风格，未全量迁移） |
| AC-12 | 阅读器保持原项目实现、零改动且不回退 | `readScreen/` 目录无任何代码改动（`git diff --stat` 为空）；在线/离线阅读、翻页（scroll / page / tap）、缩放与还原、亮度、章节切换、自动翻页、首次提示关闭均与改动前一致；阅读器工具栏/侧栏/退出按钮布局未变，配色按 DEC-13 随 `MaterialTheme` 继承新 Token | `git diff --stat` + AVD 手测（在线 + 离线）+ 改动前后截图对比 | T-17 | Pass（零改动）+ Partial（阅读器可进入无崩溃；缩放/亮度/自动翻页/章节切换未逐项手测） |
| AC-13 | 构建与测试 | `:app:compileDebugKotlin` 与 `:app:testDebugUnitTest` 退出码 0；`:app:assembleDebug` 产出 APK；`git status` 无密钥/APK/临时文件 | 命令输出 | T-21 | Pass（compileDebugKotlin / testDebugUnitTest / assembleDebug 均 exit 0；git status 无 APK/临时文件） |
| AC-14 | 预览一致性 | 实现后的主流程布局与已选定方向 `design-previews/direction-a.html`（v2）屏幕流一致；阅读器屏为原项目实现的原样复刻，实现时同样不得改动现有阅读器；凡与预览有差异（字体、封面、真实数据字段、Token 继承导致的阅读器配色变化）均在交付说明列出 | 人工比对 AVD 截图与预览 | 全部 | Partial（主流程结构与 Direction A 对齐；screencap 全黑，无像素级比对） |

**不适用 / 降级说明**
- 自动化 UI 测试：N/A —— AGENTS.md 第 6 节明确 Compose 页面不做 UI 单测（依赖 Koin 与网络），以 AVD 手动验证替代。
- SEO / 浏览器视口 / Core Web Vitals：N/A —— 本项目是 Android 原生应用。
- 真机厂商差异（MIUI 等后台策略、部分 ROM 字体）：未覆盖，列入交付说明的「未验证范围」。

## 2. 方案阶段已执行的验证（2026-12-27）

| 检查 | 方式 | 结果 |
|---|---|---|
| 预览文件存在 | `Get-ChildItem design-previews` | 通过：`index.html`（14,909 B）、`direction-a.html`（57,307 B，v2）、`direction-b.html`（59,564 B）、`direction-c.html`（64,690 B） |
| 内联 JS 语法 | Node 24 `new Function` 解析每个 `<script>` | 通过：三个方向各 1 段脚本均可解析；index 无脚本 |
| HTML 结构平衡 | 统计 `<section>`、`<div>` 开闭与 `</html>` | 通过：A 6/6 section、107/107 div；B 6/6、96/96；C 7/7、116/116；均含闭合 `</html>` |
| ID 唯一性 / 图标引用 | 正则提取 `id` 与 `<use href>` 对照 `<symbol>` | 通过：无重复 ID；无缺失 symbol 引用 |
| 方向互链 | `direction-[abc].html` 数量 | 通过：index 含 3 条方向链接，各方向页互链 A/B/C 与 index |
| 修复记录 | Direction A 两个 Tab 共用 `data-tab='shelf'` 会同时高亮 | 已修复：下载 Tab 改为 `data-tab='download'` 并在脚本中映射到收藏视图；修复后 JS 仍可解析 |
| v2 预览更新（2026-12-27） | Direction A 阅读器屏按 `ComicReadScreen` / `ReadSideBar` / `ToolsBar` 原实现复刻（主题背景 + 左上退出按钮 + 左侧 82dp 竖条 + 底部 28dp 圆角工具卡片与自绘进度条）；同步 index 标注「已选定 / 阅读器保持原实现」 | 通过：JS 可解析、section 6/6、div 107/107、`</html>` 闭合；旧阅读器样式类（`.r-top`/`.r-bottom` 等）已移除；BrowserPreview 重新打开 `direction-a.html` 与 `index.html` |
| 浏览器实际打开 | 内置 BrowserPreview 打开 `index.html` 与三个方向页 | 通过：4 个页面均已在内置浏览器标签中打开并保持可预览；未用截图工具采集像素级证据，视觉与点击体验由用户确认 |
| 构建 / 单测 / APK | — | **未执行**：本轮没有业务代码改动，未安装依赖与未运行 Gradle |
| AVD 真机截图 | — | **未执行**：方案阶段不进入正式实施 |

## 3. 实施时验收记录（2026-12-27，/PADO）

| AC ID | 结果（Pass / Fail / N/A） | 证据（截图路径 / 命令退出码 / 代码位置） | 备注 |
|---|---|---|---|
| AC-01 | Pass（AI 未验证） | AVD uiautomator：窄屏底部「首页/收藏/下载/我的」；`wm size 1600x2560; wm density 320` 后导航项纵向排列于 x≈58、内容 x≈192、无底栏 | `TabScreen.kt` / `BottomNavigationBarComponent.kt` |
| AC-02 | Partial | AVD 首页层级见「发现 / 搜索… / 提取码 / 分类 / 本周精选 / 正在热更 / 本周推荐 / 查看全部」；空/错态代码走查 | 空/错态未强制复现 |
| AC-03 | Partial | 代码保留分类横滑、排序弹窗、屏蔽过滤、分页、下拉刷新、回到顶部 | 未逐项手测 |
| AC-04 | Partial | AVD 详情层级见头部统计、主 CTA、内容信息 +22、简介/展开、底部操作条 | 弹窗/宽屏未手测 |
| AC-05 | Partial | 搜索页 AVD 层级通过；章节/相关/榜单编译通过 | 未逐页手测 |
| AC-06 | Partial | 收藏 Tab 未登录占位 AVD 通过；我的页分组 AVD 通过 | 登录态未手测 |
| AC-07 | Partial | 下载 Tab 标题 + 空态 AVD 通过 | 下载任务态未手测 |
| AC-08 | Partial | 默认浅色 AVD 启动；深色模式启动保持前台无崩溃 | 预设/莫奈/自定义未切换 |
| AC-09 | 未验证 | — | 未做 1.3× 字体缩放 |
| AC-10 | Partial | 代码走查：NavigationBarItem/NavigationRailItem、IconActionButton、ChapterTile 语义 | TalkBack 未手测 |
| AC-11 | Partial | `strings.xml` 新增条目；LoadMore/StateViews/CommonScaffold/AppSearchField/BottomNav/TabScreen 已接入 | 重写页面内联文案未全量迁移 |
| AC-12 | Pass + Partial | `git diff --stat -- .../readScreen` 空；AVD 进入阅读器无崩溃 | 完整手势回归未逐项手测 |
| AC-13 | Pass | `:app:compileDebugKotlin` exit 0；`:app:testDebugUnitTest` exit 0；`:app:assembleDebug` exit 0；APK 安装成功 | 详见 IMPLEMENTATION_LOG.md |
| AC-14 | Partial | 结构对照 Direction A；截图全黑无法像素比对 | 差异见 IMPLEMENTATION_LOG.md §5 |
