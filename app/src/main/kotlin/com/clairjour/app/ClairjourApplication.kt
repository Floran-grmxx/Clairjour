package com.clairjour.app

import android.app.ActivityManager
import android.app.Application
import android.os.Build
import android.os.Process
import android.util.Log
import androidx.glance.appwidget.updateAll
import com.clairjour.app.data.AppContainer
import com.clairjour.app.data.DefaultAppContainer
import com.clairjour.app.notifications.NotificationChannels
import com.clairjour.app.notifications.ReminderScheduler
import com.clairjour.app.shield.ShieldWatchdogWorker
import com.clairjour.app.widget.CounterWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ClairjourApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // The ":shield" process only hosts the accessibility service: no database, no scheduling.
        if (isShieldProcess()) return
        try {
            container = DefaultAppContainer(this)
            NotificationChannels.register(this)
            ShieldWatchdogWorker.schedule(this)
            // Moves the shield settings to their multi-process store right away for the ":shield" process.
            val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            appScope.launch {
                container.settingsRepository.shieldSettingsFlow.first()
            }
            // Daily reminders drift by an hour after a daylight saving change: re-align them.
            appScope.launch {
                try {
                    ReminderScheduler.realignScheduled(this@ClairjourApplication, container.settingsRepository)
                } catch (exception: Exception) {
                    Log.w("Clairjour", "Reminder realignment failed", exception)
                }
            }
            // Redraws the home screen widget as soon as the primary counter changes
            // (app start, new addiction, edit, relapse, backup import) instead of waiting 30 minutes.
            appScope.launch {
                container.addictionRepository.observePrimary()
                    .map { primary -> Triple(primary?.id, primary?.name, primary?.startDate) }
                    .distinctUntilChanged()
                    .collect {
                        try {
                            CounterWidget().updateAll(this@ClairjourApplication)
                        } catch (exception: Exception) {
                            Log.w("Clairjour", "Widget refresh failed", exception)
                        }
                    }
            }
        } catch (t: Throwable) {
            Log.e("Clairjour", "Fatal init error", t)
            throw t
        }
    }

    private fun isShieldProcess(): Boolean {
        val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getProcessName()
        } else {
            getSystemService(ActivityManager::class.java)?.runningAppProcesses
                ?.firstOrNull { it.pid == Process.myPid() }?.processName
        }
        return processName?.endsWith(SHIELD_PROCESS_SUFFIX) == true
    }

    private companion object {
        const val SHIELD_PROCESS_SUFFIX = ":shield"
    }
}
