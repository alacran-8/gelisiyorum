package com.gunlukgelisim.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gunlukgelisim.app.data.UserSettings
import com.gunlukgelisim.app.notify.NotificationHelper
import com.gunlukgelisim.app.ui.components.rememberReduceMotion
import com.gunlukgelisim.app.ui.onboarding.OnboardingScreen
import com.gunlukgelisim.app.ui.routine.RoutineScreen
import com.gunlukgelisim.app.ui.routine.RoutineViewModel
import com.gunlukgelisim.app.ui.settings.SettingsScreen
import com.gunlukgelisim.app.ui.settings.SettingsViewModel
import com.gunlukgelisim.app.ui.splash.IntroOverlay
import com.gunlukgelisim.app.ui.stats.StatsScreen
import com.gunlukgelisim.app.ui.stats.StatsViewModel
import com.gunlukgelisim.app.ui.theme.GunlukGelisimTheme
import com.gunlukgelisim.app.ui.theme.accentPalette
import com.gunlukgelisim.app.ui.today.TodayScreen
import com.gunlukgelisim.app.ui.today.TodayViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal enum class AppTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    TODAY("today", "Bugün", Icons.Rounded.Today),
    ROUTINE("routine", "Rutin", Icons.Rounded.CalendarMonth),
    STATS("stats", "İstatistik", Icons.Rounded.BarChart),
    SETTINGS("settings", "Ayarlar", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {

    private val pendingWorkLogItemId = MutableStateFlow<Int?>(null)
    private val pendingTabRoute = MutableStateFlow<String?>(null)
    private val pendingOpenMoodCard = MutableStateFlow(false)
    private val splashIconSizePx = MutableStateFlow<Int?>(null)
    private val introDismissSignal = MutableStateFlow(false)

    @Volatile
    private var settingsReady: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as GunlukGelisimApp
        val showIntroOnColdStart = !app.introConsumed &&
            isNormalLauncherColdStart(intent, savedInstanceState) &&
            !isSystemReduceMotionEnabled()
        app.introConsumed = true

        extractIntentExtras(intent)

        splashScreen.setKeepOnScreenCondition { !settingsReady }
        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            runCatching {
                val iconWidth = splashViewProvider.iconView.width
                if (iconWidth > 0) {
                    splashIconSizePx.value = iconWidth
                }
            }
            splashViewProvider.remove()
        }

        val container = app.container

        setContent {
            val loadedSettings by container.settingsStore.settingsFlow
                .collectAsStateWithLifecycle(initialValue = null)

            LaunchedEffect(loadedSettings) {
                if (loadedSettings != null) {
                    settingsReady = true
                }
            }

            val settings = loadedSettings ?: UserSettings()
            val workLogRequest by pendingWorkLogItemId.collectAsStateWithLifecycle()
            val tabRequest by pendingTabRoute.collectAsStateWithLifecycle()
            val moodCardRequest by pendingOpenMoodCard.collectAsStateWithLifecycle()
            val measuredSplashIconPx by splashIconSizePx.collectAsStateWithLifecycle()
            val dismissIntro by introDismissSignal.collectAsStateWithLifecycle()
            val reduceMotion = rememberReduceMotion()
            val coroutineScope = rememberCoroutineScope()
            var showIntro by remember { mutableStateOf(showIntroOnColdStart) }

            LaunchedEffect(dismissIntro, reduceMotion) {
                if (dismissIntro || reduceMotion) {
                    showIntro = false
                }
            }

            GunlukGelisimTheme(
                appTheme = settings.appTheme,
                accentColor = settings.accentColor,
                dynamicColor = settings.dynamicColor
            ) {
                if (loadedSettings == null) {
                    return@GunlukGelisimTheme
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (!settings.onboardingCompleted) {
                        OnboardingScreen(
                            onComplete = { profile ->
                                coroutineScope.launch {
                                    container.repository.completeOnboarding(profile)
                                }
                            }
                        )
                    } else {
                        MainAppShell(
                            container = container,
                            pendingWorkLogItemId = workLogRequest,
                            onConsumeWorkLogRequest = { pendingWorkLogItemId.value = null },
                            pendingTabRoute = tabRequest,
                            onConsumeTabRequest = { pendingTabRoute.value = null },
                            pendingOpenMoodCard = moodCardRequest,
                            onConsumeMoodCardRequest = { pendingOpenMoodCard.value = false }
                        )
                    }

                    if (showIntro && !reduceMotion) {
                        val density = LocalDensity.current
                        val introLogoSize = measuredSplashIconPx
                            ?.let { with(density) { it.toDp() } }
                            ?: 288.dp
                        val introAccentColor = if (settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            dynamicDarkColorScheme(this@MainActivity).primary
                        } else {
                            accentPalette(settings.accentColor, darkTheme = true).primary
                        }
                        IntroOverlay(
                            accentColor = introAccentColor,
                            logoSize = introLogoSize,
                            onFinished = { showIntro = false }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        introDismissSignal.value = true
        extractIntentExtras(intent)
    }

    private fun isNormalLauncherColdStart(intent: Intent?, savedInstanceState: Bundle?): Boolean {
        if (savedInstanceState != null) return false
        if (intent == null) return false
        val isLauncher = intent.action == Intent.ACTION_MAIN &&
            intent.hasCategory(Intent.CATEGORY_LAUNCHER)
        val hasDeepLinkExtra =
            intent.getIntExtra(NotificationHelper.EXTRA_OPEN_WORK_LOG_ITEM_ID, -1) > 0 ||
                !intent.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB).isNullOrBlank() ||
                intent.getBooleanExtra(NotificationHelper.EXTRA_OPEN_MOOD_CARD, false)
        return isLauncher && !hasDeepLinkExtra
    }

    private fun isSystemReduceMotionEnabled(): Boolean = runCatching {
        Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }.getOrDefault(false)

    private fun extractIntentExtras(intent: Intent?) {
        if (intent == null) return
        val itemId = intent.getIntExtra(NotificationHelper.EXTRA_OPEN_WORK_LOG_ITEM_ID, -1)
        if (itemId > 0) {
            pendingWorkLogItemId.value = itemId
            intent.removeExtra(NotificationHelper.EXTRA_OPEN_WORK_LOG_ITEM_ID)
        }
        val openTab = intent.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB)
        if (!openTab.isNullOrBlank()) {
            pendingTabRoute.value = openTab
            intent.removeExtra(NotificationHelper.EXTRA_OPEN_TAB)
        }
        if (intent.getBooleanExtra(NotificationHelper.EXTRA_OPEN_MOOD_CARD, false)) {
            pendingOpenMoodCard.value = true
            intent.removeExtra(NotificationHelper.EXTRA_OPEN_MOOD_CARD)
        }
    }
}

@Composable
private fun MainAppShell(
    container: GunlukGelisimApp.AppContainer,
    pendingWorkLogItemId: Int?,
    onConsumeWorkLogRequest: () -> Unit,
    pendingTabRoute: String?,
    onConsumeTabRequest: () -> Unit,
    pendingOpenMoodCard: Boolean,
    onConsumeMoodCardRequest: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val todayViewModel: TodayViewModel = viewModel(
        factory = TodayViewModel.factory(container.repository)
    )
    val routineViewModel: RoutineViewModel = viewModel(
        factory = RoutineViewModel.factory(container.repository)
    )
    val statsViewModel: StatsViewModel = viewModel(
        factory = StatsViewModel.factory(container.repository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(container.repository)
    )

    val navigateToTab: (AppTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Çalışma saati bildirimine/widget/kutucuğa tıklandığında Bugün sekmesine yönlendir
    LaunchedEffect(pendingWorkLogItemId) {
        if (pendingWorkLogItemId != null) {
            todayViewModel.returnToToday()
            navigateToTab(AppTab.TODAY)
        }
    }

    // Bildirimden belirli bir sekmeye (örn. Haftalık rapor -> İstatistik) yönlendirme
    LaunchedEffect(pendingTabRoute) {
        val targetRoute = pendingTabRoute ?: return@LaunchedEffect
        val targetTab = AppTab.entries.firstOrNull { it.route == targetRoute }
        if (targetTab != null) {
            navigateToTab(targetTab)
        }
        onConsumeTabRequest()
    }

    // Gün sonu "Günü değerlendir" aksiyonu -> Bugün sekmesi + ruh hali kartı
    LaunchedEffect(pendingOpenMoodCard) {
        if (pendingOpenMoodCard) {
            todayViewModel.returnToToday()
            navigateToTab(AppTab.TODAY)
        }
    }

    val selectedTab = AppTab.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    } ?: AppTab.TODAY

    val reduceMotion = rememberReduceMotion()

    MainScaffoldShell(
        selectedTab = selectedTab,
        onSelectTab = navigateToTab
    ) {
        NavHost(
            navController = navController,
            startDestination = AppTab.TODAY.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                if (reduceMotion) {
                    EnterTransition.None
                } else {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = 210,
                            delayMillis = 90,
                            easing = FastOutSlowInEasing
                        )
                    ) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(
                            durationMillis = 210,
                            delayMillis = 90,
                            easing = FastOutSlowInEasing
                        )
                    )
                }
            },
            exitTransition = {
                if (reduceMotion) {
                    ExitTransition.None
                } else {
                    fadeOut(
                        animationSpec = tween(
                            durationMillis = 90,
                            easing = FastOutSlowInEasing
                        )
                    )
                }
            },
            popEnterTransition = {
                if (reduceMotion) {
                    EnterTransition.None
                } else {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = 210,
                            delayMillis = 90,
                            easing = FastOutSlowInEasing
                        )
                    ) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(
                            durationMillis = 210,
                            delayMillis = 90,
                            easing = FastOutSlowInEasing
                        )
                    )
                }
            },
            popExitTransition = {
                if (reduceMotion) {
                    ExitTransition.None
                } else {
                    fadeOut(
                        animationSpec = tween(
                            durationMillis = 90,
                            easing = FastOutSlowInEasing
                        )
                    )
                }
            }
        ) {
            composable(AppTab.TODAY.route) {
                TodayScreen(
                    viewModel = todayViewModel,
                    pendingWorkLogItemId = pendingWorkLogItemId,
                    onConsumeWorkLogRequest = onConsumeWorkLogRequest,
                    pendingOpenMoodCard = pendingOpenMoodCard,
                    onConsumeMoodCardRequest = onConsumeMoodCardRequest,
                    onNavigateToRoutine = { navigateToTab(AppTab.ROUTINE) }
                )
            }
            composable(AppTab.ROUTINE.route) {
                RoutineScreen(viewModel = routineViewModel)
            }
            composable(AppTab.STATS.route) {
                StatsScreen(
                    viewModel = statsViewModel,
                    onEditDateInToday = { date ->
                        todayViewModel.selectDate(date)
                        navigateToTab(AppTab.TODAY)
                    }
                )
            }
            composable(AppTab.SETTINGS.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}

@Composable
internal fun MainScaffoldShell(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content()
        }
    }
}
