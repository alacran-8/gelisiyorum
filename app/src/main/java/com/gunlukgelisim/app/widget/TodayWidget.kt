package com.gunlukgelisim.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.gunlukgelisim.app.GunlukGelisimApp
import com.gunlukgelisim.app.MainActivity
import com.gunlukgelisim.app.data.AccentColor
import com.gunlukgelisim.app.data.AppTheme
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineType
import com.gunlukgelisim.app.notify.NotificationHelper
import com.gunlukgelisim.app.tile.NextTaskTileService
import com.gunlukgelisim.app.ui.theme.buildGrafitColorScheme
import com.gunlukgelisim.app.ui.theme.buildLightColorScheme
import com.gunlukgelisim.app.ui.theme.buildSiyahColorScheme

internal val WidgetTaskIdKey = ActionParameters.Key<Int>("widget_task_id")
internal val WidgetDateKey = ActionParameters.Key<String>("widget_date")

internal fun widgetColorsFor(appTheme: AppTheme, accentColor: AccentColor) = when (appTheme) {
    AppTheme.ACIK -> {
        val light = buildLightColorScheme(accentColor)
        ColorProviders(light = light, dark = light)
    }

    AppTheme.GRAFIT -> {
        val grafit = buildGrafitColorScheme(accentColor)
        ColorProviders(light = grafit, dark = grafit)
    }

    AppTheme.SIYAH -> {
        val siyah = buildSiyahColorScheme(accentColor)
        ColorProviders(light = siyah, dark = siyah)
    }

    AppTheme.SISTEM -> ColorProviders(
        light = buildLightColorScheme(accentColor),
        dark = buildGrafitColorScheme(accentColor)
    )
}

internal fun widgetCategoryDotColor(
    appTheme: AppTheme,
    lightColor: Color,
    darkColor: Color
) = when (appTheme) {
    AppTheme.ACIK -> ColorProvider(day = lightColor, night = lightColor)
    AppTheme.GRAFIT, AppTheme.SIYAH -> ColorProvider(day = darkColor, night = darkColor)
    AppTheme.SISTEM -> ColorProvider(day = lightColor, night = darkColor)
}

internal fun buildWorkLogIntent(context: Context, itemId: Int): Intent =
    Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
            Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(NotificationHelper.EXTRA_OPEN_WORK_LOG_ITEM_ID, itemId)
    }

internal data class TodayWidgetState(
    val dateStr: String,
    val completedCount: Int,
    val totalCount: Int,
    val nextTaskId: Int?,
    val nextTaskTime: String?,
    val nextTaskTitle: String?,
    val nextTaskIsWorkLog: Boolean,
    val nextTaskLightColor: Color? = null,
    val nextTaskDarkColor: Color? = null
) {
    val progress: Float
        get() = if (totalCount > 0) (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f

    val allDone: Boolean
        get() = totalCount > 0 && completedCount >= totalCount
}

class TodayWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? GunlukGelisimApp
        val settings = runCatching { app?.container?.settingsStore?.getSnapshot() }.getOrNull()
        val appTheme = settings?.appTheme ?: AppTheme.GRAFIT
        val colors = widgetColorsFor(
            appTheme = appTheme,
            accentColor = settings?.accentColor ?: AccentColor.NANE
        )
        val state = loadTodayState(context)

        provideContent {
            GlanceTheme(colors = colors) {
                TodayWidgetContent(state = state, appTheme = appTheme)
            }
        }
    }

    private suspend fun loadTodayState(context: Context): TodayWidgetState {
        val today = DateUtils.today()
        val todayStr = today.toStorageString()
        val app = context.applicationContext as? GunlukGelisimApp
            ?: return TodayWidgetState(todayStr, 0, 0, null, null, null, false)

        val scheduled = app.container.repository.getEnabledRoutines()
            .filter { it.isScheduledOn(today.dayOfWeek) }
            .sortedWith(compareBy<RoutineItem> { it.hour }.thenBy { it.minute }.thenBy { it.id })

        val logs = app.container.repository.getLogsByDate(todayStr)
        val doneIds = logs.filter { it.completed }.map { it.itemId }.toSet()

        val completedCount = scheduled.count { it.id in doneIds }
        val nextTask = DateUtils.findNextPendingRoutine(
            scheduledRoutines = scheduled,
            completedIds = doneIds
        )

        return TodayWidgetState(
            dateStr = todayStr,
            completedCount = completedCount,
            totalCount = scheduled.size,
            nextTaskId = nextTask?.id,
            nextTaskTime = nextTask?.formattedTime(),
            nextTaskTitle = nextTask?.title,
            nextTaskIsWorkLog = nextTask?.type == RoutineType.WORK_LOG,
            nextTaskLightColor = nextTask?.displayColor(isDark = false),
            nextTaskDarkColor = nextTask?.displayColor(isDark = true)
        )
    }
}

