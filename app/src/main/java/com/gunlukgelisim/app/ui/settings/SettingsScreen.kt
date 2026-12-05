package com.gunlukgelisim.app.ui.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import android.widget.Toast
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gunlukgelisim.app.BuildConfig
import com.gunlukgelisim.app.data.AccentColor
import com.gunlukgelisim.app.data.AppTheme
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.FutureNote
import com.gunlukgelisim.app.data.FutureNoteSelector
import com.gunlukgelisim.app.data.RoutineScheduleGenerator
import com.gunlukgelisim.app.data.SettingsStore
import com.gunlukgelisim.app.data.UserScheduleProfile
import com.gunlukgelisim.app.data.UserSettings
import com.gunlukgelisim.app.notify.AlarmScheduler
import com.gunlukgelisim.app.notify.NotificationHelper
import com.gunlukgelisim.app.ui.components.NoteComposeBottomSheet
import com.gunlukgelisim.app.ui.components.openExactAlarmSettings
import com.gunlukgelisim.app.ui.components.openNotificationSettings
import com.gunlukgelisim.app.ui.components.rememberPermissionState
import com.gunlukgelisim.app.ui.routine.RoutineTimePickerDialog
import com.gunlukgelisim.app.ui.theme.BackgroundGrafit
import com.gunlukgelisim.app.ui.theme.BackgroundLight
import com.gunlukgelisim.app.ui.theme.BackgroundSiyah
import com.gunlukgelisim.app.ui.theme.LocalIsDarkTheme
import com.gunlukgelisim.app.ui.theme.OnSurfaceGrafit
import com.gunlukgelisim.app.ui.theme.OnSurfaceLight
import com.gunlukgelisim.app.ui.theme.OnSurfaceVariantGrafit
import com.gunlukgelisim.app.ui.theme.OnSurfaceVariantLight
import com.gunlukgelisim.app.ui.theme.OutlineVariantLight
import com.gunlukgelisim.app.ui.theme.SurfaceContainerGrafit
import com.gunlukgelisim.app.ui.theme.SurfaceContainerLowLight
import com.gunlukgelisim.app.ui.theme.SurfaceContainerSiyah
import com.gunlukgelisim.app.ui.theme.SurfaceVariantGrafit
import com.gunlukgelisim.app.ui.theme.SurfaceVariantLight
import com.gunlukgelisim.app.ui.theme.SurfaceVariantSiyah
import com.gunlukgelisim.app.ui.theme.accentPalette
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val futureNotes by viewModel.futureNotes.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissionState = rememberPermissionState()

    SettingsContent(
        settings = settings,
        futureNotes = futureNotes,
        notificationPermissionGranted = permissionState.notificationGranted,
        exactAlarmPermissionGranted = permissionState.exactAlarmGranted,
        supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        versionName = BuildConfig.VERSION_NAME,
        onAppThemeChange = viewModel::setAppTheme,
        onAccentColorChange = viewModel::setAccentColor,
        onDynamicColorChange = viewModel::setDynamicColor,
        onDailyWorkGoalChange = viewModel::setDailyWorkGoalHours,
        onEndOfDaySummaryChange = viewModel::setEndOfDaySummaryEnabled,
        onSmartFollowUpChange = viewModel::setSmartFollowUpEnabled,
        onSmartFollowUpDelayChange = viewModel::setSmartFollowUpDelayMinutes,
        onWeeklyReportChange = viewModel::setWeeklyReportEnabled,
        onUpdateUserName = viewModel::updateUserName,
        onSaveScheduleProfile = viewModel::saveScheduleProfile,
        onRegenerateRoutineFromProfile = viewModel::regenerateRoutinesFromProfile,
        onShowNotesOnTodayChange = viewModel::setShowNotesOnToday,
        onMorningNoteNotificationChange = viewModel::setMorningNoteNotificationEnabled,
        onSaveFutureNote = viewModel::saveFutureNote,
        onDeleteFutureNote = viewModel::deleteFutureNote,
        onRestoreFutureNote = viewModel::restoreFutureNote,
        onToggleFutureNoteFavorite = viewModel::toggleFutureNoteFavorite,
        onOpenNotificationSettings = { openNotificationSettings(context) },
        onOpenExactAlarmSettings = { openExactAlarmSettings(context) },
        onSendTestNotification = { NotificationHelper.showTestNotification(context) },
        onResetToDefaults = viewModel::resetToDefaults,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsContent(
    settings: UserSettings,
    notificationPermissionGranted: Boolean,
    exactAlarmPermissionGranted: Boolean,
    supportsDynamicColor: Boolean,
    versionName: String,
    onAppThemeChange: (AppTheme) -> Unit,
    onAccentColorChange: (AccentColor) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onDailyWorkGoalChange: (Float) -> Unit,
    onEndOfDaySummaryChange: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onSendTestNotification: () -> Boolean,
    onResetToDefaults: () -> Unit,
    modifier: Modifier = Modifier,
    futureNotes: List<FutureNote> = emptyList(),
    onSmartFollowUpChange: (Boolean) -> Unit = {},
    onSmartFollowUpDelayChange: (Int) -> Unit = {},
    onWeeklyReportChange: (Boolean) -> Unit = {},
    onUpdateUserName: (String) -> Unit = {},
    onSaveScheduleProfile: (UserScheduleProfile) -> Unit = {},
    onRegenerateRoutineFromProfile: (UserScheduleProfile) -> Unit = {},
    onShowNotesOnTodayChange: (Boolean) -> Unit = {},
    onMorningNoteNotificationChange: (Boolean) -> Unit = {},
    onSaveFutureNote: (FutureNote) -> Unit = {},
    onDeleteFutureNote: (FutureNote) -> Unit = {},
    onRestoreFutureNote: (FutureNote) -> Unit = {},
    onToggleFutureNoteFavorite: (FutureNote) -> Unit = {},
    initialFirstVisibleItemIndex: Int = 0
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialFirstVisibleItemIndex
    )
    val coroutineScope = rememberCoroutineScope()
    val dynamicColorActive = settings.dynamicColor && supportsDynamicColor

    var showResetDialog by remember { mutableStateOf(false) }
    var showMyNotesSheet by remember { mutableStateOf(false) }
    var showNoteComposeSheet by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<FutureNote?>(null) }
    var pendingRegenerateProfile by remember { mutableStateOf<UserScheduleProfile?>(null) }

    val deleteNoteWithUndo: (FutureNote) -> Unit = { target ->
        onDeleteFutureNote(target)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Not silindi",
                actionLabel = "Geri al",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreFutureNote(target)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "settings_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Ayarlar",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tema, hedefler ve bildirim tercihlerini yönet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Profil
            item(key = "section_profile") {
                SettingsProfileCard(
                    settings = settings,
                    onSaveName = { name ->
                        onUpdateUserName(name)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("İsim kaydedildi")
                        }
                    },
                    onUpdateSchedule = onSaveScheduleProfile,
                    onRequestRegenerate = { profile ->
                        pendingRegenerateProfile = profile
                    }
                )
            }

            // Görünüm
            item(key = "section_appearance") {
                SettingsCard(title = "Görünüm") {
                    Text(
                        text = "Tema",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = AppTheme.entries,
                            key = { it.name }
                        ) { theme ->
                            ThemePreviewCard(
                                theme = theme,
                                accentColor = settings.accentColor,
                                dynamicColorActive = dynamicColorActive,
                                selected = settings.appTheme == theme,
                                onClick = { onAppThemeChange(theme) }
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (dynamicColorActive) 0.42f else 1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Vurgu rengi",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (dynamicColorActive) {
                                    "Material You etkin"
                                } else {
                                    settings.accentColor.displayName
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AccentColorRow(
                            selectedAccent = settings.accentColor,
                            enabled = !dynamicColorActive,
                            onSelectAccent = onAccentColorChange
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Material You dinamik renk",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = if (supportsDynamicColor) {
                                    "Duvar kağıdı renklerini uygulamaya yansıt"
                                } else {
                                    "Android 12 ve üzeri cihazlarda desteklenir"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = dynamicColorActive,
                            onCheckedChange = onDynamicColorChange,
                            enabled = supportsDynamicColor
                        )
                    }
                }
            }

            // Çalışma hedefi
            item(key = "section_goals") {
                SettingsCard(title = "Çalışma hedefi") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Günlük iş hedefi",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "${DateUtils.formatHoursTr(settings.dailyWorkGoalHours)} saat",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Slider(
                            value = settings.dailyWorkGoalHours.coerceIn(1f, 16f),
                            onValueChange = { raw ->
                                val stepped = (raw * 2f).roundToInt() / 2f
                                onDailyWorkGoalChange(stepped)
                            },
                            valueRange = 1f..16f,
                            steps = 29,
                            colors = SliderDefaults.colors(
                                activeTickColor = Color.Transparent,
                                inactiveTickColor = Color.Transparent
                            )
                        )
                    }
                }
            }

            // Bildirimler
            item(key = "section_notifications") {
                SettingsNotificationsCard(
                    settings = settings,
                    onEndOfDaySummaryChange = onEndOfDaySummaryChange,
                    onSmartFollowUpChange = onSmartFollowUpChange,
                    onSmartFollowUpDelayChange = onSmartFollowUpDelayChange,
                    onWeeklyReportChange = onWeeklyReportChange
                )
            }

            // Kendine notlar
            item(key = "section_notes") {
                SettingsNotesCard(
                    settings = settings,
                    notes = futureNotes,
                    onShowNotesOnTodayChange = onShowNotesOnTodayChange,
                    onMorningNoteNotificationChange = onMorningNoteNotificationChange,
                    onOpenMyNotes = { showMyNotesSheet = true }
                )
            }

            // İzinler
            item(key = "section_permissions") {
                SettingsCard(title = "İzin durumları") {
                    PermissionStatusRow(
                        title = "Bildirim izni",
                        granted = notificationPermissionGranted,
                        onOpenSettings = onOpenNotificationSettings
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    PermissionStatusRow(
                        title = "Kesin alarm izni",
                        granted = exactAlarmPermissionGranted,
                        onOpenSettings = onOpenExactAlarmSettings
                    )
                }
            }

            // Araçlar
            item(key = "section_tools") {
                SettingsCard(title = "Araçlar") {
                    FilledTonalButton(
                        onClick = {
                            val sent = onSendTestNotification()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    if (sent) {
                                        "Test bildirimi gönderildi"
                                    } else {
                                        "Bildirim izni kapalı olduğu için gönderilemedi"
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Test bildirimi gönder")
                    }

                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Varsayılan rutine sıfırla")
                    }
                }
            }

            // Uygulama sürümü
            item(key = "version_footer") {
                // Easter egg: sürüm satırına art arda 7 kez dokununca video açılır.
                val uriHandler = LocalUriHandler.current
                val context = LocalContext.current
                var tapCount by remember { mutableStateOf(0) }
                var lastTapAt by remember { mutableStateOf(0L) }
                var toast by remember { mutableStateOf<Toast?>(null) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Gelişiyorum",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Sürüm $versionName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                val now = System.currentTimeMillis()
                                tapCount = if (now - lastTapAt > 1500L) 1 else tapCount + 1
                                lastTapAt = now
                                val left = 7 - tapCount
                                toast?.cancel()
                                if (left <= 0) {
                                    tapCount = 0
                                    toast = null
                                    runCatching {
                                        uriHandler.openUri("https://youtube.com/shorts/h8OqbGRkLBE")
                                    }.onFailure {
                                        toast = Toast.makeText(
                                            context,
                                            "Bağlantı açılamadı",
                                            Toast.LENGTH_SHORT
                                        ).also { t -> t.show() }
                                    }
                                } else if (left <= 3) {
                                    toast = Toast.makeText(context, "$left adım kaldı...", Toast.LENGTH_SHORT)
                                        .also { it.show() }
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                    Text(
                        text = "Geliştirici: Dılşad Şeker",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clickable {
                                runCatching { uriHandler.openUri("https://alacran.vercel.app") }.onFailure {
                                    Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }

            item(key = "settings_bottom") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Varsayılan rutine sıfırla") },
            text = {
                Text("Mevcut tüm görevler silinecek ve başlangıçtaki 10 varsayılan rutin görevi yeniden kurulacak. Tüm geçmiş kayıtların, serin ve istatistiklerin de silinecek. Devam etmek istiyor musun?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetToDefaults()
                        showResetDialog = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Varsayılan rutin geri yüklendi")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Sıfırla")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    pendingRegenerateProfile?.let { targetProfile ->
        AlertDialog(
            onDismissRequest = { pendingRegenerateProfile = null },
            title = { Text("Rutini yeniden oluştur") },
            text = {
                Text("Mevcut varsayılan görevlerin saatleri ve durumları seçtiğin uyku ve çalışma düzenine göre güncellenecek; silinen varsayılan görevler geri eklenir. Kendi görevlerin ve geçmiş kayıtların silinmez. Devam etmek istiyor musun?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRegenerateRoutineFromProfile(targetProfile)
                        pendingRegenerateProfile = null
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Rutin saatlerin güncellendi")
                        }
                    }
                ) {
                    Text("Güncelle")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRegenerateProfile = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    if (showMyNotesSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMyNotesSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            MyNotesSheetContent(
                notes = futureNotes,
                onComposeNewNote = {
                    editingNote = null
                    showMyNotesSheet = false
                    showNoteComposeSheet = true
                },
                onToggleFavorite = onToggleFutureNoteFavorite,
                onEditNote = { note ->
                    editingNote = note
                    showMyNotesSheet = false
                    showNoteComposeSheet = true
                },
                onDeleteNote = deleteNoteWithUndo
            )
        }
    }

    if (showNoteComposeSheet) {
        NoteComposeBottomSheet(
            initialNote = editingNote,
            onDismiss = {
                showNoteComposeSheet = false
                editingNote = null
            },
            onSave = onSaveFutureNote
        )
    }
}

@Composable
private fun ThemePreviewCard(
    theme: AppTheme,
    accentColor: AccentColor,
    dynamicColorActive: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (selected) 2.dp else 1.dp

    val darkAccent = if (dynamicColorActive) {
        MaterialTheme.colorScheme.primary
    } else {
        accentPalette(accentColor, darkTheme = true).primary
    }
    val lightAccent = if (dynamicColorActive) {
        MaterialTheme.colorScheme.primary
    } else {
        accentPalette(accentColor, darkTheme = false).primary
    }

    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .width(92.dp)
            .height(126.dp)
            .clip(shape)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .semantics { contentDescription = "${theme.displayName} teması" }
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp))
        ) {
            when (theme) {
                AppTheme.GRAFIT -> ThemeMiniPreviewCanvas(
                    bgColor = BackgroundGrafit,
                    cardColor = SurfaceContainerGrafit,
                    cardBorderColor = null,
                    trackColor = SurfaceVariantGrafit,
                    linePrimaryColor = OnSurfaceGrafit.copy(alpha = 0.72f),
                    lineSecondaryColor = OnSurfaceVariantGrafit.copy(alpha = 0.55f),
                    accentColor = darkAccent
                )

                AppTheme.SIYAH -> ThemeMiniPreviewCanvas(
                    bgColor = BackgroundSiyah,
                    cardColor = SurfaceContainerSiyah,
                    cardBorderColor = null,
                    trackColor = SurfaceVariantSiyah,
                    linePrimaryColor = OnSurfaceGrafit.copy(alpha = 0.72f),
                    lineSecondaryColor = OnSurfaceVariantGrafit.copy(alpha = 0.55f),
                    accentColor = darkAccent
                )

                AppTheme.ACIK -> ThemeMiniPreviewCanvas(
                    bgColor = BackgroundLight,
                    cardColor = SurfaceContainerLowLight,
                    cardBorderColor = OutlineVariantLight,
                    trackColor = SurfaceVariantLight,
                    linePrimaryColor = OnSurfaceLight.copy(alpha = 0.72f),
                    lineSecondaryColor = OnSurfaceVariantLight.copy(alpha = 0.5f),
                    accentColor = lightAccent
                )

                AppTheme.SISTEM -> SystemSplitPreview(
                    darkAccent = darkAccent,
                    lightAccent = lightAccent
                )
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = theme.displayName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ThemeMiniPreviewCanvas(
    bgColor: Color,
    cardColor: Color,
    cardBorderColor: Color?,
    trackColor: Color,
    linePrimaryColor: Color,
    lineSecondaryColor: Color,
    accentColor: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(color = bgColor)

        val pad = 8.dp.toPx()
        val cardRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())

        // Üst mini özet kartı (mini halka + 2 satır)
        val topCardHeight = 36.dp.toPx()
        val topCardTop = pad + 10.dp.toPx()
        val cardWidth = size.width - pad * 2f

        drawRoundRect(
            color = cardColor,
            topLeft = Offset(pad, topCardTop),
            size = Size(cardWidth, topCardHeight),
            cornerRadius = cardRadius
        )
        if (cardBorderColor != null) {
            drawRoundRect(
                color = cardBorderColor,
                topLeft = Offset(pad, topCardTop),
                size = Size(cardWidth, topCardHeight),
                cornerRadius = cardRadius,
                style = Stroke(width = 0.8.dp.toPx())
            )
        }

        // Mini halka
        val ringDiameter = 20.dp.toPx()
        val ringStroke = 2.8.dp.toPx()
        val ringTopLeft = Offset(
            x = pad + 6.dp.toPx(),
            y = topCardTop + (topCardHeight - ringDiameter) / 2f
        )
        val ringSize = Size(ringDiameter, ringDiameter)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = ringTopLeft,
            size = ringSize,
            style = Stroke(width = ringStroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = accentColor,
            startAngle = -90f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = ringTopLeft,
            size = ringSize,
            style = Stroke(width = ringStroke, cap = StrokeCap.Round)
        )

        // Halka yanındaki mini metin çubukları
        val textLeft = ringTopLeft.x + ringDiameter + 6.dp.toPx()
        val textMaxW = (pad + cardWidth - 6.dp.toPx() - textLeft).coerceAtLeast(10.dp.toPx())
        drawRoundRect(
            color = linePrimaryColor,
            topLeft = Offset(textLeft, topCardTop + 11.dp.toPx()),
            size = Size(textMaxW, 3.8.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = lineSecondaryColor,
            topLeft = Offset(textLeft, topCardTop + 19.dp.toPx()),
            size = Size(textMaxW * 0.72f, 3.2.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )

        // Alt mini görev kartı + vurgu çubuğu
        val secondCardTop = topCardTop + topCardHeight + 6.dp.toPx()
        val secondCardHeight = 24.dp.toPx()
        drawRoundRect(
            color = cardColor,
            topLeft = Offset(pad, secondCardTop),
            size = Size(cardWidth, secondCardHeight),
            cornerRadius = cardRadius
        )
        if (cardBorderColor != null) {
            drawRoundRect(
                color = cardBorderColor,
                topLeft = Offset(pad, secondCardTop),
                size = Size(cardWidth, secondCardHeight),
                cornerRadius = cardRadius,
                style = Stroke(width = 0.8.dp.toPx())
            )
        }

        // Alt kart içi vurgu çubuğu
        val barLeft = pad + 7.dp.toPx()
        val barWidth = cardWidth - 14.dp.toPx()
        drawRoundRect(
            color = linePrimaryColor,
            topLeft = Offset(barLeft, secondCardTop + 6.dp.toPx()),
            size = Size(barWidth * 0.58f, 3.5.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(barLeft, secondCardTop + 15.dp.toPx()),
            size = Size(barWidth, 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(barLeft, secondCardTop + 15.dp.toPx()),
            size = Size(barWidth * 0.65f, 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
}

@Composable
private fun SystemSplitPreview(
    darkAccent: Color,
    lightAccent: Color
) {
    Row(modifier = Modifier.fillMaxSize()) {
        // Sol yarı: Grafit koyu önizleme
        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            drawRect(color = BackgroundGrafit)
            val pad = 6.dp.toPx()
            val cardW = size.width - pad - 2.dp.toPx()
            val topY = 18.dp.toPx()
            drawRoundRect(
                color = SurfaceContainerGrafit,
                topLeft = Offset(pad, topY),
                size = Size(cardW, 36.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            val ringD = 18.dp.toPx()
            val ringX = pad + (cardW - ringD) / 2f
            val ringY = topY + 9.dp.toPx()
            drawArc(
                color = SurfaceVariantGrafit,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(ringX, ringY),
                size = Size(ringD, ringD),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = darkAccent,
                startAngle = -90f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(ringX, ringY),
                size = Size(ringD, ringD),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawRoundRect(
                color = SurfaceContainerGrafit,
                topLeft = Offset(pad, topY + 42.dp.toPx()),
                size = Size(cardW, 24.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = darkAccent,
                topLeft = Offset(pad + 5.dp.toPx(), topY + 52.dp.toPx()),
                size = Size((cardW - 10.dp.toPx()) * 0.8f, 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }

        // Sağ yarı: Açık önizleme
        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            drawRect(color = BackgroundLight)
            val pad = 6.dp.toPx()
            val startX = 2.dp.toPx()
            val cardW = size.width - pad - startX
            val topY = 18.dp.toPx()
            drawRoundRect(
                color = SurfaceContainerLowLight,
                topLeft = Offset(startX, topY),
                size = Size(cardW, 36.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = OutlineVariantLight,
                topLeft = Offset(startX, topY),
                size = Size(cardW, 36.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 0.8.dp.toPx())
            )
            val ringD = 18.dp.toPx()
            val ringX = startX + (cardW - ringD) / 2f
            val ringY = topY + 9.dp.toPx()
            drawArc(
                color = SurfaceVariantLight,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(ringX, ringY),
                size = Size(ringD, ringD),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = lightAccent,
                startAngle = -90f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(ringX, ringY),
                size = Size(ringD, ringD),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawRoundRect(
                color = SurfaceContainerLowLight,
                topLeft = Offset(startX, topY + 42.dp.toPx()),
                size = Size(cardW, 24.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = lightAccent,
                topLeft = Offset(startX + 5.dp.toPx(), topY + 52.dp.toPx()),
                size = Size((cardW - 10.dp.toPx()) * 0.8f, 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun AccentColorRow(
    selectedAccent: AccentColor,
    enabled: Boolean,
    onSelectAccent: (AccentColor) -> Unit
) {
    val isDark = LocalIsDarkTheme.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccentColor.entries.forEach { accent ->
            val palette = accentPalette(accent, darkTheme = isDark)
            val isSelected = selectedAccent == accent

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = "${accent.displayName} vurgu rengi" }
                    .selectable(
                        selected = isSelected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelectAccent(accent) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected && enabled) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .border(
                                width = 2.dp,
                                color = palette.primary,
                                shape = CircleShape
                            )
                    )
                }

                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    color = palette.primary
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = palette.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    granted: Boolean,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = if (granted) "Etkin" else "Kapalı",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (granted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    }
                )
            }
        }

        TextButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text("Ayarlara git")
        }
    }
}

@Composable
internal fun SettingsNotificationsCard(
    settings: UserSettings,
    onEndOfDaySummaryChange: (Boolean) -> Unit,
    onSmartFollowUpChange: (Boolean) -> Unit,
    onSmartFollowUpDelayChange: (Int) -> Unit,
    onWeeklyReportChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
            Text(
                text = "Bildirimler",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // 1. Gün sonu özeti
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gün sonu özeti (23:00)",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Her akşam kaç görevi tamamladığını özetler ve günü değerlendirmeni ister",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = settings.endOfDaySummaryEnabled,
                    onCheckedChange = onEndOfDaySummaryChange
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // 2. Akıllı tekrar hatırlatma + gecikme
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Akıllı tekrar hatırlatma",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Tamamlanmayan görev için belirlenen süre sonra bir kez nazik hatırlatma gönderir",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = settings.smartFollowUpEnabled,
                        onCheckedChange = onSmartFollowUpChange
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (settings.smartFollowUpEnabled) 1f else 0.45f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Tekrar gecikmesi",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsStore.ALLOWED_FOLLOW_UP_DELAYS.forEach { minutes ->
                            val selected = settings.smartFollowUpDelayMinutes == minutes
                            val shape = RoundedCornerShape(12.dp)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(shape)
                                    .selectable(
                                        selected = selected,
                                        enabled = settings.smartFollowUpEnabled,
                                        role = Role.RadioButton,
                                        onClick = { onSmartFollowUpDelayChange(minutes) }
                                    ),
                                shape = shape,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = if (selected) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                }
                            ) {
                                Text(
                                    text = "$minutes dk",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // 3. Haftalık rapor
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Haftalık rapor (Pazar 20:00)",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Haftalık tamamlanma oranını ve en iyi kategorini bildirir",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = settings.weeklyReportEnabled,
                    onCheckedChange = onWeeklyReportChange
                )
            }
        }
    }
}

@Composable
internal fun SettingsNotesCard(
    settings: UserSettings,
    notes: List<FutureNote>,
    onShowNotesOnTodayChange: (Boolean) -> Unit,
    onMorningNoteNotificationChange: (Boolean) -> Unit,
    onOpenMyNotes: () -> Unit,
    modifier: Modifier = Modifier,
    todayDate: LocalDate = DateUtils.today()
) {
    val (noteHour, noteMinute) = remember(settings.wakeTime) {
        AlarmScheduler.computeMorningNoteTime(settings.wakeTime)
    }
    val noteTimeLabel = remember(noteHour, noteMinute) {
        RoutineScheduleGenerator.formatTime(noteHour, noteMinute)
    }
    val todayStr = remember(todayDate) { todayDate.toStorageString() }
    val pendingCount = remember(notes, todayStr) { notes.count { it.isPending(todayStr) } }
    val notesSubtitle = when {
        notes.isEmpty() -> "Henüz not yazmadın"
        pendingCount > 0 -> "${notes.size} not · $pendingCount bekliyor"
        else -> "${notes.size} kayıtlı not"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
            Text(
                text = "Kendine notlar",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bugün ekranında göster",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Selamlamanın altında kendine yazdığın notları gösterir",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = settings.showNotesOnToday,
                    onCheckedChange = onShowNotesOnTodayChange
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sabah bildirimi ($noteTimeLabel)",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Kalkış saatinden 10 dakika sonra notunu hatırlatır",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = settings.morningNoteNotificationEnabled,
                    onCheckedChange = onMorningNoteNotificationChange
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenMyNotes),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Notlarım",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = notesSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Aç",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
internal fun MyNotesSheetContent(
    notes: List<FutureNote>,
    onComposeNewNote: () -> Unit,
    onToggleFavorite: (FutureNote) -> Unit,
    onEditNote: (FutureNote) -> Unit,
    onDeleteNote: (FutureNote) -> Unit,
    modifier: Modifier = Modifier,
    todayDate: LocalDate = DateUtils.today()
) {
    val todayStr = remember(todayDate) { todayDate.toStorageString() }
    val sortedNotes = remember(notes, todayStr) {
        FutureNoteSelector.sortForMyNotes(notes, todayStr)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Notlarım",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (sortedNotes.isNotEmpty()) {
                        "${sortedNotes.size} not · Favoriler üstte sıralanır"
                    } else {
                        "Gelecekteki kendine bıraktığın notlar"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (sortedNotes.isNotEmpty()) {
                FilledTonalButton(
                    onClick = onComposeNewNote,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Not yaz", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (sortedNotes.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Henüz kendine not yazmadın",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Zor bir günde sana iyi gelecek ya da seçtiğin bir tarihte açılacak bir not bırak.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    FilledTonalButton(
                        onClick = onComposeNewNote,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Not yaz")
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                sortedNotes.forEach { note ->
                    val isPending = note.isPending(todayStr)
                    if (isPending) {
                        PendingFutureNoteRow(
                            note = note,
                            onDelete = { onDeleteNote(note) }
                        )
                    } else {
                        VisibleFutureNoteRow(
                            note = note,
                            onToggleFavorite = { onToggleFavorite(note) },
                            onEdit = { onEditNote(note) },
                            onDelete = { onDeleteNote(note) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun PendingFutureNoteRow(
    note: FutureNote,
    onDelete: () -> Unit
) {
    val openDateLabel = remember(note.deliverOn) {
        val parsed = note.deliverOn?.let { runCatching { DateUtils.parseStorageDate(it) }.getOrNull() }
        if (parsed != null) {
            "${DateUtils.formatTurkishDateWithLocative(parsed)} açılacak"
        } else {
            "Zamanlanmış not"
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LockClock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = openDateLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Henüz açılmadı",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Notu sil",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun VisibleFutureNoteRow(
    note: FutureNote,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(note.createdAt) {
        DateUtils.formatTurkishDayMonthYear(note.createdLocalDate())
    }
    val typeLabel = if (note.deliverOn == null) "Arada bir hatırlat" else "Açıldı"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            if (note.favorite) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = note.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(end = 6.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = typeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (note.favorite) {
                                Icons.Rounded.Favorite
                            } else {
                                Icons.Rounded.FavoriteBorder
                            },
                            contentDescription = if (note.favorite) {
                                "Favorilerden çıkar"
                            } else {
                                "Favorilere ekle"
                            },
                            tint = if (note.favorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Notu düzenle",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Notu sil",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private enum class ProfileTimeField {
    WAKE,
    SLEEP,
    WORK_START,
    WORK_END
}

@Composable
internal fun SettingsProfileCard(
    settings: UserSettings,
    onSaveName: (String) -> Unit,
    onUpdateSchedule: (UserScheduleProfile) -> Unit,
    onRequestRegenerate: (UserScheduleProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var draftName by remember(settings.userName) { mutableStateOf(settings.userName) }
    var activeTimeField by remember { mutableStateOf<ProfileTimeField?>(null) }
    val nameChanged = draftName.trim() != settings.userName.trim()
    val currentProfile = settings.scheduleProfile().copy(userName = draftName.trim())

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
            Text(
                text = "Profil",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 32) draftName = it },
                    label = { Text("Adın") },
                    placeholder = { Text("İsteğe bağlı") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )

                FilledTonalButton(
                    onClick = { onSaveName(draftName.trim()) },
                    enabled = nameChanged,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Text("Kaydet")
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Text(
                text = "Günün düzeni",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileTimeChip(
                    label = "Kalkış",
                    time = settings.wakeTime,
                    icon = Icons.Rounded.WbSunny,
                    onClick = { activeTimeField = ProfileTimeField.WAKE },
                    modifier = Modifier.weight(1f)
                )
                ProfileTimeChip(
                    label = "Yatış",
                    time = settings.sleepTime,
                    icon = Icons.Rounded.Bedtime,
                    onClick = { activeTimeField = ProfileTimeField.SLEEP },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Çalışma / okul düzeni",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = if (settings.works) {
                            "${settings.workStart} – ${settings.workEnd}"
                        } else {
                            "Kapalı (iş görevleri devre dışı)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.works,
                    onCheckedChange = { checked ->
                        onUpdateSchedule(currentProfile.copy(works = checked))
                    }
                )
            }

            if (settings.works) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileTimeChip(
                        label = "İş başlangıcı",
                        time = settings.workStart,
                        icon = Icons.Rounded.Schedule,
                        onClick = { activeTimeField = ProfileTimeField.WORK_START },
                        modifier = Modifier.weight(1f)
                    )
                    ProfileTimeChip(
                        label = "İş bitişi",
                        time = settings.workEnd,
                        icon = Icons.Rounded.Schedule,
                        onClick = { activeTimeField = ProfileTimeField.WORK_END },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            FilledTonalButton(
                onClick = { onRequestRegenerate(currentProfile) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Rutini saatlerime göre yeniden oluştur")
            }
        }
    }

    activeTimeField?.let { field ->
        val (currentStr, fallbackH, fallbackM) = when (field) {
            ProfileTimeField.WAKE -> Triple(settings.wakeTime, 7, 30)
            ProfileTimeField.SLEEP -> Triple(settings.sleepTime, 23, 30)
            ProfileTimeField.WORK_START -> Triple(settings.workStart, 9, 0)
            ProfileTimeField.WORK_END -> Triple(settings.workEnd, 18, 0)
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
                    ProfileTimeField.WAKE -> currentProfile.copy(wakeTime = formatted)
                    ProfileTimeField.SLEEP -> currentProfile.copy(sleepTime = formatted)
                    ProfileTimeField.WORK_START -> currentProfile.copy(workStart = formatted)
                    ProfileTimeField.WORK_END -> currentProfile.copy(workEnd = formatted)
                }
                onUpdateSchedule(updated)
                activeTimeField = null
            }
        )
    }
}

@Composable
private fun ProfileTimeChip(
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = time,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
