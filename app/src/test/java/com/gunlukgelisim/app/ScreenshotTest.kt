package com.gunlukgelisim.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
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
import com.gunlukgelisim.app.data.UserScheduleProfile
import com.gunlukgelisim.app.data.UserSettings
import com.gunlukgelisim.app.data.WeeklySummaryData
import com.gunlukgelisim.app.ui.components.NoteComposeSheetContent
import com.gunlukgelisim.app.ui.components.NoteDeliveryOption
import com.gunlukgelisim.app.ui.components.WorkHoursDialogContent
import com.gunlukgelisim.app.ui.onboarding.OnboardingContent
import com.gunlukgelisim.app.ui.onboarding.PermissionContent
import com.gunlukgelisim.app.ui.routine.EditItemSheetContent
import com.gunlukgelisim.app.ui.routine.RoutineContent
import com.gunlukgelisim.app.ui.routine.RoutineUiState
import com.gunlukgelisim.app.ui.settings.MyNotesSheetContent
import com.gunlukgelisim.app.ui.settings.SettingsContent
import com.gunlukgelisim.app.ui.settings.SettingsNotesCard
import com.gunlukgelisim.app.ui.settings.SettingsNotificationsCard
import com.gunlukgelisim.app.ui.settings.SettingsProfileCard
import com.gunlukgelisim.app.ui.splash.IntroOverlay
import com.gunlukgelisim.app.ui.stats.BadgesSectionCard
import com.gunlukgelisim.app.ui.stats.CategoryStat
import com.gunlukgelisim.app.ui.stats.DayCompletionStat
import com.gunlukgelisim.app.ui.stats.DayWorkStat
import com.gunlukgelisim.app.ui.stats.HeatmapDayItem
import com.gunlukgelisim.app.ui.stats.HeatmapDaySheetContent
import com.gunlukgelisim.app.ui.stats.MonthlyHeatmapState
import com.gunlukgelisim.app.ui.stats.MoodCompletionChartCard
import com.gunlukgelisim.app.ui.stats.MoodCompletionPoint
import com.gunlukgelisim.app.ui.stats.StatsContent
import com.gunlukgelisim.app.ui.stats.StatsUiState
import com.gunlukgelisim.app.ui.stats.StatsViewModel
import com.gunlukgelisim.app.ui.theme.BackgroundGrafit
import com.gunlukgelisim.app.ui.theme.GunlukGelisimTheme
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

class ScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5
    )

    private fun capture(
        appTheme: AppTheme = AppTheme.GRAFIT,
        accentColor: AccentColor = AccentColor.NANE,
        screenWidth: Int = DeviceConfig.PIXEL_5.screenWidth,
        screenHeight: Int = DeviceConfig.PIXEL_5.screenHeight,
        content: @Composable () -> Unit
    ) {
        if (screenWidth != DeviceConfig.PIXEL_5.screenWidth ||
            screenHeight != DeviceConfig.PIXEL_5.screenHeight
        ) {
            paparazzi.unsafeUpdateConfig(
                deviceConfig = DeviceConfig.PIXEL_5.copy(
                    screenWidth = screenWidth,
                    screenHeight = screenHeight
                )
            )
        }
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
    fun today() {
        capture {
            TodayContent(
                state = sampleTodayState(),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_siyah() {
        capture(appTheme = AppTheme.SIYAH) {
            TodayContent(
                state = sampleTodayState(),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_acik() {
        capture(appTheme = AppTheme.ACIK) {
            TodayContent(
                state = sampleTodayState(),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_grafit_mavi() {
        capture(appTheme = AppTheme.GRAFIT, accentColor = AccentColor.MAVI) {
            TodayContent(
                state = sampleTodayState(),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_pastDay() {
        capture {
            TodayContent(
                state = sampleTodayPastDayState(),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_allCompleted() {
        capture {
            TodayContent(
                state = sampleTodayAllCompletedState(),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_empty() {
        capture {
            TodayContent(
                state = sampleTodayEmptyState(),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun appShell() {
        capture {
            MainScaffoldShell(
                selectedTab = AppTab.TODAY,
                onSelectTab = {}
            ) {
                TodayContent(
                    state = sampleTodayState(),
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
    fun routine() {
        capture {
            RoutineContent(
                state = sampleRoutineState(),
                onSaveRoutine = {},
                onToggleEnabled = { _, _ -> },
                onUpdateTime = { _, _, _ -> },
                onDeleteRoutine = {},
                onResetToDefaults = {}
            )
        }
    }

    @Test
    fun stats() {
        capture {
            StatsContent(state = sampleStatsState())
        }
    }

    @Test
    fun settings_theme_picker() {
        capture(screenHeight = 3000) {
            SettingsContent(
                settings = UserSettings(
                    appTheme = AppTheme.GRAFIT,
                    accentColor = AccentColor.NANE,
                    dynamicColor = false,
                    dailyWorkGoalHours = 8f,
                    endOfDaySummaryEnabled = true,
                    userName = "Deniz"
                ),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = false,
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
                onResetToDefaults = {}
            )
        }
    }

    @Test
    fun permission() {
        capture {
            PermissionContent(
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = false,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onContinue = {}
            )
        }
    }

    @Test
    fun editItemSheet() {
        capture {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                EditItemSheetContent(
                    initialItem = RoutineItem(
                        id = 5,
                        title = "Kişisel gelişim (okuma / öğrenme)",
                        category = Category.GELISIM,
                        hour = 21,
                        minute = 0,
                        enabled = true,
                        daysMask = RoutineItem.WEEKDAYS_MASK,
                        note = "En az 25 sayfa teknik kitap oku",
                        type = RoutineType.NORMAL
                    ),
                    onSave = {},
                    onRequestDelete = {}
                )
            }
        }
    }

    @Test
    fun workHoursDialog() {
        capture {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                WorkHoursDialogContent(
                    title = "Bugün kaç saat çalıştın?",
                    initialHours = 6.5f,
                    goalHours = 8f,
                    onDismiss = {},
                    onConfirm = {}
                )
            }
        }
    }

    @Test
    fun today_mood_card() {
        capture(screenHeight = 2800) {
            TodayContent(
                state = sampleTodayAllCompletedState().copy(
                    showMoodCard = true,
                    dailyMood = null
                ),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun stats_weekly_and_heatmap() {
        capture(screenHeight = 3200) {
            StatsContent(state = sampleStatsState())
        }
    }

    @Test
    fun stats_mood_chart() {
        capture {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MoodCompletionChartCard(points = sampleMoodPoints())
                MoodCompletionChartCard(
                    points = sampleMoodPoints().map { it.copy(mood = null) }
                )
            }
        }
    }

    @Test
    fun heatmap_day_sheet() {
        val sampleDay = HeatmapDayItem(
            date = LocalDate.of(2026, 4, 14),
            dayOfMonth = 14,
            completedCount = 8,
            totalCount = 10,
            completionRatio = 0.8f,
            level = 3,
            workHours = 7.5f,
            mood = DailyMood(
                date = "2026-04-14",
                mood = 4,
                energy = 4,
                note = "Akşam koşusu iyi geldi, odak yüksekti."
            ),
            isToday = false,
            isFuture = false,
            isWithinEditableWindow = true
        )
        capture {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                HeatmapDaySheetContent(
                    day = sampleDay,
                    onEditDay = {}
                )
            }
        }
    }

    @Test
    fun settings_notifications() {
        capture {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsNotificationsCard(
                    settings = UserSettings(
                        appTheme = AppTheme.GRAFIT,
                        accentColor = AccentColor.NANE,
                        endOfDaySummaryEnabled = true,
                        smartFollowUpEnabled = true,
                        smartFollowUpDelayMinutes = 30,
                        weeklyReportEnabled = true
                    ),
                    onEndOfDaySummaryChange = {},
                    onSmartFollowUpChange = {},
                    onSmartFollowUpDelayChange = {},
                    onWeeklyReportChange = {}
                )
            }
        }
    }

    @Test
    fun onboarding_1() {
        capture {
            OnboardingContent(
                profile = UserScheduleProfile(),
                onProfileChange = {},
                notificationPermissionGranted = false,
                exactAlarmPermissionGranted = false,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onComplete = {},
                initialPage = 0
            )
        }
    }

    @Test
    fun onboarding_2() {
        capture {
            OnboardingContent(
                profile = UserScheduleProfile(userName = "Deniz"),
                onProfileChange = {},
                notificationPermissionGranted = false,
                exactAlarmPermissionGranted = false,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onComplete = {},
                initialPage = 1
            )
        }
    }

    @Test
    fun onboarding_3() {
        capture(screenHeight = 3100) {
            OnboardingContent(
                profile = UserScheduleProfile(
                    userName = "Deniz",
                    wakeTime = "07:30",
                    sleepTime = "23:30",
                    works = true,
                    workStart = "09:00",
                    workEnd = "18:00"
                ),
                onProfileChange = {},
                notificationPermissionGranted = false,
                exactAlarmPermissionGranted = false,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onComplete = {},
                initialPage = 2
            )
        }
    }

    @Test
    fun onboarding_4() {
        capture {
            OnboardingContent(
                profile = UserScheduleProfile(userName = "Deniz"),
                onProfileChange = {},
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = false,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onComplete = {},
                initialPage = 3
            )
        }
    }

    @Test
    fun today_badge_celebration() {
        capture {
            TodayContent(
                state = sampleTodayState().copy(
                    greeting = "İyi akşamlar, Deniz",
                    currentStreak = 7,
                    celebrationBadge = BadgeDefinition.STREAK_7
                ),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun stats_badges() {
        capture(screenHeight = 2500) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                BadgesSectionCard(badges = sampleBadges())
            }
        }
    }

    @Test
    fun settings_profile() {
        capture {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                SettingsProfileCard(
                    settings = UserSettings(
                        appTheme = AppTheme.GRAFIT,
                        accentColor = AccentColor.NANE,
                        userName = "Deniz",
                        wakeTime = "07:30",
                        sleepTime = "23:30",
                        works = true,
                        workStart = "09:00",
                        workEnd = "18:00"
                    ),
                    onSaveName = {},
                    onUpdateSchedule = {},
                    onRequestRegenerate = {}
                )
            }
        }
    }

    @Test
    fun launcher_icon() {
        capture(screenWidth = 512, screenHeight = 512) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundGrafit),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "Gelişiyorum uygulama ikonu",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    @Test
    fun today_note_delivered() {
        capture {
            TodayContent(
                state = sampleTodayState().copy(
                    greeting = "Günaydın, Deniz",
                    showNotesOnToday = true,
                    dueFutureNotes = listOf(
                        FutureNote(
                            id = 10,
                            text = "Üç ay önce bu rutine başladığında çok tereddütlüydün. Bugün geldiğin noktayla gurur duy, küçük adımlar gerçekten birikiyor.",
                            createdAt = epochMs(2026, 1, 15),
                            deliverOn = "2026-04-15",
                            delivered = true,
                            favorite = true
                        ),
                        FutureNote(
                            id = 11,
                            text = "Kendine karşı nazik ol; kusursuz olmak değil, devam etmek önemli.",
                            createdAt = epochMs(2026, 3, 15),
                            deliverOn = "2026-04-15",
                            delivered = true,
                            favorite = false
                        )
                    ),
                    rotationFutureNotes = emptyList()
                ),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_note_rotation() {
        capture {
            TodayContent(
                state = sampleTodayState().copy(
                    greeting = "Günaydın, Deniz",
                    showNotesOnToday = true,
                    dueFutureNotes = emptyList(),
                    rotationFutureNotes = listOf(
                        FutureNote(
                            id = 1,
                            text = "Zorlandığın bir günde sadece ilk 10 dakikayı başlat. Gerisi hep kendiliğinden geliyor.",
                            createdAt = epochMs(2026, 3, 28),
                            deliverOn = null,
                            delivered = false,
                            favorite = true
                        )
                    )
                ),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun today_note_empty() {
        capture {
            TodayContent(
                state = sampleTodayState().copy(
                    greeting = "Günaydın, Deniz",
                    showNotesOnToday = true,
                    dueFutureNotes = emptyList(),
                    rotationFutureNotes = emptyList()
                ),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun note_compose_sheet() {
        capture {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                NoteComposeSheetContent(
                    initialNote = null,
                    todayDate = LocalDate.of(2026, 4, 15),
                    initialTextDraft = "Bugün kendimi gerçekten dinç ve odaklı hissettim. Zor bir haftaya denk gelirsen bu anı hatırla; ritmini tekrar kurabilirsin.",
                    initialDeliveryOption = NoteDeliveryOption.ONE_MONTH,
                    onSave = {}
                )
            }
        }
    }

    @Test
    fun today_all_done() {
        capture {
            TodayContent(
                state = sampleTodayAllCompletedState().copy(
                    greeting = "İyi akşamlar, Deniz",
                    showNotesOnToday = true,
                    rotationFutureNotes = sampleRotationNotes(),
                    celebratedDate = "2026-04-15"
                ),
                notificationPermissionGranted = true,
                exactAlarmPermissionGranted = true,
                onRequestNotificationPermission = {},
                onOpenExactAlarmSettings = {},
                onToggleTask = { _, _ -> },
                onLogWorkHours = { _, _ -> }
            )
        }
    }

    @Test
    fun routine_custom_task_sheet() {
        capture(screenHeight = 3350) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                EditItemSheetContent(
                    initialItem = RoutineItem(
                        id = 0,
                        title = "2 litre su iç",
                        category = Category.KENDI,
                        hour = 11,
                        minute = 0,
                        enabled = true,
                        daysMask = RoutineItem.ALL_DAYS_MASK,
                        note = "Her saat başı bir bardak",
                        customIcon = "water",
                        customColor = "blue"
                    ),
                    onSave = {},
                    initialCategory = Category.KENDI
                )
            }
        }
    }

    @Test
    fun routine_with_custom_task() {
        val customTasks = listOf(
            RoutineItem(
                id = 101,
                title = "2 litre su iç",
                category = Category.KENDI,
                hour = 11,
                minute = 0,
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
            )
        )
        val base = sampleRoutineState()
        val withCustom = RoutineUiState(
            isLoading = false,
            groupedRoutines = listOf(Category.KENDI to customTasks) + base.groupedRoutines,
            totalCount = base.totalCount + customTasks.size
        )
        capture {
            RoutineContent(
                state = withCustom,
                onSaveRoutine = {},
                onToggleEnabled = { _, _ -> },
                onUpdateTime = { _, _, _ -> },
                onDeleteRoutine = {},
                onResetToDefaults = {}
            )
        }
    }

    @Test
    fun settings_notes() {
        val sampleDate = LocalDate.of(2026, 4, 15)
        capture {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsNotesCard(
                    settings = UserSettings(
                        appTheme = AppTheme.GRAFIT,
                        accentColor = AccentColor.NANE,
                        wakeTime = "07:30",
                        showNotesOnToday = true,
                        morningNoteNotificationEnabled = true
                    ),
                    notes = sampleAllFutureNotes(),
                    todayDate = sampleDate,
                    onShowNotesOnTodayChange = {},
                    onMorningNoteNotificationChange = {},
                    onOpenMyNotes = {}
                )
            }
        }
    }

    @Test
    fun my_notes_sheet() {
        val sampleDate = LocalDate.of(2026, 4, 15)
        capture {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                MyNotesSheetContent(
                    notes = sampleAllFutureNotes(),
                    todayDate = sampleDate,
                    onComposeNewNote = {},
                    onToggleFavorite = {},
                    onEditNote = {},
                    onDeleteNote = {}
                )
            }
        }
    }

    @Test
    fun intro_overlay_mid() {
        capture {
            IntroOverlay(
                accentColor = accentPalette(AccentColor.NANE, darkTheme = true).primary,
                onFinished = {},
                fixedProgress = 0.60f
            )
        }
    }

    private fun epochMs(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day)
            .atTime(10, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    private fun sampleRotationNotes(): List<FutureNote> = listOf(
        FutureNote(
            id = 1,
            text = "Zorlandığın bir günde sadece ilk 10 dakikayı başlat. Gerisi hep kendiliğinden geliyor.",
            createdAt = epochMs(2026, 3, 28),
            deliverOn = null,
            delivered = false,
            favorite = true
        )
    )

    private fun sampleAllFutureNotes(): List<FutureNote> = listOf(
        FutureNote(
            id = 1,
            text = "Zorlandığın bir günde sadece ilk 10 dakikayı başlat. Gerisi hep kendiliğinden geliyor.",
            createdAt = epochMs(2026, 3, 28),
            deliverOn = null,
            delivered = false,
            favorite = true
        ),
        FutureNote(
            id = 2,
            text = "Üç ay önce bu rutine başladığında çok tereddütlüydün. Bugün geldiğin noktayla gurur duy.",
            createdAt = epochMs(2026, 1, 15),
            deliverOn = "2026-04-15",
            delivered = true,
            favorite = false
        ),
        FutureNote(
            id = 3,
            text = "Her akşam kısa bir yürüyüş zihnini toparlıyor, yorgun olsan bile erteleme.",
            createdAt = epochMs(2026, 4, 4),
            deliverOn = null,
            delivered = false,
            favorite = false
        ),
        FutureNote(
            id = 4,
            text = "Sürpriz metin gizli kalmalı!",
            createdAt = epochMs(2026, 4, 12),
            deliverOn = "2026-05-15",
            delivered = false,
            favorite = false
        ),
        FutureNote(
            id = 5,
            text = "Yıl sonu sürpriz metni gizli kalmalı!",
            createdAt = epochMs(2026, 4, 14),
            deliverOn = "2027-04-15",
            delivered = false,
            favorite = false
        )
    )

    private fun sampleWeekDays(
        today: LocalDate,
        selectedDate: LocalDate,
        todayRatio: Float = 0.4f,
        hasTasksToday: Boolean = true
    ): List<WeekDayItem> {
        val ratios = listOf(0.6f, 0.7f, 0.8f, 0.9f, 1.0f, 0.8f, todayRatio)
        return (-6L..0L).mapIndexed { index, offset ->
            val d = today.plusDays(offset)
            val isToday = d == today
            WeekDayItem(
                date = d,
                shortDayName = DateUtils.turkishShortDayName(d.dayOfWeek),
                dayOfMonth = d.dayOfMonth,
                completionRatio = ratios[index],
                hasScheduledTasks = if (isToday) hasTasksToday else true,
                isToday = isToday,
                isSelected = d == selectedDate
            )
        }
    }

    private fun sampleRoutines(): List<RoutineItem> = listOf(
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
            hour = 15,
            minute = 30,
            type = RoutineType.WORK_LOG
        ),
        RoutineItem(
            id = 6,
            title = "Özel aktivite",
            category = Category.OZEL,
            hour = 16,
            minute = 30,
            enabled = false
        ),
        RoutineItem(
            id = 7,
            title = "Spor",
            category = Category.SPOR,
            hour = 18,
            minute = 0,
            daysMask = RoutineItem.WEEKDAYS_MASK
        ),
        RoutineItem(
            id = 8,
            title = "Akşam yemeği",
            category = Category.BESLENME,
            hour = 19,
            minute = 0
        ),
        RoutineItem(
            id = 9,
            title = "Kişisel gelişim (okuma / öğrenme)",
            category = Category.GELISIM,
            hour = 21,
            minute = 0
        ),
        RoutineItem(
            id = 10,
            title = "Kişisel bakım",
            category = Category.BAKIM,
            hour = 22,
            minute = 30
        )
    )

    private fun sampleTodayState(): TodayUiState {
        val sampleDate = LocalDate.of(2026, 4, 15)
        val dateStr = "2026-04-15"
        val routines = sampleRoutines().map { it.copy(enabled = true) }

        val completedIds = setOf(1, 2, 3, 5)
        val tasks = routines.map { item ->
            val log = when {
                item.type == RoutineType.WORK_LOG -> DailyLog(
                    date = dateStr,
                    itemId = item.id,
                    completed = true,
                    completedAt = 1_776_258_000_000L,
                    workHours = 6.5f
                )
                item.id in completedIds -> DailyLog(
                    date = dateStr,
                    itemId = item.id,
                    completed = true,
                    completedAt = 1_776_240_000_000L
                )
                else -> null
            }
            TodayTaskItem(
                routine = item,
                log = log,
                isNextUp = item.id == 4
            )
        }

        return TodayUiState(
            isLoading = false,
            todayDate = sampleDate,
            date = sampleDate,
            dateLabel = DateUtils.formatTurkishFullDate(sampleDate),
            greeting = "İyi günler",
            weekDays = sampleWeekDays(today = sampleDate, selectedDate = sampleDate, todayRatio = 0.4f),
            tasks = tasks,
            nextUpTask = tasks.first { it.isNextUp },
            nextUpRelativeTime = "45 dk sonra",
            completedCount = 4,
            totalCount = 10,
            currentStreak = 5,
            dailyWorkGoalHours = 8f,
            isMutedToday = false,
            hasAnyEnabledRoutines = true,
            rotationFutureNotes = sampleRotationNotes()
        )
    }

    private fun sampleTodayPastDayState(): TodayUiState {
        val today = LocalDate.of(2026, 4, 15)
        val yesterday = today.minusDays(1)
        val dateStr = "2026-04-14"
        val routines = sampleRoutines().map { it.copy(enabled = true) }
        val completedIds = setOf(1, 2, 3, 4, 5, 6, 7, 8)
        val tasks = routines.map { item ->
            val log = when {
                item.type == RoutineType.WORK_LOG -> DailyLog(
                    date = dateStr,
                    itemId = item.id,
                    completed = true,
                    completedAt = 1_776_171_600_000L,
                    workHours = 8f
                )
                item.id in completedIds -> DailyLog(
                    date = dateStr,
                    itemId = item.id,
                    completed = true,
                    completedAt = 1_776_150_000_000L
                )
                else -> null
            }
            TodayTaskItem(
                routine = item,
                log = log,
                isNextUp = false
            )
        }

        return TodayUiState(
            isLoading = false,
            todayDate = today,
            date = yesterday,
            dateLabel = DateUtils.formatTurkishFullDate(yesterday),
            greeting = "Dün",
            weekDays = sampleWeekDays(today = today, selectedDate = yesterday, todayRatio = 0.4f),
            tasks = tasks,
            nextUpTask = null,
            nextUpRelativeTime = null,
            completedCount = 8,
            totalCount = 10,
            currentStreak = 5,
            dailyWorkGoalHours = 8f,
            isMutedToday = false,
            hasAnyEnabledRoutines = true,
            rotationFutureNotes = sampleRotationNotes()
        )
    }

    private fun sampleTodayAllCompletedState(): TodayUiState {
        val sampleDate = LocalDate.of(2026, 4, 15)
        val dateStr = "2026-04-15"
        val routines = sampleRoutines().map { it.copy(enabled = true) }
        val tasks = routines.map { item ->
            TodayTaskItem(
                routine = item,
                log = DailyLog(
                    date = dateStr,
                    itemId = item.id,
                    completed = true,
                    completedAt = 1_776_265_000_000L,
                    workHours = if (item.type == RoutineType.WORK_LOG) 8.5f else null
                ),
                isNextUp = false
            )
        }

        return TodayUiState(
            isLoading = false,
            todayDate = sampleDate,
            date = sampleDate,
            dateLabel = DateUtils.formatTurkishFullDate(sampleDate),
            greeting = "İyi akşamlar",
            weekDays = sampleWeekDays(today = sampleDate, selectedDate = sampleDate, todayRatio = 1.0f),
            tasks = tasks,
            nextUpTask = null,
            nextUpRelativeTime = null,
            completedCount = 10,
            totalCount = 10,
            currentStreak = 6,
            dailyWorkGoalHours = 8f,
            isMutedToday = false,
            hasAnyEnabledRoutines = true,
            rotationFutureNotes = sampleRotationNotes()
        )
    }

    private fun sampleTodayEmptyState(): TodayUiState {
        val sampleDate = LocalDate.of(2026, 4, 15)
        return TodayUiState(
            isLoading = false,
            todayDate = sampleDate,
            date = sampleDate,
            dateLabel = DateUtils.formatTurkishFullDate(sampleDate),
            greeting = "Günaydın",
            weekDays = sampleWeekDays(
                today = sampleDate,
                selectedDate = sampleDate,
                todayRatio = 0f,
                hasTasksToday = false
            ),
            tasks = emptyList(),
            nextUpTask = null,
            nextUpRelativeTime = null,
            completedCount = 0,
            totalCount = 0,
            currentStreak = 5,
            dailyWorkGoalHours = 8f,
            isMutedToday = false,
            hasAnyEnabledRoutines = true,
            rotationFutureNotes = sampleRotationNotes()
        )
    }

    private fun sampleRoutineState(): RoutineUiState {
        val routines = sampleRoutines()
        val grouped = Category.entries.mapNotNull { category ->
            val list = routines.filter { it.category == category }
            if (list.isEmpty()) null else category to list
        }
        return RoutineUiState(
            isLoading = false,
            groupedRoutines = grouped,
            totalCount = routines.size
        )
    }

    private fun sampleMoodPoints(): List<MoodCompletionPoint> {
        val today = LocalDate.of(2026, 4, 15)
        val pcts = listOf(50, 60, 80, 70, 90, 80, 60, 70, 90, 100, 80, 70, 90, 90)
        val moods = listOf(3, 3, 4, null, 5, 4, 3, 4, 4, 5, 4, 3, 4, 5)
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

    private fun sampleHeatmapState(): MonthlyHeatmapState {
        val today = LocalDate.of(2026, 4, 15)
        val month = YearMonth.of(2026, 4)
        val ratios = listOf(
            0.9f, 0.7f, 1.0f, 0.4f, 0.8f, 0.0f, 0.6f,
            0.9f, 0.8f, 1.0f, 0.5f, 0.7f, 0.9f, 0.8f, 0.9f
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

    private fun sampleStatsState(): StatsUiState = StatsUiState(
        isLoading = false,
        currentStreak = 5,
        longestStreak = 12,
        weeklyCompletionAvg = 81,
        dailyCompletion = listOf(
            DayCompletionStat("Per", 60, 6, 10, isToday = false),
            DayCompletionStat("Cum", 70, 7, 10, isToday = false),
            DayCompletionStat("Cmt", 80, 8, 10, isToday = false),
            DayCompletionStat("Paz", 90, 9, 10, isToday = false),
            DayCompletionStat("Pzt", 100, 10, 10, isToday = false),
            DayCompletionStat("Sal", 80, 8, 10, isToday = false),
            DayCompletionStat("Çar", 90, 9, 10, isToday = true)
        ),
        dailyWorkHours = listOf(
            DayWorkStat("Per", 7.5f, isToday = false),
            DayWorkStat("Cum", 8.5f, isToday = false),
            DayWorkStat("Cmt", 4.5f, isToday = false),
            DayWorkStat("Paz", 3.0f, isToday = false),
            DayWorkStat("Pzt", 9.0f, isToday = false),
            DayWorkStat("Sal", 8.0f, isToday = false),
            DayWorkStat("Çar", 6.5f, isToday = true)
        ),
        averageWorkHours = 6.7f,
        workGoalHours = 8f,
        categoryStats = listOf(
            CategoryStat(Category.BESLENME, 19, 21, 90),
            CategoryStat(Category.IS, 12, 14, 86),
            CategoryStat(Category.HAREKET, 5, 7, 71),
            CategoryStat(Category.SPOR, 4, 5, 80),
            CategoryStat(Category.GELISIM, 6, 7, 86),
            CategoryStat(Category.BAKIM, 5, 7, 71)
        ),
        hasAnyRoutines = true,
        weeklySummary = WeeklySummaryData(
            completionPct = 81,
            previousWeekCompletionPct = 74,
            deltaPercentagePoints = 7,
            bestCategory = CategoryPerformance(Category.BESLENME, 19, 21, 90),
            weakestCategory = CategoryPerformance(Category.HAREKET, 5, 7, 71),
            averageWorkHours = 6.7f,
            averageMood = 4.2f,
            hasScheduledTasks = true
        ),
        heatmap = sampleHeatmapState(),
        moodCompletion14Days = sampleMoodPoints(),
        badges = sampleBadges()
    )

    private fun sampleBadges(): List<BadgeProgressItem> = BadgeEvaluator.buildProgressList(
        currentStreak = 12,
        totalCompletedTasks = 148,
        earnedBadges = mapOf(
            BadgeDefinition.STREAK_3.id to "2026-04-06",
            BadgeDefinition.STREAK_7.id to "2026-04-10",
            BadgeDefinition.TASKS_50.id to "2026-04-08"
        )
    )
}
