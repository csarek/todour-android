package com.example.todour

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput

object NotificationHelper {

    const val CHANNEL_ID = "todour_quick_capture"
    const val NOTIFICATION_ID_INBOX = 1001
    const val NOTIFICATION_ID_JOURNAL = 1002
    const val KEY_INBOX_INPUT = "key_inbox_input"
    const val KEY_JOURNAL_INPUT = "key_journal_input"
    const val EXTRA_TARGET = "extra_target"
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

    private fun buildTextAction(context: Context, target: String, remoteKey: String, label: String, requestCode: Int): NotificationCompat.Action {
        val remoteInput = RemoteInput.Builder(remoteKey).setLabel(label).build()
        val intent = Intent(context, QuickCaptureReceiver::class.java).apply {
            putExtra(EXTRA_TARGET, target)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Action.Builder(0, label, pendingIntent)
            .addRemoteInput(remoteInput)
            .build()
    }

    private fun buildVoiceAction(context: Context, target: String, label: String, requestCode: Int): NotificationCompat.Action {
        val intent = Intent(context, VoiceCaptureActivity::class.java).apply {
            putExtra(VoiceCaptureActivity.EXTRA_TARGET, target)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Action.Builder(0, label, pendingIntent).build()
    }

    fun showQuickCaptureNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val inboxNotification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle("Todour — Inbox")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setSortKey("0")
            .addAction(buildTextAction(context, TARGET_INBOX, KEY_INBOX_INPUT, "Inbox ✍️", 101))
            .addAction(buildVoiceAction(context, VoiceCaptureActivity.TARGET_INBOX, "Inbox 🎤", 102))
            .build()

        val journalNotification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle("Todour — Napló")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setSortKey("1")
            .addAction(buildTextAction(context, TARGET_JOURNAL, KEY_JOURNAL_INPUT, "Napló ✍️", 103))
            .addAction(buildVoiceAction(context, VoiceCaptureActivity.TARGET_JOURNAL, "Napló 🎤", 104))
            .build()

        manager.notify(NOTIFICATION_ID_INBOX, inboxNotification)
        manager.notify(NOTIFICATION_ID_JOURNAL, journalNotification)
    }
}
