package com.example.neelimeshassistant

import android.app.Notification
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class WhatsAppListenerService : NotificationListenerService() {

    companion object {
        val recentMessages = mutableListOf<Pair<String, String>>()
        var lastSender: String = ""
        private var lastReplyAction: Notification.Action? = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn?.packageName != "com.whatsapp") return
        val extras = sbn.notification.extras
        val sender = extras.getString(Notification.EXTRA_TITLE) ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return

        lastSender = sender
        recentMessages.add(0, Pair(sender, text))
        if (recentMessages.size > 10) recentMessages.removeAt(recentMessages.size - 1)

        sbn.notification.actions?.forEach { action ->
            if (action.remoteInputs != null && action.remoteInputs.isNotEmpty()) {
                lastReplyAction = action
            }
        }
    }

    fun sendReply(context: Context, replyText: String): Boolean {
        val action = lastReplyAction ?: return false
        val remoteInputs = action.remoteInputs ?: return false
        val intent = Intent()
        val bundle = Bundle()
        for (remoteInput in remoteInputs) {
            bundle.putCharSequence(remoteInput.resultKey, replyText)
        }
        RemoteInput.addResultsToIntent(remoteInputs, intent, bundle)
        return try {
            action.actionIntent.send(context, 0, intent)
            true
        } catch (e: Exception) {
            false
        }
    }
}
