package com.gunlukgelisim.app.notify

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.os.Build
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.gunlukgelisim.app.MainActivity
import com.gunlukgelisim.app.R
import com.gunlukgelisim.app.data.BadgeDefinition
import com.gunlukgelisim.app.data.FutureNote
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineType
import kotlin.math.roundToInt

object NotificationHelper {

    const val CHANNEL_REMINDERS = "routine_reminders"
    const val CHANNEL_SUMMARY = "daily_summary"
    const val CHANNEL_WEEKLY = "weekly_report"
    const val CHANNEL_ACHIEVEMENTS = "achievements"
    const val CHANNEL_SELF_NOTES = "self_notes"

    const val ACTION_REMINDER = "com.gunlukgelisim.app.ACTION_REMINDER"
    const val ACTION_SNOOZE_REMINDER = "com.gunlukgelisim.app.ACTION_SNOOZE_REMINDER"
    const val ACTION_FOLLOW_UP_REMINDER = "com.gunlukgelisim.app.ACTION_FOLLOW_UP_REMINDER"
    const val ACTION_MIDNIGHT_REFRESH = "com.gunlukgelisim.app.ACTION_MIDNIGHT_REFRESH"
    const val ACTION_END_OF_DAY_SUMMARY = "com.gunlukgelisim.app.ACTION_END_OF_DAY_SUMMARY"
    const val ACTION_WEEKLY_REPORT = "com.gunlukgelisim.app.ACTION_WEEKLY_REPORT"
    const val ACTION_DAILY_NOTE = "com.gunlukgelisim.app.ACTION_DAILY_NOTE"
    const val ACTION_MARK_DONE = "com.gunlukgelisim.app.ACTION_MARK_DONE"
    const val ACTION_SNOOZE = "com.gunlukgelisim.app.ACTION_SNOOZE"
    const val ACTION_SUBMIT_WORK_HOURS = "com.gunlukgelisim.app.ACTION_SUBMIT_WORK_HOURS"

    const val EXTRA_ITEM_ID = "extra_item_id"
    const val EXTRA_DATE = "extra_date"
    const val EXTRA_ALLOW_SNOOZE = "extra_allow_snooze"
    const val EXTRA_OPEN_WORK_LOG_ITEM_ID = "extra_open_work_log_item_id"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_OPEN_MOOD_CARD = "extra_open_mood_card"
    const val KEY_WORK_HOURS_INPUT = "key_work_hours_input"

    const val TAB_TODAY = "today"
    const val TAB_STATS = "stats"

    const val SNOOZE_REQUEST_CODE_OFFSET = 100_000
    private const val ACTION_DONE_REQUEST_OFFSET = 200_000
    private const val ACTION_SNOOZE_REQUEST_OFFSET = 300_000
    private const val ACTION_WORK_HOURS_REQUEST_OFFSET = 400_000
    private const val CONTENT_INTENT_REQUEST_OFFSET = 500_000
    const val FOLLOW_UP_REQUEST_CODE_OFFSET = 600_000
    private const val BADGE_NOTIFICATION_ID_OFFSET = 950_000

    const val SUMMARY_NOTIFICATION_ID = 900_001
    const val TEST_NOTIFICATION_ID = 900_002
    const val MIDNIGHT_REFRESH_REQUEST_CODE = 900_003
    const val WEEKLY_REPORT_NOTIFICATION_ID = 900_004
    private const val ACTION_RATE_DAY_REQUEST_CODE = 900_005
    const val DAILY_NOTE_NOTIFICATION_ID = 900_006

