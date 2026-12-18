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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import com.bigbrother.mobile.data.FamilySyncConfig
import com.bigbrother.mobile.data.FamilySyncStatusUi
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
internal fun SettingsMainScreen(
    familySyncConfig: FamilySyncConfig,
    onOpenSubpage: (SettingsPage) -> Unit,
    onRestartOnboarding: () -> Unit,
    onRegisterOnboardingTarget: (OnboardingTarget, Rect) -> Unit
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val dataAndSyncEntries = remember(familySyncConfig.autoSyncEnabled, familySyncConfig.lastSuccessAtMillis) {
        settingsMenuEntries.drop(5).map { entry ->
            if (entry.page == SettingsPage.FamilySync) {
                val syncSummary = when {
                    familySyncConfig.lastSuccessAtMillis != null -> {
                        val prefix = if (familySyncConfig.autoSyncEnabled) "已开启" else "未开启"
                        "$prefix · 上次同步 ${TimeUtils.formatDateTime(familySyncConfig.lastSuccessAtMillis!!)}"
                    }
                    familySyncConfig.autoSyncEnabled -> "已开启自动同步 · 尚未同步"
                    else -> entry.summary
                }
                entry.copy(summary = syncSummary)
            } else {
                entry
            }
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = statusBarTop + 12.dp, bottom = 8.dp)
        ) {
            Text(
                "设置",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().overScrollVertical(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = LocalMainBottomBarPadding.current)
        ) {
            item {
                SettingsMenuGroup(
                    entries = settingsMenuEntries.take(1),
                    highlightedPage = SettingsPage.Appearance,
                    onHighlightedPositioned = { onRegisterOnboardingTarget(OnboardingTarget.SettingsMenu, it) },
                    onClick = { onOpenSubpage(it.page) }
                )
            }
            item { SettingsMenuGroup(entries = settingsMenuEntries.slice(1..2), onClick = { onOpenSubpage(it.page) }) }
            item { SettingsMenuGroup(entries = settingsMenuEntries.slice(3..4), onClick = { onOpenSubpage(it.page) }) }
            item {
                SettingsMenuGroup(
                    entries = dataAndSyncEntries,
                    footerEntry = SettingsMenuEntry(SettingsPage.Main, "新手引导", "重新查看主要功能说明", Icons.Rounded.Info),
                    onClick = { entry -> if (entry.page == SettingsPage.Main) onRestartOnboarding() else onOpenSubpage(entry.page) }
                )
            }
        }
    }
}

@Composable
internal fun SettingsSubpage(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart).size(40.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize().overScrollVertical(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = navBarBottomPadding + 16.dp
            )
        ) {
            item { content() }
        }
    }
}

@Composable
internal fun SettingsMenuGroup(
    entries: List<SettingsMenuEntry>,
    footerEntry: SettingsMenuEntry? = null,
    highlightedPage: SettingsPage? = null,
    onHighlightedPositioned: ((Rect) -> Unit)? = null,
    onClick: (SettingsMenuEntry) -> Unit
) {
    val allEntries = if (footerEntry == null) entries else entries + footerEntry
    val containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(
        alpha = (LocalComponentAlpha.current * if (LocalGlassEffect.current) 0.78f else 1f).coerceIn(0f, 1f)
    )
    val groupContent: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
        CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface
        ) {
            Column {
                allEntries.forEachIndexed { index, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (entry.page == highlightedPage && onHighlightedPositioned != null) {
                                    Modifier.onGloballyPositioned { coordinates -> onHighlightedPositioned(coordinates.boundsInRoot()) }
                                } else Modifier
                            )
                            .clickable { onClick(entry) }
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                entry.summary,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (index != allEntries.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 64.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    }
                }
            }
        }
    }
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            colors = MiuixCardDefaults.defaultColors(
                color = containerColor,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            content = groupContent
        )
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = if (LocalGlassEffect.current) {
                androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f))
            } else null,
            content = groupContent
        )
    }
}

