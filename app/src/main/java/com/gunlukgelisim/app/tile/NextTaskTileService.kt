package com.gunlukgelisim.app.tile

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import com.gunlukgelisim.app.GunlukGelisimApp
import com.gunlukgelisim.app.MainActivity
import com.gunlukgelisim.app.R
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineType
import com.gunlukgelisim.app.notify.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NextTaskTileService : TileService() {

    private var serviceScope: CoroutineScope? = null

    override fun onStartListening() {
        super.onStartListening()
        ensureScope().launch {
            refreshTile()
        }
    }

    override fun onStopListening() {
        super.onStopListening()
        serviceScope?.cancel()
        serviceScope = null
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope?.cancel()
        serviceScope = null
    }

    override fun onClick() {
        super.onClick()
        val app = applicationContext as? GunlukGelisimApp ?: return
        app.container.appScope.launch {
            val snapshot = loadNextTaskSnapshot(app)
            val nextTask = snapshot.nextTask
            if (nextTask == null) {
                withContext(Dispatchers.Main) {
                    applyTileState(snapshot)
                }
                return@launch
            }

            if (nextTask.type == RoutineType.WORK_LOG) {
                val openIntent = Intent(this@NextTaskTileService, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(NotificationHelper.EXTRA_OPEN_WORK_LOG_ITEM_ID, nextTask.id)
                }
                val wrapper = PendingIntentActivityWrapper(
                    this@NextTaskTileService,
                    TILE_WORK_LOG_REQUEST_CODE + nextTask.id,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT,
                    false
                )
                withContext(Dispatchers.Main) {
                    val launchAction = Runnable {
                        runCatching {
                            TileServiceCompat.startActivityAndCollapse(
                                this@NextTaskTileService,
                                wrapper
                            )
                        }
                    }
                    if (isLocked) {
                        unlockAndRun(launchAction)
                    } else {
                        launchAction.run()
                    }
                }
                return@launch
            }

            // Normal görevi tamamla (bildirim ve widget güncellemesi repository üzerinden tetiklenir)
            app.container.repository.toggleCompletion(
                date = snapshot.todayStr,
                itemId = nextTask.id,
                completed = true
            )
            refreshTile()
        }
    }

    private suspend fun refreshTile() {
        val app = applicationContext as? GunlukGelisimApp ?: return
        val snapshot = loadNextTaskSnapshot(app)
        withContext(Dispatchers.Main) {
            applyTileState(snapshot)
        }
    }

    private suspend fun loadNextTaskSnapshot(app: GunlukGelisimApp): TileSnapshot {
        val today = DateUtils.today()
        val todayStr = today.toStorageString()
        val scheduled = app.container.repository.getEnabledRoutines()
            .filter { it.isScheduledOn(today.dayOfWeek) }
            .sortedWith(compareBy<RoutineItem> { it.hour }.thenBy { it.minute }.thenBy { it.id })

        val logs = app.container.repository.getLogsByDate(todayStr)
        val completedIds = logs.filter { it.completed }.map { it.itemId }.toSet()
        val completedCount = scheduled.count { it.id in completedIds }
        val nextTask = DateUtils.findNextPendingRoutine(
            scheduledRoutines = scheduled,
            completedIds = completedIds
        )

        return TileSnapshot(
            todayStr = todayStr,
            nextTask = nextTask,
            completedCount = completedCount,
            totalCount = scheduled.size
        )
    }

    private fun applyTileState(snapshot: TileSnapshot) {
        runCatching {
            val tile = qsTile ?: return
            val nextTask = snapshot.nextTask
            if (nextTask != null) {
                tile.label = nextTask.title
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = nextTask.formattedTime()
                }
                val iconBitmap = NotificationHelper.createMonochromeIconBitmap(this, nextTask.displayIcon())
                tile.icon = if (iconBitmap != null) {
                    Icon.createWithBitmap(iconBitmap)
                } else {
                    Icon.createWithResource(this, R.drawable.ic_notification)
                }
                tile.state = Tile.STATE_ACTIVE
            } else {
                tile.label = "Bugün tamam"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = if (snapshot.totalCount > 0) {
                        "${snapshot.completedCount}/${snapshot.totalCount}"
                    } else {
                        "Planlı görev yok"
                    }
                }
                tile.icon = Icon.createWithResource(this, R.drawable.ic_notification)
                tile.state = Tile.STATE_INACTIVE
            }
            tile.updateTile()
        }
    }

    private fun ensureScope(): CoroutineScope {
        val existing = serviceScope
        if (existing != null) return existing
        return CoroutineScope(SupervisorJob() + Dispatchers.IO).also { serviceScope = it }
    }

    private data class TileSnapshot(
        val todayStr: String,
        val nextTask: RoutineItem?,
        val completedCount: Int,
        val totalCount: Int
    )

    companion object {
        private const val TILE_WORK_LOG_REQUEST_CODE = 750_000

        fun requestUpdate(context: Context) {
            runCatching {
                val appContext = context.applicationContext
                requestListeningState(
                    appContext,
                    ComponentName(appContext, NextTaskTileService::class.java)
                )
            }
        }
    }
}
