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
internal fun StatsScreen(
    viewModel: MainViewModel,
    settings: AppSettings,
    groups: List<GroupEntity>,
    events: List<EventEntity>,
    records: List<RecordEntity>,
    tasks: List<TaskEntity>,
    taskDurationsMs: Map<String, Long> = emptyMap(),
    range: StatsRangeKind,
    date: LocalDate,
    contentActive: Boolean,
    onRangeChange: (StatsRangeKind) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onOpenNote: (RecordEntity) -> Unit,
    onRegisterOnboardingTarget: (OnboardingTarget, Rect) -> Unit
) {
    var calendarExpanded by rememberSaveable { mutableStateOf(false) }
    var rankingExpanded by rememberSaveable { mutableStateOf(false) }
    val selectedGroupIdState = rememberSaveable { mutableStateOf("") }
    var selectedEventId by rememberSaveable { mutableStateOf<String?>(null) }
    val bounds = remember(range, date, settings.semesterStartDate, settings.semesterWeeks) {
        StatsCalculator.rangeFor(range, date, settings.semesterStartDate, java.time.DayOfWeek.SUNDAY, settings.semesterWeeks)
    }
    val calculationKey = remember(records, events, bounds) { Any() }
    var calculation by remember { mutableStateOf<Pair<Any, StatsResult>?>(null) }

    LaunchedEffect(contentActive, calculationKey) {
        if (!contentActive) return@LaunchedEffect
        val result = withContext(Dispatchers.Default) {
            StatsCalculator.compute(records, events, bounds.first, bounds.second)
        }
        calculation = calculationKey to result
    }
    val result = calculation?.takeIf { it.first === calculationKey }?.second
    val periodStartDate = remember(bounds) { TimeUtils.toLocalDate(bounds.first) }
    val periodEndDate = remember(bounds) { TimeUtils.toLocalDate(bounds.second).minusDays(1) }
    val calendarMode = when (range) {
        StatsRangeKind.Today -> CalendarHeaderMode.Day
        StatsRangeKind.Week -> CalendarHeaderMode.Week
        StatsRangeKind.Month -> CalendarHeaderMode.Month
        StatsRangeKind.Semester -> CalendarHeaderMode.Semester
    }
    val selectedGroupId = selectedGroupIdState.value
    val resultGroups = result?.groups.orEmpty()
    val selectedGroup = remember(resultGroups, selectedGroupId) { findGroupById(resultGroups, selectedGroupId) }
    val displayedEventItems = selectedGroup?.items ?: result?.items.orEmpty()

    LaunchedEffect(resultGroups, selectedGroupId, selectedEventId) {
        val currentGroup = findGroupById(resultGroups, selectedGroupId)
        if (selectedGroupId.isNotEmpty() && currentGroup == null) {
            selectedGroupIdState.value = ""
            selectedEventId = null
        } else if (selectedEventId != null && currentGroup?.items?.none { it.eventId == selectedEventId } != false) {
            selectedEventId = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MiuixCalendarHeader(
            selectedDate = date,
            mode = calendarMode,
            expanded = calendarExpanded,
            onExpandedChange = { calendarExpanded = it },
            onDateSelected = onDateChange,
            semesterStart = periodStartDate,
            semesterEnd = periodEndDate,
            actions = {
                StatsRangeDropdown(
                    range = range,
                    onRangeChange = {
                        calendarExpanded = false
                        onRangeChange(it)
                    }
                )
            }
        )
        LazyColumn(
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryCard(modifier = Modifier.weight(1f), title = "去重时长", value = result?.let { formatDurationToMinute(it.uniqueTotal) } ?: "—")
                SummaryCard(modifier = Modifier.weight(1f), title = "累计时长", value = result?.let { formatDurationToMinute(it.sumTotal) } ?: "—")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryCard(modifier = Modifier.weight(1f), title = "活跃天数", value = result?.activeDays?.toString() ?: "—")
                SummaryCard(modifier = Modifier.weight(1f), title = "事件数", value = result?.items?.size?.toString() ?: "—")
            }
        }
        item {
            SectionCard(
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    onRegisterOnboardingTarget(OnboardingTarget.StatsChart, coordinates.boundsInRoot())
                },
                title = selectedGroup?.let { "分组时间占比 · ${it.groupName}" } ?: "分组时间占比",
                trailing = {
                    if (selectedGroup != null) {
                        TextButton(
                            onClick = {
                                selectedGroupIdState.value = ""
                                selectedEventId = null
                            }
                        ) {
                            Text("返回")
                        }
                    }
                }
            ) {
                when {
                    result == null -> {
                        Text(
                            if (contentActive) "正在计算当前统计范围…" else "打开统计页后计算",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    result.groups.isEmpty() -> {
                        Text("没有可统计的记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    selectedGroup != null -> {
                        GroupEventTimePieChart(
                            group = selectedGroup,
                            selectedEventId = selectedEventId,
                            onEventSelected = { selectedEventId = it }
                        )
                    }
                    else -> {
                        GroupTimePieChart(
                            groups = result.groups,
                            total = result.sumTotal,
                            onGroupSelected = {
                                selectedGroupIdState.value = it.groupId
                                selectedEventId = null
                            }
                        )
                    }
                }
            }
        }
        item {
            SectionCard(title = selectedGroup?.let { "事件排行 · ${it.groupName}" } ?: "事件排行") {
                if (result == null) {
                    Text(
                        if (contentActive) "正在生成事件排行…" else "打开统计页后加载",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (displayedEventItems.isEmpty()) {
                    Text("没有可统计的记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val maxMillis = max(1L, displayedEventItems.maxOf { it.total.toMillis() })
                    val itemsToDisplay = if (rankingExpanded) displayedEventItems else displayedEventItems.take(5)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsToDisplay.forEach { item ->
                            val progress = item.total.toMillis().toFloat() / maxMillis.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(item.eventName, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(formatDurationToMinute(item.total))
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .height(8.dp)
                                            .background(colorFromArgb(item.groupColorArgb))
                                    )
                                }
                            }
                        }

                        if (displayedEventItems.size > 5) {
                            TextButton(
                                onClick = { rankingExpanded = !rankingExpanded },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (rankingExpanded) "收起 ▴" else "展开全部 (${displayedEventItems.size}) ▾")
                            }
                        }
                    }
                }
            }
        }
        item {
            TagClassificationSectionCard(
                viewModel = viewModel,
                groups = groups,
                events = events,
                records = records,
                tasks = tasks,
                taskDurationsMs = taskDurationsMs,
                contentActive = contentActive,
                onOpenNote = onOpenNote
            )
        }
    }
}
}

