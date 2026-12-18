# ITT 安卓应用架构与功能规格交接说明

> **文档定位声明**：本文仅用于描述 ITT 安卓应用**当前真实、有效的架构、数据结构与功能规格**，**不是历史工作日志或版本更新记录**。
> 后续任何维护或迭代更新本文时，请直接覆盖修改对应章节，**删除一切已废弃、被替换或属于过去试错过程的内容**，始终保持全文为「当前软件现状」的单一事实来源。

---

## 一、项目快照

- **应用名称**：ITT（Individual Time Trial，个人计时）
- **工程目录**：`android-mobile/`（多模块 Gradle 结构：`:core-data`、`:core-ui`、`:feature-voice`、`:app`）
- **技术栈**：Kotlin、Jetpack Compose（Material 3 + MiuiX `0.9.2`）、Room `2.8.4`、DataStore Preferences、ViewModel + Repository
- **Android 配置**：`applicationId = "com.bigbrother.mobile"`，`minSdk = 31`，`compileSdk = 37`，`targetSdk = 37`
- **当前版本**：`versionName = "2.25"`，`versionCode = 30`
- **Git 仓库**：`origin` 为 `git@github.com:panrvisian/itt-android.git`；功能与 UI 迭代在 `ui` 分支推进，验收后合入 `main`。开始工作前应先检查 `git status`、`git log -1` 与 `git diff`。

---

## 二、构建与测试环境

- **JDK**：要求 JDK 21，由当前主机的 `JAVA_HOME` 指定安装目录。
- **Android SDK**：由当前主机的 `ANDROID_SDK_ROOT` / `ANDROID_HOME` 或 `local.properties` 指定，需安装 `platforms;android-37.0`、`build-tools;37.0.0` 与 `platform-tools`。
- **工具链版本**：Gradle `9.7.1` / AGP `9.3.2` / Kotlin `2.4.10` / KSP `2.3.10` / Compose BOM `2026.08.00` / JVM Target `21`。
- **环境变量解析**：`auto_install/common.ps1` 自动解析当前主机的 JDK 21、Android SDK 与 `adb` 路径；自动化构建、安装与无线 ADB 见 `AUTO_INSTALL.md`。

常用命令（在 `android-mobile/` 下执行）：

```powershell
# 编译与单元测试
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest --no-daemon
# 打包 Debug APK（无网环境可追加 --offline）
.\gradlew.bat :app:assembleDebug --no-daemon
# 静态检查
.\gradlew.bat :app:lintDebug --no-daemon
```

- **产物路径**：`app\build\outputs\apk\debug\app-debug.apk`（需对外交付时可按 `ITT-v<版本>-build-yyyyMMdd-HHmm-debug.apk` 命名复制到根目录）。
- **忽略文件**：`local.properties`、构建输出目录与 APK 不提交至 Git。

---

## 三、代码结构与数据层

### 1. Gradle 模块与核心文件索引

- **`:core-data`**（数据模型、Room v6、Repository、备份编解码、家庭看板同步存储与上传、统计与时间工具）
  - `core-data/src/main/java/com/bigbrother/mobile/data/`：`AppModels.kt`、`AppDatabase.kt`、`AppRepository.kt`、`AutoBackupStore.kt`、`CsvCodec.kt`、`FamilySyncClient.kt`、`FamilySyncExecutor.kt`、`FamilySyncStore.kt`、`SettingsStore.kt`、`NoteDraftStore.kt`
  - `core-data/src/main/java/com/bigbrother/mobile/domain/`：`StatsCalculator.kt`、`TimeUtils.kt`
  - `core-data/src/test/java/com/bigbrother/mobile/`：`CsvCodecTest.kt`、`FamilySyncTest.kt`、`StatsCalculatorTest.kt`
- **`:core-ui`**（全局主题、双风格基础组件、共享日历顶栏与液态玻璃效果）
  - `core-ui/src/main/java/com/bigbrother/mobile/ui/`：`Theme.kt`、`AppComponents.kt`、`MiuixCalendarHeader.kt`、`Miuix*.kt`（含 Apache-2.0 来源声明）
