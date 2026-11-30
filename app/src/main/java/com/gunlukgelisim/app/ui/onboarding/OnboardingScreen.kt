package com.gunlukgelisim.app.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineScheduleGenerator
import com.gunlukgelisim.app.data.UserScheduleProfile
import com.gunlukgelisim.app.ui.components.drawGelisiyorumLogo
import com.gunlukgelisim.app.ui.components.findActivity
import com.gunlukgelisim.app.ui.components.openExactAlarmSettings
import com.gunlukgelisim.app.ui.components.openNotificationSettings
import com.gunlukgelisim.app.ui.components.rememberPermissionState
import com.gunlukgelisim.app.ui.components.rememberReduceMotion
import com.gunlukgelisim.app.ui.routine.RoutineTimePickerDialog
import kotlinx.coroutines.launch

private const val ONBOARDING_PAGE_COUNT = 4

private enum class OnboardingTimeField {
    WAKE,
    SLEEP,
    WORK_START,
    WORK_END
}

private val UserScheduleProfileSaver = listSaver<UserScheduleProfile, Any>(
    save = {
        listOf(
            it.userName,
            it.wakeTime,
            it.sleepTime,
            it.works,
            it.workStart,
            it.workEnd
        )
    },
    restore = {
        UserScheduleProfile(
            userName = it[0] as String,
            wakeTime = it[1] as String,
            sleepTime = it[2] as String,
            works = it[3] as Boolean,
            workStart = it[4] as String,
            workEnd = it[5] as String
        )
    }
)

@Composable
fun OnboardingScreen(
    onComplete: (UserScheduleProfile) -> Unit
) {
    val context = LocalContext.current
    var refreshTrigger by remember { mutableIntStateOf(0) }
    val permissionState = rememberPermissionState(refreshTrigger)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        refreshTrigger++
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val activity = context.findActivity()
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            if (!canAskAgain) {
                openNotificationSettings(context)
            }
        }
    }

    var profile by rememberSaveable(stateSaver = UserScheduleProfileSaver) {
        mutableStateOf(UserScheduleProfile())
    }

    OnboardingContent(
        profile = profile,
        onProfileChange = { profile = it },
        notificationPermissionGranted = permissionState.notificationGranted,
        exactAlarmPermissionGranted = permissionState.exactAlarmGranted,
        onRequestNotificationPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                openNotificationSettings(context)
            }
        },
        onOpenExactAlarmSettings = { openExactAlarmSettings(context) },
        onComplete = { onComplete(profile) }
    )
}

@Composable
internal fun OnboardingContent(
    profile: UserScheduleProfile,
    onProfileChange: (UserScheduleProfile) -> Unit,
    notificationPermissionGranted: Boolean,
    exactAlarmPermissionGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0
) {
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, ONBOARDING_PAGE_COUNT - 1),
        pageCount = { ONBOARDING_PAGE_COUNT }
    )
    val coroutineScope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    var activeTimeField by remember { mutableStateOf<OnboardingTimeField?>(null) }

    val goToPage: (Int) -> Unit = { target ->
        val clamped = target.coerceIn(0, ONBOARDING_PAGE_COUNT - 1)
        coroutineScope.launch {
            if (reduceMotion) {
                pagerState.scrollToPage(clamped)
            } else {
                pagerState.animateScrollToPage(
                    page = clamped,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Üst adım göstergesi
            OnboardingStepHeader(
                currentPage = pagerState.currentPage,
                pageCount = ONBOARDING_PAGE_COUNT,
                onBack = { goToPage(pagerState.currentPage - 1) }
            )

            // Sayfalar (kaydırma ve butonlarla geçiş)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                when (page) {
                    0 -> WelcomeStep()
                    1 -> NameStep(
                        userName = profile.userName,
                        onUserNameChange = { onProfileChange(profile.copy(userName = it)) },
                        onNext = { goToPage(2) },
                        onSkip = {
                            onProfileChange(profile.copy(userName = ""))
                            goToPage(2)
                        }
                    )
                    2 -> ScheduleStep(
                        profile = profile,
                        onToggleWorks = { onProfileChange(profile.copy(works = it)) },
                        onPickTime = { activeTimeField = it }
                    )
                    else -> PermissionsStep(
                        notificationPermissionGranted = notificationPermissionGranted,
                        exactAlarmPermissionGranted = exactAlarmPermissionGranted,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenExactAlarmSettings = onOpenExactAlarmSettings
                    )
                }
            }

            // Alt ileri/geri buton çubuğu
            OnboardingBottomBar(
                currentPage = pagerState.currentPage,
                onBack = { goToPage(pagerState.currentPage - 1) },
                onNext = {
                    if (pagerState.currentPage < ONBOARDING_PAGE_COUNT - 1) {
                        goToPage(pagerState.currentPage + 1)
                    } else {
                        onComplete()
                    }
                }
            )
        }
    }

    activeTimeField?.let { field ->
        val (currentStr, fallbackH, fallbackM) = when (field) {
            OnboardingTimeField.WAKE -> Triple(profile.wakeTime, 7, 30)
            OnboardingTimeField.SLEEP -> Triple(profile.sleepTime, 23, 30)
            OnboardingTimeField.WORK_START -> Triple(profile.workStart, 9, 0)
            OnboardingTimeField.WORK_END -> Triple(profile.workEnd, 18, 0)
        }
        val (initHour, initMinute) = RoutineScheduleGenerator.parseTime(
            currentStr,
            fallbackH,
            fallbackM
        )
        RoutineTimePickerDialog(
            initialHour = initHour,
            initialMinute = initMinute,
            onDismiss = { activeTimeField = null },
            onConfirm = { pickedHour, pickedMinute ->
                val formatted = RoutineScheduleGenerator.formatTime(pickedHour, pickedMinute)
                val updated = when (field) {
                    OnboardingTimeField.WAKE -> profile.copy(wakeTime = formatted)
                    OnboardingTimeField.SLEEP -> profile.copy(sleepTime = formatted)
                    OnboardingTimeField.WORK_START -> profile.copy(workStart = formatted)
                    OnboardingTimeField.WORK_END -> profile.copy(workEnd = formatted)
                }
                onProfileChange(updated)
                activeTimeField = null
            }
        )
    }
}

