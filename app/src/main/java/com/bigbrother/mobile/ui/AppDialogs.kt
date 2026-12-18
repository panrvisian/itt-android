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
internal fun AppIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = contentDescription,
        modifier = modifier
    )
}

@Composable
internal fun IconText(text: String, @DrawableRes iconRes: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AppIcon(iconRes, text)
        Text(text)
    }
}

@Composable
internal fun IconTextButton(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    TextButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        IconText(text, iconRes)
    }
}

@Composable
internal fun SettingLine(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        AdaptiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun SummaryCard(modifier: Modifier = Modifier, title: String, value: String) {
    Card(modifier = modifier, shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = LocalComponentAlpha.current))) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun AddGroupDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    val palette = listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFF8B5CF6))
    var selectedColor by rememberSaveable { mutableIntStateOf(0) }
    SimpleDialog(title = "新建分组", onDismiss = onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("分组名称") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        Text("选择颜色")
        Spacer(modifier = Modifier.height(8.dp))
        ColorSwatchRow(colors = palette, selectedIndex = selectedColor, onSelected = { selectedColor = it })
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("取消") }
            Button(onClick = { onConfirm(name.ifBlank { "新分组" }, palette[selectedColor].toArgb()) }, modifier = Modifier.weight(1f)) { Text("确认") }
        }
    }
}

@Composable
internal fun AddEventDialog(
    groups: List<GroupEntity>,
    initialGroupId: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    val defaultGroupId = remember(initialGroupId, groups) {
        val initialMatch = groups.firstOrNull { it.id == initialGroupId }?.id
        initialMatch ?: groups.firstOrNull()?.id.orEmpty()
    }
    var selectedGroupId by remember(defaultGroupId, groups) { mutableStateOf(defaultGroupId) }
    SimpleDialog(title = "新建事件", onDismiss = onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("事件名称") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))
        Text("选择分组")
        Spacer(modifier = Modifier.height(8.dp))
        if (groups.isEmpty()) {
            Text("当前无可选分组", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 220.dp).stopParentScrollAtBounds().verticalScroll(rememberScrollState())) {
                groups.forEach { group ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        RadioButton(selected = selectedGroupId == group.id, onClick = { selectedGroupId = group.id })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(group.name)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("取消") }
            Button(onClick = { if (selectedGroupId.isNotBlank()) onConfirm(selectedGroupId, name.ifBlank { "新事件" }) }, modifier = Modifier.weight(1f)) { Text("确认") }
        }
    }
}

@Composable
internal fun GroupMenuDialog(
    group: GroupEntity,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit,
    onChangeColor: (Int) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = listOf(Color(0xFF4F46E5), Color(0xFF0EA5E9), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFF8B5CF6))
    var name by rememberSaveable(group.id) { mutableStateOf(group.name) }
    var selectedColor by rememberSaveable(group.id) { mutableIntStateOf(palette.indexOfFirst { it.toArgb() == group.colorArgb }.coerceAtLeast(0)) }
    SimpleDialog(title = group.name, onDismiss = onDismiss) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("分组名称") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("分组颜色")
        Spacer(modifier = Modifier.height(8.dp))
        ColorSwatchRow(colors = palette, selectedIndex = selectedColor, onSelected = { selectedColor = it })
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onMoveUp, modifier = Modifier.weight(1f), enabled = canMoveUp) { Text("上移") }
            TextButton(onClick = onMoveDown, modifier = Modifier.weight(1f), enabled = canMoveDown) { Text("下移") }
            if (!group.isSystem) {
                TextButton(onClick = onDelete, modifier = Modifier.weight(1f)) { Text("删除") }
            }
        }
        if (group.isSystem) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("系统分组不能删除或排序", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("取消") }
            Button(
                onClick = {
                    val nextName = name.ifBlank { group.name }
                    if (nextName != group.name) onRename(nextName)
                    val nextColor = palette[selectedColor].toArgb()
                    if (nextColor != group.colorArgb) onChangeColor(nextColor)
                    onDismiss()
                },
                modifier = Modifier.weight(1f)
            ) { Text("保存") }
        }
    }
}

