@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.bigbrother.mobile.ui

import android.Manifest
import android.net.Uri
import androidx.core.net.toUri
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewDay
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Velocity
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bigbrother.mobile.data.AppSettings
import com.bigbrother.mobile.data.IttForegroundService
import com.bigbrother.mobile.data.AutoBackupStore
import com.bigbrother.mobile.data.IttNotificationHelper
import com.bigbrother.mobile.data.TaskEntity
import com.bigbrother.mobile.R
import com.bigbrother.mobile.data.EventEntity
import com.bigbrother.mobile.data.EventGridColumns
import com.bigbrother.mobile.data.FontScaleMode
import com.bigbrother.mobile.data.GroupEntity
import com.bigbrother.mobile.data.NoteImageEntity
import com.bigbrother.mobile.data.RecordEntity
import com.bigbrother.mobile.data.ThemeMode
import com.bigbrother.mobile.data.TotalDurationMode
import com.bigbrother.mobile.data.UiStyle
import com.bigbrother.mobile.data.WallpaperMode
import com.bigbrother.mobile.domain.GroupStat
import com.bigbrother.mobile.domain.StatsCalculator
import com.bigbrother.mobile.domain.StatsRangeKind
import com.bigbrother.mobile.domain.StatsResult
import com.bigbrother.mobile.domain.TimeUtils
import com.bigbrother.mobile.voice.VoiceInputDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.DropdownImpl as MiuixDropdownItem
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.ListPopupColumn as MiuixListPopupColumn
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ChevronForward as MiuixChevronForward
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.time.Duration
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.roundToInt

enum class OnboardingTarget {
    HomeEvents,
    TimelineControls,
    NotesControls,
    StatsChart,
    SettingsMenu
}

internal data class OnboardingStep(
    val tab: AppTab,
    val target: OnboardingTarget,
    val title: String,
    val description: String
)

internal val onboardingSteps = listOf(
    OnboardingStep(
        tab = AppTab.Home,
        target = OnboardingTarget.HomeEvents,
        title = "首页：开始与结束计时",
        description = "短按事件卡片可以管理事件，长按 0.5 秒开始计时。正在进行中的记录会显示在首页，长按记录即可结束计时。",
    ),
    OnboardingStep(
        tab = AppTab.Timeline,
        target = OnboardingTarget.TimelineControls,
        title = "时间轴：查看和补录",
        description = "按日期查看记录，点击色块可以编辑或克隆。顶部可以补录记录，并在比例视图与紧凑视图之间切换。",
    ),
    OnboardingStep(
        tab = AppTab.Notes,
        target = OnboardingTarget.NotesControls,
        title = "备注：集中查看记录说明",
        description = "这里按日期显示带有文字或图片备注的记录。点击记录可以查看备注，也可以继续编辑。",
    ),
    OnboardingStep(
        tab = AppTab.Stats,
        target = OnboardingTarget.StatsChart,
        title = "统计：查看时间分布",
        description = "可以切换天、周、月、学期及日期范围。点击分组饼图可查看组内事件占比，下方会显示事件排行。",
    ),
    OnboardingStep(
        tab = AppTab.Settings,
        target = OnboardingTarget.SettingsMenu,
        title = "设置：主题与数据管理",
        description = "这里可以切换 Material 或 MiuiX、Monet 动态色、悬浮底栏和液态玻璃，并导入或导出备份。",
    )
)

internal enum class SettingsPage {
    Main,
    Appearance,
    Behavior,
    HomeDisplay,
    Statistics,
    Semester,
    Data,
    FamilySync
}

internal data class SettingsMenuEntry(
    val page: SettingsPage,
    val title: String,
    val summary: String,
    val icon: ImageVector
)

internal val settingsMenuEntries = listOf(
    SettingsMenuEntry(SettingsPage.Appearance, "主题设置", "自定义更多主题选项", Icons.Rounded.Palette),
    SettingsMenuEntry(SettingsPage.Behavior, "行为", "震动反馈和收藏自动填充", Icons.Rounded.Swipe),
    SettingsMenuEntry(SettingsPage.HomeDisplay, "首页显示", "首页区块、时钟和事件按钮布局", Icons.Rounded.Home),
    SettingsMenuEntry(SettingsPage.Statistics, "统计", "统计口径", Icons.Rounded.BarChart),
    SettingsMenuEntry(SettingsPage.Semester, "学期设置", "学期起始日期和周数", Icons.Rounded.CalendarMonth),
    SettingsMenuEntry(SettingsPage.Data, "导入 / 导出", "备份、恢复和数据迁移", Icons.Rounded.ImportExport),
    SettingsMenuEntry(SettingsPage.FamilySync, "家庭看板同步", "自动上传 CSV 到家庭看板", Icons.Rounded.CloudUpload)
)