@Composable
private fun OnboardingStepHeader(
    currentPage: Int,
    pageCount: Int,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentPage > 0) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Geri",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(36.dp))
            }

            Text(
                text = "${currentPage + 1} / $pageCount",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.size(36.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val reduceMotion = rememberReduceMotion()
            repeat(pageCount) { index ->
                val filled = index <= currentPage
                val barColor by animateColorAsState(
                    targetValue = if (filled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    animationSpec = tween(if (reduceMotion) 0 else 220, easing = FastOutSlowInEasing),
                    label = "step_bar_$index"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun OnboardingBottomBar(
    currentPage: Int,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val primaryLabel = when (currentPage) {
        0 -> "Başlayalım"
        ONBOARDING_PAGE_COUNT - 1 -> "Rutinimi oluştur"
        else -> "Devam et"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (currentPage > 0) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(0.42f)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Geri",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .weight(1f)
                .height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = primaryLabel,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Parçalı animasyonlu logo: 3 basamak sırayla alttan yükselir, ardından filiz yaprağı açılır (~900 ms)
        Surface(
            modifier = Modifier.size(124.dp),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedOnboardingLogo(
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(116.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Gelişiyorum",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Günlük rutinini senin ritmine göre kurar, küçük adımlarla kalıcı alışkanlıklar oluşturmanı sağlar.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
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
                WelcomeFeatureRow(
                    icon = Icons.Rounded.NotificationsActive,
                    text = "Rutinini hatırlatır"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                WelcomeFeatureRow(
                    icon = Icons.Rounded.BarChart,
                    text = "İlerlemeni gösterir"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                WelcomeFeatureRow(
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    text = "Her gün bir adım ileri"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AnimatedOnboardingLogo(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val timeline = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            timeline.snapTo(1f)
        } else if (timeline.value < 1f) {
            timeline.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 900, easing = LinearEasing)
            )
        }
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Gelişiyorum logosu"
        }
    ) {
        val t = timeline.value

        fun phase(startMs: Float, durationMs: Float): Float {
            if (reduceMotion || t >= 1f) return 1f
            val raw = ((t * 900f - startMs) / durationMs).coerceIn(0f, 1f)
            return FastOutSlowInEasing.transform(raw)
        }

        drawGelisiyorumLogo(
            tint = tint,
            bar1ScaleY = phase(0f, 260f),
            bar2ScaleY = phase(150f, 280f),
            bar3ScaleY = phase(300f, 300f),
            leafScale = phase(560f, 340f)
        )
    }
}

@Composable
private fun WelcomeFeatureRow(
    icon: ImageVector,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun NameStep(
    userName: String,
    onUserNameChange: (String) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PersonOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Seni tanıyalım",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Sana nasıl hitap edelim?",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedTextField(
            value = userName,
            onValueChange = { if (it.length <= 32) onUserNameChange(it) },
            label = { Text("Adın (isteğe bağlı)") },
            placeholder = { Text("Örn. Deniz") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            trailingIcon = if (userName.isNotEmpty()) {
                {
                    IconButton(onClick = { onUserNameChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Temizle"
                        )
                    }
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { onNext() }),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Adını yalnızca cihazında saklarız. İstersen bu adımı atlayabilir ya da daha sonra Ayarlar'dan değiştirebilirsin.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(onClick = onSkip) {
            Text(
                text = "Şimdilik atla",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun ScheduleStep(
    profile: UserScheduleProfile,
    onToggleWorks: (Boolean) -> Unit,
    onPickTime: (OnboardingTimeField) -> Unit
) {
    val previewRoutines = remember(profile) {
        RoutineScheduleGenerator.buildRoutines(profile)
    }
    val enabledCount = previewRoutines.count { it.enabled }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Günün düzeni",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Uyku ve çalışma saatlerine göre rutinini otomatik hesaplayalım.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Kalkış ve yatış saatleri
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Uyku düzeni",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ScheduleTimeTile(
                        label = "Kalkış",
                        time = profile.wakeTime,
                        icon = Icons.Rounded.WbSunny,
                        onClick = { onPickTime(OnboardingTimeField.WAKE) },
                        modifier = Modifier.weight(1f)
                    )
                    ScheduleTimeTile(
                        label = "Yatış",
                        time = profile.sleepTime,
                        icon = Icons.Rounded.Bedtime,
                        onClick = { onPickTime(OnboardingTimeField.SLEEP) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Çalışma / okul durumu
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Çalışıyor musun / okuyor musun?",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = profile.works,
                        onCheckedChange = onToggleWorks
                    )
                }

                if (profile.works) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ScheduleTimeTile(
                            label = "Başlangıç",
                            time = profile.workStart,
                            icon = Icons.Rounded.Schedule,
                            onClick = { onPickTime(OnboardingTimeField.WORK_START) },
                            modifier = Modifier.weight(1f)
                        )
                        ScheduleTimeTile(
                            label = "Bitiş",
                            time = profile.workEnd,
                            icon = Icons.Rounded.Schedule,
                            onClick = { onPickTime(OnboardingTimeField.WORK_END) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        text = "İş görevleri kapalı oluşturulur; istersen daha sonra Rutin ekranından açabilirsin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Canlı önizleme: 10 görev saatleriyle
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Oluşacak rutinin",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (enabledCount == previewRoutines.size) {
                            "${previewRoutines.size} görev"
                        } else {
                            "$enabledCount aktif · ${previewRoutines.size - enabledCount} kapalı"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    previewRoutines.forEach { item ->
                        RoutinePreviewRow(item = item)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ScheduleTimeTile(
    label: String,
    time: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = time,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun RoutinePreviewRow(item: RoutineItem) {
    val catColor = item.displayThemedColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.enabled) 1f else 0.48f)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(catColor)
        )

        Text(
            text = item.formattedTime(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (item.enabled) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )

        Text(
            text = item.title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (!item.enabled) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "Kapalı",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PermissionsStep(
    notificationPermissionGranted: Boolean,
    exactAlarmPermissionGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Hatırlatma izinleri",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Rutin saatlerinde gecikmeden haber verebilmek için bu iki izin önemli.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        PermissionCard(
            icon = Icons.Rounded.NotificationsActive,
            title = "Bildirim izni",
            description = "Rutin saatlerinde hatırlatma alabilmen ve bildirim üzerinden tek dokunuşla tamamlayabilmen için gerekli.",
            granted = notificationPermissionGranted,
            buttonText = "İzin ver",
            onAction = onRequestNotificationPermission
        )

        PermissionCard(
            icon = Icons.Rounded.Alarm,
            title = "Kesin alarm izni",
            description = "Hatırlatmaların pil tasarrufu nedeniyle gecikmeden tam belirlediğin dakikada gelmesini sağlar.",
            granted = exactAlarmPermissionGranted,
            buttonText = "Ayarlara git",
            onAction = onOpenExactAlarmSettings
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "İzin vermeden de uygulamayı kullanabilir, istediğin zaman Ayarlar ekranından açabilirsin.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
