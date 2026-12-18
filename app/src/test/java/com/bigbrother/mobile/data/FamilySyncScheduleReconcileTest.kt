package com.bigbrother.mobile.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilySyncScheduleReconcileTest {

    private class FakeFamilySyncConfigRepository(
        initial: FamilySyncConfig = FamilySyncConfig()
    ) : FamilySyncConfigRepository {
        private val state = MutableStateFlow(initial)
        override val flow: Flow<FamilySyncConfig> = state
        override suspend fun getConfig(): FamilySyncConfig = state.value
        override suspend fun setAutoSyncEnabled(enabled: Boolean) {
            state.value = state.value.copy(autoSyncEnabled = enabled)
        }
        override suspend fun setToken(token: String) {
            state.value = state.value.copy(token = token.trim())
        }
        override suspend fun recordSuccess(timestampMillis: Long) {
            state.value = state.value.copy(lastSuccessAtMillis = timestampMillis)
        }
    }

    private class FakeFamilyWorkScheduler : FamilyWorkScheduler {
        var periodicScheduled = false
        var scheduleCalls = 0
        var cancelCalls = 0
        var backgroundCatchUpCalls = 0

        override fun schedulePeriodicSync() {
            periodicScheduled = true
            scheduleCalls++
        }

        override fun cancelAllSyncWork() {
            periodicScheduled = false
            cancelCalls++
        }

        override fun enqueueBackgroundCatchUp() {
            backgroundCatchUpCalls++
        }
    }

    @Test
    fun disablingSwitchOrClearingToken_cancelsPeriodicWork() = runBlocking {
        val repo = FakeFamilySyncConfigRepository()
        val scheduler = FakeFamilyWorkScheduler()
        var uploadCalls = 0
        val manager = FamilySyncManager(
            store = repo,
            csvExporter = { "#BIGBROTHER_EXPORT_V1\n" },
            userAgentProvider = { "ITT-Android/2.25" },
            scheduler = scheduler,
            uploader = object : FamilySyncUploader {
                override suspend fun uploadCsv(csvText: String, token: String, userAgent: String): FamilySyncHttpResult {
                    uploadCalls++
                    return FamilySyncHttpResult.Success(csvText.length.toLong())
                }
            },
            clock = { 10_000_000L }
        )

        manager.setToken("test-token")
        assertFalse(scheduler.periodicScheduled)
        assertEquals(0, scheduler.scheduleCalls)

        manager.setAutoSyncEnabled(true)
        assertTrue(scheduler.periodicScheduled)
        assertEquals(1, scheduler.scheduleCalls)

        manager.setAutoSyncEnabled(false)
        assertFalse(scheduler.periodicScheduled)
        assertTrue(scheduler.cancelCalls >= 1)

        manager.setAutoSyncEnabled(true)
        assertTrue(scheduler.periodicScheduled)

        manager.setToken("   ")
        assertFalse(scheduler.periodicScheduled)
        assertEquals(0, uploadCalls)
    }

    @Test
    fun backgroundedMoreThanOneHour_enqueuesCatchUpOnlyWhenEligible() = runBlocking {
        val repo = FakeFamilySyncConfigRepository(
            FamilySyncConfig(autoSyncEnabled = true, token = "tok", lastSuccessAtMillis = 1_000_000L)
        )
        val scheduler = FakeFamilyWorkScheduler()
        var now = 1_000_000L + 3_599_000L
        val manager = FamilySyncManager(
            store = repo,
            csvExporter = { "#BIGBROTHER_EXPORT_V1\n" },
            userAgentProvider = { "ITT-Android/2.25" },
            scheduler = scheduler,
            clock = { now }
        )

        manager.onAppBackgrounded()
        assertEquals(0, scheduler.backgroundCatchUpCalls)

        now = 1_000_000L + 3_600_000L
        manager.onAppBackgrounded()
        assertEquals(1, scheduler.backgroundCatchUpCalls)

        manager.setAutoSyncEnabled(false)
        manager.onAppBackgrounded()
        assertEquals(1, scheduler.backgroundCatchUpCalls)
    }
}
