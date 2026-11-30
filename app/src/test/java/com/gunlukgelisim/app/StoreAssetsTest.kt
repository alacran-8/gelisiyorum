package com.gunlukgelisim.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.ScreenOrientation
import com.gunlukgelisim.app.data.AccentColor
import com.gunlukgelisim.app.data.AppTheme
import com.gunlukgelisim.app.data.BadgeDefinition
import com.gunlukgelisim.app.data.BadgeEvaluator
import com.gunlukgelisim.app.data.BadgeProgressItem
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.CategoryPerformance
import com.gunlukgelisim.app.data.DailyLog
import com.gunlukgelisim.app.data.DailyMood
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.FutureNote
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineType
import com.gunlukgelisim.app.data.UserSettings
import com.gunlukgelisim.app.data.WeeklySummaryData
import com.gunlukgelisim.app.ui.components.drawGelisiyorumLogo
import com.gunlukgelisim.app.ui.routine.RoutineContent
import com.gunlukgelisim.app.ui.routine.RoutineUiState
import com.gunlukgelisim.app.ui.settings.SettingsContent
import com.gunlukgelisim.app.ui.stats.BadgesSectionCard
import com.gunlukgelisim.app.ui.stats.CategoryStat
import com.gunlukgelisim.app.ui.stats.DayCompletionStat
import com.gunlukgelisim.app.ui.stats.DayWorkStat
import com.gunlukgelisim.app.ui.stats.HeatmapDayItem
import com.gunlukgelisim.app.ui.stats.MonthlyHeatmapState
import com.gunlukgelisim.app.ui.stats.MoodCompletionChartCard
import com.gunlukgelisim.app.ui.stats.MoodCompletionPoint
import com.gunlukgelisim.app.ui.stats.StatsContent
import com.gunlukgelisim.app.ui.stats.StatsUiState
import com.gunlukgelisim.app.ui.stats.StatsViewModel
import com.gunlukgelisim.app.ui.theme.BackgroundGrafit
import com.gunlukgelisim.app.ui.theme.GunlukGelisimTheme
import com.gunlukgelisim.app.ui.theme.OnBackgroundGrafit
import com.gunlukgelisim.app.ui.theme.OnSurfaceVariantGrafit
import com.gunlukgelisim.app.ui.theme.OutlineVariantGrafit
import com.gunlukgelisim.app.ui.theme.SurfaceContainerGrafit
import com.gunlukgelisim.app.ui.theme.accentPalette
import com.gunlukgelisim.app.ui.today.TodayContent
import com.gunlukgelisim.app.ui.today.TodayTaskItem
import com.gunlukgelisim.app.ui.today.TodayUiState
import com.gunlukgelisim.app.ui.today.WeekDayItem
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class StoreAssetsTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(
            screenWidth = 1080,
            screenHeight = 2400
        ),
        useDeviceResolution = true
    )

    private fun captureStore(
        width: Int = 1080,
        height: Int = 2400,
        appTheme: AppTheme = AppTheme.GRAFIT,
        accentColor: AccentColor = AccentColor.NANE,
        content: @Composable () -> Unit
    ) {
        val orientation = if (width > height) {
            ScreenOrientation.LANDSCAPE
        } else {
            ScreenOrientation.PORTRAIT
        }
        paparazzi.unsafeUpdateConfig(
            deviceConfig = DeviceConfig.PIXEL_5.copy(
                screenWidth = width,
                screenHeight = height,
                orientation = orientation
            )
        )
        paparazzi.snapshot {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                GunlukGelisimTheme(
                    appTheme = appTheme,
                    accentColor = accentColor,
                    dynamicColor = false
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        content()
                    }
                }
            }
        }
    }

    @Test
    fun icon_512() {
        val logoTint = accentPalette(AccentColor.NANE, darkTheme = true).primary
        captureStore(width = 512, height = 512) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGrafit),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(230.dp)) {
                    drawGelisiyorumLogo(tint = logoTint)
                }
            }
        }
    }

    @Test
    fun feature_graphic() {
        val logoTint = accentPalette(AccentColor.NANE, darkTheme = true).primary
        captureStore(width = 1024, height = 500) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGrafit)
                    .padding(horizontal = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(SurfaceContainerGrafit)
                            .border(
                                BorderStroke(1.dp, OutlineVariantGrafit),
                                RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(114.dp)) {
                            drawGelisiyorumLogo(tint = logoTint)
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Gelişiyorum",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 31.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = OnBackgroundGrafit,
                            maxLines = 1
                        )
                        Text(
                            text = "Her gün bir adım ileri",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = OnSurfaceVariantGrafit,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    @Test
    fun screenshot_01_today() {
        captureStore {
            MainScaffoldShell(
                selectedTab = AppTab.TODAY,
                onSelectTab = {}
            ) {
                TodayContent(
                    state = storeTodayState(withDeliveredNote = false),
                    notificationPermissionGranted = true,
                    exactAlarmPermissionGranted = true,
                    onRequestNotificationPermission = {},
                    onOpenExactAlarmSettings = {},
                    onToggleTask = { _, _ -> },
                    onLogWorkHours = { _, _ -> }
                )
            }
        }
    }

    @Test
    fun screenshot_02_self_note() {
        captureStore {
            MainScaffoldShell(
                selectedTab = AppTab.TODAY,
                onSelectTab = {}
            ) {
                TodayContent(
                    state = storeTodayState(withDeliveredNote = true),
                    notificationPermissionGranted = true,
                    exactAlarmPermissionGranted = true,
                    onRequestNotificationPermission = {},
                    onOpenExactAlarmSettings = {},
                    onToggleTask = { _, _ -> },
                    onLogWorkHours = { _, _ -> }
                )
            }
        }
    }

    @Test
    fun screenshot_03_routine_custom() {
        captureStore {
            MainScaffoldShell(
                selectedTab = AppTab.ROUTINE,
                onSelectTab = {}
            ) {
                RoutineContent(
                    state = storeRoutineState(),
                    onSaveRoutine = {},
                    onToggleEnabled = { _, _ -> },
                    onUpdateTime = { _, _, _ -> },
                    onDeleteRoutine = {},
                    onResetToDefaults = {}
                )
            }
        }
    }

    @Test
    fun screenshot_04_stats_heatmap() {
        captureStore {
            MainScaffoldShell(
                selectedTab = AppTab.STATS,
                onSelectTab = {}
            ) {
                StatsContent(state = storeStatsState())
            }
        }
    }

    @Test
    fun screenshot_05_badges() {
        captureStore {
            MainScaffoldShell(
                selectedTab = AppTab.STATS,
                onSelectTab = {}
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(key = "header") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Başarılar",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Seri ve tamamlanan görev kilometre taşların",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item(key = "badges") {
                        BadgesSectionCard(badges = storeBadges())
                    }
                    item(key = "mood_chart") {
                        MoodCompletionChartCard(points = storeMoodPoints())
                    }
                    item(key = "spacer") {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    @Test
    fun screenshot_06_theme_picker() {
        captureStore {
            MainScaffoldShell(
                selectedTab = AppTab.SETTINGS,
                onSelectTab = {}
            ) {
                SettingsContent(
                    settings = UserSettings(
                        appTheme = AppTheme.GRAFIT,
                        accentColor = AccentColor.NANE,
                        dynamicColor = false,
                        dailyWorkGoalHours = 8f,
                        endOfDaySummaryEnabled = true,
                        smartFollowUpEnabled = true,
                        smartFollowUpDelayMinutes = 30,
                        weeklyReportEnabled = true,
                        userName = "Deniz"
                    ),
                    notificationPermissionGranted = true,
                    exactAlarmPermissionGranted = true,
                    supportsDynamicColor = true,
                    versionName = "1.2.0",
                    onAppThemeChange = {},
                    onAccentColorChange = {},
                    onDynamicColorChange = {},
                    onDailyWorkGoalChange = {},
                    onEndOfDaySummaryChange = {},
                    onOpenNotificationSettings = {},
                    onOpenExactAlarmSettings = {},
                    onSendTestNotification = { true },
                    onResetToDefaults = {},
                    initialFirstVisibleItemIndex = 2
                )
            }
        }
    }

    private fun epochMs(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day)
            .atTime(9, 30)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    private fun storeRoutines(): List<RoutineItem> = listOf(
        RoutineItem(
            id = 1,
            title = "Kahvaltı",
            category = Category.BESLENME,
            hour = 8,
            minute = 0,
            note = "Protein ağırlıklı dengeli öğün"
        ),
        RoutineItem(
            id = 2,
            title = "İş başlangıcı",
            category = Category.IS,
            hour = 9,
            minute = 0,
            daysMask = RoutineItem.WEEKDAYS_MASK
        ),
        RoutineItem(
            id = 3,
            title = "Rutin hareket (esneme / kısa yürüyüş)",
            category = Category.HAREKET,
            hour = 10,
            minute = 30
        ),
        RoutineItem(
            id = 101,
            title = "2 litre su iç",
            category = Category.KENDI,
            hour = 11,
            minute = 30,
            note = "Masada dolu matara bulundur",
            customIcon = "water",
            customColor = "blue"
        ),
        RoutineItem(
            id = 4,
            title = "Öğle yemeği",
            category = Category.BESLENME,
            hour = 13,
            minute = 0,
            note = "Ekran başında yemeden 20 dk mola"
        ),
        RoutineItem(
            id = 5,
            title = "Bugün kaç saat çalıştın?",
            category = Category.IS,
            hour = 18,
            minute = 0,
            type = RoutineType.WORK_LOG
        ),
        RoutineItem(
            id = 6,
            title = "Spor",
            category = Category.SPOR,
            hour = 18,
            minute = 30,
            daysMask = RoutineItem.WEEKDAYS_MASK
        ),
        RoutineItem(
            id = 102,
            title = "15 dk İngilizce pratik",
            category = Category.KENDI,
            hour = 20,
            minute = 0,
            daysMask = RoutineItem.WEEKDAYS_MASK,
            customIcon = "language",
            customColor = "purple"
        ),
        RoutineItem(
            id = 7,
            title = "Kişisel gelişim (okuma / öğrenme)",
            category = Category.GELISIM,
            hour = 21,
            minute = 0,
            note = "En az 20 sayfa kitap"
        ),
        RoutineItem(
            id = 8,
            title = "Kişisel bakım",
            category = Category.BAKIM,
            hour = 22,
            minute = 30
        )
    )

    private fun storeTodayState(withDeliveredNote: Boolean): TodayUiState {
        val sampleDate = LocalDate.of(2026, 11, 18)
        val dateStr = "2026-11-18"
        val routines = storeRoutines()
        val completedIds = setOf(1, 2, 3, 101, 5)
        val tasks = routines.map { item ->
            val log = when {
                item.type == RoutineType.WORK_LOG -> DailyLog(
                    date = dateStr,
                    itemId = item.id,
                    completed = true,
                    completedAt = epochMs(2026, 11, 18),
                    workHours = 7.5f
                )
                item.id in completedIds -> DailyLog(
                    date = dateStr,
                    itemId = item.id,
                    completed = true,
                    completedAt = epochMs(2026, 11, 18)
                )
                else -> null
            }
            TodayTaskItem(
                routine = item,
                log = log,
                isNextUp = item.id == 4
            )
        }

        val ratios = listOf(0.8f, 0.9f, 1.0f, 0.8f, 0.9f, 1.0f, 0.5f)
        val weekDays = (-6L..0L).mapIndexed { index, offset ->
            val d = sampleDate.plusDays(offset)
            WeekDayItem(
                date = d,
                shortDayName = DateUtils.turkishShortDayName(d.dayOfWeek),
                dayOfMonth = d.dayOfMonth,
                completionRatio = ratios[index],
                hasScheduledTasks = true,
                isToday = d == sampleDate,
                isSelected = d == sampleDate
            )
        }

        val dueNotes = if (withDeliveredNote) {
            listOf(
                FutureNote(
                    id = 10,
                    text = "Üç ay önce bu rutine başladığında çok tereddütlüydün. Bugün geldiğin noktayla gurur duy, küçük adımlar gerçekten birikiyor.",
                    createdAt = epochMs(2026, 8, 18),
                    deliverOn = dateStr,
                    delivered = true,
                    favorite = true
                ),
                FutureNote(
                    id = 11,
                    text = "Kusursuz olmak değil, kaldığın yerden devam etmek önemli.",
                    createdAt = epochMs(2026, 10, 18),
                    deliverOn = dateStr,
                    delivered = true,
                    favorite = false
                )
            )
        } else {
            emptyList()
        }

        val rotationNotes = listOf(
            FutureNote(
                id = 1,
                text = "Zorlandığın bir günde sadece ilk 10 dakikayı başlat. Gerisi hep kendiliğinden geliyor.",
                createdAt = epochMs(2026, 10, 28),
                deliverOn = null,
                delivered = false,
                favorite = true
            )
        )

        return TodayUiState(
            isLoading = false,
            todayDate = sampleDate,
            date = sampleDate,
            dateLabel = DateUtils.formatTurkishFullDate(sampleDate),
            greeting = if (withDeliveredNote) "Günaydın, Deniz" else "İyi günler, Deniz",
            weekDays = weekDays,
            tasks = tasks,
            nextUpTask = tasks.first { it.isNextUp },
            nextUpRelativeTime = "35 dk sonra",
            completedCount = 5,
            totalCount = 10,
            currentStreak = 12,
            dailyWorkGoalHours = 8f,
            isMutedToday = false,
            hasAnyEnabledRoutines = true,
            showNotesOnToday = withDeliveredNote,
            dueFutureNotes = dueNotes,
            rotationFutureNotes = if (withDeliveredNote) emptyList() else rotationNotes
        )
    }

    private fun storeRoutineState(): RoutineUiState {
        val customTasks = listOf(
            RoutineItem(
                id = 101,
                title = "2 litre su iç",
                category = Category.KENDI,
                hour = 11,
                minute = 30,
                daysMask = RoutineItem.ALL_DAYS_MASK,
                customIcon = "water",
                customColor = "blue"
            ),
            RoutineItem(
                id = 102,
                title = "15 dk İngilizce pratik",
                category = Category.KENDI,
                hour = 20,
                minute = 0,
                daysMask = RoutineItem.WEEKDAYS_MASK,
                customIcon = "language",
                customColor = "purple"
            ),
            RoutineItem(
                id = 103,
                title = "Akşam günlüğü",
                category = Category.KENDI,
                hour = 22,
                minute = 0,
                daysMask = RoutineItem.ALL_DAYS_MASK,
                customIcon = "write",
                customColor = "amber"
            )
        )
        val standard = storeRoutines().filter { it.category != Category.KENDI }
        val groupedStandard = Category.entries
            .filter { it != Category.KENDI }
            .mapNotNull { category ->
                val list = standard.filter { it.category == category }
                if (list.isEmpty()) null else category to list
            }
        val grouped = listOf(Category.KENDI to customTasks) + groupedStandard
        return RoutineUiState(
            isLoading = false,
            groupedRoutines = grouped,
            totalCount = customTasks.size + standard.size
        )
    }

    private fun storeMoodPoints(): List<MoodCompletionPoint> {
        val today = LocalDate.of(2026, 11, 18)
        val pcts = listOf(60, 70, 80, 70, 90, 80, 70, 80, 90, 100, 80, 90, 90, 100)
        val moods = listOf(3, 4, 4, 3, 5, 4, 4, 4, 5, 5, 4, 4, 5, 5)
        return (13L downTo 0L).mapIndexed { index, daysAgo ->
            val d = today.minusDays(daysAgo)
            MoodCompletionPoint(
                date = d,
                label = d.dayOfMonth.toString(),
                completionPct = pcts[index],
                mood = moods[index],
                isToday = d == today
            )
        }
    }

    private fun storeHeatmapState(): MonthlyHeatmapState {
        val today = LocalDate.of(2026, 11, 18)
        val month = YearMonth.of(2026, 11)
        val ratios = listOf(
            0.8f, 0.9f, 1.0f, 0.7f, 0.8f, 0.5f, 0.9f,
            0.8f, 1.0f, 0.9f, 0.7f, 0.8f, 0.9f, 1.0f,
            0.8f, 0.9f, 1.0f, 0.8f
        )
        val days = (1..month.lengthOfMonth()).map { dayNum ->
            val date = month.atDay(dayNum)
            val isFuture = date.isAfter(today)
            val ratio = if (isFuture) 0f else ratios[(dayNum - 1).coerceAtMost(ratios.lastIndex)]
            val completed = if (isFuture) 0 else (ratio * 10).toInt()
            HeatmapDayItem(
                date = date,
                dayOfMonth = dayNum,
                completedCount = completed,
                totalCount = 10,
                completionRatio = ratio,
                level = if (isFuture) 0 else StatsViewModel.heatmapLevelFor(ratio, completed),
                workHours = if (isFuture) 0f else 7.5f,
                mood = if (isFuture) null else DailyMood(date.toString(), 4, 4, null),
                isToday = date == today,
                isFuture = isFuture,
                isWithinEditableWindow = !isFuture && !date.isBefore(today.minusDays(6))
            )
        }
        return MonthlyHeatmapState(
            yearMonth = month,
            monthTitle = DateUtils.formatTurkishMonthYear(month),
            canGoNext = false,
            leadingEmptyDays = month.atDay(1).dayOfWeek.value - 1,
            days = days
        )
    }

    private fun storeBadges(): List<BadgeProgressItem> = BadgeEvaluator.buildProgressList(
        currentStreak = 12,
        totalCompletedTasks = 164,
        earnedBadges = mapOf(
            BadgeDefinition.STREAK_3.id to "2026-10-20",
            BadgeDefinition.STREAK_7.id to "2026-10-24",
            BadgeDefinition.TASKS_50.id to "2026-10-26"
        )
    )

    private fun storeStatsState(): StatsUiState = StatsUiState(
        isLoading = false,
        currentStreak = 12,
        longestStreak = 18,
        weeklyCompletionAvg = 86,
        dailyCompletion = listOf(
            DayCompletionStat("Per", 80, 8, 10, isToday = false),
            DayCompletionStat("Cum", 90, 9, 10, isToday = false),
            DayCompletionStat("Cmt", 70, 7, 10, isToday = false),
            DayCompletionStat("Paz", 80, 8, 10, isToday = false),
            DayCompletionStat("Pzt", 100, 10, 10, isToday = false),
            DayCompletionStat("Sal", 90, 9, 10, isToday = false),
            DayCompletionStat("Çar", 90, 9, 10, isToday = true)
        ),
        dailyWorkHours = listOf(
            DayWorkStat("Per", 8.0f, isToday = false),
            DayWorkStat("Cum", 8.5f, isToday = false),
            DayWorkStat("Cmt", 4.0f, isToday = false),
            DayWorkStat("Paz", 3.5f, isToday = false),
            DayWorkStat("Pzt", 9.0f, isToday = false),
            DayWorkStat("Sal", 8.0f, isToday = false),
            DayWorkStat("Çar", 7.5f, isToday = true)
        ),
        averageWorkHours = 6.9f,
        workGoalHours = 8f,
        categoryStats = listOf(
            CategoryStat(Category.BESLENME, 20, 21, 95),
            CategoryStat(Category.KENDI, 13, 14, 93),
            CategoryStat(Category.IS, 13, 14, 93),
            CategoryStat(Category.SPOR, 4, 5, 80),
            CategoryStat(Category.GELISIM, 6, 7, 86),
            CategoryStat(Category.HAREKET, 5, 7, 71),
            CategoryStat(Category.BAKIM, 6, 7, 86)
        ),
        hasAnyRoutines = true,
        weeklySummary = WeeklySummaryData(
            completionPct = 86,
            previousWeekCompletionPct = 78,
            deltaPercentagePoints = 8,
            bestCategory = CategoryPerformance(Category.BESLENME, 20, 21, 95),
            weakestCategory = CategoryPerformance(Category.HAREKET, 5, 7, 71),
            averageWorkHours = 6.9f,
            averageMood = 4.4f,
            hasScheduledTasks = true
        ),
        heatmap = storeHeatmapState(),
        moodCompletion14Days = storeMoodPoints(),
        badges = storeBadges()
    )
}
