<p align="center">
  <img src="readme-assets/icon.png" width="128" alt="JMcomic NEO 图标">
</p>

<h1 align="center">JMcomic NEO</h1>

<p align="center">在 JMcomic Next 之上继续二开的 Android 漫画客户端 · Jetpack Compose · Material 3</p>

<p align="center">
  <a href="https://github.com/G1oow/JMcomic-NEO/releases"><img src="https://img.shields.io/github/v/release/G1oow/JMcomic-NEO?include_prereleases&label=release" alt="最新 Release"></a>
  <img src="https://img.shields.io/badge/Android-6.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 6.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.4.21">
  <img src="https://img.shields.io/badge/Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/license-GPL--3.0-green" alt="GPL-3.0">
</p>

> [!WARNING]
> 本项目包含 NSFW 内容。请根据自身情况与当地法律法规谨慎使用。

JMcomic NEO 是一个 Android 漫画客户端：界面使用 Kotlin、Jetpack Compose 与 Material 3 实现，内置 [JUKOMU/JMComic-Api-Java](https://github.com/JUKOMU/JMComic-Api-Java) 作为默认数据源，同时保留可切换的网络 API 入口。应用只有 `:app` 一个 Android 模块（Android 6.0+），网络、缓存、下载与 AI 对话统一按 `Service / DAO / Storage → Repository → ViewModel → StateFlow → Composable` 分层。

本仓库源自 [G1oow/jmcomic-next](https://github.com/G1oow/jmcomic-next) 的 beta 分支，已独立为 NEO 仓库，使用新的包名（`io.github.g1oow.jmcomicneo`）与签名，与旧版互不影响、可同机共存。当前版本 **2.0.0-beta.1**（代号「刊物式书架」）：在保留上游全部功能的前提下重做整套界面语言，并换上全新的应用图标。

## 致谢上游

NEO 站在上游的肩膀上。没有下面这些项目，就没有今天的客户端：

| 项目 | 在本仓库中的位置 |
| --- | --- |
| [Dedicatus546/jm-mobile](https://github.com/Dedicatus546/jm-mobile) | 最初的 Kotlin + Compose 漫画客户端 |
| [HongShi2333/jmcomic-next](https://github.com/HongShi2333/jmcomic-next) | 在 jm-mobile 基础上持续演进的 JMcomic Next（停更于 v1.2.6） |
| [G1oow/jmcomic-next](https://github.com/G1oow/jmcomic-next) | **本仓库的直接上游**：内置 API、内容过滤、自动更新与大量体验改进（v1.3.0） |
| [JUKOMU/JMComic-Api-Java](https://github.com/JUKOMU/JMComic-Api-Java) | 内置数据源库（当前 v2.0.0） |

感谢上述项目的作者与所有贡献者。NEO 沿用上游的数据分层、本地数据结构与阅读器实现，上游的成果是这一切的基础。

## NEO 的新变化

相对直接上游 `G1oow/jmcomic-next`（v1.3.0），2.0.0 带来以下变化：

| 方向 | 改动 |
| --- | --- |
| 界面语言 | 选定 **Direction A · 刊物式书架**：暖纸 / 近黑中性面、墨色标题、朱砂只点主操作；新增 `Spacing.kt`（AppSpacing / AppSizes / AppRadius）与完整字阶、形状 Token，配色仍支持 5 套预设、莫奈取色与自定义三色 |
| 导航壳层 | 底部导航改为固定 4 项（首页 / 收藏 / 下载 / 我的，开启 AI 入口时 AI 为第 2 项），选中 pill + 加粗标签；≥700dp 宽屏切换为 NavigationRail，不再显示底栏 |
| 公共组件 | 新增 `ComicPosterCard`、`ComicRowCard`、`RankRow`、`StateViews`（加载 / 空 / 错误）、`CategoryTabs`、`AppSearchField`、`PrimaryCtaButton`、`IconActionButton`、`BottomActionBar`、`ChapterTile`、`SectionHeader`；骨架屏 shimmer 跟随系统动效开关，关闭动画时静态展示 |
| 首页与详情 | 首页重排为搜索栏 + 提取码、吸顶分类 Tab + 排序、精选大卡、3 列海报网格与本周推荐横轨；详情页改为封面头部 + 三组等宽统计、全宽主 CTA、标签展开、多列话数卡、相关推荐横轨与固定底部操作条 |
| 二级页 | 通用顶栏改为自定义 56dp 顶栏，20+ 二级页自动继承；榜单改单列 `RankRow`，搜索、每周必看、收藏、我的与下载页统一新组件与三态 |
| 应用图标 | 矢量自适应图标，采用 Google Material 3 深色令牌与 Expressive 形状语言：墨底（`#141218`）+ 浅紫（`#D0BCFF`）8 瓣饼干形徽章，徽章内镂空等宽圆角几何 `JM` 字标露出底色；附 `monochrome` 主题图标与旧版启动器位图，图层源文件见 `design/icon-layers/` |
| 设计文档 | 新增 `docs/` 设计方案包（设计系统、实施计划、验收清单）与 `design-previews/` 三套方向预览 |
| 兼容性 | 阅读器代码零改动；无数据结构、存储格式与导航路由变更，可直接覆盖安装 1.3.0 |

## 界面预览

> [!NOTE]
> 下图由已确认的 2.0.0 设计稿（`design-previews/direction-a.html`）渲染，示例作品、作者与封面均为占位内容，不含 NSFW 素材；实机界面按同一套设计系统实现。

<p align="center">
  <img src="readme-assets/neo-home.png" width="19%" alt="首页">
  <img src="readme-assets/neo-detail.png" width="19%" alt="漫画详情">
  <img src="readme-assets/neo-reader.png" width="19%" alt="阅读器">
  <img src="readme-assets/neo-shelf.png" width="19%" alt="收藏">
  <img src="readme-assets/neo-profile.png" width="19%" alt="我的">
</p>

<p align="center"><sub>首页 · 漫画详情 · 阅读器 · 收藏 · 我的</sub></p>

## 功能

### 浏览与发现

- 首页：页头「发现」与签到 / 下载入口、46dp 搜索栏与「提取码」、吸顶分类文字 Tab 与排序、精选大卡、3 列海报网格、本周推荐横轨；支持分类滑动切换、排序、屏蔽标签过滤、触底加载与下拉刷新。
- 推荐来源可选内置推荐、网络推荐或基于账号偏好的个性化推荐。
- 搜索支持关键词、`-tag` 排除语法、主分类筛选、排序方式与搜索历史；内置 / 混合模式额外支持「最旧」排序与年份 / 月份筛选。
- 从任意标签或分类进入日榜 / 周榜 / 月榜；详情页展示封面、作者、标签、话数、评论与相关推荐，支持收藏、点赞与评论回复。
- 每周必看按期数与分栏请求服务端分页，跨页去重并处理空页与重复页；收藏列表支持按收藏时间 / 漫画更新时间原生排序；各列表触底自动加载。

### 阅读

- 滚动、分页、点击三种阅读模式，点击区支持 `default` 与 `side` 两种布局。
- 自动翻页：间隔 200 毫秒到 60 秒可调（默认 3 秒），按钮外圈显示剩余进度，翻到章末自动停止，运行期间屏幕常亮。
- 章节切换方式：关闭 / 弹性确认 / 有缝衔接 / 无缝衔接；弹性确认在章节边界阻尼拖拽并提示松手切章，无缝衔接可跨章节连续滚动。
- 音量键翻页、亮度调节；记住上次阅读的章节与页码，章节选择器标记已读章节。
- 按前后范围预解码图片，支持并发解码上限与内存优化开关；长按图片保存到相册（默认关闭，开启后仍需二次确认）。
- 图片以原始尺寸解码后再做切片还原，规避缩放导致的错位与白线；阅读器代码保持上游实现，配色与字阶随全局主题继承。

### 下载与缓存

- WorkManager 后台下载，Room 记录进度、状态与分组信息，通知栏显示进度并支持重试。
- 下载目录可留在应用私有目录，也可通过系统目录授权（SAF）放到外部存储，支持后台迁移与持续进度通知。
- 离线阅读支持图片目录与 zip 包两种来源；已缓存漫画可导出为 PDF。
- 缓存完整性检查（关闭 / 配置与封面 / 全量）；缓存清理页可按类别清理封面、漫画、解码与导出临时文件。

### 内容过滤

- 本地屏蔽标签：全局单列表，保存在本机并对首页、搜索、排行、周推荐、收藏、历史与相关推荐生效；可在「设置 → 屏蔽标签」管理，也可在详情页长按标签直接屏蔽或取消屏蔽。
- JM 账号屏蔽标签（服务端）：展示编辑权限、等级、锁定原因、冷却与下次可编辑时间、可选 / 已保存标签，确认后全量保存或清空；与本地列表相互独立，不会自动上传本地列表。
- 内置 API 列表不返回标签时，首页与相关推荐先做详情校验再展示，校验结果与搜索、排行共用 30 天详情标签缓存。
- 评论区关键词屏蔽：支持自定义关键词与 4 组广告预设（外链引流、社交加群、博彩灰产、卖片付费），匹配回复与昵称，忽略大小写与全角。

### 签到与账号

- 每日签到展示服务端返回的金币 / 经验奖励回执；内置 / 混合模式支持查看补签额度与指定日期补签。
- 全签奖励与历年全签礼：当月整月签到后可领取全签奖励；「历年全签礼」默认定位今年（无今年取最新年份），按年份分段切换并以 4 列年历展示 12 个月奖励缩略图（未达成显示虚线占位，本月有描边与标签），点击图片查看大图；内置 / 混合 / 网络模式均支持。
- 漫画评论页与「我的评论」支持删除本人发布的顶层评论与回复，确认后刷新列表。
- 登录会话（JWT、AVS Cookie、自动续登）与 Cookie 由 JMComic-Api-Java v2.0.0 客户端托管，退出登录时清理服务端会话与本地 Cookie。

### 隐私与安全

- 应用锁：密码、图案、生物识别，解锁规则可选「任一通过」或「全部通过」。
- 胁迫凭据：输入预设的密码或图案后进入电子木鱼伪装页，不会解锁主应用。
- 桌面图标伪装：可在 JMcomic、系统工具、相册、木鱼之间切换。
- 启用 `FLAG_SECURE` 阻止截图与任务预览，切到后台时再盖一层纯色遮挡。
- 本地敏感数据经 `SecureStorage` 统一加密，优先使用 Android Keystore 的 AES/GCM 密钥。
- 备份与恢复：导出带访问保护的备份，覆盖设置、下载路径、AI 会话、人设与缓存索引，不保存应用锁凭据。

### 网络与数据源

- 数据源支持 `builtin`（内置 JMComic-Api-Java 客户端）、`network`（Retrofit 请求本地设置的 API 域名）与 `mixed`（内置优先，失败回退同章节网络接口）。
- 内置客户端在仓库间共享同一个 `JmApiClient`，登录态与 Cookie 复用；官方 APP API 版本对齐 2.1.15，并遵循库内置版本与服务端 `/setting` 下发的动态版本。
- 冷启动复用上次探测到的最快域名；内置客户端在线路异常时自动换线；Android 6 上使用兼容域名避免启动等待。
- 「线路延迟检测」页可测内置 API、网络 API 与图片 CDN 的真实延迟，支持一键选用最快或点击条目设为优先线路。
- DoH 作为进程级 `Dns` 实现，支持内置与自定义服务器、延迟测速与启动自动启用。
- 启动期与后台静默请求失败不弹网络错误提示（`@SilentHttpError`）。
- 网络模式兼容边界：不支持「最旧」排序与年份 / 月份筛选、指定日期补签、删除评论与账号级屏蔽标签（入口隐藏或返回明确的不支持提示）。

### 外观与交互

- 主题跟随系统 / 浅色 / 深色；配色支持预设方案、莫奈取色与自定义主色 / 辅助色 / 第三色。
- 自定义 56dp 顶栏；切页与阅读页转场使用 Material 3 动效，系统关闭动画时自动降级；全局提示统一由 `ToastManager` 与 `AppToastHost` 呈现。
- 设置页各分组支持点击标题折叠与展开，折叠状态在页面重建后保持。

### AI 助手

- 流式对话与 Markdown 渲染，思考块可折叠。
- 可在两个上游模型间切换，支持多个联网搜索引擎与自定义人设（Persona）管理。
- 会话保存在本地，可纳入备份。

### 更新与维护

- 「设置 → 检查更新」支持手动检查，每次冷启动也会静默检查一次，可跳过某个版本。
- 更新默认经 `edgeone.gh-proxy.org` 镜像，失败时按候选线路回退；可在检查更新页切换线路或使用「自动」测速选线。
- 应用内下载支持后台下载、暂停与通知栏进度，下载前校验 ZIP 魔数，完成后调起系统安装器。
- 剪贴板识别与「提取码」页可从分享文案里提取编码并直接拉取漫画详情；内置运行日志查看器便于反馈问题。

## 技术栈

| 类型 | 使用内容 |
| --- | --- |
| 语言 | Kotlin 2.4.21，JVM 17 |
| UI | Jetpack Compose（BOM 2026.01.00）、Material 3、Material Icons Extended 1.7.8 |
| 导航 | AndroidX Navigation Compose 2.9.6 |
| 架构与状态 | ViewModel、StateFlow、Compose State |
| 依赖注入 | Koin 4.2.0 |
| 网络 | Retrofit 3.0.0、OkHttp 4.12.0、Gson 2.13.2 |
| 内置数据源 | JMComic-Api-Java v2.0.0 |
| 图片加载 | Coil 2.7.0 |
| 本地数据库 | Room 2.8.4、Room Paging |
| 分页 | Paging 3.4.2 |
| 后台任务 | WorkManager 2.11.1 |
| 日历组件 | Kizitonwose Calendar Compose 2.10.0 |
| 构建 | Gradle 9.5.1、AGP 9.1.0、KSP 2.3.4、Gradle Kotlin DSL |

## 项目结构

```text
.
├── app/                         手机端 Android 应用模块（:app）
│   ├── build.gradle.kts         构建配置、版本读取、发布签名、coexist 变体
│   ├── proguard-rules.pro       Release 混淆规则
│   └── src/main/
│       ├── AndroidManifest.xml  权限、入口 Activity、桌面图标别名
│       ├── java/com/par9uet/jm/ Kotlin 源码
│       └── res/                 矢量自适应图标、主题、字符串等资源
├── design/icon-layers/          应用图标图层源文件（SVG 分层 + Android 矢量 XML）
├── design-previews/             2.0.0「刊物式书架」设计方向预览（HTML）
├── docs/                        设计方案包与验证记录
├── gradle/libs.versions.toml    依赖与插件版本目录
├── readme-assets/               README 图标与界面预览
├── tools/                       一次性验证脚本
├── AGENTS.md                    仓库约定与开发规范
├── CHANGELOG.md                 面向用户的版本变更记录
├── version.properties           唯一的版本号来源
└── settings.gradle.kts
```

## 构建

需要 JDK 17 及以上与 Android SDK（`platforms;android-36`、`build-tools;36.0.0`、`platform-tools`），仓库自带 Gradle Wrapper（9.5.1），无需本机安装 Gradle。

```powershell
./gradlew :app:compileDebugKotlin   # 编译 Kotlin
./gradlew :app:testDebugUnitTest    # 单元测试
./gradlew :app:assembleDebug        # Debug APK
./gradlew :app:assembleRelease      # Release APK（R8 + 资源压缩）
```

- Windows 下使用 `gradlew.bat`；依赖源默认走阿里云镜像，CI 通过 init script 切回官方仓库。
- Release 签名读取 `secrets.properties` 或同名环境变量（`JM_RELEASE_STORE_FILE`、`JM_RELEASE_STORE_PASSWORD`、`JM_RELEASE_KEY_ALIAS`，可选 `JM_RELEASE_KEY_PASSWORD`）；`JM_REQUIRE_RELEASE_SIGNING=true` 时缺少配置直接构建失败。未配置时回退 debug 签名，产物不可用于分发。
- `coexist` 构建类型使用 `io.github.g1oow.jmcomicneo.coexist` 包名，可与正式版共存安装。
- 更多开发约定见 [AGENTS.md](AGENTS.md)。

## 下载与发布

- 安装包发布在 [Releases](https://github.com/G1oow/JMcomic-NEO/releases)，由 GitHub Actions 使用项目自有密钥签名，可直接覆盖安装。
- `version.properties` 是唯一版本来源（当前 `VERSION_CODE=200`、`VERSION_NAME=2.0.0-beta.1`）；推送 `v*` 标签或手动触发 `Release APK` workflow 会构建并发布，资产名形如 `JMcomic-Neo_v{versionName}.apk`。
- 版本名带 `-`（如 `2.0.0-beta.1`）时以 prerelease 发布，不占用 `releases/latest`，普通用户不会收到 beta 提示，需到 Releases 页手动下载。
- 应用内「检查更新」读取 GitHub Releases 的 latest 发布并按版本名逐段比较（仓库常量位于 `utils/AppUpdateVersion.kt`）。

## 文档

- [docs/PROJECT_PLAN_INDEX.md](docs/PROJECT_PLAN_INDEX.md)：2.0.0 改版方案包入口（决策、范围与文档索引）
- [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md)：颜色 / 字阶 / 形状 / 间距 Token 与组件规范
- [docs/IMPLEMENTATION_LOG.md](docs/IMPLEMENTATION_LOG.md)：实施摘要、验证命令与 AVD 运行记录
- [design-previews/index.html](design-previews/index.html)：三个设计方向的对比预览
- [CHANGELOG.md](CHANGELOG.md)：面向用户的版本变更记录
