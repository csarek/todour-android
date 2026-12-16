package com.example.todour

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat

object NotificationHelper {

    const val CHANNEL_ID = "todour_quick_capture"
    const val NOTIFICATION_ID = 1001
    const val TARGET_INBOX = "inbox"
    const val TARGET_JOURNAL = "journal"

    fun createChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Gyors jegyzet",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Gyorsrögzítő"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun openTargetPendingIntent(context: Context, target: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("open_target", target)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun voicePendingIntent(context: Context, target: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, VoiceCaptureActivity::class.java).apply {
            putExtra(VoiceCaptureActivity.EXTRA_TARGET, target)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showQuickCaptureNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val views = RemoteViews(context.packageName, R.layout.notification_todour)
        views.setOnClickPendingIntent(R.id.notif_inbox_text, openTargetPendingIntent(context, TARGET_INBOX, 101))
        views.setOnClickPendingIntent(R.id.notif_inbox_voice, voicePendingIntent(context, VoiceCaptureActivity.TARGET_INBOX, 102))
        views.setOnClickPendingIntent(R.id.notif_journal_text, openTargetPendingIntent(context, TARGET_JOURNAL, 103))
        views.setOnClickPendingIntent(R.id.notif_journal_voice, voicePendingIntent(context, VoiceCaptureActivity.TARGET_JOURNAL, 104))

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle("Todour")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(views)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }
}
