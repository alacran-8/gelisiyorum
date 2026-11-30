package com.gunlukgelisim.app.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.ui.components.AnimatedStreakFlame
import com.gunlukgelisim.app.ui.components.AnimatedStreakNumber
import com.gunlukgelisim.app.ui.components.animateListItem
import com.gunlukgelisim.app.ui.components.listEntranceItem
import com.gunlukgelisim.app.ui.components.rememberListEntrance
import com.gunlukgelisim.app.ui.components.rememberReduceMotion
import java.time.LocalDate
import kotlin.math.max

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onEditDateInToday: (LocalDate) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    StatsContent(
        state = uiState,
        onPreviousMonth = viewModel::previousMonth,
        onNextMonth = viewModel::nextMonth,
        onEditDateInToday = onEditDateInToday,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StatsContent(
    state: StatsUiState,
    modifier: Modifier = Modifier,
    onPreviousMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
    onEditDateInToday: (LocalDate) -> Unit = {}
) {
    var selectedHeatmapDay by remember { mutableStateOf<HeatmapDayItem?>(null) }
    val reduceMotion = rememberReduceMotion()
    val entrance = rememberListEntrance(reduceMotion)

    if (state.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        var entranceIdx = 0

        item(key = "stats_header") {
            val idx = entranceIdx++
            Column(
                modifier = Modifier
                    .animateListItem(this, reduceMotion)
                    .listEntranceItem(entrance, idx),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "İstatistikler",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Haftalık rapor, aylık ısı haritası ve gelişim trendin",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // En üstte "Bu hafta" özet kartı
        state.weeklySummary?.let { summary ->
            if (state.hasAnyRoutines) {
                item(key = "weekly_summary") {
                    val idx = entranceIdx++
                    WeeklySummaryCard(
                        summary = summary,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, idx)
                    )
                }
            }
        }

        // Seri kartları (Ek B: surfaceContainerHigh zemin + vurgu/tertiary renkte ikon ve sayı)
        item(key = "streak_row") {
            val idx = entranceIdx++
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateListItem(this, reduceMotion)
                    .listEntranceItem(entrance, idx),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CurrentStreakMetricCard(
                    streak = state.currentStreak,
                    accentColor = MaterialTheme.colorScheme.primary,
                    reduceMotion = reduceMotion,
                    modifier = Modifier.weight(1f)
                )
                StreakMetricCard(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "En uzun seri",
                    value = "${state.longestStreak} gün",
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (!state.hasAnyRoutines) {
            item(key = "stats_empty") {
                val idx = entranceIdx++
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Text(
                        text = "İstatistiklerin oluşması için Rutin sekmesinden en az bir etkin görev ekle.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
            return@LazyColumn
        }

        // Aylık ısı haritası
        state.heatmap?.let { heatmap ->
            item(key = "monthly_heatmap") {
                val idx = entranceIdx++
                MonthlyHeatmapCard(
                    heatmap = heatmap,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onDayClick = { day -> selectedHeatmapDay = day },
                    modifier = Modifier
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx)
                )
            }
        }

        // Son 14 gün ruh hali + tamamlanma oranı grafiği
        if (state.moodCompletion14Days.isNotEmpty()) {
            item(key = "mood_completion_chart") {
                val idx = entranceIdx++
                MoodCompletionChartCard(
                    points = state.moodCompletion14Days,
                    modifier = Modifier
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx)
                )
            }
        }

        item(key = "completion_chart") {
            val idx = entranceIdx++
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateListItem(this, reduceMotion)
                    .listEntranceItem(entrance, idx),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Tamamlanma oranı",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Son 7 gün · %80 hedef çizgisi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Ort. %${state.weeklyCompletionAvg}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    CanvasBarChart(
                        values = state.dailyCompletion.map { it.percentage.toFloat() },
                        maxValue = 100f,
                        referenceLineValue = 80f,
                        valueLabels = state.dailyCompletion.map { "%${it.percentage}" },
                        dayLabels = state.dailyCompletion.map { it.dayLabel },
                        highlightTodayFlags = state.dailyCompletion.map { it.isToday },
                        barColor = MaterialTheme.colorScheme.primary,
                        todayBarColor = MaterialTheme.colorScheme.primary,
                        inactiveBarColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        referenceLineColor = MaterialTheme.colorScheme.tertiary,
                        reduceMotion = reduceMotion
                    )
                }
            }
        }

        item(key = "work_hours_chart") {
            val idx = entranceIdx++
            val maxWork = max(
                state.workGoalHours * 1.2f,
                (state.dailyWorkHours.maxOfOrNull { it.hours } ?: 0f) * 1.15f
            ).coerceAtLeast(8f)

            val workColor = Category.IS.themedColor()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateListItem(this, reduceMotion)
                    .listEntranceItem(entrance, idx),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Çalışma saatleri",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Hedef: ${DateUtils.formatHoursTr(state.workGoalHours)} sa/gün",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Ort. ${DateUtils.formatHoursTr(state.averageWorkHours)} sa",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = workColor
                        )
                    }

                    CanvasBarChart(
                        values = state.dailyWorkHours.map { it.hours },
                        maxValue = maxWork,
                        referenceLineValue = state.workGoalHours,
                        valueLabels = state.dailyWorkHours.map {
                            if (it.hours > 0f) DateUtils.formatHoursTr(it.hours) else "0"
                        },
                        dayLabels = state.dailyWorkHours.map { it.dayLabel },
                        highlightTodayFlags = state.dailyWorkHours.map { it.isToday },
                        barColor = workColor,
                        todayBarColor = workColor,
                        inactiveBarColor = workColor.copy(alpha = 0.55f),
                        referenceLineColor = MaterialTheme.colorScheme.tertiary,
                        reduceMotion = reduceMotion
                    )
                }
            }
        }

        if (state.categoryStats.isNotEmpty()) {
            item(key = "category_stats") {
                val idx = entranceIdx++
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Kategori bazlı tamamlanma",
                            style = MaterialTheme.typography.titleMedium
                        )

                        state.categoryStats.forEach { stat ->
                            CategoryProgressRow(stat = stat, reduceMotion = reduceMotion)
                        }
                    }
                }
            }
        }

        if (state.badges.isNotEmpty()) {
            item(key = "badges_section") {
                val idx = entranceIdx++
                BadgesSectionCard(
                    badges = state.badges,
                    modifier = Modifier
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx)
                )
            }
        }

        item(key = "stats_bottom") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    selectedHeatmapDay?.let { activeDay ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedHeatmapDay = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            HeatmapDaySheetContent(
                day = activeDay,
                onEditDay = { date ->
                    selectedHeatmapDay = null
                    onEditDateInToday(date)
                }
            )
        }
    }
}

