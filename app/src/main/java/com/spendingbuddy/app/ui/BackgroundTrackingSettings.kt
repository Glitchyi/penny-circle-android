package com.spendingbuddy.app.ui

import android.app.ActivityManager
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.spendingbuddy.app.R
import com.spendingbuddy.app.detect.SmsReceiver
import com.spendingbuddy.app.detect.SmsResult
import java.text.DateFormat
import java.util.Date

@Composable
internal fun BackgroundTrackingSettings(onBattery: () -> Unit, onAppInfo: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(SmsReceiver.STATUS_PREFS, Context.MODE_PRIVATE) }
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(context) { tick++; onPauseOrDispose {} }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> tick++ }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val battery = remember(tick) {
        when {
            context.getSystemService(ActivityManager::class.java).isBackgroundRestricted -> R.string.sms_background_restricted
            context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName) -> R.string.sms_battery_exempt
            else -> R.string.sms_battery_optimized
        }
    }
    val last = remember(tick) {
        val result = SmsResult.entries.find { it.name == prefs.getString("result", null) }
        val message = when (result) {
            SmsResult.Added -> R.string.sms_added
            SmsResult.Review -> R.string.sms_review
            SmsResult.NoMatch -> R.string.sms_no_match
            SmsResult.Skipped -> R.string.sms_skipped
            SmsResult.Error -> R.string.sms_error
            null -> null
        }
        if (message == null) context.getString(R.string.sms_no_history)
        else context.getString(R.string.sms_last_result, DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(prefs.getLong("time", 0))), context.getString(message))
    }
    val xiaomi = listOf(Build.MANUFACTURER, Build.BRAND).any {
        it.lowercase() in setOf("xiaomi", "redmi", "poco")
    }
    SettingsGroup(context.getString(R.string.sms_background_title), footer = context.getString(R.string.sms_background_help)) {
        SettingsButton(context.getString(R.string.settings_battery_settings), onBattery, context.getString(battery))
        GroupDivider()
        SettingsButton(context.getString(R.string.sms_app_info), onAppInfo,
            if (xiaomi) context.getString(R.string.sms_xiaomi_help) else null)
        Text(last, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = LocalPennyTokens.current.text)
    }
}
