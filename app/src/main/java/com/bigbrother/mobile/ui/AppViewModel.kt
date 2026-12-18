package com.bigbrother.mobile.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bigbrother.mobile.BigBrotherApp
import com.bigbrother.mobile.data.AppSettings
import com.bigbrother.mobile.data.AppRepository
import com.bigbrother.mobile.data.EventEntity
import com.bigbrother.mobile.data.EventGridColumns
import com.bigbrother.mobile.data.FamilySyncConfig
import com.bigbrother.mobile.data.FamilySyncOutcome
import com.bigbrother.mobile.data.FamilySyncStatusUi
import com.bigbrother.mobile.data.FontScaleMode
import com.bigbrother.mobile.data.GroupEntity
import com.bigbrother.mobile.data.NoteEditorState
import com.bigbrother.mobile.data.NoteViewState
import com.bigbrother.mobile.data.RecordActionResult
import com.bigbrother.mobile.data.RecordEntity
import com.bigbrother.mobile.data.ThemeMode
import com.bigbrother.mobile.data.TaskType
import com.bigbrother.mobile.data.TotalDurationMode
import com.bigbrother.mobile.data.UiStyle
import com.bigbrother.mobile.data.WallpaperMode
import com.bigbrother.mobile.domain.StatsRangeKind
import com.bigbrother.mobile.domain.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class RecordMode {
    Realtime,
    Backfill
}

enum class AppTab {
    Home,
    Timeline,
    Stats,
    Notes,
    Settings
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppRepository = (application as BigBrotherApp).container.repository
    private val familySyncManager = (application as BigBrotherApp).container.familySyncManager

    private enum class HomeDataSource { Groups, Events, Records, Settings }