@Composable
internal fun EventMenuDialog(
    event: EventEntity,
    groups: List<GroupEntity>,
    onDismiss: () -> Unit,
    onStart: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: (String) -> Unit,
    onMoveGroup: (String) -> Unit,
    onDelete: () -> Unit
) {
    var name by rememberSaveable(event.id) { mutableStateOf(event.name) }
    var selectedGroupId by rememberSaveable(event.id) { mutableStateOf(event.groupId) }
    SimpleDialog(title = event.name, onDismiss = onDismiss) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("事件名称") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("移动到")
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 180.dp).stopParentScrollAtBounds().verticalScroll(rememberScrollState())) {
            groups.forEach { group ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    RadioButton(selected = selectedGroupId == group.id, onClick = { selectedGroupId = group.id })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(group.name)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            IconTextButton("保存", R.drawable.ic_save, onClick = {
                val nextName = name.ifBlank { event.name }
                if (nextName != event.name) onRename(nextName)
                if (selectedGroupId.isNotBlank() && selectedGroupId != event.groupId) onMoveGroup(selectedGroupId)
                onDismiss()
            }, modifier = Modifier.fillMaxWidth())
            IconTextButton(if (event.isFavorite) "取消收藏" else "收藏", R.drawable.ic_favorite, onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth())
            IconTextButton("移动分组", R.drawable.ic_group_add, onClick = {
                if (selectedGroupId.isNotBlank() && selectedGroupId != event.groupId) onMoveGroup(selectedGroupId)
            }, modifier = Modifier.fillMaxWidth(), enabled = selectedGroupId.isNotBlank() && selectedGroupId != event.groupId)
            IconTextButton("开始", R.drawable.ic_start, onClick = onStart, modifier = Modifier.fillMaxWidth())
            IconTextButton("删除", R.drawable.ic_delete, onClick = onDelete, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("关闭") }
        }
    }
}

