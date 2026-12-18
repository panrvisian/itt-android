package com.bigbrother.mobile.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bigbrother.mobile.BigBrotherApp
import kotlinx.coroutines.CancellationException

/**
 * 家庭看板后台全量同步 Worker。
 * 失败时静默返回 [Result.success]，等待下一个周期（6 小时或后台补传）再重试，不触发通知骚扰或高频退避重试。
 */
class FamilySyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? BigBrotherApp ?: return Result.success()
        try {
            app.container.familySyncManager.runScheduledSync()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 静默等待下个周期
        }
        return Result.success()
    }
}
