package com.bigbrother.mobile.data

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.bigbrother.mobile.BigBrotherApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class IttForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observerJob: Job? = null
    private var reminderScheduled = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        IttNotificationHelper.createNotificationChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = IttNotificationHelper.buildOngoingNotification(this, emptyList())
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    IttNotificationHelper.NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(IttNotificationHelper.NOTIFICATION_ID, notification)
            }
        }

        ensureObservingAppState()
        return START_STICKY
    }

    private fun ensureObservingAppState() {
        if (observerJob?.isActive == true) return
        val app = application as? BigBrotherApp ?: return
        val repository = app.container.repository

        observerJob = serviceScope.launch {
            combine(repository.records, repository.settings) { records, settings ->
                records.filter { it.endTime == null } to settings
            }.collectLatest { (runningRecords, settings) ->
                if (settings.ongoingNotificationEnabled) {
                    IttNotificationHelper.updateOngoingNotification(
                        context = this@IttForegroundService,
                        runningEvents = runningRecords
                    )
                }

                if (runningRecords.isNotEmpty() || !settings.inactivityReminderEnabled) {
                    if (reminderScheduled) {
                        InactivityReminderScheduler.cancel(this@IttForegroundService)
                        reminderScheduled = false
                    }
                } else if (!reminderScheduled) {
                    InactivityReminderScheduler.scheduleStage(this@IttForegroundService, 0)
                    reminderScheduled = true
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        InactivityReminderScheduler.cancel(this)
        reminderScheduled = false
        observerJob?.cancel()
        observerJob = null
        serviceScope.cancel()
    }

    companion object {
        fun startService(context: Context) {
            val intent = Intent(context, IttForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                runCatching { context.startForegroundService(intent) }
            } else {
                runCatching { context.startService(intent) }
            }
        }

        fun stopService(context: Context) {
            InactivityReminderScheduler.cancel(context)
            val intent = Intent(context, IttForegroundService::class.java)
            runCatching { context.stopService(intent) }
        }
    }
}