@Composable
internal fun RecordDetailDialog(
    record: RecordEntity,
    event: EventEntity?,
    group: GroupEntity?,
    onDismiss: () -> Unit,
    onEnd: () -> Unit,
    onEdit: () -> Unit,
    onClone: () -> Unit,
    onNote: () -> Unit,
    onDelete: () -> Unit
) {
    val now = produceClock()
    val eventColor = colorFromArgb(event?.let { group?.colorArgb } ?: record.groupColorArgbSnapshot)
    SimpleDialog(
        title = event?.name ?: record.eventNameSnapshot,
        onDismiss = onDismiss,
        titleStyle = MaterialTheme.typography.headlineSmall,
        titleAlign = TextAlign.Center,
        titleBackgroundColor = eventColor,
        titleContentColor = if (eventColor.luminance() > 0.5f) Color.Black else Color.White
    ) {
        Text("分组：${group?.name ?: record.groupNameSnapshot}")
        Spacer(modifier = Modifier.height(8.dp))
        Text("开始：${TimeUtils.formatDateTime(record.startTime)}")
        Spacer(modifier = Modifier.height(4.dp))
        Text("结束：${record.endTime?.let { TimeUtils.formatDateTime(it) } ?: "进行中"}")
        Spacer(modifier = Modifier.height(4.dp))
        val recordEndTime = record.endTime
        Text("时长：${recordEndTime?.let { formatDuration(Duration.ofMillis(it - record.startTime)) } ?: formatRunning(record.startTime, now)}")
        Spacer(modifier = Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (record.endTime == null) {
                IconTextButton("结束", R.drawable.ic_stop, onClick = onEnd, modifier = Modifier.fillMaxWidth())
                IconTextButton("编辑", R.drawable.ic_edit, onClick = onEdit, modifier = Modifier.fillMaxWidth())
                IconTextButton("克隆", R.drawable.ic_clone, onClick = onClone, modifier = Modifier.fillMaxWidth())
                IconTextButton("备注", R.drawable.ic_notes, onClick = onNote, modifier = Modifier.fillMaxWidth())
                IconTextButton("删除", R.drawable.ic_delete, onClick = onDelete, modifier = Modifier.fillMaxWidth())
            } else {
                IconTextButton("编辑", R.drawable.ic_edit, onClick = onEdit, modifier = Modifier.fillMaxWidth())
                IconTextButton("克隆", R.drawable.ic_clone, onClick = onClone, modifier = Modifier.fillMaxWidth())
                IconTextButton("备注", R.drawable.ic_notes, onClick = onNote, modifier = Modifier.fillMaxWidth())
                IconTextButton("删除", R.drawable.ic_delete, onClick = onDelete, modifier = Modifier.fillMaxWidth())
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("关闭") }
        }
    }
}
@Composable
internal fun UnifiedEventSelector(
    selectedEventId: String?,
    sortedEvents: List<EventEntity>,
    groups: List<GroupEntity>,
    groupById: Map<String, GroupEntity>,
    allowUnlinked: Boolean = false,
    onEventSelect: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterGroupId by remember(groups) { mutableStateOf<String?>(null) }
    val displayEvents = remember(filterGroupId, sortedEvents) {
        if (filterGroupId == null) sortedEvents else sortedEvents.filter { it.groupId == filterGroupId }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = filterGroupId == null,
                onClick = { filterGroupId = null },
                label = { Text("全部") }
            )
            groups.forEach { group ->
                FilterChip(
                    selected = filterGroupId == group.id,
                    onClick = { filterGroupId = group.id },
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
                .heightIn(max = 200.dp)
        ) {
            if (displayEvents.isEmpty() && !allowUnlinked) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("无可用事件", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(modifier = Modifier.padding(6.dp)) {
                    if (allowUnlinked) {
                        item {
                            val selected = selectedEventId == null
                            Surface(
                                onClick = { onEventSelect(null) },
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
                                        onClick = { onEventSelect(null) }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "不关联（仅做待办）",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    items(displayEvents) { event ->
                        val selected = selectedEventId == event.id
                        val group = groupById[event.groupId]
                        val groupColor = colorFromArgb(group?.colorArgb ?: 0xFF9E9E9E.toInt())

                        Surface(
                            onClick = { onEventSelect(event.id) },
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
                                    onClick = { onEventSelect(event.id) }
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
    }
}

@Composable
internal fun CloneRecordDialog(
    record: RecordEntity,
    sortedEvents: List<EventEntity>,
    eventsByGroup: Map<String, List<EventEntity>>,
    groups: List<GroupEntity>,
    groupById: Map<String, GroupEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initialEvent = remember(record.id, sortedEvents) {
        sortedEvents.firstOrNull { it.id == record.eventId } ?: sortedEvents.firstOrNull()
    }
    var selectedEventId by rememberSaveable("${record.id}_clone_event") {
        mutableStateOf(initialEvent?.id.orEmpty())
    }
    val dialogMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.86f).dp

    SimpleDialog(title = "克隆记录", onDismiss = onDismiss) {
        Column(modifier = Modifier.heightIn(max = dialogMaxHeight)) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .stopParentScrollAtBounds()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("原记录：${record.eventNameSnapshot}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "时间：${TimeUtils.formatDateTime(record.startTime)} → " +
                        (record.endTime?.let { TimeUtils.formatDateTime(it) } ?: "进行中"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text("选择克隆到的事件：", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (sortedEvents.isEmpty()) {
                    Text("请先创建事件", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    UnifiedEventSelector(
                        selectedEventId = selectedEventId,
                        sortedEvents = sortedEvents,
                        groups = groups,
                        groupById = groupById,
                        allowUnlinked = false,
                        onEventSelect = { if (it != null) selectedEventId = it }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("取消") }
                Button(
                    onClick = { if (selectedEventId.isNotBlank()) onConfirm(selectedEventId) },
                    enabled = selectedEventId.isNotBlank(),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("确认") }
            }
        }
    }
}
@Composable
internal fun ManualRecordDialog(
    date: LocalDate,
    records: List<RecordEntity>,
    sortedEvents: List<EventEntity>,
    eventsByGroup: Map<String, List<EventEntity>>,
    groups: List<GroupEntity>,
    groupById: Map<String, GroupEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, Long) -> Unit
) {
    var selectedEventId by rememberSaveable(date.toString()) { mutableStateOf(sortedEvents.firstOrNull()?.id.orEmpty()) }
    val nowDefault = remember { TimeUtils.toLocalDateTime(TimeUtils.now()) }
    var startHour by rememberSaveable(date.toString()) { mutableIntStateOf(8) }
    var startMinute by rememberSaveable(date.toString()) { mutableIntStateOf(0) }
    var endHour by rememberSaveable(date.toString()) { mutableIntStateOf(nowDefault.hour) }
    var endMinute by rememberSaveable(date.toString()) { mutableIntStateOf(nowDefault.minute) }
    val crossesDay = endHour < startHour || (endHour == startHour && endMinute < startMinute)
    val lastEndOfDay = remember(date, records) {
        records
            .filter { it.endTime != null }
            .filter { TimeUtils.toLocalDate(it.endTime!!) == date }
            .maxByOrNull { it.endTime!! }
    }
    val lastEndPlusOne = remember(lastEndOfDay) { lastEndOfDay?.endTime?.plus(60_000L) }
    val lastEndPlusOneUsable = remember(lastEndPlusOne, date) {
        lastEndPlusOne != null && TimeUtils.toLocalDate(lastEndPlusOne) == date
    }
    val dialogMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.86f).dp

    LaunchedEffect(sortedEvents) {
        if (sortedEvents.none { it.id == selectedEventId }) {
            selectedEventId = sortedEvents.firstOrNull()?.id.orEmpty()
        }
    }

    SimpleDialog(title = "补录记录", onDismiss = onDismiss) {
        Column(modifier = Modifier.heightIn(max = dialogMaxHeight)) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .stopParentScrollAtBounds().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("日期：$date", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (sortedEvents.isEmpty()) {
                    Text("请先创建事件", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text("选择事件：", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    UnifiedEventSelector(
                        selectedEventId = selectedEventId,
                        sortedEvents = sortedEvents,
                        groups = groups,
                        groupById = groupById,
                        allowUnlinked = false,
                        onEventSelect = { if (it != null) selectedEventId = it }
                    )

                    Text("开始")
                    TimeAdjustRow(
                        startHour, { startHour = it }, startMinute, { startMinute = it },
                        extraLabel = "上条结束+1分",
                        extraEnabled = lastEndPlusOneUsable,
                        onExtraClick = {
                            lastEndPlusOne?.let { t ->
                                val ldt = TimeUtils.toLocalDateTime(t)
                                startHour = ldt.hour
                                startMinute = ldt.minute
                            }
                        }
                    )
                    TimePickerRow(startHour, { startHour = it }, startMinute, { startMinute = it })
                    Text("结束")
                    TimeAdjustRow(
                        endHour, { endHour = it }, endMinute, { endMinute = it },
                        extraLabel = "当前时间",
                        extraEnabled = true,
                        onExtraClick = {
                            val nowLdt = TimeUtils.toLocalDateTime(TimeUtils.now())
                            endHour = nowLdt.hour
                            endMinute = nowLdt.minute
                        }
                    )
                    TimePickerRow(endHour, { endHour = it }, endMinute, { endMinute = it })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            if (crossesDay && sortedEvents.isNotEmpty()) {
                Text("结束时间早于开始时间，将在次日结束", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("取消") }
                Button(
                    onClick = {
                        val start = date.atTime(LocalTime.of(startHour, startMinute)).atZone(TimeUtils.zoneId).toInstant().toEpochMilli()
                        val endDate = if (crossesDay) date.plusDays(1) else date
                        val end = endDate.atTime(LocalTime.of(endHour, endMinute)).atZone(TimeUtils.zoneId).toInstant().toEpochMilli()
                        if (selectedEventId.isNotBlank()) onConfirm(selectedEventId, start, end)
                    },
                    enabled = selectedEventId.isNotBlank(),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("保存") }
            }
        }
    }
}
@Composable
internal fun TimePickerRow(
    hour: Int,
    onHourChange: (Int) -> Unit,
    minute: Int,
    onMinuteChange: (Int) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        NumberWheel(0..23, hour, onHourChange, "小时", Modifier.weight(1f), showLabel = false, compact = true)
        NumberWheel(0..59, minute, onMinuteChange, "分钟", Modifier.weight(1f), showLabel = false, compact = true)
    }
}

internal fun adjustTime(hour: Int, minute: Int, deltaMinutes: Int): Pair<Int, Int> {
    val total = (hour * 60 + minute + deltaMinutes).mod(24 * 60)
    return total / 60 to total % 60
}

@Composable
internal fun TimeAdjustRow(
    hour: Int,
    onHourChange: (Int) -> Unit,
    minute: Int,
    onMinuteChange: (Int) -> Unit,
    extraLabel: String? = null,
    extraEnabled: Boolean = true,
    onExtraClick: (() -> Unit)? = null
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (extraLabel != null && onExtraClick != null) {
            TextButton(
                onClick = onExtraClick,
                enabled = extraEnabled,
                modifier = Modifier.weight(1f)
            ) {
                Text(extraLabel, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        TextButton(
            onClick = {
                val (h, m) = adjustTime(hour, minute, -15)
                onHourChange(h)
                onMinuteChange(m)
            },
            modifier = Modifier.weight(1f)
        ) { Text("-15 分") }
        TextButton(
            onClick = {
                val (h, m) = adjustTime(hour, minute, 15)
                onHourChange(h)
                onMinuteChange(m)
            },
            modifier = Modifier.weight(1f)
        ) { Text("+15 分") }
    }
}

@Composable
internal fun NumberWheel(
    values: IntRange,
    selected: Int,
    onSelected: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    cyclic: Boolean = true,
    formatter: (Int) -> String = { it.toString().padStart(2, '0') },
    showLabel: Boolean = true,
    compact: Boolean = false
) {
    val valueList = remember(values.first, values.last) { values.toList() }
    val itemHeight = 40.dp
    val repeatCount = if (cyclic && valueList.isNotEmpty()) 1000 else 1
    val totalItems = (valueList.size * repeatCount).coerceAtLeast(valueList.size)
    val selectedIndex = valueList.indexOf(selected).coerceAtLeast(0)
    val initialIndex = remember(valueList.firstOrNull(), valueList.lastOrNull(), selectedIndex, totalItems) {
        if (cyclic && valueList.isNotEmpty()) {
            val middle = totalItems / 2
            (middle - middle.mod(valueList.size) + selectedIndex).coerceIn(0, totalItems - 1)
        } else {
            selectedIndex
        }
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val centeredItemInfo by remember(listState) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                null
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                visibleItems.minByOrNull { item -> abs((item.offset + item.size / 2f) - viewportCenter) }
            }
        }
    }
    val centeredIndex = centeredItemInfo?.index ?: selectedIndex
    val centeredValue = if (valueList.isEmpty()) selected else valueList[centeredIndex.mod(valueList.size)]

    LaunchedEffect(selected, valueList, listState) {
        if (valueList.isEmpty()) return@LaunchedEffect
        val layoutInfo = listState.layoutInfo
        val visibleItems = layoutInfo.visibleItemsInfo
        if (visibleItems.isEmpty()) return@LaunchedEffect
        val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
        val centered = visibleItems.minByOrNull { item -> abs((item.offset + item.size / 2f) - viewportCenter) } ?: return@LaunchedEffect
        val centeredValueNow = valueList[centered.index.mod(valueList.size)]
        if (centeredValueNow == selected) return@LaunchedEffect
        var delta = ((selected - centeredValueNow) + valueList.size) % valueList.size
        if (delta > valueList.size / 2) delta -= valueList.size
        val targetIndex = (centered.index + delta).coerceIn(0, totalItems - 1)
        listState.scrollToItem(targetIndex)
        val infoAfter = listState.layoutInfo
        val visibleAfter = infoAfter.visibleItemsInfo
        if (visibleAfter.isNotEmpty()) {
            val centerAfter = (infoAfter.viewportStartOffset + infoAfter.viewportEndOffset) / 2f
            val targetItem = visibleAfter.minByOrNull { item -> abs((item.offset + item.size / 2f) - centerAfter) }
            if (targetItem != null) {
                listState.scrollBy((targetItem.offset + targetItem.size / 2f) - centerAfter)
            }
        }
    }

    LaunchedEffect(centeredValue, valueList) {
        if (valueList.isNotEmpty() && centeredValue != selected) onSelected(centeredValue)
    }

    LaunchedEffect(listState, valueList) {
        snapshotFlow { listState.isScrollInProgress }.distinctUntilChanged().collect { scrolling ->
            if (!scrolling && valueList.isNotEmpty()) {
                val layoutInfo = listState.layoutInfo
                val visibleItems = layoutInfo.visibleItemsInfo
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                val target = visibleItems.minByOrNull { item -> abs((item.offset + item.size / 2f) - viewportCenter) }
                if (target != null) {
                    val delta = (target.offset + target.size / 2f) - viewportCenter
                    if (abs(delta) > 0.5f) listState.animateScrollBy(delta)
                    val snappedLayoutInfo = listState.layoutInfo
                    val snappedCenter = (snappedLayoutInfo.viewportStartOffset + snappedLayoutInfo.viewportEndOffset) / 2f
                    val snappedTarget = snappedLayoutInfo.visibleItemsInfo.minByOrNull { item -> abs((item.offset + item.size / 2f) - snappedCenter) }
                    val finalValue = valueList[(snappedTarget?.index ?: target.index).mod(valueList.size)]
                    if (finalValue != selected) onSelected(finalValue)
                }
            }
        }
    }

    Column(modifier = modifier) {
        if (showLabel) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
        }
        Box(modifier = Modifier.height(if (compact) itemHeight * 2 else itemHeight * 5).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().stopParentScrollAtBounds(),
                contentPadding = PaddingValues(vertical = if (compact) itemHeight / 2 else itemHeight * 2)
            ) {
                items(totalItems) { index ->
                    val value = valueList[index.mod(valueList.size)]
                    val isSelected = index == centeredIndex
                    Box(modifier = Modifier.fillMaxWidth().height(itemHeight), contentAlignment = Alignment.Center) {
                        Text(
                            text = formatter(value),
                            style = if (isSelected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(itemHeight)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
            )
        }
    }
}
@Composable
internal fun DateWheelDialog(
    title: String,
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    var yearText by rememberSaveable(title, initialDate.toString()) { mutableStateOf(initialDate.year.toString()) }
    var month by rememberSaveable(title, initialDate.toString()) { mutableIntStateOf(initialDate.monthValue) }
    var day by rememberSaveable(title, initialDate.toString()) { mutableIntStateOf(initialDate.dayOfMonth) }
    val year = yearText.toIntOrNull()?.coerceIn(1900, 2100) ?: LocalDate.now().year
    val maxDay = remember(year, month) { YearMonth.of(year, month).lengthOfMonth() }
    LaunchedEffect(maxDay) {
        if (day > maxDay) day = maxDay
    }

    SimpleDialog(title = title, onDismiss = onDismiss) {
        OutlinedTextField(
            value = yearText,
            onValueChange = { input -> yearText = input.filter { it.isDigit() }.take(4) },
            label = { Text("年份") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            NumberWheel(1..12, month, { month = it }, "月", Modifier.weight(1f), cyclic = true, formatter = { it.toString() })
            NumberWheel(1..maxDay, day, { day = it.coerceAtMost(maxDay) }, "日", Modifier.weight(1f), cyclic = true, formatter = { it.toString() })
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("取消") }
            Button(
                onClick = { onConfirm(LocalDate.of(year, month, day.coerceAtMost(maxDay))) },
                modifier = Modifier.weight(1f),
                enabled = yearText.length == 4
            ) { Text("确认") }
        }
    }
}

@Composable
internal fun RecordEditorDialog(
    title: String,
    record: RecordEntity?,
    records: List<RecordEntity>,
    sortedEvents: List<EventEntity>,
    eventsByGroup: Map<String, List<EventEntity>>,
    groups: List<GroupEntity>,
    groupById: Map<String, GroupEntity>,
    requireEndTime: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, Long?) -> Unit
) {
    val groupIdsWithEvents = remember(groups, sortedEvents, eventsByGroup) {
        groupIdsWithEvents(groups, eventsByGroup, sortedEvents)
    }
    val date = remember(record?.startTime) { TimeUtils.toLocalDate(record?.startTime ?: TimeUtils.now()) }
    val startDateTime = remember(record?.startTime) { TimeUtils.toLocalDateTime(record?.startTime ?: TimeUtils.now()) }
    val endDateTime = remember(record?.endTime, record?.startTime) {
        record?.endTime?.let { TimeUtils.toLocalDateTime(it) } ?: startDateTime.plusHours(1)
    }
    val defaultEventId = record?.eventId?.takeIf { id -> sortedEvents.any { it.id == id } } ?: sortedEvents.firstOrNull()?.id.orEmpty()
    var selectedEventId by rememberSaveable(record?.id ?: "new", defaultEventId) { mutableStateOf(defaultEventId) }
    var selectedGroupId by rememberSaveable("${record?.id ?: "new"}_edit_group") { mutableStateOf(sortedEvents.firstOrNull { it.id == defaultEventId }?.groupId ?: sortedEvents.firstOrNull()?.groupId.orEmpty()) }
    var showingEventList by rememberSaveable("${record?.id ?: "new"}_edit_event_level") { mutableStateOf(false) }
    var startHour by rememberSaveable("${record?.id ?: "new"}_start_hour") { mutableIntStateOf(startDateTime.hour) }
    var startMinute by rememberSaveable("${record?.id ?: "new"}_start_minute") { mutableIntStateOf(startDateTime.minute) }
    var endHour by rememberSaveable("${record?.id ?: "new"}_end_hour") { mutableIntStateOf(endDateTime.hour) }
    var endMinute by rememberSaveable("${record?.id ?: "new"}_end_minute") { mutableIntStateOf(endDateTime.minute) }
    var keepRunning by rememberSaveable("${record?.id ?: "new"}_keep_running") { mutableStateOf(record?.endTime == null && !requireEndTime) }
    val selectedEvent = remember(selectedEventId, sortedEvents) { sortedEvents.firstOrNull { it.id == selectedEventId } }
    val selectedGroupName = selectedEvent?.let { groupById[it.groupId]?.name ?: "未分组" }.orEmpty()
    val crossesDay = !keepRunning && (endHour < startHour || (endHour == startHour && endMinute < startMinute))
    val canConfirm = selectedEventId.isNotBlank() && sortedEvents.isNotEmpty()
    val dialogMaxHeight = (LocalConfiguration.current.screenHeightDp * 0.86f).dp
    val recordStart = record?.startTime ?: TimeUtils.now()
    val previousEndPlusOne = remember(recordStart, records, date) {
        val previous = records
            .filter { it.endTime != null && it.id != record?.id }
            .filter { it.endTime!! < recordStart }
            .filter { TimeUtils.toLocalDate(it.endTime!!) == date }
            .maxByOrNull { it.endTime!! }
        previous?.endTime?.plus(60_000L)
    }
    val previousEndPlusOneUsable = remember(previousEndPlusOne, date) {
        previousEndPlusOne != null && TimeUtils.toLocalDate(previousEndPlusOne) == date
    }

    LaunchedEffect(sortedEvents) {
        if (sortedEvents.none { it.id == selectedEventId }) {
            val first = sortedEvents.firstOrNull()
            selectedEventId = first?.id.orEmpty()
            selectedGroupId = first?.groupId.orEmpty()
            showingEventList = false
        }
    }

    SimpleDialog(title = title, onDismiss = onDismiss) {
        Column(modifier = Modifier.heightIn(max = dialogMaxHeight)) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .stopParentScrollAtBounds().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("日期：$date", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (sortedEvents.isEmpty()) {
                    Text("请先创建事件", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text("选择事件：", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    UnifiedEventSelector(
                        selectedEventId = selectedEventId,
                        sortedEvents = sortedEvents,
                        groups = groups,
                        groupById = groupById,
                        allowUnlinked = false,
                        onEventSelect = { if (it != null) selectedEventId = it }
                    )

                    Text("开始")
                    TimeAdjustRow(
                        startHour, { startHour = it }, startMinute, { startMinute = it },
                        extraLabel = "上条结束+1分",
                        extraEnabled = previousEndPlusOneUsable,
                        onExtraClick = {
                            previousEndPlusOne?.let { t ->
                                val ldt = TimeUtils.toLocalDateTime(t)
                                startHour = ldt.hour
                                startMinute = ldt.minute
                            }
                        }
                    )
                    TimePickerRow(startHour, { startHour = it }, startMinute, { startMinute = it })
                    if (record?.endTime == null && !requireEndTime) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Checkbox(checked = keepRunning, onCheckedChange = { keepRunning = it })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("保持进行中")
                        }
                    }
                    if (!keepRunning) {
                        Text("结束")
                        TimeAdjustRow(
                            endHour, { endHour = it }, endMinute, { endMinute = it },
                            extraLabel = "当前时间",
                            extraEnabled = true,
                            onExtraClick = {
                                val nowLdt = TimeUtils.toLocalDateTime(TimeUtils.now())
                                endHour = nowLdt.hour
                                endMinute = nowLdt.minute
                            }
                        )
                        TimePickerRow(endHour, { endHour = it }, endMinute, { endMinute = it })
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            if (crossesDay && sortedEvents.isNotEmpty()) {
                Text("结束时间早于开始时间，将在次日结束", color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("取消") }
                Button(
                    onClick = {
                        val start = date.atTime(LocalTime.of(startHour, startMinute)).atZone(TimeUtils.zoneId).toInstant().toEpochMilli()
                        val end = if (keepRunning) {
                            null
                        } else {
                            val endDate = if (crossesDay) date.plusDays(1) else date
                            endDate.atTime(LocalTime.of(endHour, endMinute)).atZone(TimeUtils.zoneId).toInstant().toEpochMilli()
                        }
                        if (selectedEventId.isNotBlank()) onConfirm(selectedEventId, start, end)
                    },
                    enabled = canConfirm,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("保存") }
            }
        }
    }
}

@Composable
internal fun SimpleDialog(
    title: String,
    onDismiss: () -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
    titleAlign: TextAlign = TextAlign.Start,
    titleBackgroundColor: Color? = null,
    titleContentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.widthIn(min = 280.dp, max = 420.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = containerColor.copy(
                    alpha = (containerColor.alpha * if (LocalGlassEffect.current) 0.82f else 1f).coerceIn(0f, 1f)
                )
            ),
            border = if (LocalGlassEffect.current) {
                androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f))
            } else null
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (titleBackgroundColor != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(titleBackgroundColor)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            title,
                            style = titleStyle,
                            textAlign = TextAlign.Center,
                            color = titleContentColor,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        title,
                        style = titleStyle,
                        textAlign = titleAlign,
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                content()
            }
        }
    }
}
@Composable
internal fun rememberClockState(enabled: Boolean = true): State<Long> {
    val state = remember { androidx.compose.runtime.mutableLongStateOf(TimeUtils.now()) }
    LaunchedEffect(enabled) {
        state.longValue = TimeUtils.now()
        if (enabled) {
            while (true) {
                delay(1000)
                state.longValue = TimeUtils.now()
            }
        }
    }
    return state
}

@Composable
internal fun produceClock(enabled: Boolean = true): Long = rememberClockState(enabled).value

internal fun colorFromArgb(argb: Int): Color = Color(argb)

internal fun formatDuration(duration: Duration): String {
    val totalSeconds = duration.seconds.coerceAtLeast(0)
    val days = totalSeconds / 86_400
    val hours = (totalSeconds % 86_400) / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return buildString {
        if (days > 0) append(days).append("天")
        if (hours > 0 || days > 0) append(hours).append("时")
        if (minutes > 0 || hours > 0 || days > 0) append(minutes).append("分")
        append(seconds).append("秒")
    }
}

internal fun formatDurationToMinute(duration: Duration): String {
    val totalMinutes = duration.toMinutes().coerceAtLeast(0)
    val days = totalMinutes / 1440
    val hours = (totalMinutes % 1440) / 60
    val minutes = totalMinutes % 60
    return buildString {
        if (days > 0) append(days).append("天")
        if (hours > 0 || days > 0) append(hours).append("时")
        append(minutes).append("分")
    }
}

internal fun formatRunning(startTime: Long, now: Long = TimeUtils.now()): String = formatDuration(Duration.ofMillis(now - startTime))

internal fun formatRunningClock(startTime: Long, now: Long): String {
    val totalSeconds = (now - startTime).coerceAtLeast(0L) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}