- **`:feature-voice`**（可插拔端侧语音识别模块，预留系统引擎与离线语音包扩展点）
  - `feature-voice/src/main/java/com/bigbrother/mobile/voice/`：`VoiceModels.kt`、`VoiceRecognizerEngine.kt`、`AndroidSpeechRecognizerEngine.kt`、`VoiceInputDialog.kt`
- **`:app`**（主壳、业务页面、小组件与后台服务）
  - `COMPONENT_LOADING_ORDER.md`：Splash 退出、5 Tab 预组合、`settledPage` 延迟计算与底栏渲染约束（修改导航或主页面前必读）。
  - `app/build.gradle.kts` & `app/src/main/AndroidManifest.xml`：应用配置、权限、Android 14+ 前台服务类型与 `FileProvider`。
  - `app/src/main/java/com/bigbrother/mobile/`：`AppContainer.kt`、`BigBrotherApp.kt`
  - `data/IttForegroundService.kt`、`data/IttNotificationHelper.kt` & `data/InactivityReminderReceiver.kt`：常驻通知栏控制服务与基于 `AlarmManager` 的 Doze 兼容渐进闲置提醒。
  - `data/FamilySyncManager.kt` & `data/FamilySyncWorker.kt`：基于 WorkManager（6 小时周期）+ `ProcessLifecycleOwner` 退后台超 1 小时自动补传的家庭看板全量 CSV 同步。
  - `ui/MainActivity.kt` & `ui/AppViewModel.kt`：系统 Splash 入口与共享界面状态管理。
  - `ui/AppRoot.kt`：顶层三层渲染结构、5 Tab `HorizontalPager`、按帧预加载、新手引导、语音速记弹窗挂载与全局 Capsule Toast。
  - `ui/HomeScreen.kt`：首页顶栏（含语音速记入口）、可选实时时钟、2×2 仪表盘、进行中列表、常用收藏与分组事件网格。
  - `ui/TimelineScreen.kt`：时间轴日视图（比例/紧凑双模式、多指缩放手势、重叠轨道计算、`TimelineNowLine` 独立时钟、点选空白填补弹窗）。
  - `ui/NoteScreens.kt`：清单页（`待办清单` 与 `打卡备注`）、多维筛选与排序、待办编辑弹窗、备注查看/编辑界面。
  - `ui/StatsScreen.kt`：统计汇总卡片、分组/事件下钻饼图、事件排行与后台异步标签分类检索。
  - `ui/SettingsScreen.kt`：设置主页、全屏视差二级子页、主题预览与壁纸编辑器、按时间段导出与灾备恢复卡片。
  - `ui/AppDialogs.kt`：全应用统一的 `UnifiedEventSelector`、记录详情/编辑/补录/克隆弹窗与滚轮时间选择器。
  - `ui/AppBottomBar.kt` & `ui/MiuixLiquidGlassNavigationBar.kt`：固态与悬浮液态玻璃底栏。
  - `widget/`：1×1 与 4×2 桌面小组件提供者、配置页与本地存储。

### 2. Room 数据库与存储结构

- **数据库**：版本 **6**，文件名 `big_brother_mobile.db`，注册 `MIGRATION_1_2` ~ `MIGRATION_5_6`（并配置 `fallbackToDestructiveMigrationOnDowngrade(true)`）。
- **核心索引**：`records` 表在 `startTime`、`endTime`、`eventId`、`taskId` 上建有索引；`note_images` 表在 `recordId` 上建有索引。
- **快照与关联**：
  - `RecordEntity` 持久化 `eventNameSnapshot`、`groupIdSnapshot`、`groupNameSnapshot`、`groupColorArgbSnapshot` 用于保留历史归属；重命名、改色或移动事件时由 Repository 同步更新。
  - `RecordEntity.taskId` 用于关联从待办清单启动的打卡记录；跨天切分与编辑记录均保留该 `taskId`。
