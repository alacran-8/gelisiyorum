package com.gunlukgelisim.app.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gunlukgelisim.app.data.BadgeProgressItem
import com.gunlukgelisim.app.data.DailyMood
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.WeeklySummaryData
import com.gunlukgelisim.app.ui.components.rememberReduceMotion
import com.gunlukgelisim.app.ui.today.energyIconFor
import com.gunlukgelisim.app.ui.today.moodIconFor
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
internal fun WeeklySummaryCard(
    summary: WeeklySummaryData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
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
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Bu hafta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Son 7 gün genel performansın",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "%${summary.completionPct}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    summary.deltaPercentagePoints?.let { delta ->
                        val (badgeBg, badgeFg, icon) = when {
                            delta > 0 -> Triple(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.onPrimaryContainer,
                                Icons.Rounded.ArrowUpward
                            )
                            delta < 0 -> Triple(
                                MaterialTheme.colorScheme.errorContainer,
                                MaterialTheme.colorScheme.onErrorContainer,
                                Icons.Rounded.ArrowDownward
                            )
                            else -> Triple(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.onSurfaceVariant,
                                Icons.Rounded.HorizontalRule
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = badgeBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = badgeFg,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${abs(delta)} puan",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = badgeFg
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // En iyi & en zayıf kategori
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "En iyi kategori",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val best = summary.bestCategory
                        if (best != null) {
                            val catColor = best.category.themedColor()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = best.category.icon,
                                    contentDescription = null,
                                    tint = catColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${best.category.statsDisplayName} · %${best.percentage}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "Veri yok",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Gelişim alanı",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val weakest = summary.weakestCategory
                        if (weakest != null) {
                            val catColor = weakest.category.themedColor()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = weakest.category.icon,
                                    contentDescription = null,
                                    tint = catColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${weakest.category.statsDisplayName} · %${weakest.percentage}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "—",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Ortalama çalışma saati & Ortalama ruh hali
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Ort. çalışma",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (summary.averageWorkHours > 0f) {
                                    "${DateUtils.formatHoursTr(summary.averageWorkHours)} sa/gün"
                                } else {
                                    "Kayıt yok"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val avgMood = summary.averageMood
                        Icon(
                            imageVector = if (avgMood != null) {
                                moodIconFor(avgMood.roundToInt().coerceIn(1, 5))
                            } else {
                                Icons.Rounded.Mood
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Ort. ruh hali",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (avgMood != null) {
                                    "${DateUtils.formatOneDecimalTr(avgMood)} / 5"
                                } else {
                                    "Kayıt yok"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MonthlyHeatmapCard(
    heatmap: MonthlyHeatmapState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (HeatmapDayItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val weekHeaders = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    fun levelColor(level: Int): Color = when (level) {
        0 -> emptyColor
        1 -> primary.copy(alpha = 0.22f)
        2 -> primary.copy(alpha = 0.45f)
        3 -> primary.copy(alpha = 0.70f)
        else -> primary.copy(alpha = 0.95f)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Aylık ısı haritası",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = onSurface
                    )
                    Text(
                        text = heatmap.monthTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Önceki ay",
                            tint = onSurface
                        )
                    }
                    IconButton(
                        onClick = onNextMonth,
                        enabled = heatmap.canGoNext,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Sonraki ay",
                            tint = if (heatmap.canGoNext) onSurface else onSurfaceVariant.copy(alpha = 0.35f)
                        )
                    }
                }
            }

            // Gün başlıkları Pzt-Paz
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekHeaders.forEach { header ->
                    Text(
                        text = header,
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Takvim ızgarası (köşegen dalga: gün indeksi * 12 ms, ay değişince yeniden oynar)
            val reduceMotion = rememberReduceMotion()
            val cells: List<HeatmapDayItem?> = buildList {
                repeat(heatmap.leadingEmptyDays) { add(null) }
                addAll(heatmap.days)
                val remainder = size % 7
                if (remainder != 0) {
                    repeat(7 - remainder) { add(null) }
                }
            }
            val rows = cells.chunked(7)

            // Köşegen sıra: (row + col, row) sıralamasına göre her güne 0..(N-1) dalga indeksi ata
            val diagonalRankByDay = remember(heatmap.yearMonth, heatmap.leadingEmptyDays, heatmap.days.size) {
                val indexed = mutableListOf<Triple<Int, Int, Int>>() // (row + col, row, dayOfMonth)
                rows.forEachIndexed { rowIdx, weekRow ->
                    weekRow.forEachIndexed { colIdx, day ->
                        if (day != null) {
                            indexed.add(Triple(rowIdx + colIdx, rowIdx, day.dayOfMonth))
                        }
                    }
                }
                indexed.sortWith(compareBy<Triple<Int, Int, Int>> { it.first }.thenBy { it.second })
                indexed.mapIndexed { rank, triple -> triple.third to rank }.toMap()
            }

            val dayCount = heatmap.days.size.coerceAtLeast(1)
            val stepDelayMs = 12
            val cellDurationMs = 180
            val totalWaveMs = (dayCount - 1) * stepDelayMs + cellDurationMs
            val waveTimeline = remember(heatmap.yearMonth, reduceMotion) {
                Animatable(if (reduceMotion) 1f else 0f)
            }
            LaunchedEffect(heatmap.yearMonth, reduceMotion) {
                if (reduceMotion) {
                    waveTimeline.snapTo(1f)
                } else {
                    waveTimeline.snapTo(0f)
                    waveTimeline.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = totalWaveMs, easing = LinearEasing)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { weekRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekRow.forEach { day ->
                            if (day == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val rank = diagonalRankByDay[day.dayOfMonth] ?: (day.dayOfMonth - 1)
                                val cellBg = if (day.isFuture) {
                                    emptyColor.copy(alpha = 0.32f)
                                } else {
                                    levelColor(day.level)
                                }
                                val cellTextColor = when {
                                    day.isFuture -> onSurfaceVariant.copy(alpha = 0.4f)
                                    day.level >= 4 -> onPrimary
                                    else -> onSurface
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .graphicsLayer {
                                            val t = waveTimeline.value
                                            val p = if (reduceMotion || t >= 1f) {
                                                1f
                                            } else {
                                                val start = (rank * stepDelayMs).toFloat() / totalWaveMs.toFloat()
                                                val end = (rank * stepDelayMs + cellDurationMs).toFloat() / totalWaveMs.toFloat()
                                                val raw = ((t - start) / (end - start)).coerceIn(0f, 1f)
                                                FastOutSlowInEasing.transform(raw)
                                            }
                                            alpha = p
                                            val s = 0.84f + 0.16f * p
                                            scaleX = s
                                            scaleY = s
                                        }
                                        .clip(RoundedCornerShape(8.dp))
                                        .then(
                                            if (!day.isFuture) {
                                                Modifier.clickable { onDayClick(day) }
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    shape = RoundedCornerShape(8.dp),
                                    color = cellBg,
                                    border = if (day.isToday) {
                                        BorderStroke(
                                            width = 2.dp,
                                            color = if (day.level >= 4) onSurface else primary
                                        )
                                    } else {
                                        null
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = day.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (day.isToday || day.level >= 3) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            },
                                            color = cellTextColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Alt açıklama: Az ... Çok
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Az",
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                (0..4).forEach { lvl ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(levelColor(lvl))
                    )
                    if (lvl < 4) Spacer(modifier = Modifier.width(4.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Çok",
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun HeatmapDaySheetContent(
    day: HeatmapDayItem,
    onEditDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val pct = if (day.totalCount > 0) {
        (day.completionRatio * 100f).roundToInt()
    } else {
        0
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = DateUtils.formatTurkishFullDate(day.date),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (day.totalCount > 0) {
                    "%$pct tamamlandı"
                } else {
                    "Bu gün için planlı görev yok"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Tamamlanan / çalışma saati satırı
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${day.completedCount}/${day.totalCount}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tamamlanan görev",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (day.workHours > 0f) {
                            "${DateUtils.formatHoursTr(day.workHours)} sa"
                        } else {
                            "—"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Çalışma saati",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Ruh hali / enerji / not
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Ruh hali ve enerji",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val mood = day.mood
                if (mood != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = moodIconFor(mood.mood),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "${DailyMood.moodLabel(mood.mood)} (${mood.mood}/5)",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = energyIconFor(mood.energy),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Enerji ${mood.energy}/5",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!mood.note.isNullOrBlank()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Text(
                            text = mood.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Text(
                        text = "Bu gün için ruh hali kaydı girilmemiş.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (day.isWithinEditableWindow) {
            Button(
                onClick = { onEditDay(day.date) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditCalendar,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bu günü düzenle")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
internal fun MoodCompletionChartCard(
    points: List<MoodCompletionPoint>,
    modifier: Modifier = Modifier
) {
    val hasMoodData = points.any { it.mood != null }
    val reduceMotion = rememberReduceMotion()
    val barColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
    val todayBarColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.62f)
    val lineColor = MaterialTheme.colorScheme.tertiary
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val barTimeline = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
    val lineProgress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(hasMoodData, reduceMotion) {
        if (!hasMoodData) return@LaunchedEffect
        if (reduceMotion) {
            barTimeline.snapTo(1f)
            lineProgress.snapTo(1f)
        } else {
            if (barTimeline.value < 1f) {
                barTimeline.animateTo(1f, tween(durationMillis = 420, easing = LinearEasing))
            }
            if (lineProgress.value < 1f) {
                lineProgress.animateTo(1f, tween(durationMillis = 440, easing = FastOutSlowInEasing))
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = surfaceColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Ruh hali ve tamamlanma",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Son 14 günlük karşılaştırma",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant
                )
            }

            if (!hasMoodData) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mood,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Henüz ruh hali kaydı yok",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Bugün ekranından gününü değerlendirdiğinde son 14 günlük ruh hali eğrin ve tamamlanma oranın birlikte burada görünür.",
                                style = MaterialTheme.typography.bodySmall,
                                color = onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Legend (açıklama)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.62f))
                        )
                        Text(
                            text = "Tamamlanma (%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(lineColor)
                        )
                        Text(
                            text = "Ruh hali (1-5)",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant
                        )
                    }
                }

                // Çift eksenli grafik alanı: Sol eksen (%), orta Canvas, Sağ eksen (1-5)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sol eksen: Tamamlanma %
                    Column(
                        modifier = Modifier
                            .height(156.dp)
                            .width(34.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "%100",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant
                        )
                        Text(
                            text = "%50",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant
                        )
                        Text(
                            text = "%0",
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(156.dp)
                    ) {
                        val count = points.size.coerceAtLeast(1)
                        val slotWidth = size.width / count
                        val barWidth = (slotWidth * 0.56f).coerceAtMost(16.dp.toPx())
                        val chartTop = 8.dp.toPx()
                        val chartBottom = size.height - 6.dp.toPx()
                        val chartHeight = (chartBottom - chartTop).coerceAtLeast(1f)
                        val cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                        // Yatay kılavuz çizgileri (0%, 50%, 100%)
                        listOf(0f, 0.5f, 1f).forEach { fraction ->
                            val y = chartBottom - chartHeight * fraction
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Arka planda tamamlanma çubukları (sırayla alttan büyür)
                        val barT = barTimeline.value
                        val perBarDelay = 16f
                        val perBarDuration = 220f
                        val totalBarsDuration = ((count - 1).coerceAtLeast(0) * perBarDelay + perBarDuration)
                            .coerceAtLeast(1f)
                        points.forEachIndexed { index, point ->
                            val factor = if (reduceMotion || barT >= 1f) {
                                1f
                            } else {
                                val s = (index * perBarDelay) / totalBarsDuration
                                val e = (index * perBarDelay + perBarDuration) / totalBarsDuration
                                FastOutSlowInEasing.transform(((barT - s) / (e - s)).coerceIn(0f, 1f))
                            }
                            val ratio = (point.completionPct / 100f).coerceIn(0f, 1f)
                            val barH = chartHeight * ratio * factor
                            if (barH > 1f) {
                                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                                drawRoundRect(
                                    color = if (point.isToday) todayBarColor else barColor,
                                    topLeft = Offset(left, chartBottom - barH),
                                    size = Size(barWidth, barH),
                                    cornerRadius = cornerRadius
                                )
                            }
                        }

                        // Ön planda ruh hali çizgisi (1..5 -> 0f..1f, soldan sağa PathMeasure kırpma)
                        val moodOffsets = points.mapIndexedNotNull { index, point ->
                            val moodValue = point.mood ?: return@mapIndexedNotNull null
                            val x = index * slotWidth + slotWidth / 2f
                            val norm = ((moodValue - 1).coerceIn(0, 4)) / 4f
                            val y = chartBottom - chartHeight * norm
                            Offset(x, y)
                        }

                        val lineP = lineProgress.value
                        if (moodOffsets.size >= 2 && lineP > 0f) {
                            val fullPath = Path().apply {
                                moveTo(moodOffsets.first().x, moodOffsets.first().y)
                                moodOffsets.drop(1).forEach { pt ->
                                    lineTo(pt.x, pt.y)
                                }
                            }
                            val drawPathToUse = if (lineP >= 1f) {
                                fullPath
                            } else {
                                val measure = PathMeasure()
                                measure.setPath(fullPath, false)
                                val clipped = Path()
                                measure.getSegment(0f, measure.length * lineP, clipped, true)
                                clipped
                            }
                            drawPath(
                                path = drawPathToUse,
                                color = lineColor,
                                style = Stroke(
                                    width = 2.4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        // Ruh hali veri noktaları (çizgi ulaştıkça belirir)
                        val totalMoodPts = (moodOffsets.size - 1).coerceAtLeast(1)
                        moodOffsets.forEachIndexed { ptIndex, pt ->
                            val threshold = ptIndex.toFloat() / totalMoodPts.toFloat()
                            val visible = reduceMotion || lineP >= threshold * 0.92f
                            if (visible) {
                                drawCircle(
                                    color = surfaceColor,
                                    radius = 5.dp.toPx(),
                                    center = pt
                                )
                                drawCircle(
                                    color = lineColor,
                                    radius = 3.5.dp.toPx(),
                                    center = pt
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Sağ eksen: Ruh hali 1-5
                    Column(
                        modifier = Modifier
                            .height(156.dp)
                            .width(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "5",
                            style = MaterialTheme.typography.labelSmall,
                            color = lineColor,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "3",
                            style = MaterialTheme.typography.labelSmall,
                            color = lineColor
                        )
                        Text(
                            text = "1",
                            style = MaterialTheme.typography.labelSmall,
                            color = lineColor
                        )
                    }
                }

                // Alt tarih etiketleri (her 2. gün + son gün görünür, temiz hizalı)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 40.dp, end = 24.dp)
                ) {
                    points.forEachIndexed { index, point ->
                        val showLabel = index == 0 || index == points.lastIndex || index % 3 == 0
                        Text(
                            text = if (showLabel) point.label else "",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (point.isToday) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BadgesSectionCard(
    badges: List<BadgeProgressItem>,
    modifier: Modifier = Modifier
) {
    val earnedCount = badges.count { it.isEarned }
    val rows = badges.chunked(2)

    Card(
        modifier = modifier.fillMaxWidth(),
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
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Rozetler",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Seri ve toplam görev kilometre taşların",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$earnedCount/${badges.size}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            BadgeGridTile(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeGridTile(
    item: BadgeProgressItem,
    modifier: Modifier = Modifier
) {
    val earned = item.isEarned
    val containerColor = if (earned) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
    }
    val border = if (earned) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = border
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (earned) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (earned) item.badge.icon else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (earned) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.badge.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (earned) FontWeight.Bold else FontWeight.Medium,
                    color = if (earned) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (earned) {
                        item.earnedDateLabel.orEmpty()
                    } else {
                        item.remainingLabel.orEmpty()
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (earned) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (earned) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
