package com.bigbrother.mobile.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import com.bigbrother.mobile.BigBrotherApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object InactivityReminderScheduler {
    const val ACTION_INACTIVITY_REMINDER = "com.bigbrother.mobile.ACTION_INACTIVITY_REMINDER"
    const val EXTRA_STAGE = "extra_stage"
    private const val REQUEST_CODE = 10020

    private fun delayForStage(stage: Int): Long = when (stage) {
        0 -> 3L * 60_000L
        1 -> 7L * 60_000L
        2 -> 20L * 60_000L
        else -> 60L * 60_000L
    }

    fun messageForStage(stage: Int): Pair<String, String> = when (stage) {
        0 -> "已经空闲 3 分钟啦" to "记得及时记录事件哦，点击返回首页打卡"
        1 -> "已经空闲 10 分钟啦" to "刚才忙了什么呢？点击返回首页打卡"
        2 -> "已经空闲 30 分钟啦" to "点击返回首页开启打卡或补录"
        else -> "已经空闲 1 小时啦" to "点击返回首页开启打卡或补录"
    }

    private fun buildPendingIntent(context: Context, stage: Int): PendingIntent {
        val intent = Intent(context, InactivityReminderReceiver::class.java).apply {
            action = ACTION_INACTIVITY_REMINDER
            putExtra(EXTRA_STAGE, stage)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleStage(context: Context, stage: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAt = SystemClock.elapsedRealtime() + delayForStage(stage)
        val pendingIntent = buildPendingIntent(context, stage)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
            }
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(context, 0)
        runCatching {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}

class InactivityReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != InactivityReminderScheduler.ACTION_INACTIVITY_REMINDER) return
        val stage = intent.getIntExtra(InactivityReminderScheduler.EXTRA_STAGE, 0)
        val app = context.applicationContext as? BigBrotherApp ?: return
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val container = app.container
                val settings = container.repository.settings.first()
                if (!settings.inactivityReminderEnabled) return@launch
                val running = container.database.records().getRunningOnce()
                if (running.isNotEmpty()) return@launch

                val (title, text) = InactivityReminderScheduler.messageForStage(stage)
                IttNotificationHelper.sendInactivityReminder(
                    context = context.applicationContext,
                    title = title,
                    text = text
                )
                InactivityReminderScheduler.scheduleStage(context.applicationContext, stage + 1)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