internal data class AccentColorPreset(val name: String, val color: Color)

internal data class NoteProjection(
    val sourceRecords: List<RecordEntity>,
    val sourceImages: List<NoteImageEntity>,
    val imageRecordIds: Set<String>,
    val notedRecordIds: Set<String>,
    val notedRecords: List<RecordEntity>,
    val taskDurationsMs: Map<String, Long>
)

internal val accentColorPresets = listOf(
    AccentColorPreset("蓝色", Color(0xFF4F6BED)),
    AccentColorPreset("靛蓝", Color(0xFF5966D9)),
    AccentColorPreset("紫色", Color(0xFF8E5CD9)),
    AccentColorPreset("粉色", Color(0xFFD9588C)),
    AccentColorPreset("红色", Color(0xFFD94C4C)),
    AccentColorPreset("橙色", Color(0xFFE07A35)),
    AccentColorPreset("绿色", Color(0xFF3A9B62)),
    AccentColorPreset("青色", Color(0xFF258F9B)),
)

@Composable
fun AppRoot(
    viewModel: MainViewModel,
    onStartupContentReady: () -> Unit
) {
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    val noteImages by viewModel.noteImages.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val statsRange by viewModel.statsRange.collectAsStateWithLifecycle()
    val statsDate by viewModel.statsDate.collectAsStateWithLifecycle()
    val notesDate by viewModel.notesDate.collectAsStateWithLifecycle()
    val homeContentReady by viewModel.homeContentReady.collectAsStateWithLifecycle()

    var showAddGroup by rememberSaveable { mutableStateOf(false) }
    var showAddEvent by rememberSaveable { mutableStateOf(false) }
    var showAddEventGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var manualRecordDate by remember { mutableStateOf<LocalDate?>(null) }
    var activeSettingsPageName by rememberSaveable { mutableStateOf(SettingsPage.Main.name) }
    var showSemesterStartDialog by rememberSaveable { mutableStateOf(false) }
    var showWallpaperEditor by rememberSaveable { mutableStateOf(false) }
    var showVoiceInput by rememberSaveable { mutableStateOf(false) }

    val activeSettingsPage = SettingsPage.entries.firstOrNull { it.name == activeSettingsPageName } ?: SettingsPage.Main
    val isSettingsSubpage = activeSettingsPage != SettingsPage.Main

    LaunchedEffect(selectedTab) {
        if (selectedTab != AppTab.Settings) activeSettingsPageName = SettingsPage.Main.name
    }

    if (isSettingsSubpage) {
        BackHandler { activeSettingsPageName = SettingsPage.Main.name }
    }

    val context = LocalContext.current
    var exportRangeStartDate by remember { mutableStateOf(LocalDate.now()) }
    var exportRangeEndDate by remember { mutableStateOf(LocalDate.now()) }

    val createRangeCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportRangeCsv(exportRangeStartDate, exportRangeEndDate, uri)
        }
    }

    val createRangeZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            viewModel.exportRangeZip(exportRangeStartDate, exportRangeEndDate, uri)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri: Uri? ->
        if (uri != null) viewModel.exportCsv(uri)
    }
    val importReplaceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) viewModel.importCsv(uri, false)
    }
    val importMergeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) viewModel.importCsv(uri, true)
    }
    val wallpaperLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            viewModel.setWallpaperUri(uri.toString())
        }
    }

    if (showWallpaperEditor) {
        WallpaperEditorDialog(
            settings = settings,
            viewModel = viewModel,
            onPickWallpaper = { wallpaperLauncher.launch(arrayOf("image/*")) },
            onDismiss = { showWallpaperEditor = false }
        )
    }
    if (showSemesterStartDialog) {
        DateWheelDialog(
            title = "学期第一天",
            initialDate = settings.semesterStartDate,
            onDismiss = { showSemesterStartDialog = false },
            onConfirm = {
                viewModel.setSemesterStartDate(it)
                showSemesterStartDialog = false
            }
        )
    }
    var selectedEvent by remember { mutableStateOf<EventEntity?>(null) }
    var selectedGroup by remember { mutableStateOf<GroupEntity?>(null) }
    var selectedRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var editingRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var cloningRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var noteViewRecord by remember { mutableStateOf<RecordEntity?>(null) }
    var noteEditRecord by remember { mutableStateOf<RecordEntity?>(null) }
    val onboardingTargets = remember { mutableStateMapOf<OnboardingTarget, Rect>() }
    var onboardingStepIndex by rememberSaveable { mutableIntStateOf(-1) }
    var onboardingHandledThisSession by rememberSaveable { mutableStateOf(false) }
    var onboardingTargetReady by rememberSaveable { mutableStateOf(false) }

    val visibleGroups = remember(groups) { groups.visibleGroupsForUi() }
    val visibleEvents = remember(events) { events.visibleEventsForUi() }
    val eventRecordCounts = remember(records) {
        records.filterNot { it.isContinuation }.groupingBy { it.eventId }.eachCount()
    }
    val sortedEvents = remember(visibleEvents, eventRecordCounts) { visibleEvents.sortedForUi(eventRecordCounts) }
    val eventsByGroup = remember(sortedEvents) { sortedEvents.groupBy { it.groupId } }
    val eventMap = remember(visibleEvents) { visibleEvents.associateBy { it.id } }
    val groupMap = remember(visibleGroups) { visibleGroups.associateBy { it.id } }
    val openNote: (RecordEntity) -> Unit = { record ->
        if (record.noteText.isNotBlank() || noteImages.any { it.recordId == record.id }) {
            noteViewRecord = record
        } else {
            noteEditRecord = record
        }
    }

    val tabs = remember { appBottomBarDestinations.map { it.tab } }
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val familySyncConfig by viewModel.familySyncConfig.collectAsStateWithLifecycle()

    LaunchedEffect(records, tasks) {
        if (records.isNotEmpty() || tasks.isNotEmpty()) {
            delay(1500L)
            viewModel.triggerAutoSnapshot()
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200)
            viewModel.dismissToast()
        }
    }

    val serviceEnabled = settings.ongoingNotificationEnabled || settings.inactivityReminderEnabled

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && serviceEnabled) {
            IttForegroundService.startService(context)
        }
    }

    LaunchedEffect(serviceEnabled) {
        if (serviceEnabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                IttForegroundService.startService(context)
            }
        } else {
            IttForegroundService.stopService(context)
            IttNotificationHelper.cancelOngoingNotification(context)
        }
    }
    val pagerState = rememberPagerState(initialPage = tabs.indexOf(selectedTab).coerceAtLeast(0), pageCount = { tabs.size })
    val pagerNavigationScope = rememberCoroutineScope()
    val startupReadyCallback by rememberUpdatedState(onStartupContentReady)
    var preloadedPageRadius by remember { mutableIntStateOf(0) }
    var startupPreloadComplete by remember { mutableStateOf(false) }

    LaunchedEffect(homeContentReady) {
        if (!homeContentReady || startupPreloadComplete) return@LaunchedEffect

        // Give the complete home page its own frame, then precompose one inactive page shell per
        // frame. Keeping these shells resident prevents first composition and layout from running
        // during a swipe or bottom-bar animation. Business content remains gated by settledPage.
        withFrameNanos { }
        for (radius in 1..tabs.lastIndex) {
            preloadedPageRadius = radius
            withFrameNanos { }
        }
        // Allow GPU HWUI/Skia pipeline to pre-warm AGSL shaders and allocate offscreen texture layers during Splash
        withFrameNanos { }
        withFrameNanos { }
        startupPreloadComplete = true
        startupReadyCallback()
    }

    val settledTab = tabs.getOrNull(pagerState.settledPage)
    val noteProjectionNeeded = startupPreloadComplete &&
        (settledTab == AppTab.Timeline || settledTab == AppTab.Notes || settledTab == AppTab.Stats)
    var noteProjection by remember { mutableStateOf<NoteProjection?>(null) }
    val validNoteProjection = noteProjection?.takeIf {
        it.sourceRecords === records && it.sourceImages === noteImages
    }

    LaunchedEffect(noteProjectionNeeded, records, noteImages) {
        if (!noteProjectionNeeded) return@LaunchedEffect
        noteProjection = withContext(Dispatchers.Default) {
            val imageIds = noteImages.mapTo(mutableSetOf()) { it.recordId }
            val recordIds = records
                .asSequence()
                .filter { it.noteText.isNotBlank() }
                .mapTo(imageIds.toMutableSet()) { it.id }
            val taskDurations = mutableMapOf<String, Long>()
            val nowMs = System.currentTimeMillis()
            for (r in records) {
                val tid = r.taskId ?: continue
                val end = r.endTime ?: nowMs
                if (end > r.startTime) {
                    taskDurations[tid] = (taskDurations[tid] ?: 0L) + (end - r.startTime)
                }
            }
            NoteProjection(
                sourceRecords = records,
                sourceImages = noteImages,
                imageRecordIds = imageIds,
                notedRecordIds = recordIds,
                notedRecords = records
                    .filter { it.noteText.isNotBlank() || it.id in imageIds }
                    .sortedByDescending { it.startTime },
                taskDurationsMs = taskDurations
            )
        }
    }

    val useFloatingBottomBar = settings.floatingBottomBarEnabled
    val useLiquidGlassBottomBar = useFloatingBottomBar && settings.liquidGlassBottomBarEnabled
    val surfaceColor = MaterialTheme.colorScheme.surface
    val bottomBarBackdrop = if (useLiquidGlassBottomBar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberLayerBackdrop {
            drawRect(surfaceColor)
            drawContent()
        }
    } else {
        null
    }
    val calendarButtonBackdrop = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberLayerBackdrop {
            drawRect(surfaceColor)
            drawContent()
        }
    } else {
        null
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.targetPage }
            .distinctUntilChanged()
            .collect { page ->
                tabs.getOrNull(page)?.let { if (it != selectedTab) viewModel.selectTab(it) }
            }
    }

    LaunchedEffect(onboardingCompleted) {
        if (onboardingCompleted == false && onboardingStepIndex < 0 && !onboardingHandledThisSession) {
            delay(300)
            onboardingStepIndex = 0
        }
    }

    LaunchedEffect(onboardingStepIndex) {
        onboardingTargetReady = false
        val step = onboardingSteps.getOrNull(onboardingStepIndex) ?: return@LaunchedEffect
        onboardingTargets.remove(step.target)
        val page = tabs.indexOf(step.tab)
        if (page >= 0 && pagerState.currentPage != page) {
            pagerState.scrollToPage(page)
        }
        viewModel.selectTab(step.tab)
    }

    val onboardingStep = onboardingSteps.getOrNull(onboardingStepIndex)
    val onboardingTarget = onboardingStep?.let { onboardingTargets[it.target] }
    LaunchedEffect(onboardingStepIndex, onboardingTarget, pagerState.currentPage) {
        val step = onboardingStep ?: return@LaunchedEffect
        val page = tabs.indexOf(step.tab)
        if (pagerState.currentPage == page && onboardingTarget != null) {
            delay(100)
            onboardingTargetReady = true
        }
    }

    var boundaryOverscrollOffset by remember { mutableFloatStateOf(0f) }
    val animatedBoundaryOffset by animateFloatAsState(
        targetValue = boundaryOverscrollOffset,
        animationSpec = spring(
            stiffness = Spring.StiffnessLow,
            dampingRatio = Spring.DampingRatioLowBouncy
        ),
        label = "animatedBoundaryOffset"
    )

    val boundaryNestedScrollConnection = remember(pagerState, isSettingsSubpage) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (isSettingsSubpage || available.x == 0f) return Offset.Zero

                val currentPage = pagerState.currentPage
                val isAtLeftBoundary = currentPage == 0 && available.x > 0
                val isAtRightBoundary = currentPage == tabs.lastIndex && available.x < 0

                if (isAtLeftBoundary || isAtRightBoundary || boundaryOverscrollOffset != 0f) {
                    val maxBound = 1080f
                    val ratio = (abs(boundaryOverscrollOffset) / maxBound).coerceIn(0f, 1f)
                    val factor = (1f - Math.pow(ratio.toDouble(), 0.75).toFloat()) * 0.5f
                    val delta = available.x * factor.coerceAtLeast(0.05f)

                    boundaryOverscrollOffset = if (currentPage == 0) {
                        (boundaryOverscrollOffset + delta).coerceAtLeast(0f)
                    } else if (currentPage == tabs.lastIndex) {
                        (boundaryOverscrollOffset + delta).coerceAtMost(0f)
                    } else {
                        0f
                    }
                    return Offset(available.x, 0f)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                boundaryOverscrollOffset = 0f
                return Velocity.Zero
            }
        }
    }

    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val mainBottomPadding = if (useFloatingBottomBar) 120.dp else navBarBottomPadding + 16.dp

    val mainScreenTranslationX by animateFloatAsState(
        targetValue = if (isSettingsSubpage) -0.25f else 0f,
        animationSpec = tween(220),
        label = "mainScreenTranslationX"
    )

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = mainScreenTranslationX * size.width
                    if (isSettingsSubpage || mainScreenTranslationX != 0f) {
                        compositingStrategy = CompositingStrategy.Offscreen
                        clip = true
                    }
                }
        ) {
            MiuixScaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = androidx.compose.material3.ScaffoldDefaults.contentWindowInsets,
                bottomBar = {
                    AppBottomBar(
                        selectedIndex = pagerState.targetPage.coerceIn(0, tabs.lastIndex),
                        floating = useFloatingBottomBar,
                        liquidGlass = useLiquidGlassBottomBar,
                        backdrop = bottomBarBackdrop,
                        onSelected = { index ->
                            tabs.getOrNull(index)?.let { tab ->
                                viewModel.selectTab(tab)
                                if (pagerState.targetPage != index) {
                                    pagerNavigationScope.launch {
                                        pagerState.animateScrollToPage(
                                            index,
                                            animationSpec = tween(200, easing = FastOutSlowInEasing)
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            ) { padding ->
                val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (bottomBarBackdrop != null) Modifier.layerBackdrop(bottomBarBackdrop) else Modifier)
                ) {
                    AnimatedVisibility(
                        visible = toastMessage != null,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = statusBarTop + 60.dp)
                            .zIndex(100f)
                    ) {
                        toastMessage?.let { msg ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                shadowElevation = 8.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                    WallpaperBackground(
                        settings = settings,
                        glassEffectEnabled = settings.glassEffectEnabled,
                        modifier = if (calendarButtonBackdrop != null) Modifier.layerBackdrop(calendarButtonBackdrop) else Modifier
                    )
                    if (settings.wallpaperMode == WallpaperMode.Image && !settings.wallpaperUri.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(statusBarTop + 140.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.55f),
                                            Color.Black.copy(alpha = 0.22f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .zIndex(1f)
                        )
                    }
                    CompositionLocalProvider(
                        LocalComponentAlpha provides settings.componentAlpha,
                        LocalGlassEffect provides (settings.glassEffectEnabled || useLiquidGlassBottomBar),
                        LocalMainBottomBarPadding provides mainBottomPadding,
                        LocalCalendarButtonBackdrop provides (if (settings.glassEffectEnabled || useLiquidGlassBottomBar) calendarButtonBackdrop else null)
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            pageSpacing = 0.dp,
                            // Shells are precomposed one per frame before Splash exits. Expensive
                            // page content is still deferred until settledPage selects that page.
                            beyondViewportPageCount = preloadedPageRadius,
                            overscrollEffect = null,
                            userScrollEnabled = !isSettingsSubpage,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (useFloatingBottomBar) Modifier else Modifier.padding(padding))
                                .nestedScroll(boundaryNestedScrollConnection)
                                .graphicsLayer {
                                    translationX = animatedBoundaryOffset
                                    if (animatedBoundaryOffset != 0f) {
                                        compositingStrategy = CompositingStrategy.Offscreen
                                    }
                                }
                        ) { page ->
                            val tab = tabs[page]
                            val contentActive = startupPreloadComplete && pagerState.settledPage == page
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clipToBounds()
                            ) {
                                when (tab) {
                                    AppTab.Home -> HomeScreen(
                                        viewModel = viewModel,
                                        settings = settings,
                                        groups = visibleGroups,
                                        events = visibleEvents,
                                        eventsByGroup = eventsByGroup,
                                        eventRecordCounts = eventRecordCounts,
                                        records = records,
                                        contentActive = contentActive,
                                        onEventClick = { selectedEvent = it },
                                        onRecordClick = { selectedRecord = it },
                                        onRecordEnd = { viewModel.endRecord(it.id) },
                                        onAddEventForGroup = { groupId ->
                                            showAddEventGroupId = groupId
                                            showAddEvent = true
                                        },
                                        onAddGroup = { showAddGroup = true },
                                        onGroupLongPress = { selectedGroup = it },
                                        onOpenVoiceInput = { showVoiceInput = true },
                                        onRegisterOnboardingTarget = { key, rect -> if (onboardingCompleted != true) onboardingTargets[key] = rect }
                                    )
                                    AppTab.Timeline -> TimelineScreen(
                                        viewModel = viewModel,
                                        settings = settings,
                                        records = records,
                                        groups = visibleGroups,
                                        eventsByGroup = eventsByGroup,
                                        notedRecordIds = validNoteProjection?.notedRecordIds.orEmpty(),
                                        contentActive = contentActive,
                                        onRecordClick = { selectedRecord = it },
                                        onAddManualRecord = { manualRecordDate = it },
                                        onRegisterOnboardingTarget = { key, rect -> if (onboardingCompleted != true) onboardingTargets[key] = rect }
                                    )
                                    AppTab.Stats -> StatsScreen(
                                        viewModel = viewModel,
                                        settings = settings,
                                        groups = visibleGroups,
                                        events = visibleEvents,
                                        records = records,
                                        tasks = tasks,
                                        taskDurationsMs = validNoteProjection?.taskDurationsMs.orEmpty(),
                                        range = statsRange,
                                        date = statsDate,
                                        contentActive = contentActive,
                                        onRangeChange = viewModel::setStatsRange,
                                        onDateChange = viewModel::setStatsDate,
                                        onOpenNote = openNote,
                                        onRegisterOnboardingTarget = { key, rect -> if (onboardingCompleted != true) onboardingTargets[key] = rect }
                                    )
                                    AppTab.Notes -> NotesScreen(
                                        viewModel = viewModel,
                                        notedRecords = validNoteProjection?.notedRecords.orEmpty(),
                                        imageRecordIds = validNoteProjection?.imageRecordIds.orEmpty(),
                                        groups = visibleGroups,
                                        events = visibleEvents,
                                        tasks = tasks,
                                        taskDurationsMs = validNoteProjection?.taskDurationsMs.orEmpty(),
                                        contentActive = contentActive,
                                        contentLoaded = contentActive && validNoteProjection != null,
                                        date = notesDate,
                                        onDateChange = viewModel::setNotesDate,
                                        onOpen = openNote,
                                        onRegisterOnboardingTarget = { key, rect -> if (onboardingCompleted != true) onboardingTargets[key] = rect }
                                    )
                                    AppTab.Settings -> SettingsMainScreen(
                                        familySyncConfig = familySyncConfig,
                                        onOpenSubpage = { activeSettingsPageName = it.name },
                                        onRestartOnboarding = {
                                            onboardingHandledThisSession = false
                                            onboardingStepIndex = 0
                                        },
                                        onRegisterOnboardingTarget = { key, rect -> if (onboardingCompleted != true) onboardingTargets[key] = rect }
                                    )
                                }
                            }
                        }

                    }
                }
            }
        }
    }

    // Layer 2: Full-screen Z-Index Overlay for Settings Subpages (Placed OUTSIDE Scaffold, ON TOP OF AppBottomBar)
    AnimatedVisibility(
        visible = isSettingsSubpage,
        enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(220)),
        exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(220)),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    clip = true
                }
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
        ) {
            if (activeSettingsPage != SettingsPage.Main) {
                SettingsSubpage(
                    title = when (activeSettingsPage) {
                        SettingsPage.Appearance -> "主题设置"
                        SettingsPage.Behavior -> "行为"
                        SettingsPage.HomeDisplay -> "首页显示"
                        SettingsPage.Statistics -> "统计"
                        SettingsPage.Semester -> "学期设置"
                        SettingsPage.Data -> "导入 / 导出"
                        SettingsPage.FamilySync -> "家庭看板同步"
                        SettingsPage.Main -> "设置"
                    },
                    onBack = { activeSettingsPageName = SettingsPage.Main.name }
                ) {
                    when (activeSettingsPage) {
                        SettingsPage.Appearance -> AppearanceSettings(settings, viewModel) { showWallpaperEditor = true }
                        SettingsPage.Behavior -> BehaviorSettings(settings = settings, viewModel = viewModel)
                        SettingsPage.HomeDisplay -> HomeDisplaySettings(settings = settings, viewModel = viewModel)
                        SettingsPage.Statistics -> StatisticsSettings(settings = settings, viewModel = viewModel)
                        SettingsPage.Semester -> SemesterSettings(settings, viewModel) { showSemesterStartDialog = true }
                        SettingsPage.Data -> DataSettings(
                            viewModel = viewModel,
                            onExportFull = { exportLauncher.launch("big_brother_mobile.zip") },
                            onExportRangeZip = { start, end, filename ->
                                exportRangeStartDate = start
                                exportRangeEndDate = end
                                createRangeZipLauncher.launch(filename)
                            },
                            onExportRangeCsv = { start, end, filename ->
                                exportRangeStartDate = start
                                exportRangeEndDate = end
                                createRangeCsvLauncher.launch(filename)
                            },
                            onImportReplace = { importReplaceLauncher.launch(arrayOf("application/zip", "text/csv", "text/*", "*/*")) },
                            onImportMerge = { importMergeLauncher.launch(arrayOf("application/zip", "text/csv", "text/*", "*/*")) }
                        )
                        SettingsPage.FamilySync -> FamilySyncSettings(viewModel = viewModel)
                        SettingsPage.Main -> Unit
                    }
                }
            }
        }
    }

    if (onboardingStep != null && onboardingTargetReady && onboardingTarget != null) {
        OnboardingOverlay(
            step = onboardingStep,
            stepIndex = onboardingStepIndex,
            stepCount = onboardingSteps.size,
            target = onboardingTarget,
            onSkip = {
                onboardingHandledThisSession = true
                onboardingStepIndex = -1
                viewModel.completeOnboarding()
            },
            onPrevious = {
                onboardingStepIndex = (onboardingStepIndex - 1).coerceAtLeast(0)
            },
            onNext = {
                if (onboardingStepIndex >= onboardingSteps.lastIndex) {
                    onboardingHandledThisSession = true
                    onboardingStepIndex = -1
                    viewModel.completeOnboarding()
                } else {
                    onboardingStepIndex += 1
                }
            }
        )
    }

    if (showAddGroup) {
        AddGroupDialog(
            onDismiss = { showAddGroup = false },
            onConfirm = { name, color -> viewModel.addGroup(name, color); showAddGroup = false }
        )
    }

    if (showVoiceInput) {
        val latestRunning = records.filter { it.endTime == null }.maxByOrNull { it.startTime }
        VoiceInputDialog(
            hasRunningRecord = latestRunning != null,
            runningEventName = latestRunning?.eventNameSnapshot,
            onDismiss = { showVoiceInput = false },
            onCreateTask = { text ->
                viewModel.addTask(title = text)
                viewModel.showToast("已通过语音创建待办")
                showVoiceInput = false
            },
            onAppendToRunningNote = { text ->
                viewModel.appendVoiceNoteToRunning(text)
                showVoiceInput = false
            }
        )
    }

    if (showAddEvent) {
        AddEventDialog(
            groups = visibleGroups,
            initialGroupId = showAddEventGroupId,
            onDismiss = {
                showAddEvent = false
                showAddEventGroupId = null
            },
            onConfirm = { groupId, name ->
                viewModel.addEvent(groupId, name)
                showAddEvent = false
                showAddEventGroupId = null
            }
        )
    }

    selectedGroup?.let { group ->
        val movableGroups = visibleGroups.filterNot { it.isSystem }
        val groupIndex = movableGroups.indexOfFirst { it.id == group.id }
        GroupMenuDialog(
            group = group,
            canMoveUp = groupIndex > 0,
            canMoveDown = groupIndex >= 0 && groupIndex < movableGroups.lastIndex,
            onDismiss = { selectedGroup = null },
            onRename = { name -> viewModel.renameGroup(group.id, name) },
            onChangeColor = { color -> viewModel.changeGroupColor(group.id, color) },
            onMoveUp = {
                viewModel.moveGroup(group.id, -1)
                selectedGroup = null
            },
            onMoveDown = {
                viewModel.moveGroup(group.id, 1)
                selectedGroup = null
            },
            onDelete = {
                viewModel.deleteGroup(group.id)
                selectedGroup = null
            }
        )
    }

    selectedEvent?.let { event ->
        EventMenuDialog(
            event = event,
            groups = visibleGroups,
            onDismiss = { selectedEvent = null },
            onStart = { viewModel.startEvent(event.id); selectedEvent = null },
            onToggleFavorite = { viewModel.toggleFavorite(event.id, !event.isFavorite); selectedEvent = null },
            onRename = { name -> viewModel.renameEvent(event.id, name) },
            onMoveGroup = { groupId -> viewModel.moveEvent(event.id, groupId) },
            onDelete = { viewModel.deleteEvent(event.id); selectedEvent = null }
        )
    }

    selectedRecord?.let { record ->
        RecordDetailDialog(
            record = record,
            event = eventMap[record.eventId],
            group = groupMap[record.groupIdSnapshot],
            onDismiss = { selectedRecord = null },
            onEnd = { viewModel.endRecord(record.id); selectedRecord = null },
            onEdit = {
                editingRecord = record
                selectedRecord = null
            },
            onClone = {
                cloningRecord = record
                selectedRecord = null
            },
            onNote = {
                selectedRecord = null
                openNote(record)
            },
            onDelete = {
                if (record.endTime == null) viewModel.deleteRunningRecord(record.id) else viewModel.deleteHistoryRecord(record.id)
                selectedRecord = null
            }
        )
    }

    cloningRecord?.let { record ->
        CloneRecordDialog(
            record = record,
            sortedEvents = sortedEvents,
            eventsByGroup = eventsByGroup,
            groups = visibleGroups,
            groupById = groupMap,
            onDismiss = { cloningRecord = null },
            onConfirm = { eventId ->
                viewModel.cloneRecord(record.id, eventId)
                cloningRecord = null
            }
        )
    }

    manualRecordDate?.let { date ->
        ManualRecordDialog(
            date = date,
            records = records,
            sortedEvents = sortedEvents,
            eventsByGroup = eventsByGroup,
            groups = visibleGroups,
            groupById = groupMap,
            onDismiss = { manualRecordDate = null },
            onConfirm = { eventId, startTime, endTime ->
                viewModel.addManualRecord(eventId, startTime, endTime)
                manualRecordDate = null
            }
        )
    }

    editingRecord?.let { record ->
        RecordEditorDialog(
            title = "编辑记录",
            record = record,
            records = records,
            sortedEvents = sortedEvents,
            eventsByGroup = eventsByGroup,
            groups = visibleGroups,
            groupById = groupMap,
            onDismiss = { editingRecord = null },
            onConfirm = { eventId, startTime, endTime ->
                viewModel.updateRecord(record.id, eventId, startTime, endTime)
                editingRecord = null
            }
        )
    }

    noteViewRecord?.let { record ->
        NoteViewDialog(
            record = record,
            viewModel = viewModel,
            onEdit = {
                noteViewRecord = null
                noteEditRecord = record
            },
            onDismiss = { noteViewRecord = null }
        )
    }

    noteEditRecord?.let { record ->
        NoteEditorDialog(
            record = record,
            viewModel = viewModel,
            onDismiss = { noteEditRecord = null }
        )
    }
}

