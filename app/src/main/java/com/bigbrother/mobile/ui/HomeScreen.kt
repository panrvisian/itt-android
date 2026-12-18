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
import androidx.compose.material.icons.rounded.Mic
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
internal fun HomeScreen(
    viewModel: MainViewModel,
    settings: AppSettings,
    groups: List<GroupEntity>,
    events: List<EventEntity>,
    eventsByGroup: Map<String, List<EventEntity>>,
    eventRecordCounts: Map<String, Int>,
    records: List<RecordEntity>,
    contentActive: Boolean,
    onEventClick: (EventEntity) -> Unit,
    onRecordClick: (RecordEntity) -> Unit,
    onRecordEnd: (RecordEntity) -> Unit,
    onAddEventForGroup: (String?) -> Unit,
    onAddGroup: () -> Unit,
    onGroupLongPress: (GroupEntity) -> Unit,
    onOpenVoiceInput: () -> Unit,
    onRegisterOnboardingTarget: (OnboardingTarget, Rect) -> Unit
) {
    val running = remember(records) { records.filter { it.endTime == null }.sortedByDescending { it.startTime } }
    val recordMode by viewModel.recordMode.collectAsStateWithLifecycle()
    val clockState = rememberClockState(enabled = contentActive)
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val collapseFractionProvider = remember {
        {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                val scrollPx = listState.firstVisibleItemScrollOffset.toFloat()
                val thresholdPx = with(density) { 52.dp.toPx() }
                (scrollPx / thresholdPx).coerceIn(0f, 1f)
            }
        }
    }

    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    val displayGroups = remember(groups, selectedGroupId) {
        if (selectedGroupId == null) {
            groups
        } else {
            groups.filter { it.id == selectedGroupId }
        }
    }
    val favoriteEvents = remember(events, eventRecordCounts, settings.favoriteAutoFillCount) {
        val sorted = events.sortedForUi(eventRecordCounts)
        val explicitFavorites = sorted.filter { it.isFavorite }
        val limit = settings.favoriteAutoFillCount.coerceAtLeast(1)
        if (explicitFavorites.size >= limit) {
            explicitFavorites
        } else {
            val ids = explicitFavorites.mapTo(mutableSetOf()) { it.id }
            val autofill = sorted.filter { it.id !in ids }.take(limit - explicitFavorites.size)
            explicitFavorites + autofill
        }
    }
    val showGroupsEffective = settings.showGroupedSection || !settings.showFavoriteSection

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().overScrollVertical(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                top = statusBarTop + 52.dp,
                end = 16.dp,
                bottom = LocalMainBottomBarPadding.current
            )
        ) {
            item(key = "home_large_title", contentType = "large_title") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                        .graphicsLayer {
                            alpha = (1f - collapseFractionProvider() * 1.5f).coerceIn(0f, 1f)
                        },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Individual Time Trial",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (settings.showClockSection) {
                        HomeCurrentTimeValue(
                            clockState = clockState,
                            showDate = settings.showDateInClock,
                            use24Hour = settings.use24Hour
                        )
                    }
                }
            }

            item(key = "home_dashboard", contentType = "dashboard_widgets") {
                HomeDashboardWidgets(
                    running = running,
                    settings = settings,
                    clockState = clockState,
                    recordMode = recordMode,
                    onRecordModeChange = viewModel::setRecordMode,
                    onEndAll = viewModel::endAllRunningRecords,
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        onRegisterOnboardingTarget(OnboardingTarget.HomeEvents, coordinates.boundsInRoot())
                    }
                )
            }

            if (running.isNotEmpty()) {
                items(
                    items = running,
                    key = { "running_${it.id}" },
                    contentType = { "running_record" }
                ) { record ->
                    RunningRecordStatusCard(
                        record = record,
                        clockState = clockState,
                        vibrationEnabled = settings.vibrationEnabled,
                        onClick = { onRecordClick(record) },
                        onLongPress = { onRecordEnd(record) }
                    )
                }
            }

            if (!settings.homeHintDismissed) {
                item(key = "home_hint", contentType = "hint_banner") {
                    HomeHintBanner(
                        tapToStartEvent = settings.tapToStartEvent,
                        onDismiss = { viewModel.dismissHomeHint() }
                    )
                }
            }

            if (settings.showFavoriteSection && selectedGroupId == null && favoriteEvents.isNotEmpty()) {
                item(key = "home_favorites", contentType = "favorite_card") {
                    SectionCard(title = "常用与收藏") {
                        EventGrid(
                            events = favoriteEvents,
                            groups = groups,
                            settings = settings,
                            eventRecordCounts = eventRecordCounts,
                            showGroupSubtitle = true,
                            onEventClick = onEventClick,
                            onEventLongPress = viewModel::handleEventLongPress
                        )
                    }
                }
            }

            if (showGroupsEffective) {
                item(key = "home_group_selector", contentType = "group_selector") {
                    HorizontalGroupSelectorBar(
                        groups = groups,
                        selectedGroupId = selectedGroupId,
                        onSelectGroup = { selectedGroupId = it },
                        onAddGroup = onAddGroup
                    )
                }

                items(
                    items = displayGroups,
                    key = { "group_${it.id}" },
                    contentType = { "group_card" }
                ) { group ->
                    GroupEventBlockCard(
                        group = group,
                        settings = settings,
                        events = eventsByGroup[group.id].orEmpty(),
                        eventRecordCounts = eventRecordCounts,
                        onEventClick = onEventClick,
                        onEventLongPress = viewModel::handleEventLongPress,
                        onAddEvent = { onAddEventForGroup(group.id) },
                        onGroupLongPress = onGroupLongPress
                    )
                }
            }
        }

        HomeTopBar(
            collapseFractionProvider = collapseFractionProvider,
            statusBarTop = statusBarTop,
            onAddEvent = { onAddEventForGroup(selectedGroupId) },
            onAddGroup = onAddGroup,
            onOpenVoiceInput = onOpenVoiceInput
        )
    }
}