- **文件目录**：
  - 正式备注图片：`filesDir/notes/<recordId>/<fileName>`（数据库仅保存文件名和排序）。
  - 编辑草稿图片：`filesDir/notes_draft/<recordId>/<fileName>`；正式保存备注时复制到正式目录、重建 `note_images` 并清理草稿。删除记录时同步清理对应文件与草稿。

### 3. 备份格式与自动灾备

- **流式导出与导入**：`AppRepository.writeZipToStream` / `importFromStream` 全程使用流式 I/O 处理 ZIP 内的 `big_brother_mobile.csv` 与 `notes/<recordId>/<fileName>` 图片文件（保留 `canonicalFile` 路径穿越校验），支持 ZIP 压缩包与纯 CSV 文件的「覆盖导入」与「合并导入」。
- **CSV 分段结构**：包含 `[SETTINGS]`、`[ANDROID]`（含主题、风格、Monet、壁纸模式/纯色/透明度/玻璃效果/模糊度、常驻通知、闲置提醒、`tap_to_start_event` 等全部设置）、`[GROUPS]`、`[EVENTS]`、`[RECORDS]`（11 列，含第 10 列 `note` 与第 11 列 `task_id`，解析向后兼容旧 10 列文件）、`[NOTE_IMAGES]`、`[TASKS]`。
- **自动防丢快照**：`AutoBackupStore` 在 `records` 或 `tasks` 变更后经 `1500ms` 防抖触发，流式写入 `.tmp` 临时文件后原子覆盖私有目录 `auto_backups/itt_auto_snapshot_latest.zip`；设置页「导入 / 导出」支持一键恢复。
- **家庭看板自动同步**：`FamilySyncStore` 独立保存开关、Android Keystore AES-256-GCM 加密的同步令牌与上次同步时间戳（不混入 `CsvCodec` / 备份 CSV）；开启后由 `FamilySyncManager` 通过 WorkManager 每 6 小时 + 退后台超 1 小时自动全量上传 `CsvCodec.export(...)` 文本。

---

## 四、当前功能与交互规格

### 1. 首页、记录与跨天切分

- **排序规则**：首页事件按记录频率降序排列（只统计 `isContinuation = false` 的首段记录，普通开始、手动补录与克隆均计入），同频率再按收藏、手动顺序与名称排序。
- **顶部与仪表盘**：
  - 顶部大标题下方可根据 `showClockSection`、`showDateInClock`、`use24Hour` 显示紧凑实时时钟（`HomeCurrentTimeValue` 叶子节点独立读取每秒时钟）。
  - 2×2 仪表盘左侧为「当前：空闲 / 工作中」正方形状态卡（工作态长按可在同一 Room 事务中以同一结束时间结束全部进行中记录）；右侧上方为 `[ 实时 | 补录 ]` 模式切换分段控件，下方显示当前进行中事件数。
  - 所有进行中记录按开始时间倒序紧接仪表盘展示，单行紧凑卡片左侧以分组色条标识、右侧以独立时钟叶子显示 `M:SS` / `H:MM:SS`，短按打开详情、长按结束单条。
- **常用收藏与分组网格**：
  - `showFavoriteSection` 开启且未筛选特定分组时，在分组区上方展示「常用与收藏」网格（收藏优先并按频率自动补足至 `favoriteAutoFillCount`）。
  - `showGroupedSection` 控制横向分组选择栏（含 `stopParentHorizontalScrollAtBounds` 防边界穿透至外层 Pager）与分组卡片列表；「未分组」为系统分组固定底部不可排序。
  - 首页顶栏右侧设有语音速记麦克风入口（`:feature-voice` 模块），支持端侧 `SpeechRecognizer` 实时流式听写或手动/输入法兜底，并可一键创建待办或追加写入当前进行中记录的备注。
  - `LongPressEventTile` 采取柔化半透明描边并用 `rememberUpdatedState` 捕获回调；默认长按 `0.5s` 触发开始/补录、短按打开管理菜单；若在行为设置开启 `tapToStartEvent`，则短按立即开始/补录、长按打开管理菜单。
