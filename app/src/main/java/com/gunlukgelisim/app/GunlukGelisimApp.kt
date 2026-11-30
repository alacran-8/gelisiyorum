package com.gunlukgelisim.app

import android.app.Application
import android.content.Context
import com.gunlukgelisim.app.data.AppDatabase
import com.gunlukgelisim.app.data.RoutineRepository
import com.gunlukgelisim.app.data.SettingsStore
import com.gunlukgelisim.app.notify.AlarmScheduler
import com.gunlukgelisim.app.notify.NotificationHelper
import com.gunlukgelisim.app.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GunlukGelisimApp : Application() {

    @Volatile
    var introConsumed: Boolean = false

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)

        container.appScope.launch {
            container.repository.ensureSeededAndScheduled()
        }
    }

    class AppContainer(context: Context) {
        private val appContext = context.applicationContext

        val database: AppDatabase = AppDatabase.create(appContext)
        val settingsStore: SettingsStore = SettingsStore(appContext)
        val alarmScheduler: AlarmScheduler = AlarmScheduler(appContext)
        val repository: RoutineRepository = RoutineRepository(
            routineDao = database.routineDao(),
            dailyLogDao = database.dailyLogDao(),
            dailyMoodDao = database.dailyMoodDao(),
            futureNoteDao = database.futureNoteDao(),
            settingsStore = settingsStore,
            alarmScheduler = alarmScheduler,
            cancelNotification = { itemId ->
                NotificationHelper.cancelNotification(appContext, itemId)
            },
            onBadgeEarned = { badge ->
                NotificationHelper.showBadgeEarnedNotification(appContext, badge)
            },
            onDataChanged = {
                WidgetUpdater.update(appContext)
            }
        )
        val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