@Composable
internal fun HomeTopBar(
    collapseFractionProvider: () -> Float,
    statusBarTop: Dp,
    onAddEvent: () -> Unit,
    onAddGroup: () -> Unit,
    onOpenVoiceInput: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val fraction = collapseFractionProvider()
                drawRect(surfaceColor.copy(alpha = fraction))
                if (fraction > 0.01f) {
                    drawLine(
                        color = dividerColor.copy(alpha = 0.35f * fraction),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
    ) {
        Spacer(modifier = Modifier.height(statusBarTop))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(80.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { alpha = collapseFractionProvider() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Individual Time Trial",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier.width(80.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenVoiceInput,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "语音速记",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        AppIcon(R.drawable.ic_add, contentDescription = "添加", modifier = Modifier.size(24.dp))
                    }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text("新建事件", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = { AppIcon(R.drawable.ic_add, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        onClick = {
                            menuExpanded = false
                            onAddEvent()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("新建分组", style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(20.dp)) },
                        onClick = {
                            menuExpanded = false
                            onAddGroup()
                        }
                    )
                }
                }
            }
        }
    }
}

@Composable
internal fun HomeDashboardWidgets(
    running: List<RecordEntity>,
    settings: AppSettings,
    clockState: State<Long>,
    recordMode: RecordMode,
    onRecordModeChange: (RecordMode) -> Unit,
    onEndAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isWorking = running.isNotEmpty()
    val haptics = LocalHapticFeedback.current
    val componentAlpha = LocalComponentAlpha.current
    val rawStatusColor = if (isWorking) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val statusCardColor = rawStatusColor.copy(alpha = (rawStatusColor.alpha * componentAlpha).coerceIn(0f, 1f))
    val statusContentColor = if (isWorking) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val statusIndicatorColor = if (isWorking) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)
    }
    val cardBgColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(
        alpha = (MaterialTheme.colorScheme.surfaceContainerLow.alpha * componentAlpha).coerceIn(0f, 1f)
    )

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val dashboardGap = 12.dp
        val statusCardSize = (maxWidth - dashboardGap) / 2

        Row(
            modifier = Modifier.fillMaxWidth().height(statusCardSize),
            horizontalArrangement = Arrangement.spacedBy(dashboardGap)
        ) {
            MiuixCard(
                modifier = Modifier.size(statusCardSize),
                cornerRadius = 22.dp,
                colors = MiuixCardDefaults.defaultColors(
                    color = statusCardColor,
                    contentColor = statusContentColor
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                        .then(
                            if (isWorking) {
                                Modifier.combinedClickable(
                                    onClick = {},
                                    onLongClick = {
                                        if (settings.vibrationEnabled) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                        onEndAll()
                                    }
                                )
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(132.dp)
                            .align(Alignment.BottomEnd)
                            .graphicsLayer {
                                translationX = 28.dp.toPx()
                                translationY = 24.dp.toPx()
                            }
                    ) {
                        val ringStroke = 12.dp.toPx()
                        drawCircle(
                            color = statusIndicatorColor,
                            radius = size.minDimension / 2f - ringStroke / 2f,
                            style = Stroke(width = ringStroke)
                        )
                        if (isWorking) {
                            val checkPath = Path().apply {
                                moveTo(size.width * 0.28f, size.height * 0.51f)
                                lineTo(size.width * 0.46f, size.height * 0.68f)
                                lineTo(size.width * 0.76f, size.height * 0.34f)
                            }
                            drawPath(
                                path = checkPath,
                                color = statusIndicatorColor,
                                style = Stroke(
                                    width = 13.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }

                    Text(
                        text = "当前",
                        modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = statusContentColor.copy(alpha = 0.8f)
                    )
                    Text(
                        text = if (isWorking) "工作中" else "空闲",
                        modifier = Modifier.align(Alignment.CenterStart).padding(horizontal = 16.dp),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusContentColor,
                        maxLines = 1
                    )
                }
            }

            Column(
                modifier = Modifier
                    .width(statusCardSize)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(dashboardGap)
            ) {
                MiuixCard(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    cornerRadius = 22.dp,
                    colors = MiuixCardDefaults.defaultColors(
                        color = cardBgColor,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "记录模式",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                        KernelSegmentedControl(
                            labels = listOf("实时", "补录"),
                            selectedIndex = if (recordMode == RecordMode.Realtime) 0 else 1,
                            onSelected = { index ->
                                onRecordModeChange(if (index == 0) RecordMode.Realtime else RecordMode.Backfill)
                            }
                        )
                    }
                }

                MiuixCard(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    cornerRadius = 22.dp,
                    colors = MiuixCardDefaults.defaultColors(
                        color = cardBgColor,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "事件数",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = running.size.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeCurrentTimeValue(
    clockState: State<Long>,
    showDate: Boolean,
    use24Hour: Boolean
) {
    Text(
        text = TimeUtils.formatClock(clockState.value, showDate, use24Hour),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun RunningRecordStatusCard(
    record: RecordEntity,
    clockState: State<Long>,
    vibrationEnabled: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val eventColor = colorFromArgb(record.groupColorArgbSnapshot)

    MiuixCard(
        modifier = Modifier.fillMaxWidth().height(72.dp),
        cornerRadius = 18.dp,
        colors = MiuixCardDefaults.defaultColors(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        if (vibrationEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onLongPress()
                    }
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(42.dp)
                    .background(eventColor, RoundedCornerShape(99.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.groupNameSnapshot,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.eventNameSnapshot,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            RunningElapsedTimeValue(
                startTime = record.startTime,
                clockState = clockState
            )
        }
    }
}

@Composable
internal fun RunningElapsedTimeValue(
    startTime: Long,
    clockState: State<Long>
) {
    Text(
        text = formatRunningClock(startTime, clockState.value),
        modifier = Modifier.widthIn(min = 72.dp),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        maxLines = 1
    )
}

@Composable
internal fun HomeHintBanner(
    tapToStartEvent: Boolean,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (tapToStartEvent) {
                    "单击事件开始，长按管理事件；长按进行中卡片结束，长按“工作中”结束全部"
                } else {
                    "长按事件开始；长按进行中卡片结束，长按“工作中”结束全部"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "关闭提示",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun HorizontalGroupSelectorBar(
    groups: List<GroupEntity>,
    selectedGroupId: String?,
    onSelectGroup: (String?) -> Unit,
    onAddGroup: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val scrollState = rememberScrollState()

        Row(
            modifier = Modifier
                .weight(1f)
                .stopParentHorizontalScrollAtBounds()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GroupChipItem(
                name = "全部",
                colorArgb = null,
                isSelected = selectedGroupId == null,
                onClick = { onSelectGroup(null) }
            )

            groups.forEach { group ->
                GroupChipItem(
                    name = group.name,
                    colorArgb = group.colorArgb,
                    isSelected = selectedGroupId == group.id,
                    onClick = { onSelectGroup(group.id) }
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onAddGroup,
            modifier = Modifier
                .size(36.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            AppIcon(R.drawable.ic_add, contentDescription = "新建分组", modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
internal fun GroupChipItem(
    name: String,
    colorArgb: Int?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val componentAlpha = LocalComponentAlpha.current
    val rawChipBg = if (isSelected) {
        colorArgb?.let { colorFromArgb(it) } ?: MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val chipBg = if (isSelected) {
        rawChipBg.copy(alpha = (rawChipBg.alpha * componentAlpha).coerceIn(0.25f, 1f))
    } else {
        rawChipBg.copy(alpha = (rawChipBg.alpha * componentAlpha).coerceIn(0f, 1f))
    }

    val chipContentColor = if (isSelected) {
        if (chipBg.luminance() > 0.5f) Color.Black else Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(chipBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = chipContentColor
        )
    }
}

@Composable
internal fun GroupEventBlockCard(
    group: GroupEntity,
    settings: AppSettings,
    events: List<EventEntity>,
    eventRecordCounts: Map<String, Int>,
    onEventClick: (EventEntity) -> Unit,
    onEventLongPress: (String) -> Unit,
    onAddEvent: () -> Unit,
    onGroupLongPress: (GroupEntity) -> Unit
) {
    SectionCard(
        title = group.name,
        onTitleLongPress = { onGroupLongPress(group) },
        trailing = {
            IconButton(
                onClick = onAddEvent,
                modifier = Modifier.size(32.dp)
            ) {
                AppIcon(R.drawable.ic_add, contentDescription = "新建事件", modifier = Modifier.size(20.dp))
            }
        }
    ) {
        if (events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "无事件",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            EventGrid(
                events = events,
                groups = listOf(group),
                settings = settings,
                eventRecordCounts = eventRecordCounts,
                showGroupSubtitle = false,
                onEventClick = onEventClick,
                onEventLongPress = onEventLongPress
            )
        }
    }
}

@Composable
internal fun EventGrid(
    events: List<EventEntity>,
    groups: List<GroupEntity>,
    settings: AppSettings,
    eventRecordCounts: Map<String, Int>,
    showGroupSubtitle: Boolean = true,
    onEventClick: (EventEntity) -> Unit,
    onEventLongPress: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val gridColumns = when (settings.eventGridColumns) {
        EventGridColumns.Auto -> autoEventGridColumns(events)
        EventGridColumns.Two -> 2
        EventGridColumns.Three -> 3
        EventGridColumns.Four -> 4
    }
    val groupMap = remember(groups) { groups.associateBy { it.id } }
    val sorted = remember(events, eventRecordCounts) { events.sortedForUi(eventRecordCounts) }
    val rows = remember(sorted, gridColumns) { buildEventRows(sorted, gridColumns) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { cell ->
                    val event = cell.event
                    val group = groupMap[event.groupId]
                    Box(modifier = Modifier.weight(cell.span.toFloat())) {
                        LongPressEventTile(
                            title = event.name,
                            subtitle = if (showGroupSubtitle) group?.name ?: "未分组" else null,
                            color = colorFromArgb(group?.colorArgb ?: 0xFF9E9E9E.toInt()),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = if (showGroupSubtitle) 64.dp else 52.dp),
                            vibrationEnabled = settings.vibrationEnabled,
                            onClick = {
                                if (settings.tapToStartEvent) {
                                    if (settings.vibrationEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onEventLongPress(event.id)
                                } else {
                                    onEventClick(event)
                                }
                            },
                            onLongPress = {
                                if (settings.tapToStartEvent) {
                                    onEventClick(event)
                                } else {
                                    onEventLongPress(event.id)
                                }
                            }
                        )
                    }
                }
                val usedSpan = row.sumOf { it.span }
                if (usedSpan < gridColumns) Spacer(modifier = Modifier.weight((gridColumns - usedSpan).toFloat()))
            }
        }
    }
}

internal fun autoEventGridColumns(events: List<EventEntity>): Int {
    if (events.isEmpty()) return 2
    for (n in 4 downTo 2) {
        val allFit = events.all { event ->
            val span = if (event.name.length > 12) 2 else 1
            span * 12 >= event.name.length * n
        }
        if (allFit) return n
    }
    return 2
}

internal data class EventGridCell(val event: EventEntity, val span: Int)

internal fun buildEventRows(events: List<EventEntity>, columns: Int): List<List<EventGridCell>> {
    val rows = mutableListOf<MutableList<EventGridCell>>()
    var current = mutableListOf<EventGridCell>()
    var used = 0
    events.forEach { event ->
        val span = if (event.name.length > 12) minOf(2, columns) else 1
        if (used + span > columns && current.isNotEmpty()) {
            rows += current
            current = mutableListOf()
            used = 0
        }
        current += EventGridCell(event, span)
        used += span
        if (used >= columns) {
            rows += current
            current = mutableListOf()
            used = 0
        }
    }
    if (current.isNotEmpty()) rows += current
    return rows
}
