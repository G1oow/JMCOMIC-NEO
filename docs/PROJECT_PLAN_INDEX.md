# Project Plan Index

> PA 项目方案包的唯一入口。`/PADO`、`/PATS`、`/PATD` 优先读取本文件定位其余文档，并按状态执行。

## Project metadata
- Project name: 发现漫画（jm-mobile-android6）全应用 UI/UX 大厂化改版
- Generated date: 2026-12-27
- Plan version: 2
- Revision history: v1（初版）— 初建 DEC-01…DEC-12 与 AC-01…AC-14；v2（2026-12-27）— 用户选定 Direction A、阅读器移出改版范围（影响 DEC-03、DEC-09、DEC-13、AC-12、T-17、DESIGN_SYSTEM §6.5）；2026-12-27 用户确认 v2 整包，Status → `approved`，DEC-02/04/05/06/07/08/10/11 随整包转为 confirmed（方案版本不变）
- Project type: 已有 Android 漫画客户端 · 全应用视觉与界面布局改版
- Scope tier: standard
- Existing project or greenfield: existing

## Project profile
- Platform: 移动 App（Android 原生）
- Surface & form: 单 Activity + Compose 多屏；4 个一级 Tab + 二级栈页面 + 沉浸式阅读器；≥700dp 宽屏切左侧 NavigationRail
- Stack / rendering: Kotlin 2.3.20、Jetpack Compose（BOM 2026.01.00）、Material 3、Navigation Compose、Koin、Paging 3、Coil；Gradle Wrapper 9.5.1 / AGP 9.1.0
- Target devices / OS: minSdk 23 / targetSdk 35 / compileSdk 36；手机竖屏为主，平板/宽屏走 NavigationRail
- Constraints: 不改 `applicationId`（`jmcomicoi.net`）与 `namespace`（`com.par9uet.jm`）；不新增第三方依赖；保留调色板预设、莫奈取色、自定义色与深浅色切换；不修改路由语义与数据层
- Available verification tools: `gradlew.bat :app:compileDebugKotlin` / `:app:testDebugUnitTest` / `:app:assembleDebug`；AVD `Pixel_7a`（`F:\AVD`）人工截图；HTML 预览用浏览器打开；无自动化 UI 测试框架
- Platform preview spec applied: `references/platforms/mobile-app.md`（/pa skill）

## Plan status
- Status: `approved`
- Last reviewed: 2026-12-27
- User approval / decision note: 用户已确认 **Q1 = A（全应用壳层 + 核心路径）**；Q2/Q3 按推荐默认执行（允许重排信息架构、先出独立 HTML 原型再选）。用户于 2026-12-27 选定 **Direction A · 刊物式书架**，并要求**阅读器保持原项目实现**；同日在过目 v2 预览后回复「OK，落地文档」，确认 v2 整包方案 → Status 转 `approved`，原 recommended 决策（DEC-02/04/05/06/07/08/10/11）随整包确认一并生效。

## Selected design
- Design approach: compare
- Reused component or behavior (reuse only): 不适用（compare）
- Selected direction: **Direction A · 刊物式书架**（confirmed 2026-12-27）
- Preview entry: `design-previews/index.html`
- Preview 形态（页面 / 手机壳屏幕流 / 窗口壳）: 手机壳 390×844 + 可点通屏幕流（5–6 屏）+ 首页状态示例（加载中 / 空数据 / 加载失败）
- Selected Preview file: `design-previews/direction-a.html`（v2：阅读器屏为原项目实现复刻）；备选保留 `direction-b.html`、`direction-c.html`
- User-confirmed design decisions: 改造范围（壳层 + 核心路径，Q1=A）；设计方向 = Direction A；阅读器保持原项目实现
- Pending design decisions: 无

## Technical baseline
- Framework / rendering: 沿用 Jetpack Compose + Material 3，不迁移、不新增 UI 框架
- Routing / navigation: 沿用 `ui/screens/AppScreen.kt`（主 NavHost）与 `ui/screens/tabScreen/TabScreen.kt`（Tab 内 NavHost）；本次只改 Tab 组成与壳层，不新增/重命名业务路由
- Styling or theme / component system: `ui/theme/`（`GTheme.kt` AppTheme + `Color.kt` + `ColorPalette.kt` + `Type.kt` + `Shape.kt` + `AppMotion.kt`）；组件在 `ui/components/`
- State / data strategy: 不变。`ViewModel` 暴露 `StateFlow`，Paging 3 分页，Repository/DAO 不动
- Existing assets to reuse: `ComicCoverImage`、`ComicSkeleton`、`TabSkeleton`、`ComicPicImage`、`PullRefreshAndLoadMoreGrid`、`LoadMore`、`ScrollToTopButton`、`ToastManager`/`AppToastHost`、`LocalAppMotion`、`ToastManager` 全局 Snackbar

