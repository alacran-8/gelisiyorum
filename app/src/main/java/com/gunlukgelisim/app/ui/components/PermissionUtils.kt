package com.gunlukgelisim.app.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.gunlukgelisim.app.notify.AlarmScheduler
import com.gunlukgelisim.app.notify.NotificationHelper

data class AppPermissionState(
    val notificationGranted: Boolean,
    val exactAlarmGranted: Boolean
) {
    val allGranted: Boolean get() = notificationGranted && exactAlarmGranted
}

@Composable
fun rememberPermissionState(refreshTrigger: Int = 0): AppPermissionState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alarmScheduler = remember(context) { AlarmScheduler(context) }

    fun readState(): AppPermissionState = AppPermissionState(
        notificationGranted = NotificationHelper.hasNotificationPermission(context),
        exactAlarmGranted = alarmScheduler.canScheduleExactAlarms()
    )

    var state by remember(refreshTrigger) { mutableStateOf(readState()) }

    DisposableEffect(lifecycleOwner, refreshTrigger) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                state = readState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return state
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun openNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        openAppDetailsSettings(context)
    }
}

fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            openAppDetailsSettings(context)
        }
    } else {
        openAppDetailsSettings(context)
    }
}

fun openAppDetailsSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

@Composable
fun PermissionWarningCard(
    permissionState: AppPermissionState,
    onRequestNotification: () -> Unit,
    onOpenExactAlarm: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (permissionState.allGranted) return

    val title = when {
        !permissionState.notificationGranted && !permissionState.exactAlarmGranted ->
            "Hatırlatma izinleri eksik"
        !permissionState.notificationGranted ->
            "Bildirim izni kapalı"
        else ->
            "Kesin alarm izni kapalı"
    }

    val description = when {
        !permissionState.notificationGranted ->
            "Rutin saatlerinde bildirim alabilmek için bildirim iznine izin verin."
        else ->
            "Hatırlatmaların tam dakikasında gelmesi için kesin alarm iznini açabilirsiniz."
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                )
            }
            FilledTonalButton(
                onClick = {
                    if (!permissionState.notificationGranted) {
                        onRequestNotification()
                    } else {
                        onOpenExactAlarm()
                    }
                }
            ) {
                Text("Ayarla")
            }
        }
    }
}