@Composable
internal fun OnboardingOverlay(
    step: OnboardingStep,
    stepIndex: Int,
    stepCount: Int,
    target: Rect,
    onSkip: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val density = LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    val scrimColor = Color.Black.copy(alpha = 0.72f)
    val outlineColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {}
            )
    ) {
        val overlayWidth = with(density) { maxWidth.toPx() }
        val overlayHeight = with(density) { maxHeight.toPx() }
        val padding = with(density) { 8.dp.toPx() }
        val highlight = Rect(
            left = (target.left - padding).coerceIn(0f, overlayWidth),
            top = (target.top - padding).coerceIn(0f, overlayHeight),
            right = (target.right + padding).coerceIn(0f, overlayWidth),
            bottom = (target.bottom + padding).coerceIn(0f, overlayHeight)
        )
        val cardAtTop = highlight.bottom > overlayHeight * 0.62f
        val cardModifier = if (cardAtTop) {
            Modifier.align(Alignment.TopCenter).padding(horizontal = 16.dp, vertical = 20.dp)
        } else {
            Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 20.dp)
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(scrimColor, topLeft = Offset.Zero, size = Size(size.width, highlight.top))
            drawRect(
                scrimColor,
                topLeft = Offset(0f, highlight.bottom),
                size = Size(size.width, (size.height - highlight.bottom).coerceAtLeast(0f))
            )
            drawRect(
                scrimColor,
                topLeft = Offset(0f, highlight.top),
                size = Size(highlight.left, highlight.height.coerceAtLeast(0f))
            )
            drawRect(
                scrimColor,
                topLeft = Offset(highlight.right, highlight.top),
                size = Size((size.width - highlight.right).coerceAtLeast(0f), highlight.height.coerceAtLeast(0f))
            )
            drawRoundRect(
                color = outlineColor,
                topLeft = highlight.topLeft,
                size = highlight.size,
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        Card(
            modifier = cardModifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "功能引导",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${stepIndex + 1} / $stepCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    repeat(stepCount) { index ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(
                                    if (index <= stepIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onSkip) { Text("跳过") }
                    Spacer(modifier = Modifier.weight(1f))
                    if (stepIndex > 0) {
                        TextButton(onClick = onPrevious) { Text("上一步") }
                    }
                    Button(onClick = onNext) {
                        Text(if (stepIndex == stepCount - 1) "完成" else "下一步")
                    }
                }
            }
        }
    }
}