- **计时与补录规则**：
  - 实时模式或桌面小组件结束记录时，持续时长不足 1 分钟（60 秒）自动忽略删除，并通过顶部自适应 Capsule Toast 提示。
  - 首页「补录」模式支持从当日上一条已结束记录的结束时间（当日无记录则为 `00:00`）连轴补录至当前时刻，若与同事件记录相邻（±1 分钟内）或重叠则自动合并延长。
- **跨天自动切分**：`AppRepository.normalizeOvernightInTransaction` 按系统时区自然日拆分跨天记录，首段 `isContinuation = false`、后续段 `true`；进行中跨天记录末段保持 `endTime = null`。备注文字在同链条切分段间双向同步，备注图片统一归属第一段。
- **记录详情与弹窗**：进行中记录详情依次提供「结束、编辑、克隆、备注、删除、关闭」，已结束记录提供「编辑、克隆、备注、删除、关闭」。新建待办、记录编辑、手动补录、克隆记录及空白填补弹窗均统一使用 `UnifiedEventSelector`（顶部分组 Chips + 下方纵向事件单选列表）。克隆支持进行中与已结束记录，不复制备注文字或图片。

### 2. 时间轴

- **共用日历顶栏**：时间轴、清单备注与统计共用三段式弹性 `Row` 布局的 `MiuixCalendarHeader`（左侧「今天/本周/本月」、中间居中日期支持单行省略防压字、右侧操作胶囊）。点击日期原地展开固定 6 行月历，选择日期保持展开，滚动正文自动收起。
- **顶栏操作**：右侧固定两枚胶囊按钮——`紧凑 / 比例` 视图切换与 `补录` 下拉菜单（包含「点选空白填补」与「手动补录」，开启点选填补时按钮显示为 `退出填补`）。
- **比例与紧凑视图**：
  - 比例视图纵向缩放范围 `0.7 ~ 36x`，支持多指中心锚点缩放 + `LazyListState.dispatchRawDelta` 同步修正滚动，缩放后剩余单指可连续滑动并在松手后按重测速度触发惯性；不识别旋转手势。
  - 色块按可用宽度自适应单/双行显示名称与起止时间，下方动态计算备注行数（纯图片显示 `[图片]`，有备注时名称前标 `★`）。
  - 重叠判定按分钟级对齐（`timelineMinute`），同一分钟内结束与开始判定为顺畅接续并全宽上下排列，仅真实重叠时横向分列。
  - 当天比例视图的红色当前时间线与时间标签封装为独立的 `TimelineNowLine` 叶子组件，与 `buildTimelineItems` 计算解耦，无进行中记录时不触发每秒列表重算。
  - 点选空白填补模式下点击任意无记录区域，自动定位上下边界并弹窗一键填充空白（相邻同事件自动合并）。

### 3. 清单（待办清单 + 打卡备注）

- **结构与切换**：底部第 3 Tab「清单」顶部提供 `[ 待办清单 | 打卡备注 ]` 分段开关。
- **待办清单**：
  - 支持 5 维属性：关联事件、多地点、多人物、多自定义标签（支持逗号/顿号/空格分隔）、时间标记（普通 / 长期截止含逾期警告 / 短期预计）。
  - 卡片使用 `MiuixCard` 材质与 `FlowRow` 自动换行展示多维标签；通过 `NoteProjection` 后台按 `RecordEntity.taskId` 汇总并显示该待办的累计投入时长（`⏱️ Xh Ym`）。
  - 配备可折叠多级多选维度筛选栏，支持跨维度交叉过滤。
  - 点击待办右侧 `▶` 按钮启动对应事件打卡（未关联事件时弹窗挑选），自动写入 `taskId` 与包含任务及标签信息的备注。
