package com.bigbrother.mobile.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface FamilySyncOutcome {
    data class Success(val syncedAtMillis: Long, val uploadedBytes: Long) : FamilySyncOutcome
    data class Failure(val reason: String) : FamilySyncOutcome
    data class Skipped(val reason: String) : FamilySyncOutcome
}

/**
 * 串行化家庭看板全量同步流程，并在导出与网络请求前强制校验开关和令牌。
 */
class FamilySyncExecutor(
    private val configProvider: suspend () -> FamilySyncConfig,
    private val onRecordSuccess: suspend (Long) -> Unit,
    private val csvExporter: suspend () -> String,
    private val uploader: FamilySyncUploader,
    private val userAgentProvider: () -> String,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private val syncMutex = Mutex()

    suspend fun syncNow(): FamilySyncOutcome = syncMutex.withLock {
        val initialConfig = configProvider()
        skipReason(initialConfig)?.let { return@withLock FamilySyncOutcome.Skipped(it) }

        val csvText = csvExporter()
        val latestConfig = configProvider()
        skipReason(latestConfig)?.let { return@withLock FamilySyncOutcome.Skipped(it) }

        when (val result = uploader.uploadCsv(csvText, latestConfig.token, userAgentProvider())) {
            is FamilySyncHttpResult.Success -> {
                val now = clock()
                onRecordSuccess(now)
                FamilySyncOutcome.Success(syncedAtMillis = now, uploadedBytes = result.uploadedBytes)
            }
            is FamilySyncHttpResult.Failure -> {
                FamilySyncOutcome.Failure(result.reason)
            }
        }
    }

    suspend fun syncIfBackgroundCatchUpDue(): FamilySyncOutcome {
        val config = configProvider()
        if (!FamilySyncPolicy.shouldTriggerBackgroundCatchUp(config, clock())) {
            return FamilySyncOutcome.Skipped("未到后台补传条件")
        }
        return syncNow()
    }

    private fun skipReason(config: FamilySyncConfig): String? = when {
        !config.autoSyncEnabled -> "请先开启「启用自动同步」"
        config.token.isBlank() -> "请先填写同步令牌"
        else -> null
    }
}
