package com.spendingbuddy.app.ui.system

import android.annotation.SuppressLint
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View

enum class PennyHaptic {
    Tick,
    Confirm,
    Reject,
    Threshold,
    RingClose,
    Celebrate,
    Cheer
}

object PennyHaptics {
    fun perform(view: View, event: PennyHaptic, enabled: Boolean, vibrator: Vibrator? = null) {
        if (!enabled || !view.isHapticFeedbackEnabled || !systemFeedbackEnabled(view)) return

        when (event) {
            PennyHaptic.Tick -> feedback(view, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.CLOCK_TICK)
            PennyHaptic.Confirm -> feedback(
                view,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY
            )
            PennyHaptic.Reject -> feedback(
                view,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
            )
            PennyHaptic.Threshold -> feedback(
                view,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE
                } else {
                    HapticFeedbackConstants.CONTEXT_CLICK
                }
            )
            PennyHaptic.RingClose -> composeOrFallback(
                view, vibrator, intArrayOf(
                    VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                    VibrationEffect.Composition.PRIMITIVE_CLICK
                ), listOf(HapticFeedbackConstants.CONFIRM)
            ) {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1f, 70)
                    .compose()
            }
            PennyHaptic.Celebrate -> composeOrFallback(
                view, vibrator, intArrayOf(
                    VibrationEffect.Composition.PRIMITIVE_THUD,
                    VibrationEffect.Composition.PRIMITIVE_SPIN,
                    VibrationEffect.Composition.PRIMITIVE_TICK
                ), listOf(HapticFeedbackConstants.CONFIRM, HapticFeedbackConstants.CONFIRM)
            ) {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_SPIN, 1f, 40)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 1f, 40)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 1f, 40)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 1f, 40)
                    .compose()
            }
            PennyHaptic.Cheer -> composeOrFallback(
                view, vibrator, intArrayOf(VibrationEffect.Composition.PRIMITIVE_LOW_TICK),
                listOf(HapticFeedbackConstants.CLOCK_TICK)
            ) {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 1f, 60)
                    .compose()
            }
        }
    }

    @SuppressLint("WrongConstant")
    private fun composeOrFallback(
        view: View,
        vibrator: Vibrator?,
        primitives: IntArray,
        fallback: List<Int>,
        effect: () -> VibrationEffect
    ) {
        val available = vibrator ?: view.context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        if (available == null || !available.hasVibrator() || !available.areAllPrimitivesSupported(*primitives)) {
            fallback.forEach { feedback(view, it) }
            return
        }
        runCatching {
            available.vibrate(effect(), android.os.VibrationAttributes.createForUsage(android.os.VibrationAttributes.USAGE_TOUCH))
        }.onFailure { fallback.forEach { feedback(view, it) } }
    }

    private fun feedback(view: View, constant: Int) {
        runCatching { view.performHapticFeedback(constant) }
    }

    private fun systemFeedbackEnabled(view: View): Boolean =
        Settings.System.getInt(view.context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0
}