@Composable
private fun CurrentStreakMetricCard(
    streak: Int,
    accentColor: Color,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnimatedStreakFlame(
                streak = streak,
                tint = accentColor,
                iconSize = 22.dp,
                reduceMotion = reduceMotion
            )
            AnimatedStreakNumber(
                streak = streak,
                suffix = " gün",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                reduceMotion = reduceMotion
            )
            Text(
                text = "Mevcut seri",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StreakMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CanvasBarChart(
    values: List<Float>,
    maxValue: Float,
    referenceLineValue: Float?,
    valueLabels: List<String>,
    dayLabels: List<String>,
    highlightTodayFlags: List<Boolean>,
    barColor: Color,
    todayBarColor: Color,
    inactiveBarColor: Color,
    referenceLineColor: Color,
    reduceMotion: Boolean
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val count = values.size.coerceAtLeast(1)
    val barDelayMs = 35
    val barDurationMs = 300
    val totalDurationMs = (count - 1) * barDelayMs + barDurationMs
    val timeline = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            timeline.snapTo(1f)
        } else if (timeline.value < 1f) {
            timeline.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = totalDurationMs, easing = LinearEasing)
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            valueLabels.forEachIndexed { index, text ->
                val isToday = highlightTodayFlags.getOrElse(index) { false }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    color = if (isToday) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.46f).coerceAtMost(32.dp.toPx())
            val chartHeight = size.height
            val cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())

            // Yatay kılavuz çizgileri
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                val y = chartHeight * (1f - fraction)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Çubuklar (sırayla kısa gecikmeyle alttan büyür)
            val t = timeline.value
            values.forEachIndexed { index, value ->
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val ratio = if (maxValue > 0f) (value / maxValue).coerceIn(0f, 1f) else 0f
                val barFactor = if (reduceMotion || t >= 1f) {
                    1f
                } else {
                    val startFrac = (index * barDelayMs).toFloat() / totalDurationMs.toFloat()
                    val endFrac = (index * barDelayMs + barDurationMs).toFloat() / totalDurationMs.toFloat()
                    val localT = ((t - startFrac) / (endFrac - startFrac)).coerceIn(0f, 1f)
                    FastOutSlowInEasing.transform(localT)
                }
                val animatedHeight = chartHeight * ratio * barFactor
                val isToday = highlightTodayFlags.getOrElse(index) { false }

                // Arka plan sütunu
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, chartHeight),
                    cornerRadius = cornerRadius
                )

                if (animatedHeight > 1f) {
                    drawRoundRect(
                        color = if (isToday) todayBarColor else inactiveBarColor,
                        topLeft = Offset(left, chartHeight - animatedHeight),
                        size = Size(barWidth, animatedHeight),
                        cornerRadius = cornerRadius
                    )
                }
            }

            // Kesikli hedef referans çizgisi
            if (referenceLineValue != null && maxValue > 0f) {
                val refRatio = (referenceLineValue / maxValue).coerceIn(0f, 1f)
                val refY = chartHeight * (1f - refRatio)
                drawLine(
                    color = referenceLineColor,
                    start = Offset(0f, refY),
                    end = Offset(size.width, refY),
                    strokeWidth = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            dayLabels.forEachIndexed { index, day ->
                val isToday = highlightTodayFlags.getOrElse(index) { false }
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CategoryProgressRow(
    stat: CategoryStat,
    reduceMotion: Boolean
) {
    val catColor = stat.category.themedColor()
    val target = (stat.percentage / 100f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = if (reduceMotion) tween(0) else tween(400, easing = FastOutSlowInEasing),
        label = "cat_progress"
    )
    val displayProgress = if (reduceMotion) target else animatedProgress

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(catColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = stat.category.icon,
                        contentDescription = null,
                        tint = catColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = stat.category.statsDisplayName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "%${stat.percentage} (${stat.completed}/${stat.scheduled})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LinearProgressIndicator(
            progress = { displayProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = catColor,
            trackColor = catColor.copy(alpha = 0.14f),
            strokeCap = StrokeCap.Round
        )
    }
}