    private const val COMPLETED_CONFIRMATION_TIMEOUT_MS = 1_500L

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Rutin hatırlatmaları",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Gelişiyorum günlük rutin görevleri ve akıllı tekrar hatırlatma bildirimleri"
            enableVibration(true)
        }

        val summaryChannel = NotificationChannel(
            CHANNEL_SUMMARY,
            "Gün sonu özeti",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gelişiyorum her akşam 23:00 günlük tamamlanma özeti"
        }

        val weeklyChannel = NotificationChannel(
            CHANNEL_WEEKLY,
            "Haftalık rapor",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gelişiyorum her pazar 20:00 haftalık ilerleme raporu"
        }

        val achievementsChannel = NotificationChannel(
            CHANNEL_ACHIEVEMENTS,
            "Başarılar",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gelişiyorum seri ve kilometre taşı rozeti bildirimleri"
        }

        val selfNotesChannel = NotificationChannel(
            CHANNEL_SELF_NOTES,
            "Kendine notlar",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gelecekteki kendine yazdığın notların sabah bildirimi"
        }

        manager.deleteNotificationChannel("daily_quote")
        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(summaryChannel)
        manager.createNotificationChannel(weeklyChannel)
        manager.createNotificationChannel(achievementsChannel)
        manager.createNotificationChannel(selfNotesChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationsEnabled && ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            notificationsEnabled
        }
    }

    @SuppressLint("MissingPermission")
    fun showRoutineNotification(
        context: Context,
        item: RoutineItem,
        date: String,
        customTitle: String? = null,
        customBody: String? = null,
        allowSnooze: Boolean = true,
        completedToday: Int? = null,
        totalToday: Int? = null
    ) {
        if (!hasNotificationPermission(context)) return

        val title = customTitle ?: "${item.title} · ${item.formattedTime()}"
        val motivation = customBody ?: item.category.randomMotivation()
        val bodyText = if (item.note.isNotBlank() && customBody == null) {
            "$motivation\nNot: ${item.note}"
        } else {
            motivation
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (item.type == RoutineType.WORK_LOG) {
                putExtra(EXTRA_OPEN_WORK_LOG_ITEM_ID, item.id)
            }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            CONTENT_INTENT_REQUEST_OFFSET + item.id,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val largeIcon = createItemBadgeBitmap(context, item)
        val itemColor = item.displayColor(isDark = false).toArgb()

        val builder = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(itemColor)
            .setContentTitle(title)
            .setContentText(motivation)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        if (completedToday != null && totalToday != null && totalToday > 0) {
            builder.setSubText("Bugün $completedToday/$totalToday")
        }
        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon)
        }

        if (item.type == RoutineType.WORK_LOG) {
            val remoteInput = RemoteInput.Builder(KEY_WORK_HOURS_INPUT)
                .setLabel("Saat girin (örn. 7,5)")
                .build()

            val submitIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_SUBMIT_WORK_HOURS
                putExtra(EXTRA_ITEM_ID, item.id)
                putExtra(EXTRA_DATE, date)
                putExtra(EXTRA_ALLOW_SNOOZE, allowSnooze)
            }
            val remoteFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val submitPendingIntent = PendingIntent.getBroadcast(
                context,
                ACTION_WORK_HOURS_REQUEST_OFFSET + item.id,
                submitIntent,
                remoteFlags
            )
            val workAction = NotificationCompat.Action.Builder(
                R.drawable.ic_notification,
                "Saat gir",
                submitPendingIntent
            )
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(false)
                .build()
            builder.addAction(workAction)
        } else {
            val doneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_ITEM_ID, item.id)
                putExtra(EXTRA_DATE, date)
            }
            val donePendingIntent = PendingIntent.getBroadcast(
                context,
                ACTION_DONE_REQUEST_OFFSET + item.id,
                doneIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(
                R.drawable.ic_notification,
                "Yaptım",
                donePendingIntent
            )
        }

        if (allowSnooze) {
            val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_ITEM_ID, item.id)
                putExtra(EXTRA_DATE, date)
            }
            val snoozePendingIntent = PendingIntent.getBroadcast(
                context,
                ACTION_SNOOZE_REQUEST_OFFSET + item.id,
                snoozeIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(
                R.drawable.ic_notification,
                "15 dk ertele",
                snoozePendingIntent
            )
        }

        NotificationManagerCompat.from(context).notify(item.id, builder.build())
    }

    @SuppressLint("MissingPermission")
    fun showCompletedConfirmation(
        context: Context,
        item: RoutineItem,
        completedToday: Int? = null,
        totalToday: Int? = null
    ) {
        if (!hasNotificationPermission(context)) {
            cancelNotification(context, item.id)
            return
        }

        val largeIcon = createItemBadgeBitmap(context, item)
        val builder = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(item.displayColor(isDark = false).toArgb())
            .setContentTitle(item.title)
            .setContentText("Harika, kaydedildi")
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setTimeoutAfter(COMPLETED_CONFIRMATION_TIMEOUT_MS)
            .setAutoCancel(true)

        if (completedToday != null && totalToday != null && totalToday > 0) {
            builder.setSubText("Bugün $completedToday/$totalToday")
        }
        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon)
        }

        val posted = runCatching {
            NotificationManagerCompat.from(context).notify(item.id, builder.build())
            true
        }.getOrDefault(false)

        if (!posted) {
            cancelNotification(context, item.id)
        }
    }

    @SuppressLint("MissingPermission")
    fun showFollowUpNotification(
        context: Context,
        item: RoutineItem,
        date: String,
        completedToday: Int? = null,
        totalToday: Int? = null
    ) {
        val gentleBody = if (item.type == RoutineType.WORK_LOG) {
            "Bugünkü çalışma saatini henüz girmedin, kısa bir kayıt ekleyebilirsin."
        } else {
            "Küçük bir adım bile günü kurtarır. Hazırsan şimdi tamamlayabilirsin."
        }
        showRoutineNotification(
            context = context,
            item = item,
            date = date,
            customTitle = "Hâlâ fırsat var: ${item.title}",
            customBody = gentleBody,
            allowSnooze = false,
            completedToday = completedToday,
            totalToday = totalToday
        )
    }

    @SuppressLint("MissingPermission")
    fun showBadgeEarnedNotification(
        context: Context,
        badge: BadgeDefinition
    ) {
        if (!hasNotificationPermission(context)) return

        val openStatsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_STATS)
        }
        val notificationId = BADGE_NOTIFICATION_ID_OFFSET + badge.ordinal
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openStatsIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ACHIEVEMENTS)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF057A55.toInt())
            .setContentTitle("Yeni rozet kazandın")
            .setContentText(badge.celebrationText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(badge.celebrationText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    @SuppressLint("MissingPermission")
    fun showEndOfDaySummary(
        context: Context,
        completedCount: Int,
        totalCount: Int
    ) {
        if (!hasNotificationPermission(context) || totalCount <= 0) return

        val ratio = completedCount.toFloat() / totalCount.toFloat()
        val subtitle = when {
            ratio >= 1f -> "Harika bir gün! Tüm rutinlerini eksiksiz tamamladın."
            ratio >= 0.8f -> "Çok güçlü bir gün geçirdin, serin devam ediyor!"
            ratio >= 0.5f -> "Güzel ilerleme kaydettin, yarın daha da iyi olacak."
            else -> "Her gün yeni bir başlangıç, yarın ritmini yeniden yakala."
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            SUMMARY_NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val rateDayIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_TODAY)
            putExtra(EXTRA_OPEN_MOOD_CARD, true)
        }
        val rateDayPendingIntent = PendingIntent.getActivity(
            context,
            ACTION_RATE_DAY_REQUEST_CODE,
            rateDayIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_SUMMARY)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF057A55.toInt())
            .setContentTitle("Bugün $completedCount/$totalCount görevi tamamladın")
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(subtitle))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .addAction(R.drawable.ic_notification, "Günü değerlendir", rateDayPendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(SUMMARY_NOTIFICATION_ID, notification)
    }

    @SuppressLint("MissingPermission")
    fun showWeeklyReport(
        context: Context,
        completionPct: Int,
        bestCategoryName: String?
    ) {
        if (!hasNotificationPermission(context)) return

        val body = if (bestCategoryName != null) {
            "Bu hafta %$completionPct tamamladın, en iyi: $bestCategoryName"
        } else {
            "Bu hafta %$completionPct tamamladın"
        }

        val openStatsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_STATS)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            WEEKLY_REPORT_NOTIFICATION_ID,
            openStatsIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_WEEKLY)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF057A55.toInt())
            .setContentTitle("Haftalık rapor")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(WEEKLY_REPORT_NOTIFICATION_ID, notification)
    }

    @SuppressLint("MissingPermission")
    fun showTestNotification(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            TEST_NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF057A55.toInt())
            .setContentTitle("Gelişiyorum · Test bildirimi")
            .setContentText("Harika! Bildirimler düzgün çalışıyor ve rutin saatlerinde seni uyaracak.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(TEST_NOTIFICATION_ID, notification)
        return true
    }

    @SuppressLint("MissingPermission")
    fun showMorningNoteNotification(
        context: Context,
        note: FutureNote,
        isDueScheduled: Boolean
    ) {
        if (!hasNotificationPermission(context)) return

        val openTodayIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_TODAY)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            DAILY_NOTE_NOTIFICATION_ID,
            openTodayIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val title = if (isDueScheduled) {
            "Geçmişteki senden bir not var"
        } else {
            "Kendine not"
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_SELF_NOTES)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF057A55.toInt())
            .setContentTitle(title)
            .setContentText(note.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(note.text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(DAILY_NOTE_NOTIFICATION_ID, notification)
    }

    fun cancelNotification(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }

    internal fun createItemBadgeBitmap(context: Context, item: RoutineItem): Bitmap? =
        runCatching {
            val density = context.resources.displayMetrics.density
            val sizePx = (48f * density).roundToInt().coerceIn(96, 192)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = item.displayColor(isDark = false).toArgb()
                style = Paint.Style.FILL
            }
            val radius = sizePx / 2f
            canvas.drawCircle(radius, radius, radius, bgPaint)

            val iconSize = sizePx * 0.54f
            val offset = (sizePx - iconSize) / 2f
            drawImageVectorOnCanvas(
                canvas = canvas,
                imageVector = item.displayIcon(),
                left = offset,
                top = offset,
                width = iconSize,
                height = iconSize,
                tintColor = AndroidColor.WHITE
            )
            bitmap
        }.getOrNull()

    internal fun createMonochromeIconBitmap(context: Context, imageVector: ImageVector): Bitmap? =
        runCatching {
            val density = context.resources.displayMetrics.density
            val sizePx = (24f * density).roundToInt().coerceIn(48, 96)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawImageVectorOnCanvas(
                canvas = canvas,
                imageVector = imageVector,
                left = 0f,
                top = 0f,
                width = sizePx.toFloat(),
                height = sizePx.toFloat(),
                tintColor = AndroidColor.WHITE
            )
            bitmap
        }.getOrNull()

    private fun drawImageVectorOnCanvas(
        canvas: Canvas,
        imageVector: ImageVector,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        tintColor: Int
    ) {
        if (imageVector.viewportWidth <= 0f || imageVector.viewportHeight <= 0f) return
        val scaleX = width / imageVector.viewportWidth
        val scaleY = height / imageVector.viewportHeight

        canvas.save()
        canvas.translate(left, top)
        canvas.scale(scaleX, scaleY)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tintColor
            style = Paint.Style.FILL
        }

        fun drawNode(node: VectorNode) {
            when (node) {
                is VectorPath -> {
                    val androidPath = PathParser()
                        .addPathNodes(node.pathData)
                        .toPath()
                        .asAndroidPath()
                    androidPath.fillType = if (node.pathFillType == PathFillType.EvenOdd) {
                        AndroidPath.FillType.EVEN_ODD
                    } else {
                        AndroidPath.FillType.WINDING
                    }
                    paint.alpha = (node.fillAlpha.coerceIn(0f, 1f) * 255f).roundToInt()
                    canvas.drawPath(androidPath, paint)
                }

                is VectorGroup -> {
                    canvas.save()
                    val matrix = Matrix()
                    matrix.postTranslate(-node.pivotX, -node.pivotY)
                    matrix.postScale(node.scaleX, node.scaleY)
                    matrix.postRotate(node.rotation)
                    matrix.postTranslate(node.pivotX + node.translationX, node.pivotY + node.translationY)
                    canvas.concat(matrix)
                    for (i in 0 until node.size) {
                        drawNode(node[i])
                    }
                    canvas.restore()
                }
            }
        }

        drawNode(imageVector.root)
        canvas.restore()
    }
}