@Composable
internal fun AppearanceSettings(
    settings: AppSettings,
    viewModel: MainViewModel,
    onAdjustWallpaper: () -> Unit
) {
    var accentPickerExpanded by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ThemePreviewCard(settings)
        KernelSegmentedControl(
            labels = listOf("跟随系统", "浅色", "深色"),
            selectedIndex = when (settings.themeMode) {
                ThemeMode.System -> 0
                ThemeMode.Light -> 1
                ThemeMode.Dark -> 2
            },
            onSelected = { index ->
                viewModel.setThemeMode(
                    when (index) {
                        1 -> ThemeMode.Light
                        2 -> ThemeMode.Dark
                        else -> ThemeMode.System
                    }
                )
            },
        )
        SectionCard(title = "界面风格") {
            Text("选择应用的组件和排版风格", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            KernelSegmentedControl(
                labels = listOf("Material", "MiuiX"),
                selectedIndex = if (settings.uiStyle == UiStyle.Material) 0 else 1,
                onSelected = { viewModel.setUiStyle(if (it == 0) UiStyle.Material else UiStyle.Miuix) }
            )
        }
        SectionCard(title = "颜色") {
            ThemeSwitchPreference(
                title = "启用 Monet 颜色",
                summary = "根据系统壁纸生成动态主题颜色",
                icon = Icons.Rounded.ColorLens,
                checked = settings.monetEnabled,
                onCheckedChange = viewModel::setMonetEnabled,
            )
            AnimatedVisibility(visible = settings.monetEnabled) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    AccentColorPreference(
                        selectedColorArgb = settings.accentColorArgb,
                        expanded = accentPickerExpanded,
                        onExpandedChange = { accentPickerExpanded = it },
                        onSelected = viewModel::setAccentColor,
                    )
                }
            }
        }
        SectionCard(title = "导航与材质") {
            ThemeSwitchPreference(
                title = "悬浮底栏",
                summary = "关闭后使用贴合屏幕底部的固态导航栏",
                icon = Icons.Rounded.ViewDay,
                checked = settings.floatingBottomBarEnabled,
                onCheckedChange = viewModel::setFloatingBottomBarEnabled
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ThemeSwitchPreference(
                title = "液态玻璃",
                summary = if (settings.floatingBottomBarEnabled) "为悬浮底栏启用实时背景模糊和流体高光" else "请先开启悬浮底栏",
                icon = Icons.Rounded.WaterDrop,
                checked = settings.liquidGlassBottomBarEnabled,
                enabled = settings.floatingBottomBarEnabled,
                onCheckedChange = viewModel::setLiquidGlassBottomBarEnabled
            )
        }
        SectionCard(title = "字体") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FontDownload, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("界面字号", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
            val fontStops = listOf(
                FontScaleMode.ExtraSmall,
                FontScaleMode.Small,
                FontScaleMode.Compact,
                FontScaleMode.System,
                FontScaleMode.Large,
                FontScaleMode.XLarge,
                FontScaleMode.ExtraLarge
            )
            val selectedFontIndex = fontStops.indexOf(settings.fontScaleMode).coerceAtLeast(3)
            var localFontIndex by remember(settings.fontScaleMode) { mutableFloatStateOf(selectedFontIndex.toFloat()) }
            val currentFontMode = fontStops[localFontIndex.roundToInt().coerceIn(fontStops.indices)]
            Text(
                text = when (currentFontMode) {
                    FontScaleMode.ExtraSmall -> "更小"
                    FontScaleMode.Small -> "小"
                    FontScaleMode.Compact -> "较小"
                    FontScaleMode.System -> "跟随系统"
                    FontScaleMode.Large -> "较大"
                    FontScaleMode.XLarge -> "大"
                    FontScaleMode.ExtraLarge -> "更大"
                },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
            AdaptiveSlider(
                value = localFontIndex,
                onValueChange = { localFontIndex = it },
                onValueChangeFinished = { viewModel.setFontScaleMode(fontStops[localFontIndex.roundToInt().coerceIn(fontStops.indices)]) },
                valueRange = 0f..6f,
                steps = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("更小", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("跟随系统", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("更大", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        SectionCard(title = "壁纸") {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val wallpaperLabel = when (settings.wallpaperMode) {
                        WallpaperMode.Default -> "Monet 动态背景"
                        WallpaperMode.Image -> "自选图片"
                        WallpaperMode.Solid -> "纯色"
                    }
                    Text("当前：$wallpaperLabel")
                    Text("可在下方调整组件透明度和效果", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onAdjustWallpaper) { Text("调整壁纸") }
            }
        }
        SectionCard(title = "背景与组件效果") {
            var localTransparency by remember(settings.componentAlpha) { mutableFloatStateOf((1f - settings.componentAlpha).coerceIn(0f, 1f)) }
            Text("组件透明度：${(localTransparency * 100).roundToInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
            AdaptiveSlider(
                value = localTransparency,
                onValueChange = { localTransparency = it },
                onValueChangeFinished = { viewModel.setComponentAlpha(1f - localTransparency) },
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth()
            )
            ThemeSwitchPreference(
                title = "背景玻璃效果",
                summary = "模糊自定义壁纸并降低主要卡片的不透明度",
                icon = Icons.Rounded.BlurOn,
                checked = settings.glassEffectEnabled,
                onCheckedChange = viewModel::setGlassEffectEnabled
            )
            var localBlurPercent by remember(settings.wallpaperBlurRadius) { mutableFloatStateOf((settings.wallpaperBlurRadius / 40f).coerceIn(0f, 1f)) }
            Text("模糊度：${(localBlurPercent * 100).roundToInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
            AdaptiveSlider(
                value = localBlurPercent,
                onValueChange = { localBlurPercent = it },
                onValueChangeFinished = { viewModel.setWallpaperBlurRadius(localBlurPercent * 40f) },
                valueRange = 0f..1f,
                enabled = settings.glassEffectEnabled,
                modifier = Modifier.fillMaxWidth()
            )
            Text("开启后使用半透明界面和背景模糊效果。", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun AccentColorPreference(
    selectedColorArgb: Int?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelected: (Int?) -> Unit,
) {
    val selectedPreset = accentColorPresets.firstOrNull { it.color.toArgb() == selectedColorArgb }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onExpandedChange(!expanded) }
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text("强调色", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            selectedPreset?.let {
                Box(modifier = Modifier.size(18.dp).background(it.color, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(selectedPreset?.name ?: "默认", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = if (expanded) "收起强调色" else "展开强调色",
                modifier = Modifier.graphicsLayer { rotationZ = if (expanded) -90f else 90f },
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = {
                        onSelected(null)
                        onExpandedChange(false)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selectedColorArgb == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (selectedColorArgb == null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                ) {
                    Text(
                        "默认（系统 Monet）",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        textAlign = TextAlign.Center,
                    )
                }
                accentColorPresets.chunked(4).forEach { rowPresets ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowPresets.forEach { preset ->
                            val selected = preset.color.toArgb() == selectedColorArgb
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                                    .clickable {
                                        onSelected(preset.color.toArgb())
                                        onExpandedChange(false)
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(preset.color, CircleShape)
                                        .border(
                                            2.dp,
                                            if (selected) MaterialTheme.colorScheme.onSecondaryContainer else Color.Transparent,
                                            CircleShape,
                                        )
                                )
                                Text(preset.name, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ThemePreviewCard(settings: AppSettings) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Card(
            modifier = Modifier.size(width = 190.dp, height = 164.dp),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
                Box(
                    modifier = Modifier.fillMaxWidth().height(26.dp).clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().height(34.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(
                                if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                            )
                        )
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = buildString {
            append(if (settings.uiStyle == UiStyle.Miuix) "MiuiX" else "Material")
            append(if (settings.monetEnabled) " · Monet" else " · 默认配色")
        },
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun KernelSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
            alpha = (LocalComponentAlpha.current * if (LocalGlassEffect.current) 0.78f else 1f).coerceIn(0f, 1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Surface(
                    onClick = { onSelected(index) },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                    contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    shadowElevation = if (selected) 1.dp else 0.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdaptiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixSlider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            showKeyPoints = steps > 0
        )
    } else {
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}

@Composable
internal fun AdaptiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        MiuixSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        )
    }
}

@Composable
internal fun ThemeSwitchPreference(
    title: String,
    summary: String,
    icon: ImageVector,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.55f)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(summary, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(modifier = Modifier.width(12.dp))
        AdaptiveSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
internal fun BehaviorSettings(settings: AppSettings, viewModel: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(title = "行为与提醒") {
            SettingLine("震动", settings.vibrationEnabled) { viewModel.setVibrationEnabled(it) }
            SettingLine("单击事件直接开始记录", settings.tapToStartEvent) { viewModel.setTapToStartEvent(it) }
            Text(
                text = "开启后单击事件立即开始/补录，长按打开事件管理菜单",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SettingLine("常驻通知栏控制", settings.ongoingNotificationEnabled) { viewModel.setOngoingNotificationEnabled(it) }
            SettingLine("闲置超时补录提醒", settings.inactivityReminderEnabled) { viewModel.setInactivityReminderEnabled(it) }
            Spacer(modifier = Modifier.height(8.dp))
            Text("收藏自动填充数量：${settings.favoriteAutoFillCount}")
            ChoiceChipRow(
                labels = listOf("4", "6", "8", "12"),
                selectedIndex = listOf(4, 6, 8, 12).indexOf(settings.favoriteAutoFillCount).coerceAtLeast(0),
                onSelected = { viewModel.setFavoriteAutoFillCount(listOf(4, 6, 8, 12)[it]) }
            )
        }
    }
}

@Composable
internal fun HomeDisplaySettings(settings: AppSettings, viewModel: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(title = "首页显示") {
            SettingLine("显示时钟", settings.showClockSection) { viewModel.setShowClockSection(it) }
            SettingLine("显示收藏", settings.showFavoriteSection) { viewModel.setShowFavoriteSection(it) }
            SettingLine("显示分组", settings.showGroupedSection) { viewModel.setShowGroupedSection(it) }
            SettingLine("时间显示日期", settings.showDateInClock) { viewModel.setShowDateInClock(it) }
            SettingLine("24 小时制", settings.use24Hour) { viewModel.setUse24Hour(it) }
            Spacer(modifier = Modifier.height(8.dp))
            Text("事件按钮列数")
            ChoiceChipRow(
                labels = listOf("自动", "2", "3", "4"),
                selectedIndex = when (settings.eventGridColumns) {
                    EventGridColumns.Auto -> 0
                    EventGridColumns.Two -> 1
                    EventGridColumns.Three -> 2
                    EventGridColumns.Four -> 3
                },
                onSelected = {
                    viewModel.setEventGridColumns(
                        when (it) {
                            1 -> EventGridColumns.Two
                            2 -> EventGridColumns.Three
                            3 -> EventGridColumns.Four
                            else -> EventGridColumns.Auto
                        }
                    )
                }
            )
        }
    }
}

@Composable
internal fun StatisticsSettings(settings: AppSettings, viewModel: MainViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(title = "统计") {
            Text("累计口径")
            ChoiceChipRow(
                labels = listOf("累计", "去重"),
                selectedIndex = if (settings.totalDurationMode == TotalDurationMode.Sum) 0 else 1,
                onSelected = { viewModel.setTotalDurationMode(if (it == 1) TotalDurationMode.Unique else TotalDurationMode.Sum) }
            )
        }
    }
}

@Composable
internal fun SemesterSettings(
    settings: AppSettings,
    viewModel: MainViewModel,
    onChangeStartDate: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(title = "学期设置") {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("学期第一天")
                    Text(settings.semesterStartDate.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onChangeStartDate) { Text("修改") }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("共计周数")
            ChoiceChipRow(
                labels = listOf("16", "18", "20", "24"),
                selectedIndex = listOf(16, 18, 20, 24).indexOf(settings.semesterWeeks).coerceAtLeast(0),
                onSelected = { viewModel.setSemesterWeeks(listOf(16, 18, 20, 24)[it]) }
            )
        }
    }
}

enum class ExportRangeKind {
    Day,
    Week,
    Month,
    Custom
}

@Composable
internal fun DataSettings(
    viewModel: MainViewModel,
    onExportFull: () -> Unit,
    onExportRangeZip: (startDate: LocalDate, endDate: LocalDate, filename: String) -> Unit,
    onExportRangeCsv: (startDate: LocalDate, endDate: LocalDate, filename: String) -> Unit,
    onImportReplace: () -> Unit,
    onImportMerge: () -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(title = "系统快照与灾备保护") {
            val hasSnapshot = remember { AutoBackupStore.hasSnapshot(context) }
            val snapshotSize = remember { AutoBackupStore.snapshotSizeFormatted(context) }
            val snapshotTime = remember { AutoBackupStore.snapshotTimeFormatted(context) }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "系统会在后台防丢自动生成快照。遇到任何异常，可随时一键恢复！",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "最新系统快照：$snapshotTime (占用 $snapshotSize)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { viewModel.restoreAutoSnapshot() },
                    enabled = hasSnapshot,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("恢复最新系统快照")
                }
            }
        }

        SectionCard(title = "全量数据备份") {
            Text("包含全历史记录、全量备注照片与所有应用设置", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                IconTextButton(text = "导出全量备份", iconRes = R.drawable.ic_export, onClick = onExportFull)
                IconTextButton(text = "导入覆盖", iconRes = R.drawable.ic_import, onClick = onImportReplace)
            }
            Spacer(modifier = Modifier.height(8.dp))
            IconTextButton(text = "导入合并", iconRes = R.drawable.ic_import, onClick = onImportMerge)
        }

        RangeExportSectionCard(
            onExportZip = onExportRangeZip,
            onExportCsv = onExportRangeCsv
        )
    }
}

@Composable
internal fun FamilySyncSettings(viewModel: MainViewModel) {
    val syncConfig by viewModel.familySyncConfig.collectAsStateWithLifecycle()
    val syncStatus by viewModel.familySyncStatus.collectAsStateWithLifecycle()
    var tokenInput by rememberSaveable { mutableStateOf(syncConfig.token) }
    var hasUserEditedToken by rememberSaveable { mutableStateOf(false) }
    var tokenVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(syncConfig.token) {
        if (!hasUserEditedToken && tokenInput != syncConfig.token) {
            tokenInput = syncConfig.token
        }
    }

    val lastSyncText = syncConfig.lastSuccessAtMillis?.let { TimeUtils.formatDateTime(it) } ?: "从未同步"
    val isSyncing = syncStatus is FamilySyncStatusUi.Syncing

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionCard(title = "家庭看板同步") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingLine(
                    title = "启用自动同步",
                    checked = syncConfig.autoSyncEnabled,
                    onCheckedChange = viewModel::setFamilyAutoSyncEnabled
                )
                Text(
                    text = "开启后每 6 小时自动全量上传 CSV 到家庭看板；应用退到后台且距上次成功同步超过 1 小时将自动补传一次。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { updated ->
                        hasUserEditedToken = true
                        tokenInput = updated
                        viewModel.setFamilySyncToken(updated)
                    },
                    label = { Text("同步令牌") },
                    placeholder = { Text("手动填入家庭看板同步令牌") },
                    singleLine = true,
                    visualTransformation = if (tokenVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    ),
                    trailingIcon = {
                        IconButton(onClick = { tokenVisible = !tokenVisible }) {
                            Icon(
                                imageVector = if (tokenVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (tokenVisible) "隐藏同步令牌" else "显示同步令牌"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "上次成功同步：$lastSyncText",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                when (val status = syncStatus) {
                    FamilySyncStatusUi.Idle -> Unit
                    FamilySyncStatusUi.Syncing -> Text(
                        text = "正在上传全量 CSV...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    is FamilySyncStatusUi.Success -> Text(
                        text = "本次同步成功（${TimeUtils.formatDateTime(status.timestampMillis)}，${formatSyncBytes(status.uploadedBytes)}）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    is FamilySyncStatusUi.Error -> Text(
                        text = "同步失败：${status.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = { viewModel.syncFamilyDashboardNow(tokenInput) },
                    enabled = !isSyncing,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isSyncing) "同步中..." else "立即同步")
                }
            }
        }
    }
}

private fun formatSyncBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024f
    return if (kb < 1024f) String.format("%.1f KB", kb) else String.format("%.2f MB", kb / 1024f)
}

@Composable
internal fun RangeExportSectionCard(
    onExportZip: (startDate: LocalDate, endDate: LocalDate, filename: String) -> Unit,
    onExportCsv: (startDate: LocalDate, endDate: LocalDate, filename: String) -> Unit
) {
    var rangeKind by rememberSaveable { mutableStateOf(ExportRangeKind.Day) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var customStartDate by rememberSaveable { mutableStateOf(LocalDate.now().minusDays(7)) }
    var customEndDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var calendarExpanded by rememberSaveable { mutableStateOf(false) }

    val (startDate, endDate, filenameLabel) = remember(rangeKind, selectedDate, customStartDate, customEndDate) {
        when (rangeKind) {
            ExportRangeKind.Day -> Triple(selectedDate, selectedDate, "itt_export_$selectedDate")
            ExportRangeKind.Week -> {
                val weekStart = selectedDate.with(DayOfWeek.MONDAY)
                val weekEnd = selectedDate.with(DayOfWeek.SUNDAY)
                Triple(weekStart, weekEnd, "itt_export_week_$weekStart")
            }
            ExportRangeKind.Month -> {
                val monthStart = selectedDate.withDayOfMonth(1)
                val monthEnd = selectedDate.withDayOfMonth(selectedDate.lengthOfMonth())
                Triple(monthStart, monthEnd, "itt_export_month_${selectedDate.year}_${selectedDate.monthValue}")
            }
            ExportRangeKind.Custom -> {
                val start = if (customStartDate.isAfter(customEndDate)) customEndDate else customStartDate
                val end = if (customEndDate.isBefore(customStartDate)) customStartDate else customEndDate
                Triple(start, end, "itt_export_${start}_to_$end")
            }
        }
    }

    SectionCard(title = "按时间段导出日志") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("按指定时间范围导出记录数据与对应备注照片", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            KernelSegmentedControl(
                labels = listOf("单日", "单周", "单月", "自定义"),
                selectedIndex = when (rangeKind) {
                    ExportRangeKind.Day -> 0
                    ExportRangeKind.Week -> 1
                    ExportRangeKind.Month -> 2
                    ExportRangeKind.Custom -> 3
                },
                onSelected = { index ->
                    rangeKind = when (index) {
                        0 -> ExportRangeKind.Day
                        1 -> ExportRangeKind.Week
                        2 -> ExportRangeKind.Month
                        else -> ExportRangeKind.Custom
                    }
                    calendarExpanded = false
                }
            )

            if (rangeKind == ExportRangeKind.Custom) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { calendarExpanded = !calendarExpanded },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("起始日期", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(customStartDate.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("至", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Surface(
                        onClick = { calendarExpanded = !calendarExpanded },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("结束日期", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(customEndDate.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                val headerMode = when (rangeKind) {
                    ExportRangeKind.Day -> CalendarHeaderMode.Day
                    ExportRangeKind.Week -> CalendarHeaderMode.Week
                    ExportRangeKind.Month -> CalendarHeaderMode.Month
                    else -> CalendarHeaderMode.Day
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        MiuixCalendarHeader(
                            selectedDate = selectedDate,
                            mode = headerMode,
                            expanded = calendarExpanded,
                            onExpandedChange = { calendarExpanded = it },
                            onDateSelected = { date ->
                                selectedDate = date
                            }
                        )
                    }
                }
            }

            Text(
                text = "导出时间区间：$startDate 至 $endDate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onExportZip(startDate, endDate, "$filenameLabel.zip") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("导出 ZIP (含照片)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = { onExportCsv(startDate, endDate, "$filenameLabel.csv") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("导出纯 CSV", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
internal fun WallpaperBackground(
    settings: AppSettings,
    glassEffectEnabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scale = if (isLandscape) settings.wallpaperLandscapeScale else settings.wallpaperPortraitScale
    val offsetX = if (isLandscape) settings.wallpaperLandscapeOffsetX else settings.wallpaperPortraitOffsetX
    val offsetY = if (isLandscape) settings.wallpaperLandscapeOffsetY else settings.wallpaperPortraitOffsetY
    val defaultColor = MaterialTheme.colorScheme.background
    val solidColor = colorFromArgb(settings.wallpaperSolidColorArgb)
    val backgroundColor = when (settings.wallpaperMode) {
        WallpaperMode.Solid -> solidColor
        else -> defaultColor
    }
    val bitmap = rememberWallpaperBitmap(if (settings.wallpaperMode == WallpaperMode.Image) settings.wallpaperUri else null)
    val blurModifier = if (glassEffectEnabled && settings.wallpaperMode == WallpaperMode.Image && settings.wallpaperBlurRadius > 0f) {
        Modifier.blur(settings.wallpaperBlurRadius.dp)
    } else Modifier

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        if (settings.wallpaperMode == WallpaperMode.Image && bitmap != null) {
            val density = LocalDensity.current
            val containerWidth = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val containerHeight = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
            val imageWidth = bitmap.width.toFloat().coerceAtLeast(1f)
            val imageHeight = bitmap.height.toFloat().coerceAtLeast(1f)
            val baseScale = max(containerWidth / imageWidth, containerHeight / imageHeight)
            val renderedWidth = imageWidth * baseScale * scale.coerceAtLeast(1f)
            val renderedHeight = imageHeight * baseScale * scale.coerceAtLeast(1f)
            val maxOffsetX = ((renderedWidth - containerWidth) / 2f).coerceAtLeast(0f)
            val maxOffsetY = ((renderedHeight - containerHeight) / 2f).coerceAtLeast(0f)
            val tx = offsetX.coerceIn(-1f, 1f) * maxOffsetX
            val ty = offsetY.coerceIn(-1f, 1f) * maxOffsetY
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
                    .graphicsLayer {
                        scaleX = renderedWidth / containerWidth
                        scaleY = renderedHeight / containerHeight
                        translationX = tx
                        translationY = ty
                    }
            )
        }
    }
}
@Composable
internal fun rememberWallpaperBitmap(uriString: String?): ImageBitmap? {
    val context = LocalContext.current
    val displayMetrics = context.resources.displayMetrics
    val targetWidth = displayMetrics.widthPixels.coerceAtLeast(1)
    val targetHeight = displayMetrics.heightPixels.coerceAtLeast(1)
    val imageBitmap by produceState<ImageBitmap?>(null, uriString, targetWidth, targetHeight) {
        value = null
        if (!uriString.isNullOrBlank()) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val uri = uriString.toUri()
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        BitmapFactory.decodeStream(input, null, bounds)
                    }
                    var sampleSize = 1
                    while (
                        bounds.outWidth / (sampleSize * 2) >= targetWidth &&
                        bounds.outHeight / (sampleSize * 2) >= targetHeight
                    ) {
                        sampleSize *= 2
                    }
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        BitmapFactory.decodeStream(
                            input,
                            null,
                            BitmapFactory.Options().apply { inSampleSize = sampleSize }
                        )?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }
    return imageBitmap
}
@Composable
internal fun WallpaperEditorDialog(
    settings: AppSettings,
    viewModel: MainViewModel,
    onPickWallpaper: () -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val baseScale = if (isLandscape) settings.wallpaperLandscapeScale else settings.wallpaperPortraitScale
    val baseOffsetX = if (isLandscape) settings.wallpaperLandscapeOffsetX else settings.wallpaperPortraitOffsetX
    val baseOffsetY = if (isLandscape) settings.wallpaperLandscapeOffsetY else settings.wallpaperPortraitOffsetY
    var scale by rememberSaveable(isLandscape) { mutableFloatStateOf(baseScale) }
    var offsetX by rememberSaveable(isLandscape) { mutableFloatStateOf(baseOffsetX) }
    var offsetY by rememberSaveable(isLandscape) { mutableFloatStateOf(baseOffsetY) }
    var showSolidPalette by rememberSaveable { mutableStateOf(false) }
    val previewSettings = if (isLandscape) {
        settings.copy(
            wallpaperLandscapeScale = scale,
            wallpaperLandscapeOffsetX = offsetX,
            wallpaperLandscapeOffsetY = offsetY
        )
    } else {
        settings.copy(
            wallpaperPortraitScale = scale,
            wallpaperPortraitOffsetX = offsetX,
            wallpaperPortraitOffsetY = offsetY
        )
    }
    val wallpaperModeText = when (settings.wallpaperMode) {
        WallpaperMode.Default -> "默认黑白纯色"
        WallpaperMode.Image -> "自选图片"
        WallpaperMode.Solid -> "纯色"
    }

    if (showSolidPalette) {
        SolidColorPaletteDialog(
            selectedColorArgb = settings.wallpaperSolidColorArgb,
            onDismiss = { showSolidPalette = false },
            onConfirm = { colorArgb ->
                viewModel.setWallpaperSolidColor(colorArgb)
                showSolidPalette = false
            }
        )
    }

    val dialogMaxHeight = (configuration.screenHeightDp * 0.92f).dp
    val previewAspect = (configuration.screenWidthDp.toFloat() / configuration.screenHeightDp.toFloat()).coerceIn(0.35f, 2.8f)
    val previewHeight = if (isLandscape) {
        (configuration.screenHeightDp * 0.34f).dp.coerceIn(130.dp, 220.dp)
    } else {
        (configuration.screenHeightDp * 0.48f).dp.coerceIn(300.dp, 460.dp)
    }

    SimpleDialog(title = "壁纸调整", onDismiss = onDismiss) {
        Column(modifier = Modifier.heightIn(max = dialogMaxHeight)) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .stopParentScrollAtBounds().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(if (isLandscape) "正在调整横屏" else "正在调整竖屏", color = MaterialTheme.colorScheme.primary)
                Text("当前壁纸：$wallpaperModeText", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onPickWallpaper, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) { Text("自选") }
                    TextButton(onClick = { viewModel.setWallpaperDefault() }, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) { Text("默认") }
                    TextButton(onClick = { showSolidPalette = true }, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) { Text("纯色") }
                }
                Text("拖动图片调整位置，双指缩放调整大小。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("横屏和竖屏的位置与缩放互相独立。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .height(previewHeight)
                            .aspectRatio(previewAspect)
                            .clip(RoundedCornerShape(18.dp))
                            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                            .background(Color.Black)
                    ) {
                        val density = LocalDensity.current
                        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(isLandscape, settings.wallpaperMode) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        if (settings.wallpaperMode == WallpaperMode.Image) {
                                            scale = (scale * zoom).coerceIn(1f, 3f)
                                            offsetX = (offsetX + pan.x / widthPx).coerceIn(-1f, 1f)
                                            offsetY = (offsetY + pan.y / heightPx).coerceIn(-1f, 1f)
                                        }
                                    }
                                }
                        ) {
                            WallpaperBackground(settings = previewSettings, glassEffectEnabled = previewSettings.glassEffectEnabled)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("取消") }
                Button(
                    onClick = {
                        if (isLandscape) viewModel.setWallpaperLandscape(scale, offsetX, offsetY)
                        else viewModel.setWallpaperPortrait(scale, offsetX, offsetY)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("保存") }
            }
        }
    }
}
@Composable
internal fun SolidColorPaletteDialog(
    selectedColorArgb: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val palette = remember {
        listOf(
            Color.White, Color.Black, Color(0xFF111827), Color(0xFF374151),
            Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFF59E0B), Color(0xFFEAB308),
            Color(0xFF22C55E), Color(0xFF14B8A6), Color(0xFF0EA5E9), Color(0xFF3B82F6),
            Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFFF43F5E)
        )
    }
    var selected by rememberSaveable(selectedColorArgb) { mutableIntStateOf(selectedColorArgb) }
    SimpleDialog(title = "选择颜色", onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("点击色块选择颜色，然后点保存。", color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(palette) { color ->
                    val argb = color.toArgb()
                    TextButton(
                        onClick = { selected = argb },
                        modifier = Modifier
                            .height(48.dp)
                            .border(
                                width = if (selected == argb) 3.dp else 1.dp,
                                color = if (selected == argb) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .background(color, RoundedCornerShape(14.dp))
                    ) {
                        if (selected == argb) Text("?", color = if (argb == Color.Black.toArgb()) Color.White else Color.Black)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("取消") }
                Button(onClick = { onConfirm(selected) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("保存") }
            }
        }
    }
}