@Composable
private fun TodayWidgetContent(
    state: TodayWidgetState,
    appTheme: AppTheme
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val isWide = size.width >= 210.dp

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.surface)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Gelişiyorum",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = if (isWide) 15.sp else 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = "${state.completedCount}/${state.totalCount}",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = if (isWide) 15.sp else 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        LinearProgressIndicator(
            progress = state.progress,
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(8.dp)
                .cornerRadius(4.dp),
            color = GlanceTheme.colors.primary,
            backgroundColor = GlanceTheme.colors.surfaceVariant
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        when {
            state.totalCount == 0 -> {
                Text(
                    text = "Bugün planlı görev yok",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 2
                )
            }

            state.allDone -> {
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(GlanceTheme.colors.primaryContainer)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Bugün tamam",
                        style = TextStyle(
                            color = GlanceTheme.colors.onPrimaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    if (isWide) {
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = "Tüm günlük görevlerin bitti",
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimaryContainer,
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            else -> {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(GlanceTheme.colors.surfaceVariant)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.nextTaskLightColor != null && state.nextTaskDarkColor != null) {
                                Box(
                                    modifier = GlanceModifier
                                        .size(8.dp)
                                        .background(
                                            widgetCategoryDotColor(
                                                appTheme = appTheme,
                                                lightColor = state.nextTaskLightColor,
                                                darkColor = state.nextTaskDarkColor
                                            )
                                        )
                                        .cornerRadius(4.dp)
                                ) {}
                                Spacer(modifier = GlanceModifier.width(6.dp))
                            }
                            Text(
                                text = if (state.nextTaskTime != null) {
                                    "Sıradaki · ${state.nextTaskTime}"
                                } else {
                                    "Sıradaki"
                                },
                                style = TextStyle(
                                    color = GlanceTheme.colors.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = state.nextTaskTitle.orEmpty(),
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = if (isWide) 14.sp else 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 2
                        )
                    }

                    val nextId = state.nextTaskId
                    if (nextId != null) {
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        val completeAction = if (state.nextTaskIsWorkLog) {
                            actionStartActivity(buildWorkLogIntent(context, nextId))
                        } else {
                            actionRunCallback<CompleteNextTaskAction>(
                                actionParametersOf(
                                    WidgetTaskIdKey to nextId,
                                    WidgetDateKey to state.dateStr
                                )
                            )
                        }
                        Box(
                            modifier = GlanceModifier
                                .background(GlanceTheme.colors.primary)
                                .cornerRadius(10.dp)
                                .clickable(completeAction)
                                .padding(horizontal = if (isWide) 10.dp else 8.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (state.nextTaskIsWorkLog) "Saat gir" else "Tamamla",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

class CompleteNextTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[WidgetTaskIdKey] ?: return
        val widgetDate = parameters[WidgetDateKey]
        val todayStr = DateUtils.todayString()
        if (widgetDate != todayStr) {
            WidgetUpdater.update(context)
            return
        }
        val app = context.applicationContext as? GunlukGelisimApp ?: return
        val item = app.container.repository.getRoutineById(taskId) ?: return
        if (item.type == RoutineType.WORK_LOG) return
        app.container.repository.toggleCompletion(
            date = todayStr,
            itemId = taskId,
            completed = true
        )
    }
}

class TodayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()
}

object WidgetUpdater {
    suspend fun update(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            TodayWidget().updateAll(appContext)
        }
        runCatching {
            DayListWidget().updateAll(appContext)
        }
        NextTaskTileService.requestUpdate(appContext)
    }
}
