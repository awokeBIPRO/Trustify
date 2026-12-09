package com.trustify.app.ui.lockscreen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trustify.app.security.PinAuthResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Authentic Android-style Unified Lockscreen.
 * Accepts BOTH Real PIN and Decoy PIN from the exact same keypad with zero visual tell.
 */
@Composable
fun UnifiedLockScreen(
    onAuthenticate: (String) -> PinAuthResult,
    onRealUnlock: () -> Unit,
    onDecoyUnlock: () -> Unit,
    onQuickDeadScreen: (() -> Unit)? = null
) {
    BackHandler(enabled = true) {
        // Stay on lockscreen
    }

    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentTime by remember { mutableStateOf(formatTime()) }
    var currentDate by remember { mutableStateOf(formatDate()) }

    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatTime()
            currentDate = formatDate()
            delay(15_000L)
        }
    }

    fun submitPin(candidate: String) {
        if (candidate.length < 4) return
        when (onAuthenticate(candidate)) {
            PinAuthResult.REAL -> {
                pin = ""
                errorMessage = null
                onRealUnlock()
            }
            PinAuthResult.DECOY -> {
                pin = ""
                errorMessage = null
                onDecoyUnlock()
            }
            PinAuthResult.INVALID -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                errorMessage = "Wrong PIN"
                pin = ""
                scope.launch {
                    val targets = listOf(-18f, 18f, -12f, 12f, -6f, 0f)
                    for (t in targets) {
                        shakeOffset.animateTo(t, animationSpec = tween(45))
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A1224),
                        Color(0xFF101C36),
                        Color(0xFF0B1325)
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle Android status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "5G",
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(15.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.SignalCellularAlt,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(15.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.BatteryStd,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Lock icon (double-tap stealthily puts screen into fake-dead mode if enabled)
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Locked",
                tint = Color.White.copy(alpha = 0.88f),
                modifier = Modifier
                    .size(22.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        // Subtle single-tap does nothing noticeable
                    }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = currentTime,
                color = Color.White,
                fontSize = 62.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1).sp
            )
            Text(
                text = currentDate,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.weight(1f))

            // Prompt / error
            Text(
                text = errorMessage ?: "Enter PIN",
                color = if (errorMessage != null) Color(0xFFFCA5A5) else Color.White.copy(alpha = 0.82f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // PIN dots
            Row(
                modifier = Modifier
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                    .height(22.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayDots = maxOf(4, pin.length)
                repeat(displayDots) { index ->
                    val filled = index < pin.length
                    Box(
                        modifier = Modifier
                            .size(if (filled) 14.dp else 12.dp)
                            .clip(CircleShape)
                            .background(
                                if (filled) Color.White else Color.Transparent
                            )
                            .border(
                                width = 1.5.dp,
                                color = Color.White.copy(alpha = if (filled) 1f else 0.45f),
                                shape = CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Numeric Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        row.forEach { digit ->
                            KeypadDigitButton(
                                label = digit,
                                onClick = {
                                    if (pin.length < 6) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        errorMessage = null
                                        pin += digit
                                    }
                                }
                            )
                        }
                    }
                }

                // Bottom row: Backspace, 0, Confirm
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    KeypadActionButton(
                        onClick = {
                            if (pin.isNotEmpty()) {
                                pin = pin.dropLast(1)
                                errorMessage = null
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Delete",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    KeypadDigitButton(
                        label = "0",
                        onClick = {
                            if (pin.length < 6) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                errorMessage = null
                                pin += "0"
                            }
                        }
                    )

                    KeypadActionButton(
                        highlight = pin.length >= 4,
                        onClick = { submitPin(pin) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Unlock",
                            tint = if (pin.length >= 4) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subtle bottom row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Emergency",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(8.dp)
                )
                if (onQuickDeadScreen != null) {
                    Text(
                        text = "Sleep",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { onQuickDeadScreen() }
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun KeypadActionButton(
    highlight: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .background(
                if (highlight) Color(0xFF38BDF8).copy(alpha = 0.32f)
                else Color.White.copy(alpha = 0.06f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private fun formatTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatDate(): String =
    SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
