package com.gunlukgelisim.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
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
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.gunlukgelisim.app.GunlukGelisimApp
import com.gunlukgelisim.app.MainActivity
import com.gunlukgelisim.app.R
import com.gunlukgelisim.app.data.AccentColor
import com.gunlukgelisim.app.data.AppTheme
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineType

private val WidgetTargetCompletedKey = ActionParameters.Key<Boolean>("widget_target_completed")

internal data class DayListWidgetTask(
    val id: Int,
    val title: String,
    val timeLabel: String,
    val lightColor: Color,
    val darkColor: Color,
    val completed: Boolean,
    val isWorkLog: Boolean,
    val workHours: Float?
)

internal data class DayListWidgetState(
    val dateStr: String,
    val dateLabel: String,
    val completedCount: Int,
    val totalCount: Int,
    val tasks: List<DayListWidgetTask>
) {
    val progress: Float
        get() = if (totalCount > 0) (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) else 0f
}

class DayListWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? GunlukGelisimApp
        val settings = runCatching { app?.container?.settingsStore?.getSnapshot() }.getOrNull()
        val appTheme = settings?.appTheme ?: AppTheme.GRAFIT
        val colors = widgetColorsFor(
            appTheme = appTheme,
            accentColor = settings?.accentColor ?: AccentColor.NANE
        )
        val state = loadState(context)

        provideContent {
            GlanceTheme(colors = colors) {
                DayListWidgetContent(state = state, appTheme = appTheme)
            }
        }
    }

    private suspend fun loadState(context: Context): DayListWidgetState {
        val today = DateUtils.today()
        val todayStr = today.toStorageString()
        val dateLabel = DateUtils.formatTurkishShortDate(today)
        val app = context.applicationContext as? GunlukGelisimApp
            ?: return DayListWidgetState(todayStr, dateLabel, 0, 0, emptyList())

        val scheduled = app.container.repository.getEnabledRoutines()
            .filter { it.isScheduledOn(today.dayOfWeek) }
            .sortedWith(compareBy<RoutineItem> { it.hour }.thenBy { it.minute }.thenBy { it.id })

        val logsByItem = app.container.repository.getLogsByDate(todayStr).associateBy { it.itemId }

        val items = scheduled.map { item ->
            val log = logsByItem[item.id]
            DayListWidgetTask(
                id = item.id,
                title = item.title,
                timeLabel = item.formattedTime(),
                lightColor = item.displayColor(isDark = false),
                darkColor = item.displayColor(isDark = true),
                completed = log?.completed == true,
                isWorkLog = item.type == RoutineType.WORK_LOG,
                workHours = log?.workHours
            )
        }
        val completedCount = items.count { it.completed }

        return DayListWidgetState(
            dateStr = todayStr,
            dateLabel = dateLabel,
            completedCount = completedCount,
            totalCount = items.size,
            tasks = items
        )
    }
}

@Composable
private fun DayListWidgetContent(
    state: DayListWidgetState,
    appTheme: AppTheme
) {
    val context = LocalContext.current

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.surface)
            .cornerRadius(20.dp)
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.Start
    ) {
        // Başlık: Tarih ve ilerleme
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = state.dateLabel,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
            Text(
                text = "${state.completedCount}/${state.totalCount}",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 14.sp,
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
                .height(6.dp)
                .cornerRadius(3.dp),
            color = GlanceTheme.colors.primary,
            backgroundColor = GlanceTheme.colors.surfaceVariant
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        if (state.tasks.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Bugün planlı görev yok",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = GlanceModifier.fillMaxSize()
            ) {
                items(
                    items = state.tasks,
                    itemId = { it.id.toLong() }
                ) { task ->
                    val rowAction = if (task.isWorkLog) {
                        actionStartActivity(buildWorkLogIntent(context, task.id))
                    } else {
                        actionRunCallback<ToggleDayListTaskAction>(
                            actionParametersOf(
                                WidgetTaskIdKey to task.id,
                                WidgetTargetCompletedKey to !task.completed,
                                WidgetDateKey to state.dateStr
                            )
                        )
                    }
                    val dotColor = widgetCategoryDotColor(
                        appTheme = appTheme,
                        lightColor = task.lightColor,
                        darkColor = task.darkColor
                    )

                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(
                                    if (task.completed) {
                                        GlanceTheme.colors.surface
                                    } else {
                                        GlanceTheme.colors.surfaceVariant
                                    }
                                )
                                .cornerRadius(12.dp)
                                .clickable(rowAction)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Kategori renk noktası
                            Box(
                                modifier = GlanceModifier
                                    .size(8.dp)
                                    .background(dotColor)
                                    .cornerRadius(4.dp)
                            ) {}

                            Spacer(modifier = GlanceModifier.width(8.dp))

                            // Saat
                            Text(
                                text = task.timeLabel,
                                style = TextStyle(
                                    color = if (task.completed) {
                                        GlanceTheme.colors.onSurfaceVariant
                                    } else {
                                        GlanceTheme.colors.primary
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )

                            Spacer(modifier = GlanceModifier.width(8.dp))

                            // Başlık
                            val titleText = if (task.isWorkLog && task.workHours != null && task.workHours > 0f) {
                                "${task.title} (${DateUtils.formatHoursTr(task.workHours)} sa)"
                            } else {
                                task.title
                            }
                            Text(
                                text = titleText,
                                style = TextStyle(
                                    color = if (task.completed) {
                                        GlanceTheme.colors.onSurfaceVariant
                                    } else {
                                        GlanceTheme.colors.onSurface
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = if (task.completed) FontWeight.Normal else FontWeight.Medium,
                                    textDecoration = if (task.completed) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    }
                                ),
                                maxLines = 1,
                                modifier = GlanceModifier.defaultWeight()
                            )

                            Spacer(modifier = GlanceModifier.width(8.dp))

                            // İşaret kutusu
                            Box(
                                modifier = GlanceModifier
                                    .size(22.dp)
                                    .background(
                                        if (task.completed) {
                                            GlanceTheme.colors.primary
                                        } else {
                                            GlanceTheme.colors.surface
                                        }
                                    )
                                    .cornerRadius(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (task.completed) {
                                    Image(
                                        provider = ImageProvider(R.drawable.ic_widget_check),
                                        contentDescription = "Tamamlandı",
                                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimary),
                                        modifier = GlanceModifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class ToggleDayListTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[WidgetTaskIdKey] ?: return
        val targetCompleted = parameters[WidgetTargetCompletedKey] ?: true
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
            completed = targetCompleted
        )
    }
}

class DayListWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DayListWidget()
}
