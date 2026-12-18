package com.bigbrother.mobile.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

interface FamilyWorkScheduler {
    fun schedulePeriodicSync()
    fun cancelAllSyncWork()
    fun enqueueBackgroundCatchUp()
}

class WorkManagerFamilyWorkScheduler(
    private val context: Context
) : FamilyWorkScheduler {

    override fun schedulePeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<FamilySyncWorker>(
            FamilySyncPolicy.PERIODIC_SYNC_HOURS,
            TimeUnit.HOURS
        )
            .setInitialDelay(FamilySyncPolicy.PERIODIC_SYNC_HOURS, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    override fun cancelAllSyncWork() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
        workManager.cancelUniqueWork(BG_CATCHUP_WORK_NAME)
    }

    override fun enqueueBackgroundCatchUp() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<FamilySyncWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            BG_CATCHUP_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    companion object {
        const val PERIODIC_WORK_NAME = "itt_family_dashboard_periodic_sync"
        const val BG_CATCHUP_WORK_NAME = "itt_family_dashboard_bg_catchup_sync"
    }
}

sealed interface FamilySyncStatusUi {
    data object Idle : FamilySyncStatusUi
    data object Syncing : FamilySyncStatusUi
    data class Success(val timestampMillis: Long, val uploadedBytes: Long) : FamilySyncStatusUi
    data class Error(val message: String) : FamilySyncStatusUi
}

class FamilySyncManager(
    private val store: FamilySyncConfigRepository,
    private val csvExporter: suspend () -> String,
    private val userAgentProvider: () -> String,
    private val scheduler: FamilyWorkScheduler,
    private val uploader: FamilySyncUploader = HttpUrlConnectionFamilySyncUploader(),
    private val clock: () -> Long = System::currentTimeMillis
) {
    constructor(
        context: Context,
        repository: AppRepository,
        store: FamilySyncConfigRepository,
        scheduler: FamilyWorkScheduler = WorkManagerFamilyWorkScheduler(context),
        uploader: FamilySyncUploader = HttpUrlConnectionFamilySyncUploader(),
        clock: () -> Long = System::currentTimeMillis
    ) : this(
        store = store,
        csvExporter = {
            val bundle = withContext(Dispatchers.IO) { repository.exportBundle() }
            withContext(Dispatchers.Default) { CsvCodec.export(bundle) }
        },
        userAgentProvider = {
            val versionName = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull()?.trim().orEmpty().ifBlank { "1.0" }
            "ITT-Android/$versionName"
        },
        scheduler = scheduler,
        uploader = uploader,
        clock = clock
    )

    val configFlow: Flow<FamilySyncConfig> = store.flow

    private val _statusFlow = MutableStateFlow<FamilySyncStatusUi>(FamilySyncStatusUi.Idle)
    val statusFlow: StateFlow<FamilySyncStatusUi> = _statusFlow.asStateFlow()

    private val executor = FamilySyncExecutor(
        configProvider = { store.getConfig() },
        onRecordSuccess = { ts -> store.recordSuccess(ts) },
        csvExporter = csvExporter,
        uploader = uploader,
        userAgentProvider = userAgentProvider,
        clock = clock
    )

    suspend fun reconcileSchedule() {
        val config = store.getConfig()
        if (FamilySyncPolicy.canSendRequest(config)) {
            scheduler.schedulePeriodicSync()
        } else {
            scheduler.cancelAllSyncWork()
        }
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        store.setAutoSyncEnabled(enabled)
        if (!enabled && _statusFlow.value is FamilySyncStatusUi.Error) {
            _statusFlow.value = FamilySyncStatusUi.Idle
        }
        reconcileSchedule()
    }

    suspend fun setToken(rawToken: String) {
        store.setToken(rawToken)
        reconcileSchedule()
    }

    suspend fun syncNowManual(latestTokenInput: String? = null): FamilySyncOutcome {
        if (latestTokenInput != null) {
            setToken(latestTokenInput)
        }
        val config = store.getConfig()
        if (!config.autoSyncEnabled) {
            val msg = "未发送请求：请先开启「启用自动同步」"
            _statusFlow.value = FamilySyncStatusUi.Error(msg)
            return FamilySyncOutcome.Skipped(msg)
        }
        if (config.token.isBlank()) {
            val msg = "未发送请求：请先填写同步令牌"
            _statusFlow.value = FamilySyncStatusUi.Error(msg)
            return FamilySyncOutcome.Skipped(msg)
        }

        _statusFlow.value = FamilySyncStatusUi.Syncing
        val outcome = executor.syncNow()
        _statusFlow.value = when (outcome) {
            is FamilySyncOutcome.Success -> FamilySyncStatusUi.Success(outcome.syncedAtMillis, outcome.uploadedBytes)
            is FamilySyncOutcome.Failure -> FamilySyncStatusUi.Error(outcome.reason)
            is FamilySyncOutcome.Skipped -> FamilySyncStatusUi.Error(outcome.reason)
        }
        return outcome
    }

    suspend fun runScheduledSync(): FamilySyncOutcome = executor.syncNow()

    suspend fun onAppBackgrounded() {
        val config = store.getConfig()
        if (FamilySyncPolicy.shouldTriggerBackgroundCatchUp(config, clock())) {
            scheduler.enqueueBackgroundCatchUp()
        }
    }
}
