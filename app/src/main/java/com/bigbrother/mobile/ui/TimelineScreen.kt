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

@Composable
internal fun TimelineScreen(
    viewModel: MainViewModel,
    settings: AppSettings,
    records: List<RecordEntity>,
    groups: List<GroupEntity>,
    eventsByGroup: Map<String, List<EventEntity>>,
    notedRecordIds: Set<String>,
    contentActive: Boolean,
    onRecordClick: (RecordEntity) -> Unit,
    onAddManualRecord: (LocalDate) -> Unit,
    onRegisterOnboardingTarget: (OnboardingTarget, Rect) -> Unit
) {
    val day by viewModel.timelineDate.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var calendarExpanded by rememberSaveable { mutableStateOf(false) }
    var compactView by rememberSaveable { mutableStateOf(false) }
    var blankFillModeActive by rememberSaveable { mutableStateOf(false) }
    var backfillMenuExpanded by remember { mutableStateOf(false) }
    var blankSlotInterval by remember { mutableStateOf<Pair<Long, Long>?>(null) }

    if (blankSlotInterval != null) {
        BlankSlotBackfillDialog(
            interval = blankSlotInterval!!,
            groups = groups,
            eventsByGroup = eventsByGroup,
            onDismiss = { blankSlotInterval = null },
            onConfirm = { eventId, startTime, endTime ->
                blankSlotInterval = null
                blankFillModeActive = false
                viewModel.handleBlankSlotConfirm(eventId, startTime, endTime)
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MiuixCalendarHeader(
            selectedDate = day,
            mode = CalendarHeaderMode.Day,
            expanded = calendarExpanded,
            onExpandedChange = { calendarExpanded = it },
            onDateSelected = viewModel::setTimelineDate,
            modifier = Modifier
                .onGloballyPositioned { coordinates ->
                    onRegisterOnboardingTarget(OnboardingTarget.TimelineControls, coordinates.boundsInRoot())
                },
            actions = {
                MiuixLiquidGlassCapsuleButton(
                    text = if (compactView) "比例" else "紧凑",
                    onClick = { compactView = !compactView }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box {
                    MiuixLiquidGlassCapsuleButton(
                        text = if (blankFillModeActive) "退出填补" else "补录",
                        onClick = {
                            if (blankFillModeActive) {
                                blankFillModeActive = false
                            } else {
                                backfillMenuExpanded = true
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = backfillMenuExpanded,
                        onDismissRequest = { backfillMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("点选空白填补") },
                            onClick = {
                                backfillMenuExpanded = false
                                blankFillModeActive = true
                                viewModel.showToast("点击时间轴空白区域即可快速填补")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("手动补录") },
                            onClick = {
                                backfillMenuExpanded = false
                                onAddManualRecord(day)
                            }
                        )
                    }
                }
            }
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .collapseCalendarOnBodyInteraction(calendarExpanded) { calendarExpanded = false }
                .overScrollVertical(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 8.dp,
                end = 16.dp,
                bottom = LocalMainBottomBarPadding.current
            )
        ) {
            item {
                Text(
                    if (compactView) "点击色块查看详情，记录按开始时间紧凑排列"
                    else "点击色块查看详情，双指纵向缩放时间轴",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                TimelineContent(
                    settings = settings,
                    records = records,
                    day = day,
                    listState = listState,
                    notedRecordIds = notedRecordIds,
                    compactView = compactView,
                    contentActive = contentActive,
                    blankFillModeActive = blankFillModeActive,
                    onBlankSlotClick = { startMs, endMs -> blankSlotInterval = startMs to endMs },
                    onRecordClick = onRecordClick
                )
            }
        }
    }
}

@Composable
internal fun TimelineContent(
    settings: AppSettings,
    records: List<RecordEntity>,
    day: LocalDate,
    listState: LazyListState,
    notedRecordIds: Set<String>,
    compactView: Boolean,
    contentActive: Boolean,
    blankFillModeActive: Boolean = false,
    onBlankSlotClick: ((startTime: Long, endTime: Long) -> Unit)? = null,
    onRecordClick: (RecordEntity) -> Unit
) {
    val dayStart = remember(day) { TimeUtils.startOfDay(day) }
    val dayEnd = remember(day) { TimeUtils.startOfDay(day.plusDays(1)) }
    val showNowLine = contentActive && day == LocalDate.now()
    val hasRunningRecords = contentActive && records.any { it.endTime == null }
    val clockState = rememberClockState(enabled = showNowLine || hasRunningRecords)
    val runningTick = if (hasRunningRecords) clockState.value else 0L
    val calculationKey = remember(records, dayStart, dayEnd, notedRecordIds) { Any() }
    var calculation by remember { mutableStateOf<Pair<Any, List<TimelineRecordUi>>?>(null) }

    LaunchedEffect(contentActive, calculationKey, runningTick) {
        if (!contentActive) return@LaunchedEffect
        val nowMs = if (hasRunningRecords) runningTick else System.currentTimeMillis()
        val items = withContext(Dispatchers.Default) {
            buildTimelineItems(records, dayStart, dayEnd, nowMs, notedRecordIds)
        }
        calculation = calculationKey to items
    }
    val dayRecords = calculation?.takeIf { it.first === calculationKey }?.second
    var timelineVerticalScale by rememberSaveable(day.toString()) { mutableFloatStateOf(1f) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (contentActive && dayRecords == null) {
            Text("正在加载记录…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (dayRecords?.isEmpty() == true) {
            Text("这一天没有记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (compactView) {
            if (!dayRecords.isNullOrEmpty()) {
                CompactTimelineView(
                    items = dayRecords,
                    settings = settings,
                    onRecordClick = onRecordClick
                )
            }
        } else {
            TimelineDayView(
                items = dayRecords.orEmpty(),
                dayStart = dayStart,
                settings = settings,
                clockState = clockState,
                showNowLine = showNowLine,
                verticalScale = timelineVerticalScale,
                parentListState = listState,
                blankFillModeActive = blankFillModeActive,
                onBlankSlotClick = onBlankSlotClick,
                onVerticalScaleChange = { timelineVerticalScale = it },
                onRecordClick = onRecordClick
            )
        }
    }
}

data class TimelineRecordUi(
    val record: RecordEntity,
    val startTime: Long,
    val endTime: Long,
    val lane: Int = 0,
    val laneCount: Int = 1,
    val hasNote: Boolean = false
)

internal val eventUiComparator = compareByDescending<EventEntity> { it.isFavorite }.thenBy { it.sortOrder }.thenBy { it.name }

internal fun List<GroupEntity>.visibleGroupsForUi(): List<GroupEntity> =
    filterNot { it.isDeleted }.sortedWith(compareBy<GroupEntity> { it.isSystem }.thenBy { it.sortOrder }.thenBy { it.name })

internal fun List<EventEntity>.visibleEventsForUi(): List<EventEntity> = filterNot { it.isDeleted }

internal fun List<EventEntity>.sortedForUi(eventRecordCounts: Map<String, Int> = emptyMap()): List<EventEntity> =
    sortedWith(compareByDescending<EventEntity> { eventRecordCounts[it.id] ?: 0 }.then(eventUiComparator))

internal fun groupIdsWithEvents(
    groups: List<GroupEntity>,
    eventsByGroup: Map<String, List<EventEntity>>,
    sortedEvents: List<EventEntity>
): List<String> {
    val knownIds = groups.map { it.id }.toSet()
    val knownGroupIds = groups.filter { eventsByGroup[it.id].orEmpty().isNotEmpty() }.map { it.id }
    val missingGroupIds = sortedEvents.map { it.groupId }.distinct().filter { it !in knownIds }
    return knownGroupIds + missingGroupIds
}

internal fun buildTimelineItems(
    records: List<RecordEntity>,
    dayStart: Long,
    dayEnd: Long,
    now: Long,
    notedRecordIds: Set<String>
): List<TimelineRecordUi> {
    val clipped = records.mapNotNull { record ->
        val actualEnd = record.endTime ?: now
        val clippedStart = maxOf(record.startTime, dayStart)
        val clippedEnd = minOf(actualEnd, dayEnd)
        if (actualEnd <= dayStart || record.startTime >= dayEnd || clippedEnd <= clippedStart) null
        else TimelineRecordUi(
            record = record,
            startTime = clippedStart,
            endTime = clippedEnd,
            hasNote = record.noteText.isNotBlank() || record.id in notedRecordIds
        )
    }.sortedBy { it.startTime }
    return positionTimelineRecords(clipped)
}

internal fun timelineMinute(timestamp: Long): Long = timestamp / 60_000L

internal fun timelineOverlapClusters(items: List<TimelineRecordUi>): List<List<TimelineRecordUi>> {
    val sorted = items.sortedBy { it.startTime }
    val clusters = mutableListOf<List<TimelineRecordUi>>()
    var index = 0
    while (index < sorted.size) {
        val cluster = mutableListOf<TimelineRecordUi>()
        var clusterEndMinute = timelineMinute(sorted[index].endTime)
        while (index < sorted.size && (cluster.isEmpty() || timelineMinute(sorted[index].startTime) < clusterEndMinute)) {
            val item = sorted[index]
            cluster += item
            val itemEndMinute = timelineMinute(item.endTime)
            if (itemEndMinute > clusterEndMinute) clusterEndMinute = itemEndMinute
            index++
        }
        clusters += cluster
    }
    return clusters
}

internal fun positionTimelineRecords(items: List<TimelineRecordUi>): List<TimelineRecordUi> {
    val result = mutableListOf<TimelineRecordUi>()
    timelineOverlapClusters(items).forEach { cluster ->
        val laneEnds = mutableListOf<Long>()
        val positioned = cluster.map { item ->
            val itemStartMinute = timelineMinute(item.startTime)
            val lane = laneEnds.indexOfFirst { timelineMinute(it) <= itemStartMinute }.let { if (it >= 0) it else laneEnds.size }
            if (lane == laneEnds.size) laneEnds += item.endTime else laneEnds[lane] = item.endTime
            item.copy(lane = lane)
        }
        val laneCount = laneEnds.size.coerceAtLeast(1)
        result += positioned.map { it.copy(laneCount = laneCount) }
    }
    return result.sortedBy { it.startTime }
}

internal val stopParentScrollAtBoundsConnection = object : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = Offset(0f, available.y)
    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = Velocity(0f, available.y)
}

internal fun Modifier.stopParentScrollAtBounds(enabled: Boolean = true): Modifier =
    if (enabled) nestedScroll(stopParentScrollAtBoundsConnection) else this

internal val stopParentHorizontalScrollAtBoundsConnection = object : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = Offset(available.x, 0f)
    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = Velocity(available.x, 0f)
}

internal fun Modifier.stopParentHorizontalScrollAtBounds(enabled: Boolean = true): Modifier =
    if (enabled) nestedScroll(stopParentHorizontalScrollAtBoundsConnection) else this

private const val TIMELINE_MIN_VERTICAL_SCALE = 0.7f
private const val TIMELINE_MAX_VERTICAL_SCALE = 36f

internal class TimelineFlingController {
    var job: Job? = null
}

internal fun Modifier.timelineTransformGestures(
    onTransform: State<(Offset, Offset, Float) -> Unit>,
    onGestureStart: State<() -> Unit>,
    onSingleFingerFling: State<(Float) -> Unit>
): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        onGestureStart.value()

        var singlePointerId = down.id
        var singleVelocityTracker: VelocityTracker? = null
        var singleTravelY = 0f
        var accumulatedMultiPan = Offset.Zero
        var accumulatedMultiZoom = 1f
        var multiGestureStarted = false
        var previousPointerCount = 1

        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val pressedChanges = event.changes.filter { it.pressed }
            val pointerCount = pressedChanges.size

            if (pointerCount >= 2) {
                val centroid = event.calculateCentroid(useCurrent = false)
                val centroidSize = event.calculateCentroidSize(useCurrent = false)
                val pan = event.calculatePan()
                val zoom = event.calculateZoom()
                if (centroid.x.isFinite() && centroid.y.isFinite() && pan.x.isFinite() && pan.y.isFinite() && zoom.isFinite() && zoom > 0f) {
                    accumulatedMultiPan += pan
                    accumulatedMultiZoom *= zoom
                    if (!multiGestureStarted) {
                        val panMotion = accumulatedMultiPan.getDistance()
                        val zoomMotion = abs(1f - accumulatedMultiZoom) * centroidSize
                        multiGestureStarted = panMotion > viewConfiguration.touchSlop || zoomMotion > viewConfiguration.touchSlop
                    }
                    if (multiGestureStarted) {
                        onTransform.value(centroid, pan, zoom)
                    }
                }
                singleVelocityTracker = null
                singleTravelY = 0f
            } else if (pointerCount == 1 && multiGestureStarted) {
                val change = pressedChanges.first()
                if (previousPointerCount != 1 || change.id != singlePointerId || singleVelocityTracker == null) {
                    singlePointerId = change.id
                    singleVelocityTracker = VelocityTracker().apply {
                        addPosition(change.uptimeMillis, change.position)
                    }
                    singleTravelY = 0f
                } else {
                    val pan = change.position - change.previousPosition
                    singleVelocityTracker.addPosition(change.uptimeMillis, change.position)
                    singleTravelY += abs(pan.y)
                    if (pan.x.isFinite() && pan.y.isFinite() && pan != Offset.Zero) {
                        onTransform.value(change.previousPosition, pan, 1f)
                    }
                }
            } else if (pointerCount == 0 && multiGestureStarted) {
                val releasedChange = event.changes.firstOrNull { it.id == singlePointerId }
                val velocityTracker = singleVelocityTracker
                if (previousPointerCount == 1 && releasedChange != null && velocityTracker != null) {
                    velocityTracker.addPosition(releasedChange.uptimeMillis, releasedChange.position)
                    if (singleTravelY > viewConfiguration.touchSlop) {
                        val maximumVelocity = viewConfiguration.maximumFlingVelocity
                        val velocityY = velocityTracker.calculateVelocity().y
                            .coerceIn(-maximumVelocity, maximumVelocity)
                        if (velocityY.isFinite() && abs(velocityY) > 1f) {
                            onSingleFingerFling.value(velocityY)
                        }
                    }
                }
            }

            if (multiGestureStarted) {
                event.changes.forEach { change ->
                    if (change.position != change.previousPosition) change.consume()
                }
            }
            previousPointerCount = pointerCount
            if (pointerCount == 0) break
        }
    }
}
internal fun timelineTimeText(item: TimelineRecordUi, settings: AppSettings): String =
    TimeUtils.formatTime(item.startTime, settings.use24Hour) + "→" + TimeUtils.formatTime(item.endTime, settings.use24Hour)

@Composable
internal fun CompactTimelineView(
    items: List<TimelineRecordUi>,
    settings: AppSettings,
    onRecordClick: (RecordEntity) -> Unit
) {
    val clusters = remember(items) { timelineOverlapClusters(items) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        clusters.forEach { cluster ->
            val laneCount = cluster.maxOfOrNull { it.laneCount }?.coerceAtLeast(1) ?: 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Top
            ) {
                repeat(laneCount) { lane ->
                    val laneItems = cluster.filter { it.lane == lane }.sortedBy { it.startTime }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        laneItems.forEach { item ->
                            CompactTimelineRecordBlock(
                                item = item,
                                settings = settings,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onRecordClick(item.record) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CompactTimelineRecordBlock(
    item: TimelineRecordUi,
    settings: AppSettings,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val color = colorFromArgb(item.record.groupColorArgbSnapshot)
    val nameText = if (item.hasNote) "★ " + item.record.eventNameSnapshot else item.record.eventNameSnapshot
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                nameText,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                timelineTimeText(item, settings),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun TimelineDayView(
    items: List<TimelineRecordUi>,
    dayStart: Long,
    settings: AppSettings,
    clockState: State<Long>,
    showNowLine: Boolean,
    verticalScale: Float,
    parentListState: LazyListState,
    blankFillModeActive: Boolean = false,
    onBlankSlotClick: ((startTime: Long, endTime: Long) -> Unit)? = null,
    onVerticalScaleChange: (Float) -> Unit,
    onRecordClick: (RecordEntity) -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val flingBehavior = ScrollableDefaults.flingBehavior()
    val flingController = remember { TimelineFlingController() }
    val scale = verticalScale.coerceIn(TIMELINE_MIN_VERTICAL_SCALE, TIMELINE_MAX_VERTICAL_SCALE)
    val minuteHeightAtScaleOnePx = with(density) { 1.dp.toPx() }
    val topPaddingPx = with(density) { 8.dp.toPx() }
    val gestureStartHandler = rememberUpdatedState<() -> Unit> {
        flingController.job?.cancel()
        flingController.job = null
    }
    val singleFingerFlingHandler = rememberUpdatedState<(Float) -> Unit> { initialVelocity ->
        flingController.job?.cancel()
        flingController.job = scope.launch {
            parentListState.scroll {
                with(flingBehavior) {
                    performFling(initialVelocity)
                }
            }
        }
    }
    val transformHandler = rememberUpdatedState<(Offset, Offset, Float) -> Unit> { centroid, pan, gestureZoom ->
        if (gestureZoom.isFinite() && gestureZoom > 0f && centroid.y.isFinite() && pan.y.isFinite()) {
            val oldScale = scale
            val newScale = (oldScale * gestureZoom)
                .coerceIn(TIMELINE_MIN_VERTICAL_SCALE, TIMELINE_MAX_VERTICAL_SCALE)
            val appliedZoom = newScale / oldScale
            val oldMinuteHeightPx = minuteHeightAtScaleOnePx * oldScale
            val anchorY = (centroid.y - topPaddingPx)
                .coerceIn(0f, oldMinuteHeightPx * 1440f)
            val scrollDelta = anchorY * (appliedZoom - 1f) - pan.y

            if (abs(newScale - oldScale) > 0.001f) {
                onVerticalScaleChange(newScale)
            }
            if (abs(scrollDelta) > 0.01f) {
                parentListState.dispatchRawDelta(scrollDelta)
            }
        }
    }
    val labelWidth = 54.dp
    val minuteHeight = 1.dp * scale
    val timelineHeight = minuteHeight * 1440f
    Card(
        modifier = Modifier.timelineTransformGestures(
            onTransform = transformHandler,
            onGestureStart = gestureStartHandler,
            onSingleFingerFling = singleFingerFlingHandler
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = LocalComponentAlpha.current))
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(timelineHeight + 16.dp).padding(vertical = 8.dp)) {
            val backgroundClickModifier = if (blankFillModeActive && onBlankSlotClick != null) {
                Modifier.pointerInput(items, dayStart, minuteHeight) {
                    detectTapGestures { offset ->
                        val clickY = offset.y
                        val minuteHeightPx = minuteHeight.toPx()
                        val clickedMinute = (clickY / minuteHeightPx).coerceIn(0f, 1440f)
                        val clickedTimestamp = dayStart + (clickedMinute * 60_000L).toLong()

                        val prevItem = items
                            .filter { it.endTime <= clickedTimestamp }
                            .maxByOrNull { it.endTime }
                        val startMs = prevItem?.endTime ?: dayStart

                        val nextItem = items
                            .filter { it.startTime >= clickedTimestamp }
                            .minByOrNull { it.startTime }
                        val isToday = TimeUtils.toLocalDate(dayStart) == LocalDate.now()
                        val currentNow = clockState.value
                        val endMs = nextItem?.startTime ?: if (isToday) minOf(currentNow, dayStart + 86_400_000L) else (dayStart + 86_400_000L)

                        if (endMs > startMs) {
                            onBlankSlotClick(startMs, endMs)
                        }
                    }
                }
            } else {
                Modifier
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(backgroundClickModifier)
            )

            val contentWidth = maxWidth - labelWidth - 8.dp
            repeat(25) { hour ->
                val y = minuteHeight * (hour * 60f)
                Text(
                    text = hour.toString().padStart(2, '0') + ":00",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.offset(y = y - 7.dp).width(labelWidth),
                    textAlign = TextAlign.End
                )
                Box(
                    modifier = Modifier
                        .offset(x = labelWidth + 6.dp, y = y)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
            items.forEach { item ->
                val topMinutes = ((item.startTime - dayStart).toDouble() / 60000.0).coerceIn(0.0, 1440.0)
                val durationMinutes = ((item.endTime - item.startTime).toDouble() / 60000.0).coerceAtLeast(1.0)
                val blockHeight = (minuteHeight * durationMinutes.toFloat()).let { if (it < 8.dp) 8.dp else it }
                val laneWidth = contentWidth / item.laneCount
                TimelineRecordBlock(
                    item = item,
                    settings = settings,
                    modifier = Modifier
                        .offset(x = labelWidth + 6.dp + laneWidth * item.lane, y = minuteHeight * topMinutes.toFloat())
                        .width(laneWidth - 4.dp)
                        .height(blockHeight),
                    blockHeight = blockHeight,
                    showDetails = blockHeight >= 24.dp,
                    onClick = { onRecordClick(item.record) }
                )
            }
            if (showNowLine) {
                TimelineNowLine(
                    dayStart = dayStart,
                    minuteHeight = minuteHeight,
                    labelWidth = labelWidth,
                    contentWidth = contentWidth,
                    use24Hour = settings.use24Hour,
                    clockState = clockState
                )
            }
        }
    }
}

@Composable
private fun TimelineNowLine(
    dayStart: Long,
    minuteHeight: Dp,
    labelWidth: Dp,
    contentWidth: Dp,
    use24Hour: Boolean,
    clockState: State<Long>
) {
    val now = clockState.value
    val nowMinutes = ((now - dayStart).toDouble() / 60000.0).coerceIn(0.0, 1440.0)
    val nowY = minuteHeight * nowMinutes.toFloat()
    Box(
        modifier = Modifier
            .offset(x = labelWidth + 6.dp, y = nowY)
            .width(contentWidth)
            .height(2.dp)
            .background(MaterialTheme.colorScheme.error)
    )
    Text(
        text = TimeUtils.formatTime(now, use24Hour),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.offset(x = 0.dp, y = nowY - 7.dp).width(labelWidth),
        textAlign = TextAlign.End
    )
}
@Composable
internal fun TimelineRecordBlock(
    item: TimelineRecordUi,
    settings: AppSettings,
    modifier: Modifier,
    blockHeight: Dp,
    showDetails: Boolean,
    onClick: () -> Unit
) {
    val color = colorFromArgb(item.record.groupColorArgbSnapshot)
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        onClick = onClick
    ) {
        if (showDetails) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val noteText = remember(item.record.id, item.record.noteText, item.hasNote) {
                    if (item.record.noteText.isNotBlank()) item.record.noteText
                    else if (item.hasNote) "[图片]" else ""
                }
                val nameText = if (item.hasNote) "★ " + item.record.eventNameSnapshot else item.record.eventNameSnapshot
                val timeText = timelineTimeText(item, settings)
                val density = LocalDensity.current
                val labelStyle = MaterialTheme.typography.labelSmall
                val textMeasurer = rememberTextMeasurer()
                val lineHeightPx = textMeasurer.measure("Ag", style = labelStyle, maxLines = 1).size.height
                    .toFloat()
                    .coerceAtLeast(1f)
                val blockHeightPx = with(density) { blockHeight.toPx() }
                val verticalPaddingPx = with(density) { 3.dp.toPx() * 2 }
                val horizontalPaddingPx = with(density) { 4.dp.roundToPx() * 2 }
                val rowSpacingPx = with(density) { 3.dp.roundToPx() }
                val contentWidthPx = (constraints.maxWidth - horizontalPaddingPx).coerceAtLeast(0)
                val nameWidthPx = textMeasurer.measure(nameText, style = labelStyle, maxLines = 1).size.width
                val timeWidthPx = textMeasurer.measure(timeText, style = labelStyle, maxLines = 1).size.width
                val singleLineHeader = nameWidthPx + rowSpacingPx + timeWidthPx <= contentWidthPx
                val headerLineCount = if (singleLineHeader) 1 else 2
                val headerHeightPx = lineHeightPx * headerLineCount
                val canShowHeader = blockHeightPx >= verticalPaddingPx + headerHeightPx
                val noteMaxLines = ((blockHeightPx - verticalPaddingPx - headerHeightPx) / lineHeightPx)
                    .toInt()
                    .coerceAtLeast(0)

                if (canShowHeader) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 3.dp)) {
                        if (singleLineHeader) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    nameText,
                                    style = labelStyle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Text(
                                    timeText,
                                    style = labelStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                nameText,
                                style = labelStyle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                timeText,
                                style = labelStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (noteText.isNotBlank() && noteMaxLines > 0) {
                            Text(
                                noteText,
                                style = labelStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = noteMaxLines,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BlankSlotBackfillDialog(
    interval: Pair<Long, Long>,
    groups: List<GroupEntity>,
    eventsByGroup: Map<String, List<EventEntity>>,
    onDismiss: () -> Unit,
    onConfirm: (eventId: String, startTime: Long, endTime: Long) -> Unit
) {
    var selectedGroupId by remember(groups) { mutableStateOf<String?>(null) }
    var selectedEventId by remember { mutableStateOf("") }
    val (startTime, endTime) = interval
    val groupById = remember(groups) { groups.associateBy { it.id } }

    val displayEvents = remember(selectedGroupId, eventsByGroup) {
        if (selectedGroupId == null) {
            eventsByGroup.values.flatten().distinctBy { it.id }
        } else {
            eventsByGroup[selectedGroupId].orEmpty()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "填补空白时段",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${TimeUtils.formatTime(startTime, false)} → ${TimeUtils.formatTime(endTime, false)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "选择分组与事件：",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedGroupId == null,
                        onClick = { selectedGroupId = null },
                        label = { Text("全部") }
                    )
                    groups.forEach { group ->
                        FilterChip(
                            selected = selectedGroupId == group.id,
                            onClick = { selectedGroupId = group.id },
                            label = { Text(group.name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(colorFromArgb(group.colorArgb), CircleShape)
                                )
                            }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                ) {
                    if (displayEvents.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("无可用事件", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.padding(6.dp)) {
                            items(displayEvents) { event ->
                                val selected = selectedEventId == event.id
                                val group = groupById[event.groupId]
                                val groupColor = colorFromArgb(group?.colorArgb ?: 0xFF9E9E9E.toInt())

                                Surface(
                                    onClick = { selectedEventId = event.id },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { selectedEventId = event.id }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(groupColor, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (event.isFavorite) "★ ${event.name}" else event.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (selectedEventId.isNotBlank()) {
                                onConfirm(selectedEventId, startTime, endTime)
                            }
                        },
                        enabled = selectedEventId.isNotBlank()
                    ) {
                        Text("确认填补")
                    }
                }
            }
        }
    }
}