## Source-of-truth documents
> 通用质量基线来自 /pa skill 的 `references/QUALITY_STANDARD.md` 与 `references/platforms/mobile-app.md`，不在项目内重复拷贝；项目级增量与例外写在 `docs/DESIGN_SYSTEM.md`。

| Document | Path | Status / notes |
|---|---|---|
| Product Brief + Design Directions + Architecture | `docs/PLAN.md` | 已生成；需求基线、三方向对比、信息架构、组件分层、风险合并在一份 |
| Design System（Token / 组件 / 页面规范 / 质量基线增量） | `docs/DESIGN_SYSTEM.md` | 已生成 |
| Implementation Plan | `docs/IMPLEMENTATION_PLAN.md` | 已生成；Phase 0–4，T-01…T-21 |
| Acceptance Checklist | `docs/ACCEPTANCE_CHECKLIST.md` | 已生成；AC-01…AC-14，全部为未验证（未实施） |
| Design Previews | `design-previews/index.html` + `direction-a.html`（已选定，v2 阅读器为原实现复刻）/ `direction-b.html` / `direction-c.html` | 已生成并通过结构/JS 语法校验；方向 A 与 v2 方案已由用户确认（2026-12-27），预览保留作为实现对照 |
| 独立 `PRODUCT_BRIEF.md` / `DESIGN_DIRECTIONS.md` / `ARCHITECTURE.md` | 并入 `docs/PLAN.md` | 决策集中，拆分会造成重复与漂移 |
| Formal Spec (`/PATS`, optional) | 未生成 | 若需跨会话冻结决策再创建 `docs/specs/<slug>.md` |
| Ticket Breakdown (`/PATD`, optional) | 未生成 | 建议下一步生成 `docs/tickets/`（见 Execution handoff） |

## Decisions
| ID | Decision | Status (confirmed / recommended / pending) | Rationale / owner |
|---|---|---|---|
| DEC-01 | 范围 = 全应用壳层 + 核心路径（首页/搜索/榜单/详情/章节/收藏/我的/设置入口）；冷门页做最小适配；**阅读器不在范围内**（DEC-09） | confirmed | 用户 Q1 选 A；体量可控，先统一导航/卡片/间距/状态规范 |
| DEC-02 | 允许重排信息架构，功能与数据一个不丢；现有路由、ViewModel、Repository 不动 | confirmed | 随整包方案确认（2026-12-27）；实施中如遇回归风险可退回纯换皮并记录偏差 |
| DEC-03 | 设计方向 = **Direction A · 刊物式书架** | confirmed | 用户 2026-12-27 选定 A；同时要求阅读器保持原项目实现 |
| DEC-04 | 底部导航从「悬浮胶囊（TabChrome）」改为固定 M3 NavigationBar，4 项：首页 / 收藏 / 下载 / 我的；`showAiEntry` 开启时插入 AI 为第 2 项 | confirmed | 固定底栏是大厂内容 App 惯例，可移除胶囊自动收起带来的底部留白与遮挡复杂度；代价：需给 `DownloadScreen` 增加可嵌入 Tab 的参数 |
| DEC-05 | 保留 `GTheme` 调色板机制（5 套预设 + 莫奈 + 自定义），只重定 Color.kt 的中性面与 default 预设主色；其余预设只覆盖 primary/secondary/tertiary/error | confirmed | 让新视觉与用户自定义共存；莫奈模式下中性色走系统动态色（记为例外） |
| DEC-06 | 字体沿用系统默认无衬线，显式定义 `AppTypography` 字阶与等宽数字（`tnum`）；不引入自定义字体文件 | confirmed | 控制在现有包体与字体加载成本内，符合项目「不新增依赖」约束 |
| DEC-07 | 不新增第三方依赖；不引入第二套 Scaffold / 主题 / Toast；页面骨架继续用 `CommonScaffold` | confirmed | AGENTS.md 明确禁止；组件沉淀在 `ui/components/` |
| DEC-08 | 首页「本周推荐」横向运营位复用已有 `weekData` 接口数据，无数据/失败时整块收起；「精选大卡」取当前分类首条数据派生，不新增接口 | confirmed | 零后端改动；空数据不产生高度跳变 |
| DEC-09 | **阅读器保持原项目实现**，不参与本次重排：`ComicReadScreen`、`ReadSideBar`、`ToolsBar`、`Tip` 等不改布局、不改交互、不改逻辑（原「token 级最小适配」方案作废） | confirmed | 用户选定 A 时明确要求；配色/字阶因使用 `MaterialTheme` 会自动继承新 Token（见 DEC-13） |
| DEC-10 | 验证以 `:app:compileDebugKotlin` + AVD 截图为主；纯逻辑不新增（本次不改逻辑）；不新增 Compose UI 单测 | confirmed | 与 AGENTS.md 测试规范一致（Compose 页面依赖 Koin 与网络，暂不做 UI 单测） |
| DEC-11 | 新增/修改的可见文案抽到 `res/values/strings.xml`；未触碰的既有硬编码不动 | confirmed | 控制 diff 面，避免全仓文案迁移 |
| DEC-12 | 不新建分支/不推送；改动留在当前 worktree 分支，由用户在应用中合并 | confirmed | 隔离会话约定；AGENTS.md 禁止推送临时分支 |
| DEC-13 | 阅读器颜色与字阶随全局主题 Token 继承（零代码改动）；如需保留旧观感另行讨论 | confirmed | 阅读器现有实现全部读 `MaterialTheme`，新 Token 生效即继承；不为此改阅读器代码 |

