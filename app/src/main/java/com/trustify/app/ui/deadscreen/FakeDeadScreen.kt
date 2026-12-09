package com.trustify.app.ui.deadscreen

import android.app.Activity
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.trustify.app.security.GestureStep
import com.trustify.app.security.SecretPatternDetector

/**
 * Pitch-black "phone is dead/off" screen.
 * Ignores Back button and random taps with zero visual feedback.
 * Only wakes when the user performs their secret tap/hold pattern (e.g. Tap-Tap-Hold-Tap).
 */
@Composable
fun FakeDeadScreen(
    secretPattern: List<GestureStep>,
    hapticEnabled: Boolean,
    onPatternMatched: () -> Unit
) {
    val context = LocalContext.current
    val detector = remember(secretPattern) {
        SecretPatternDetector(targetPattern = secretPattern)
    }

    // Intercept Back button completely so snooping doesn't exit the dead screen
    BackHandler(enabled = true) {
        // Intentionally swallow back press
    }

    // Dim window brightness to minimum and keep screen awake while pretending to be off
    DisposableEffect(Unit) {
        val activity = context as? Activity
        val window = activity?.window
        val originalBrightness = window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE

        window?.let { w ->
            val attrs = w.attributes
            attrs.screenBrightness = 0.01f
            w.attributes = attrs
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        onDispose {
            window?.let { w ->
                val attrs = w.attributes
                attrs.screenBrightness = originalBrightness
                w.attributes = attrs
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(detector) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downTime = down.uptimeMillis
                    val up = waitForUpOrCancellation()
                    if (up != null) {
                        val pressDuration = (up.uptimeMillis - downTime).coerceAtLeast(0L)
                        val matched = detector.onTouchCompleted(
                            pressDurationMs = pressDuration,
                            nowMs = System.currentTimeMillis()
                        )
                        if (matched) {
                            if (hapticEnabled) {
                                triggerSubtleHaptic(context)
                            }
                            onPatternMatched()
                        }
                    }
                }
            }
    )
}

private fun triggerSubtleHaptic(context: android.content.Context) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator?.vibrate(
            VibrationEffect.createOneShot(35L, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }
}
