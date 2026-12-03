package com.spendingbuddy.app.detect

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.core.content.edit
import com.spendingbuddy.app.looksLikeBusinessSender

/**
 * Receives each incoming SMS as it arrives. Messages from ordinary phone numbers are dropped unread; bank and
 * payment alerts are parsed on the phone. The inbox is never scanned and no message text is stored.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val parts = runCatching { Telephony.Sms.Intents.getMessagesFromIntent(intent) }.getOrNull()?.filterNotNull().orEmpty()
        if (parts.isEmpty()) return
        val sender = parts.first().displayOriginatingAddress.orEmpty()
        if (!looksLikeBusinessSender(sender)) return
        if (parts.any { it.displayOriginatingAddress != sender }) return
        val body = parts.joinToString("") { it.displayMessageBody.orEmpty() }
        val pending = goAsync()
        PurchaseDetector.worker.execute {
            try {
                val app = context.applicationContext
                PurchaseDetector.onMessage(app, body) { result ->
                    // This worker can lose its process as soon as Android finishes the broadcast.
                    app.getSharedPreferences(STATUS_PREFS, Context.MODE_PRIVATE).edit(commit = true) {
                        putString("result", result.name)
                        putLong("time", System.currentTimeMillis())
                    }
                }
            } catch (_: Exception) {
                // A notification failure does not change a decision already saved on this phone.
            } finally { pending.finish() }
        }
    }

    companion object {
        internal const val STATUS_PREFS = "last_bank_sms"
    }
}