## Scope boundaries
- Acceptance criteria: 见 `docs/ACCEPTANCE_CHECKLIST.md`（AC-01…AC-14）
- Must: 设计 Token 落地（颜色/字阶/形状/间距）；通用状态组件（加载/空/错）；卡片与列表行组件；`CommonScaffold` 顶栏统一；Tab 壳层（固定底栏 + 宽屏 NavigationRail + 安全区）；首页、漫画详情、章节目录页、搜索、榜单、收藏、我的 改版；设置入口行样式
- Later: 下载中心/下载详情、历史观看、评论、签到、AI 聊天页面的深度重排（本次只做壳层与组件适配）；列表/网格视图切换新设置项；Compose UI 自动化测试；阅读器旧观感隔离（若用户后续要求保留旧配色再单独做）
- Out of scope: **阅读器 UI 与逻辑（`ComicReadScreen`、`ReadSideBar`、`ToolsBar`、`Tip` 等保持原项目实现）**；修改数据层/接口/数据库/鉴权/加密/下载引擎/AI 逻辑；改 `applicationId`/`namespace`；新增第三方依赖；第二套主题/Scaffold/Toast；首页排序与屏蔽标签过滤逻辑变更；iOS/Web
- Assumptions: Direction A 已选定（2026-12-27）；`weekData` 在首页调用不会带来明显额外耗时；AVD `Pixel_7a` 可用于截图
- Risks / blockers: 移除 `TabChrome` 会影响 `HomeScreen`、`UserScreen` 的底部留白与滚动联动（需同步改 `LocalTabFloatingChrome` 引用）；`DownloadScreen` 以 Tab 内嵌需要新增 `useScaffold` 式参数；`LocalSettingScreen` 行数多，统一行样式需谨慎回归；深色中性色变更会影响既有截图的视觉基线

## Execution handoff
- Single-session implementation: `/PADO`
- Multi-session formal spec (optional): `/PATS`
- Multi-session task split (optional): `/PATD`
- Multi-session ticket execution: `/PADO <ticket-id | issue | path>`
- First milestone / frontier ticket: T-01「Token 落地（Color/Type/Shape/Spacing）」（见 `docs/IMPLEMENTATION_PLAN.md`）
- Known prerequisites: 已完成 —— 用户于 2026-12-27 确认 v2 整包方案，Status 已转 `approved`；下一步按 `references/NEXT_STEP_ROUTING.md` 选择 `/PATD`（拆分 Ticket）或 `/PADO`（单会话实施）
- Do not change without approval: `applicationId`/`namespace`、`ColorPalette` 预设机制、路由表、**阅读器全部实现（`readScreen/*`，含手势/工具栏/逻辑）**、`build.gradle.kts` 依赖

## Implementation status
- Status: implemented（核心路径已落地并通过编译/单测/APK 构建与 AVD 冒烟；待用户确认后提交）
- Last implementation update: 2026-12-27 — /PADO 单会话实施 T-01…T-21 主体；新增 IMPLEMENTATION_LOG.md
- Deviations from plan: 本周推荐横轨改用现有 `getWeekData()` + `weekComicPager`（WeekData 不含漫画列表）；详情底栏相关/章节入口移至内容区；TabChrome.kt 已删除；共享组件文案接入 strings.xml，重写页面内联文案未全量迁移；Login/SignIn/Welcome/DownloadComicDetail 等自定义 Scaffold 页未迁移 CommonScaffold；AVD screencap 全黑导致无像素截图（详见 docs/IMPLEMENTATION_LOG.md §5）
- Outstanding acceptance items: AC-02/03/04/05/06/07/08/09/10/11/12/14 为部分验证（正常态或代码走查），AC-09 未验证；AC-01/AC-13 通过；AC-12 零改动通过、完整手势回归未逐项手测；T-21 提交待用户确认