- **打卡备注**：按 `startTime` 所在日期独立筛选；支持文字 + 最多 10 张图（相册多选或 `FileProvider` 拍照）、全屏文字编辑、查看页一键删除；未保存退出自动持久化草稿（进行中持续保留，已结束超过 1 天或记录不存在时自动清理）。

### 4. 统计

- **范围与计算**：顶栏菜单支持「天、周、月、学期」，基准日期 `statsDate` 在进程内由天/周/月共用；日历周与统计周均按周日起始。`StatsCalculator.compute` 在 `Dispatchers.Default` 执行，汇总卡片显示基于排序区间合并（Sweep-line）的毫秒级去重时长、累计时长、活跃天数与事件数。
- **饼图与排行**：分组饼图点击扇形或图例原地切换为组内事件饼图，组内各事件在 HSV 空间按明度与饱和度梯次着色以清晰区分；事件排行同步过滤并支持超过 5 项折叠/展开。
- **标签分类与备忘检索**：在 `Dispatchers.Default` 异步按地点、人物、自定义标签（支持多标签分隔解析）或事件聚合待办与打卡备注；结果中的待办卡片支持累计时长展示、点击编辑与一键启动打卡。

### 5. 外观、导航与性能

- **5 Tab 顺序**：首页、时间轴、清单、统计、设置。
- **主题与材质**：支持跟随系统 / 浅色 / 深色、Material 3 / MiuiX 双风格、Monet 动态色与预设强调色、7 档相对字号、全局组件透明度、默认/纯色/自定义图片壁纸（横竖屏缩放偏移分别保存）及整页玻璃模糊。
- **导航与遮罩**：
  - 底栏绑定 `pagerState.targetPage`，点击发起单次 `200ms` 平滑切页动画；主页面边界回弹仅在偏移非零时启用离屏合成（`CompositingStrategy.Offscreen`）。
  - 顶部暗色渐变遮罩仅在启用自定义图片壁纸时渲染。
  - 悬浮液态玻璃底栏与日历顶栏胶囊共用共享 `LayerBackdrop`，重力方向按 3° 量化仅触发绘制失效。
  - 设置二级子页在最上层全屏滑入覆盖（遮盖底栏），主页面同步执行 `-25%` 视差左移。
- **启动与延迟加载**：严格遵循 `COMPONENT_LOADING_ORDER.md`，首页四项必需数据源首次到达后按帧递进预组合各 Tab 外壳并退出系统 Splash；时间轴、清单、统计的后台计算严格受 `settledPage` 停稳状态门控。

### 6. 桌面小组件与后台服务

- **桌面小组件**：支持 1×1 与 4×2 磨砂半透明小组件（`16dp` 圆角、可调卡片透明度、事件名 `16sp` 居中、进行中卡片底部使用系统原生 `Chronometer` 零耗电计时）；配置页使用独立任务栈并在完成/取消后直接返回系统桌面。
- **前台服务与提醒**：
  - `IttForegroundService` 声明 `specialUse` 前台服务与 `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`，使用单实例协程订阅流并在 `onDestroy()` 释放，随 `ongoingNotificationEnabled` / `inactivityReminderEnabled` 开关启停。
  - 多事件并发打卡时通知栏合并展示总数与项目列表。
  - 闲置渐进提醒（3 分钟 → 10 分钟 → 30 分钟 → 每 1 小时）通过 `InactivityReminderReceiver` 配合 `AlarmManager.setAndAllowWhileIdle` 调度，保障设备休眠后仍按期触发。

---

## 五、协作与维护约定

- 改动与 `COMPONENT_LOADING_ORDER.md` 涉及的启动、Pager 门控、时钟读取位置或底栏相关的代码时，须保持性能约束并在必要时同步更新文档。
- 涉及 Room 表结构调整时必须编写无损 `Migration` 并同步 `CsvCodec` 与 `AutoBackupStore` 兼容性。
- 不修改与当前任务无关的代码；是否升版、构建 APK、提交、推送或创建 Release 以用户明确要求为准。
- 所有文本文件使用 UTF-8 编码保存。
