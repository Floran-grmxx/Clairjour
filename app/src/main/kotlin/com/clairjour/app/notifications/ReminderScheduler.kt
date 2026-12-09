package com.clairjour.app.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.clairjour.app.data.prefs.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {

    private const val WORK_PLEDGE = "clairjour_pledge_reminder"
    private const val WORK_JOURNAL = "clairjour_journal_reminder"

    fun schedulePledge(context: Context, hour: Int, minute: Int) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_PLEDGE,
            // Not UPDATE: once a periodic work has run, WorkManager keeps its last run time and
            // ignores a new initial delay, so a changed reminder time would never apply.
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            PeriodicWorkRequestBuilder<PledgeReminderWorker>(Duration.ofDays(1))
                .setInitialDelay(delayUntil(hour, minute))
                .build()
        )
    }

    fun scheduleJournal(context: Context, hour: Int, minute: Int) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_JOURNAL,
            // Not UPDATE: once a periodic work has run, WorkManager keeps its last run time and
            // ignores a new initial delay, so a changed reminder time would never apply.
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            PeriodicWorkRequestBuilder<JournalReminderWorker>(Duration.ofDays(1))
                .setInitialDelay(delayUntil(hour, minute))
                .build()
        )
    }

    fun schedule(context: Context, pledgeHour: Int, pledgeMinute: Int, journalHour: Int, journalMinute: Int) {
        schedulePledge(context, pledgeHour, pledgeMinute)
        scheduleJournal(context, journalHour, journalMinute)
    }

    /**
     * Re-aligns the reminders that are currently scheduled on their wall-clock time. A daily
     * periodic work repeats every 24 h of real time, so it drifts by one hour after a daylight
     * saving change; called at app start. Reminders that are off stay off.
     */
    suspend fun realignScheduled(context: Context, settings: SettingsRepository) {
        val workManager = WorkManager.getInstance(context)
        if (workManager.isScheduled(WORK_PLEDGE)) {
            val (hour, minute) = settings.notifPledgeTimeFlow.first()
            schedulePledge(context, hour, minute)
        }
        if (workManager.isScheduled(WORK_JOURNAL)) {
            val (hour, minute) = settings.notifJournalTimeFlow.first()
            scheduleJournal(context, hour, minute)
        }
    }

    private suspend fun WorkManager.isScheduled(uniqueName: String): Boolean =
        getWorkInfosForUniqueWorkFlow(uniqueName).first().any { !it.state.isFinished }

    fun cancelPledge(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_PLEDGE)
    }

    fun cancelJournal(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_JOURNAL)
    }

    private fun delayUntil(hour: Int, minute: Int): Duration {
        val zone = ZoneId.systemDefault()
        val now = LocalDateTime.now(zone)
        var target = LocalDateTime.of(now.toLocalDate(), LocalTime.of(hour, minute))
        if (!target.isAfter(now)) target = target.plusDays(1)
        return Duration.between(now, target)
    }
}