    private val pendingHomeDataSources = MutableStateFlow(HomeDataSource.entries.toSet())
    val homeContentReady = pendingHomeDataSources
        .map { it.isEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private fun markHomeDataSourceReady(source: HomeDataSource) {
        pendingHomeDataSources.update { pending -> pending - source }
    }

    val groups = repository.groups
        .onEach { markHomeDataSourceReady(HomeDataSource.Groups) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val events = repository.events
        .onEach { markHomeDataSourceReady(HomeDataSource.Events) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val records = repository.records
        .onEach { markHomeDataSourceReady(HomeDataSource.Records) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val noteImages = repository.noteImages.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val tasks = repository.tasks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val settings = repository.settings
        .onEach { markHomeDataSourceReady(HomeDataSource.Settings) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val onboardingCompleted = repository.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val familySyncConfig: StateFlow<FamilySyncConfig> = familySyncManager.configFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, FamilySyncConfig())
    val familySyncStatus: StateFlow<FamilySyncStatusUi> = familySyncManager.statusFlow

    private val _selectedTab = MutableStateFlow(AppTab.Home)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _statsRange = MutableStateFlow(StatsRangeKind.Today)
    val statsRange: StateFlow<StatsRangeKind> = _statsRange.asStateFlow()

    private val _statsDate = MutableStateFlow(LocalDate.now())
    val statsDate: StateFlow<LocalDate> = _statsDate.asStateFlow()

    private val _timelineDate = MutableStateFlow(LocalDate.now())
    val timelineDate: StateFlow<LocalDate> = _timelineDate.asStateFlow()

    private val _notesDate = MutableStateFlow(LocalDate.now())
    val notesDate: StateFlow<LocalDate> = _notesDate.asStateFlow()

    private val _recordMode = MutableStateFlow(RecordMode.Realtime)
    val recordMode: StateFlow<RecordMode> = _recordMode.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun dismissToast() {
        _toastMessage.value = null
    }

    fun cycleRecordMode() {
        _recordMode.value = when (_recordMode.value) {
            RecordMode.Realtime -> RecordMode.Backfill
            RecordMode.Backfill -> RecordMode.Realtime
        }
    }

    init {
        viewModelScope.launch {
            repository.initialize()
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.setOnboardingCompleted(true) }
    }

    fun setStatsRange(range: StatsRangeKind) {
        _statsRange.value = range
    }

    fun setStatsDate(date: LocalDate) {
        _statsDate.value = date
    }

    fun setTimelineDate(date: LocalDate) {
        _timelineDate.value = date
    }

    fun setNotesDate(date: LocalDate) {
        _notesDate.value = date
    }

    fun addGroup(name: String, colorArgb: Int) {
        viewModelScope.launch { repository.addGroup(name.trim(), colorArgb) }
    }

    fun addEvent(groupId: String, name: String) {
        viewModelScope.launch { repository.addEvent(groupId, name.trim()) }
    }

    fun renameGroup(groupId: String, name: String) {
        viewModelScope.launch { repository.renameGroup(groupId, name.trim()) }
    }

    fun changeGroupColor(groupId: String, colorArgb: Int) {
        viewModelScope.launch { repository.changeGroupColor(groupId, colorArgb) }
    }

    fun moveGroup(groupId: String, direction: Int) {
        viewModelScope.launch { repository.moveGroup(groupId, direction) }
    }

    fun renameEvent(eventId: String, name: String) {
        viewModelScope.launch { repository.renameEvent(eventId, name.trim()) }
    }

    fun moveEvent(eventId: String, groupId: String) {
        viewModelScope.launch { repository.moveEvent(eventId, groupId) }
    }

    fun toggleFavorite(eventId: String, favorite: Boolean) {
        viewModelScope.launch { repository.toggleFavorite(eventId, favorite) }
    }

    fun deleteGroup(groupId: String) {
        viewModelScope.launch { repository.deleteGroup(groupId) }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch { repository.deleteEvent(eventId) }
    }

    fun setRecordMode(mode: RecordMode) {
        _recordMode.value = mode
    }

    fun handleEventLongPress(eventId: String) {
        viewModelScope.launch {
            when (_recordMode.value) {
                RecordMode.Realtime -> {
                    repository.startEvent(eventId)
                }
                RecordMode.Backfill -> {
                    val today = LocalDate.now()
                    val currentRecords = repository.records.first()
                    val latestEndedToday = currentRecords
                        .filter { it.endTime != null && TimeUtils.toLocalDate(it.startTime) == today }
                        .maxOfOrNull { it.endTime!! }
                    val startTime = latestEndedToday ?: TimeUtils.startOfDay(today)
                    val endTime = TimeUtils.now()
                    if (endTime > startTime) {
                        val result = repository.addBackfillRecord(eventId, startTime, endTime)
                        _toastMessage.value = when (result) {
                            is RecordActionResult.BackfillCreated ->
                                "已无缝补录 “${result.eventName}” (${TimeUtils.formatTime(result.startTime, false)} - ${TimeUtils.formatTime(result.endTime, false)})"
                            is RecordActionResult.BackfillMerged ->
                                "已合并延长 “${result.eventName}” 至 ${TimeUtils.formatTime(result.newEndTime, false)}"
                            else -> null
                        }
                    } else {
                        repository.startEvent(eventId)
                    }
                }
            }
        }
    }

    fun startEvent(eventId: String) {
        viewModelScope.launch { repository.startEvent(eventId) }
    }

    fun addManualRecord(eventId: String, startTime: Long, endTime: Long) {
        viewModelScope.launch { repository.addManualRecord(eventId, startTime, endTime) }
    }

    fun handleBlankSlotConfirm(eventId: String, startTime: Long, endTime: Long) {
        viewModelScope.launch {
            val result = repository.addBackfillRecord(eventId, startTime, endTime)
            _toastMessage.value = when (result) {
                is RecordActionResult.BackfillCreated ->
                    "已成功填补 “${result.eventName}” (${TimeUtils.formatTime(result.startTime, false)} - ${TimeUtils.formatTime(result.endTime, false)})"
                is RecordActionResult.BackfillMerged ->
                    "已扩展合并 “${result.eventName}” 至 ${TimeUtils.formatTime(result.newEndTime, false)}"
                else -> null
            }
        }
    }

    fun cloneRecord(recordId: String, eventId: String) {
        viewModelScope.launch { repository.cloneRecord(recordId, eventId) }
    }

    fun endRecord(recordId: String) {
        viewModelScope.launch {
            val result = repository.endRecord(recordId)
            if (result is RecordActionResult.IgnoredShortRecord) {
                _toastMessage.value = "记录不足 1 分钟，已忽略 “${result.eventName}”"
            }
        }
    }

    fun endAllRunningRecords() {
        viewModelScope.launch {
            val result = repository.endAllRunningRecords()
            if (result is RecordActionResult.IgnoredShortRecord) {
                _toastMessage.value = "记录不足 1 分钟，已忽略 “${result.eventName}”"
            }
        }
    }

    fun deleteRunningRecord(recordId: String) {
        viewModelScope.launch { repository.deleteRunningRecord(recordId) }
    }

    fun updateRecord(recordId: String, eventId: String, startTime: Long, endTime: Long?) {
        viewModelScope.launch { repository.updateRecord(recordId, eventId, startTime, endTime) }
    }

    fun deleteHistoryRecord(recordId: String) {
        viewModelScope.launch { repository.deleteHistoryRecord(recordId) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setSettings { it.copy(themeMode = mode) } }
    }

    fun setUiStyle(style: UiStyle) {
        viewModelScope.launch { repository.setSettings { it.copy(uiStyle = style) } }
    }

    fun setMonetEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(monetEnabled = enabled) } }
    }

    fun setAccentColor(colorArgb: Int?) {
        viewModelScope.launch { repository.setSettings { it.copy(accentColorArgb = colorArgb) } }
    }

    fun setFloatingBottomBarEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(floatingBottomBarEnabled = enabled) } }
    }

    fun setLiquidGlassBottomBarEnabled(enabled: Boolean) {
        if (enabled) {
            _toastMessage.value = "开启液态玻璃高阶渲染可能会增加耗电"
        }
        viewModelScope.launch { repository.setSettings { it.copy(liquidGlassBottomBarEnabled = enabled) } }
    }

    fun setFontScaleMode(mode: FontScaleMode) {
        viewModelScope.launch { repository.setSettings { it.copy(fontScaleMode = mode) } }
    }

    fun setShowClockSection(show: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(showClockSection = show) } }
    }

    fun setShowRunningSection(show: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(showRunningSection = show) } }
    }

    fun setShowFavoriteSection(show: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(showFavoriteSection = show) } }
    }

    fun setShowGroupedSection(show: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(showGroupedSection = show) } }
    }

    fun setEventGridColumns(columns: EventGridColumns) {
        viewModelScope.launch { repository.setSettings { it.copy(eventGridColumns = columns) } }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(vibrationEnabled = enabled) } }
    }

    fun setOngoingNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(ongoingNotificationEnabled = enabled) } }
    }

    fun setInactivityReminderEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(inactivityReminderEnabled = enabled) } }
    }

    fun setTapToStartEvent(enabled: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(tapToStartEvent = enabled) } }
    }

    fun setFavoriteAutoFillCount(count: Int) {
        viewModelScope.launch { repository.setSettings { it.copy(favoriteAutoFillCount = count.coerceIn(1, 12)) } }
    }

    fun setShowDateInClock(show: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(showDateInClock = show) } }
    }

    fun setUse24Hour(use24Hour: Boolean) {
        viewModelScope.launch { repository.setSettings { it.copy(use24Hour = use24Hour) } }
    }

    fun dismissHomeHint() {
        viewModelScope.launch { repository.setSettings { it.copy(homeHintDismissed = true) } }
    }

    fun setTotalDurationMode(mode: TotalDurationMode) {
        viewModelScope.launch { repository.setSettings { it.copy(totalDurationMode = mode) } }
    }

    fun setSemesterStartDate(date: LocalDate) {
        viewModelScope.launch { repository.setSettings { it.copy(semesterStartDate = date) } }
    }

    fun setSemesterWeeks(weeks: Int) {
        viewModelScope.launch { repository.setSettings { it.copy(semesterWeeks = weeks.coerceIn(4, 52)) } }
    }

    fun setWallpaperUri(uri: String?) {
        viewModelScope.launch { repository.setSettings { it.copy(wallpaperMode = WallpaperMode.Image, wallpaperUri = uri) } }
    }

    fun setWallpaperDefault() {
        viewModelScope.launch { repository.setSettings { it.copy(wallpaperMode = WallpaperMode.Default, wallpaperUri = null) } }
    }

    fun setWallpaperSolidColor(colorArgb: Int) {
        viewModelScope.launch { repository.setSettings { it.copy(wallpaperMode = WallpaperMode.Solid, wallpaperSolidColorArgb = colorArgb) } }
    }

    fun setWallpaperPortrait(scale: Float, offsetX: Float, offsetY: Float) {
        viewModelScope.launch {
            repository.setSettings {
                it.copy(
                    wallpaperPortraitScale = scale.coerceIn(1f, 3f),
                    wallpaperPortraitOffsetX = offsetX.coerceIn(-1f, 1f),
                    wallpaperPortraitOffsetY = offsetY.coerceIn(-1f, 1f)
                )
            }
        }
    }

    fun setWallpaperLandscape(scale: Float, offsetX: Float, offsetY: Float) {
        viewModelScope.launch {
            repository.setSettings {
                it.copy(
                    wallpaperLandscapeScale = scale.coerceIn(1f, 3f),
                    wallpaperLandscapeOffsetX = offsetX.coerceIn(-1f, 1f),
                    wallpaperLandscapeOffsetY = offsetY.coerceIn(-1f, 1f)
                )
            }
        }
    }

    fun setComponentAlpha(alpha: Float) {
        val transparency = 1f - alpha
        if (transparency > 0.4f) {
            _toastMessage.value = "较高透明度需要更多 GPU 离屏渲染开销"
        }
        viewModelScope.launch { repository.setSettings { it.copy(componentAlpha = alpha.coerceIn(0f, 1f)) } }
    }

    // ---------- Tasks ----------

    fun addTask(
        title: String,
        eventId: String? = null,
        location: String? = null,
        person: String? = null,
        tag: String? = null,
        taskType: TaskType = TaskType.Normal,
        targetDateEpochDay: Long? = null,
        priority: Int = 0
    ) {
        viewModelScope.launch {
            repository.addTask(title, eventId, location, person, tag, taskType, targetDateEpochDay, priority)
        }
    }

    fun updateTask(
        taskId: String,
        title: String,
        eventId: String?,
        location: String?,
        person: String?,
        tag: String?,
        taskType: TaskType,
        targetDateEpochDay: Long?
    ) {
        viewModelScope.launch {
            repository.updateTask(taskId, title, eventId, location, person, tag, taskType, targetDateEpochDay)
            showToast("已更新待办事项！")
        }
    }

    fun toggleTaskCompleted(taskId: String) {
        viewModelScope.launch { repository.toggleTaskCompleted(taskId) }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch { repository.deleteTask(taskId) }
    }

    fun triggerAutoSnapshot() {
        viewModelScope.launch { repository.triggerAutoSnapshot() }
    }

    fun restoreAutoSnapshot() {
        viewModelScope.launch {
            val success = repository.restoreAutoSnapshot()
            if (success) {
                showToast("已成功从系统快照还原全量打卡与待办数据！")
            } else {
                showToast("未找到可恢复的系统快照")
            }
        }
    }

    fun startTaskAsEvent(taskId: String, customEventId: String? = null) {
        viewModelScope.launch {
            repository.startTaskAsEvent(taskId, customEventId)
            showToast("已启动任务打卡！")
        }
    }

    fun setGlassEffectEnabled(enabled: Boolean) {
        if (enabled) {
            _toastMessage.value = "开启实时壁纸模糊与玻璃材质可能会增加耗电"
        }
        viewModelScope.launch { repository.setSettings { it.copy(glassEffectEnabled = enabled) } }
    }

    fun setWallpaperBlurRadius(radius: Float) {
        if (radius > 10f) {
            _toastMessage.value = "较高的高斯模糊半径可能会增加耗电"
        }
        viewModelScope.launch { repository.setSettings { it.copy(wallpaperBlurRadius = radius.coerceIn(0f, 40f)) } }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch { repository.exportCsv(uri) }
    }

    fun exportRangeCsv(startDate: LocalDate, endDate: LocalDate, uri: Uri) {
        viewModelScope.launch {
            repository.exportRangeCsv(startDate, endDate, uri)
            val label = if (startDate == endDate) "$startDate" else "$startDate 至 $endDate"
            _toastMessage.value = "已成功导出 $label CSV 日志"
        }
    }

    fun exportRangeZip(startDate: LocalDate, endDate: LocalDate, uri: Uri) {
        viewModelScope.launch {
            repository.exportRangeZip(startDate, endDate, uri)
            val label = if (startDate == endDate) "$startDate" else "$startDate 至 $endDate"
            _toastMessage.value = "已成功导出 $label ZIP 日志"
        }
    }

    fun importCsv(uri: Uri, merge: Boolean) {
        viewModelScope.launch { repository.importCsv(uri, merge) }
    }

    fun noteImageFile(recordId: String, fileName: String): java.io.File =
        repository.noteImageFile(recordId, fileName)

    fun draftImageFile(recordId: String, fileName: String): java.io.File =
        repository.draftImageFile(recordId, fileName)

    suspend fun loadNoteView(recordId: String): NoteViewState = repository.loadNoteView(recordId)

    suspend fun loadNoteEditor(recordId: String): NoteEditorState = repository.loadNoteEditor(recordId)

    suspend fun copyNoteImageToDraft(recordId: String, uri: Uri): String? =
        repository.copyImageToDraft(recordId, uri)

    suspend fun saveNoteDraft(recordId: String, text: String, imageNames: List<String>) {
        repository.saveNoteDraft(recordId, text, imageNames)
    }

    suspend fun saveNote(recordId: String, text: String, imageNames: List<String>) {
        repository.saveNote(recordId, text, imageNames)
    }

    fun clearNote(recordId: String) {
        viewModelScope.launch {
            repository.saveNote(recordId, "", emptyList())
            showToast("已清空该条记录的备注")
        }
    }

    suspend fun removeDraftImageFile(recordId: String, fileName: String) {
        repository.removeDraftImageFile(recordId, fileName)
    }

    fun appendVoiceNoteToRunning(text: String) {
        viewModelScope.launch {
            val eventName = repository.appendNoteToLatestRunning(text)
            _toastMessage.value = if (eventName != null) {
                "已追加语音备注到「$eventName」"
            } else {
                "当前没有进行中的事件"
            }
        }
    }

    // ---------- Family Dashboard Sync ----------

    fun setFamilyAutoSyncEnabled(enabled: Boolean) {
        viewModelScope.launch { familySyncManager.setAutoSyncEnabled(enabled) }
    }

    fun setFamilySyncToken(token: String) {
        viewModelScope.launch { familySyncManager.setToken(token) }
    }

    fun syncFamilyDashboardNow(tokenInput: String) {
        viewModelScope.launch {
            when (val outcome = familySyncManager.syncNowManual(tokenInput)) {
                is FamilySyncOutcome.Success -> showToast("家庭看板同步成功")
                is FamilySyncOutcome.Failure -> showToast("同步失败：${outcome.reason}")
                is FamilySyncOutcome.Skipped -> showToast(outcome.reason)
            }
        }
    }
}

class MainViewModelFactory(
    private val application: BigBrotherApp
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(application) as T
    }
}

