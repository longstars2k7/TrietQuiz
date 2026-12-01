package com.example.notification

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object StudyReminderScheduler {

    private const val CHANNEL_ID_WITH_SOUND = "triet_quiz_study_reminder_sound_v2"
    private const val CHANNEL_ID_SILENT = "triet_quiz_study_reminder_silent_v2"
    private const val ALARM_REQUEST_CODE = 2201
    private const val TEST_NOTIFICATION_ID = 2202
    private const val DAILY_NOTIFICATION_ID = 2203

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.sfx_reminder}")
        val soundAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val soundChannel = NotificationChannel(
            CHANNEL_ID_WITH_SOUND,
            "Nhắc học hằng ngày (Có âm thanh)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Thông báo nhắc nhở hoàn thành thời lượng ôn tập Triết học Mác - Lênin kèm âm thanh."
            enableVibration(true)
            enableLights(true)
            setSound(soundUri, soundAttrs)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_ID_SILENT,
            "Nhắc học hằng ngày (Im lặng)",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Thông báo nhắc nhở ôn tập không phát chuông."
            setSound(null, null)
        }

        manager.createNotificationChannel(soundChannel)
        manager.createNotificationChannel(silentChannel)
    }

    fun showStudyReminderNotification(
        context: Context,
        withSound: Boolean,
        dailyTargetMinutes: Int,
        todayStudySeconds: Int,
        isTest: Boolean = false
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureNotificationChannels(context)

        val channelId = if (withSound) CHANNEL_ID_WITH_SOUND else CHANNEL_ID_SILENT
        val soundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.sfx_reminder}")

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            ALARM_REQUEST_CODE + 10,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val studiedMinutes = todayStudySeconds / 60
        val remainingMinutes = (dailyTargetMinutes - studiedMinutes).coerceAtLeast(0)

        val title = if (isTest) {
            "Thông báo nhắc học thử • Triết Quiz"
        } else {
            "Đến giờ ôn tập Triết học Mác - Lênin!"
        }

        val body = when {
            studiedMinutes >= dailyTargetMinutes ->
                "Tuyệt vời! Bạn đã đạt mục tiêu $dailyTargetMinutes phút hôm nay. Ôn thêm vài câu để giữ phong độ nhé!"
            studiedMinutes > 0 ->
                "Hôm nay bạn đã học $studiedMinutes/$dailyTargetMinutes phút. Chỉ còn $remainingMinutes phút nữa để hoàn thành mục tiêu!"
            else ->
                "Mục tiêu tối thiểu hôm nay là $dailyTargetMinutes phút. Vào Đấu trường Ôn luyện hoặc Ngân hàng 300 câu ngay nào!"
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (withSound) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        if (withSound) {
            builder.setSound(soundUri)
            builder.setDefaults(NotificationCompat.DEFAULT_VIBRATE or NotificationCompat.DEFAULT_LIGHTS)
        } else {
            builder.setSilent(true)
        }

        val notificationId = if (isTest) TEST_NOTIFICATION_ID else DAILY_NOTIFICATION_ID
        return try {
            val nm = NotificationManagerCompat.from(context)
            // Cancel prior test notification so repeat presses re-trigger the channel sound cleanly
            if (isTest) {
                nm.cancel(TEST_NOTIFICATION_ID)
            }
            nm.notify(notificationId, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context)

        alarmManager.cancel(pendingIntent)
        if (!enabled) return

        val now = Calendar.getInstance()
        val nextTrigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTrigger.timeInMillis,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Safe ignore if OS denies alarm
        }
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