enum class TagDimension { Location, Person, CustomTag, Event }

private fun splitTagTokens(value: String?): List<String> =
    value?.split(',', ' ', '，', '、')?.map { it.trim() }?.filter { it.isNotBlank() }.orEmpty()

@Composable
internal fun TagClassificationSectionCard(
    viewModel: MainViewModel,
    groups: List<GroupEntity>,
    events: List<EventEntity>,
    records: List<RecordEntity>,
    tasks: List<TaskEntity>,
    taskDurationsMs: Map<String, Long>,
    contentActive: Boolean,
    onOpenNote: (RecordEntity) -> Unit
) {
    var dimension by rememberSaveable { mutableStateOf(TagDimension.Location) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var unlinkedTaskToStart by remember { mutableStateOf<TaskEntity?>(null) }

    val eventMap = remember(events) { events.associateBy { it.id } }
    val groupById = remember(groups) { groups.associateBy { it.id } }

    if (editingTask != null) {
        val existingLocations = remember(tasks) { tasks.flatMap { splitTagTokens(it.location) }.distinct() }
        val existingPeople = remember(tasks) { tasks.flatMap { splitTagTokens(it.person) }.distinct() }
        val existingTags = remember(tasks) { tasks.flatMap { splitTagTokens(it.tag) }.distinct() }
        TaskEditDialog(
            initialTask = editingTask,
            groups = groups,
            events = events,
            existingLocations = existingLocations,
            existingPeople = existingPeople,
            existingTags = existingTags,
            onDismiss = { editingTask = null },
            onConfirm = { title, eventId, location, person, tag, taskType, targetDateEpochDay ->
                val taskId = editingTask!!.id
                editingTask = null
                viewModel.updateTask(taskId, title, eventId, location, person, tag, taskType, targetDateEpochDay)
            }
        )
    }

    if (unlinkedTaskToStart != null) {
        val task = unlinkedTaskToStart!!
        SimpleDialog(
            title = "启动打卡 · 请选择事件",
            onDismiss = { unlinkedTaskToStart = null }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "待办“${task.title}”未关联事件，请选择本次要启动打卡的事件：",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                UnifiedEventSelector(
                    selectedEventId = "",
                    sortedEvents = events,
                    groups = groups,
                    groupById = groupById,
                    allowUnlinked = false,
                    onEventSelect = { selectedId ->
                        if (!selectedId.isNullOrBlank()) {
                            viewModel.startTaskAsEvent(task.id, customEventId = selectedId)
                            unlinkedTaskToStart = null
                        }
                    }
                )
            }
        }
    }

    val calculationKey = remember(dimension, records, tasks, events) { Any() }
    var calculation by remember {
        mutableStateOf<Pair<Any, List<Triple<String, List<TaskEntity>, List<RecordEntity>>>>?>(null)
    }

    LaunchedEffect(contentActive, calculationKey) {
        if (!contentActive) return@LaunchedEffect
        val computed = withContext(Dispatchers.Default) {
            when (dimension) {
                TagDimension.Location -> {
                    val locRegex = Regex("\\[地点:\\s*([^\\]]+)\\]")
                    val locsFromTasks = tasks.flatMap { splitTagTokens(it.location) }
                    val locsFromRecords = records.flatMap { r ->
                        locRegex.find(r.noteText)?.groupValues?.get(1)?.let(::splitTagTokens).orEmpty()
                    }
                    val allLocs = (locsFromTasks + locsFromRecords).distinct()
                    allLocs.map { loc ->
                        val matchedTasks = tasks.filter { loc in splitTagTokens(it.location) }
                        val matchedRecords = records.filter { r ->
                            val tagStr = locRegex.find(r.noteText)?.groupValues?.get(1)
                            loc in splitTagTokens(tagStr)
                        }
                        Triple(loc, matchedTasks, matchedRecords)
                    }.sortedByDescending { it.second.size + it.third.size }
                }
                TagDimension.Person -> {
                    val personRegex = Regex("\\[人物:\\s*([^\\]]+)\\]")
                    val peopleFromTasks = tasks.flatMap { splitTagTokens(it.person) }
                    val peopleFromRecords = records.flatMap { r ->
                        personRegex.find(r.noteText)?.groupValues?.get(1)?.let(::splitTagTokens).orEmpty()
                    }
                    val allPeople = (peopleFromTasks + peopleFromRecords).distinct()
                    allPeople.map { p ->
                        val matchedTasks = tasks.filter { p in splitTagTokens(it.person) }
                        val matchedRecords = records.filter { r ->
                            val tagStr = personRegex.find(r.noteText)?.groupValues?.get(1)
                            p in splitTagTokens(tagStr)
                        }
                        Triple(p, matchedTasks, matchedRecords)
                    }.sortedByDescending { it.second.size + it.third.size }
                }
                TagDimension.CustomTag -> {
                    val customRegex = Regex("\\[标签:\\s*([^\\]]+)\\]")
                    val tagsFromTasks = tasks.flatMap { splitTagTokens(it.tag) }
                    val tagsFromRecords = records.flatMap { r ->
                        customRegex.find(r.noteText)?.groupValues?.get(1)?.let(::splitTagTokens).orEmpty()
                    }
                    val allTags = (tagsFromTasks + tagsFromRecords).distinct()
                    allTags.map { t ->
                        val matchedTasks = tasks.filter { t in splitTagTokens(it.tag) }
                        val matchedRecords = records.filter { r ->
                            val tagStr = customRegex.find(r.noteText)?.groupValues?.get(1)
                            t in splitTagTokens(tagStr)
                        }
                        Triple(t, matchedTasks, matchedRecords)
                    }.sortedByDescending { it.second.size + it.third.size }
                }
                TagDimension.Event -> {
                    events.map { event ->
                        val matchedTasks = tasks.filter { it.eventId == event.id }
                        val matchedRecords = records.filter { it.eventId == event.id && it.noteText.isNotBlank() }
                        Triple(event.name, matchedTasks, matchedRecords)
                    }.filter { it.second.isNotEmpty() || it.third.isNotEmpty() }
                        .sortedByDescending { it.second.size + it.third.size }
                }
            }
        }
        calculation = calculationKey to computed
    }
    val tagItems = calculation?.takeIf { it.first === calculationKey }?.second
    val isLoading = contentActive && tagItems == null

    SectionCard(title = "标签分类与备忘检索") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("按指定地点、人物、自定义标签或事件，精准检索分类下的待办与历史备注", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            KernelSegmentedControl(
                labels = listOf("📍 地点", "👤 人物", "🏷️ 标签", "📌 事件"),
                selectedIndex = when (dimension) {
                    TagDimension.Location -> 0
                    TagDimension.Person -> 1
                    TagDimension.CustomTag -> 2
                    TagDimension.Event -> 3
                },
                onSelected = { index ->
                    dimension = when (index) {
                        1 -> TagDimension.Person
                        2 -> TagDimension.CustomTag
                        3 -> TagDimension.Event
                        else -> TagDimension.Location
                    }
                    selectedTag = null
                }
            )

            if (isLoading) {
                Text("正在检索关联标签…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (tagItems.isNullOrEmpty()) {
                Text("暂无关联标签记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tagItems.forEach { (tagName, matchedTasks, matchedRecords) ->
                        val isSelected = selectedTag == tagName
                        val totalCount = matchedTasks.size + matchedRecords.size
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedTag = if (isSelected) null else tagName
                            },
                            label = { Text("$tagName ($totalCount)") }
                        )
                    }
                }

                val activeTagItem = remember(selectedTag, tagItems) {
                    selectedTag?.let { name -> tagItems.firstOrNull { it.first == name } } ?: tagItems.firstOrNull()
                }

                if (activeTagItem != null) {
                    val (tagName, matchedTasks, matchedRecords) = activeTagItem
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "“$tagName” 分类检索结果：",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (matchedTasks.isNotEmpty()) {
                            Text(
                                text = "待办清单 (${matchedTasks.size})：",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            matchedTasks.forEach { task ->
                                val event = task.eventId?.let { eventMap[it] }
                                TaskItemCard(
                                    task = task,
                                    event = event,
                                    investedMillis = taskDurationsMs[task.id] ?: 0L,
                                    onClick = { editingTask = task },
                                    onToggle = { viewModel.toggleTaskCompleted(task.id) },
                                    onStartEvent = {
                                        if (task.eventId.isNullOrBlank()) {
                                            unlinkedTaskToStart = task
                                        } else {
                                            viewModel.startTaskAsEvent(task.id)
                                        }
                                    },
                                    onDelete = { viewModel.deleteTask(task.id) }
                                )
                            }
                        }

                        if (matchedRecords.isNotEmpty()) {
                            if (matchedTasks.isNotEmpty()) Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "打卡图文备注 (${matchedRecords.size})：",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            matchedRecords.take(5).forEach { record ->
                                NoteListRow(
                                    record = record,
                                    isImageOnly = record.noteText.isBlank(),
                                    onClick = { onOpenNote(record) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun StatsRangeDropdown(
    range: StatsRangeKind,
    onRangeChange: (StatsRangeKind) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val ranges = remember {
        listOf(
            StatsRangeKind.Today to "天",
            StatsRangeKind.Week to "周",
            StatsRangeKind.Month to "月",
            StatsRangeKind.Semester to "学期"
        )
    }
    val currentLabel = ranges.first { it.first == range }.second
    val menuBackdrop = LocalCalendarButtonBackdrop.current
    val menuSurfaceColor = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.52f)
    val popupColors = MiuixTheme.colorScheme.copy(surfaceContainer = Color.Transparent)

    Box {
        MiuixLiquidGlassCapsuleButton(
            onClick = { expanded = !expanded },
            contentDescription = "选择统计范围"
        ) {
            top.yukonga.miuix.kmp.basic.Text(currentLabel)
            MiuixIcon(
                imageVector = MiuixIcons.MiuixChevronForward,
                contentDescription = "选择统计范围",
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(18.dp)
                    .graphicsLayer { rotationZ = if (expanded) -90f else 90f }
            )
        }
        MiuixTheme(colors = popupColors) {
            OverlayListPopup(
                show = expanded,
                alignment = PopupPositionProvider.Align.End,
                enableWindowDim = false,
                onDismissRequest = { expanded = false },
                minWidth = 148.dp
            ) {
                MiuixLiquidGlassMenuSurface(
                    backdrop = menuBackdrop,
                    containerColor = menuSurfaceColor
                ) {
                    MiuixListPopupColumn {
                        ranges.forEachIndexed { index, (candidate, label) ->
                            MiuixDropdownItem(
                                text = label,
                                optionSize = ranges.size,
                                isSelected = candidate == range,
                                index = index,
                                onSelectedIndexChange = {
                                    expanded = false
                                    onRangeChange(candidate)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun GroupTimePieChart(
    groups: List<GroupStat>,
    total: Duration,
    onGroupSelected: (GroupStat) -> Unit
) {
    val durations = remember(groups) { groups.map { it.total.toMillis() } }
    val sweeps = remember(durations) { calculatePieSweeps(durations) }
    val dividerColor = MaterialTheme.colorScheme.surface
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .size(200.dp)
                    .pointerInput(groups) {
                        detectTapGestures { position ->
                            pieSliceIndexAt(position, size.width, size.height, durations)?.let { index ->
                                onGroupSelected(groups[index])
                            }
                        }
                    }
            ) {
                var startAngle = -90f
                groups.forEachIndexed { index, group ->
                    drawArc(
                        color = colorFromArgb(group.groupColorArgb),
                        startAngle = startAngle,
                        sweepAngle = sweeps[index],
                        useCenter = true
                    )
                    startAngle += sweeps[index]
                }
                startAngle = -90f
                groups.forEachIndexed { index, _ ->
                    drawArc(
                        color = dividerColor,
                        startAngle = startAngle,
                        sweepAngle = sweeps[index],
                        useCenter = true,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    startAngle += sweeps[index]
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            groups.forEach { group ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onGroupSelected(group) }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(colorFromArgb(group.groupColorArgb))
                    )
                    Text(
                        text = group.groupName,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatDurationToMinute(group.total) + " · " + formatPercentage(group.total, total),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun eventSliceColor(baseArgb: Int, index: Int, count: Int): Color {
    if (count <= 1) return colorFromArgb(baseArgb)
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(baseArgb, hsv)
    val fraction = index.toFloat() / (count - 1).coerceAtLeast(1)
    // Spread brightness and saturation across slices in the same group for visual clarity
    val targetValue = (0.98f - 0.36f * fraction).coerceIn(0.45f, 1f)
    val targetSaturation = (hsv[1] * (0.72f + 0.35f * fraction)).coerceIn(0.18f, 1f)
    hsv[1] = targetSaturation
    hsv[2] = targetValue
    return Color(android.graphics.Color.HSVToColor(hsv))
}

@Composable
internal fun GroupEventTimePieChart(
    group: GroupStat,
    selectedEventId: String?,
    onEventSelected: (String) -> Unit
) {
    val durations = remember(group.items) { group.items.map { it.total.toMillis() } }
    val sweeps = remember(durations) { calculatePieSweeps(durations) }
    val dividerColor = MaterialTheme.colorScheme.surface
    val selectedOutlineColor = MaterialTheme.colorScheme.onSurface
    val selectedEvent = group.items.firstOrNull { it.eventId == selectedEventId }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .size(200.dp)
                    .pointerInput(group.items) {
                        detectTapGestures { position ->
                            pieSliceIndexAt(position, size.width, size.height, durations)?.let { index ->
                                onEventSelected(group.items[index].eventId)
                            }
                        }
                    }
            ) {
                var startAngle = -90f
                group.items.forEachIndexed { index, _ ->
                    drawArc(
                        color = eventSliceColor(group.groupColorArgb, index, group.items.size),
                        startAngle = startAngle,
                        sweepAngle = sweeps[index],
                        useCenter = true
                    )
                    startAngle += sweeps[index]
                }
                startAngle = -90f
                group.items.forEachIndexed { index, item ->
                    drawArc(
                        color = if (item.eventId == selectedEventId) selectedOutlineColor else dividerColor,
                        startAngle = startAngle,
                        sweepAngle = sweeps[index],
                        useCenter = true,
                        style = Stroke(width = if (item.eventId == selectedEventId) 4.dp.toPx() else 1.5.dp.toPx())
                    )
                    startAngle += sweeps[index]
                }
            }
        }
        selectedEvent?.let { event ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(event.eventName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    formatDurationToMinute(event.total) + " · " + formatPercentage(event.total, group.total),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            group.items.forEachIndexed { index, event ->
                val selected = event.eventId == selectedEventId
                val sliceColor = eventSliceColor(group.groupColorArgb, index, group.items.size)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                        .clickable { onEventSelected(event.eventId) }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(sliceColor)
                            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(3.dp))
                    )
                    Text(
                        text = event.eventName,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatDurationToMinute(event.total) + " · " + formatPercentage(event.total, group.total),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

internal fun findGroupById(groups: List<GroupStat>, groupId: String): GroupStat? {
    if (groupId.isEmpty()) return null
    return groups.firstOrNull { it.groupId == groupId }
}

internal fun calculatePieSweeps(durations: List<Long>): List<Float> {
    val total = durations.sum()
    if (total <= 0L) return List(durations.size) { 0f }
    var accumulated = 0f
    return durations.mapIndexed { index, duration ->
        val sweep = if (index == durations.lastIndex) {
            360f - accumulated
        } else {
            (duration.toDouble() * 360.0 / total.toDouble()).toFloat()
        }.coerceAtLeast(0f)
        accumulated += sweep
        sweep
    }
}

internal fun pieSliceIndexAt(position: Offset, width: Int, height: Int, durations: List<Long>): Int? {
    if (width <= 0 || height <= 0 || durations.isEmpty()) return null
    val centerX = width / 2f
    val centerY = height / 2f
    val dx = position.x - centerX
    val dy = position.y - centerY
    val radius = minOf(width, height) / 2f
    if (dx * dx + dy * dy > radius * radius) return null

    val total = durations.sum()
    if (total <= 0L) return null
    val angle = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 450.0) % 360.0
    var accumulated = 0.0
    durations.forEachIndexed { index, duration ->
        accumulated += duration.toDouble() * 360.0 / total.toDouble()
        if (angle < accumulated || index == durations.lastIndex) return index
    }
    return null
}

internal fun formatPercentage(part: Duration, total: Duration): String {
    val totalMillis = total.toMillis()
    if (totalMillis <= 0L) return "0.0%"
    val percentage = part.toMillis().toDouble() * 100.0 / totalMillis.toDouble()
    return java.lang.String.format(java.util.Locale.getDefault(), "%.1f%%", percentage)
}
