package com.ashynkevich.timephaser.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import com.ashynkevich.timephaser.domain.model.TimerProfile
import com.ashynkevich.timephaser.domain.timer.phaseBoundariesAfter
import com.ashynkevich.timephaser.ui.session.SessionAlarmScheduler

/**
 * Schedules exact, Doze-friendly alarms on the monotonic clock for every phase boundary.
 * Each time a boundary fires, [PhaseAlarmReceiver] alerts the user and arms the next one.
 */
class PhaseAlarmScheduler(context: Context) : SessionAlarmScheduler {

    private val appContext = context.applicationContext
    private val store = PhaseAlarmStore(appContext)
    private val alarmManager = appContext.getSystemService(AlarmManager::class.java)

    override fun schedule(profile: TimerProfile, elapsedMs: Long) {
        // Domain boundaries are relative to the session start; AlarmManager needs absolute
        // elapsedRealtime timestamps, so shift them by "now - elapsed".
        val now = SystemClock.elapsedRealtime()
        val boundaries = phaseBoundariesAfter(profile, elapsedMs).map { boundary ->
            boundary.copy(atElapsedMs = now + (boundary.atElapsedMs - elapsedMs))
        }
        store.save(boundaries)
        val first = boundaries.firstOrNull()
        if (first != null) {
            setAlarmForBoundary(appContext, alarmManager, first.atElapsedMs)
        } else {
            alarmManager?.cancel(alarmIntent(appContext))
        }
    }

    override fun cancel() {
        store.clear()
        alarmManager?.cancel(alarmIntent(appContext))
    }

    companion object {
        const val ACTION_PHASE_ALARM = "com.ashynkevich.timephaser.action.PHASE_ALARM"
        private const val REQUEST_CODE = 7001

        fun alarmIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
            context.applicationContext,
            REQUEST_CODE,
            Intent(context.applicationContext, PhaseAlarmReceiver::class.java)
                .setAction(ACTION_PHASE_ALARM),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        fun setAlarmForBoundary(context: Context, alarmManager: AlarmManager?, atElapsedMs: Long) {
            val manager = alarmManager ?: return
            val pendingIntent = alarmIntent(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !manager.canScheduleExactAlarms()) {
                manager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    atElapsedMs,
                    pendingIntent,
                )
            } else {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    atElapsedMs,
                    pendingIntent,
                )
            }
        }
    }
}
