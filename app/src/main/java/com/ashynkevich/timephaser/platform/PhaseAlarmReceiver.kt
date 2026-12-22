package com.ashynkevich.timephaser.platform

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock

/** Fires at a phase boundary, alerts the user, and schedules the next boundary. */
class PhaseAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PhaseAlarmScheduler.ACTION_PHASE_ALARM) return

        val store = PhaseAlarmStore(context)
        val pending = store.load()
        if (pending.isEmpty()) return

        val now = SystemClock.elapsedRealtime()
        val due = pending.filter { it.atElapsedMs <= now }
        if (due.isEmpty()) {
            // Fired slightly early: keep everything and re-arm for the first boundary.
            PhaseAlarmScheduler.setAlarmForBoundary(
                context,
                context.getSystemService(AlarmManager::class.java),
                pending.first().atElapsedMs,
            )
            return
        }

        val remaining = pending.filter { it.atElapsedMs > now }
        store.save(remaining)
        PhaseNotifier(context).alert(due.last().nextPhaseName)

        val next = remaining.firstOrNull()
        if (next != null) {
            PhaseAlarmScheduler.setAlarmForBoundary(
                context,
                context.getSystemService(AlarmManager::class.java),
                next.atElapsedMs,
            )
        }
    }
}
