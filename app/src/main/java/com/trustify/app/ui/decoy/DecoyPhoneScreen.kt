package com.trustify.app.ui.decoy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trustify.app.data.DecoyCallLog
import com.trustify.app.data.DecoyMessageThread
import com.trustify.app.data.DecoyNote
import com.trustify.app.data.DecoyPhoto
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class DecoyAppId {
    HOME,
    PHOTOS,
    MESSAGES,
    NOTES,
    CALCULATOR,
    CLOCK,
    PHONE,
    SETTINGS
}

/**
 * Self-contained Decoy Phone experience (no second launcher required).
 * Secret exit to Unified Lockscreen:
 *  1) Long-press the top-left status bar clock, OR
 *  2) Open Settings -> About phone -> tap "Build number" 5 times.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DecoyPhoneScreen(
    photos: List<DecoyPhoto>,
    messageThreads: List<DecoyMessageThread>,
    notes: List<DecoyNote>,
    callLogs: List<DecoyCallLog>,
    onSecretExitRequested: () -> Unit
) {
    var activeApp by remember { mutableStateOf(DecoyAppId.HOME) }
    var currentTime by remember { mutableStateOf(formatShortTime()) }
    var currentDate by remember { mutableStateOf(formatHomeDate()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatShortTime()
            currentDate = formatHomeDate()
            delay(15_000L)
        }
    }

    when (activeApp) {
        DecoyAppId.PHOTOS -> {
            DecoyGalleryApp(photos = photos, onBackToHome = { activeApp = DecoyAppId.HOME })
            return
        }
        DecoyAppId.MESSAGES -> {
            DecoyMessagesApp(initialThreads = messageThreads, onBackToHome = { activeApp = DecoyAppId.HOME })
            return
        }
        DecoyAppId.NOTES -> {
            DecoyNotesApp(notes = notes, onBackToHome = { activeApp = DecoyAppId.HOME })
            return
        }
        DecoyAppId.CALCULATOR -> {
            DecoyCalculatorApp(onBackToHome = { activeApp = DecoyAppId.HOME })
            return
        }
        DecoyAppId.CLOCK -> {
            DecoyClockApp(onBackToHome = { activeApp = DecoyAppId.HOME })
            return
        }
        DecoyAppId.PHONE -> {
            DecoyDialerApp(callLogs = callLogs, onBackToHome = { activeApp = DecoyAppId.HOME })
            return
        }
        DecoyAppId.SETTINGS -> {
            DecoySettingsApp(
                onBackToHome = { activeApp = DecoyAppId.HOME },
                onSecretExitRequested = onSecretExitRequested
            )
            return
        }
        DecoyAppId.HOME -> {
            // Stay inside Decoy Home on Back press
            BackHandler(enabled = true) { }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2038),
                        Color(0xFF17324F),
                        Color(0xFF1E3A5F),
                        Color(0xFF0F172A)
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Authentic status bar — long-press clock to trigger secret exit to Unified Lockscreen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentTime,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .combinedClickable(
                            onClick = {},
                            onLongClick = onSecretExitRequested
                        )
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Icon(Icons.Default.SignalCellularAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Text("74%", color = Color.White, fontSize = 12.sp)
                    Icon(Icons.Default.BatteryStd, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // At-a-Glance Date + Weather widget
            Column(modifier = Modifier.padding(horizontal = 6.dp)) {
                Text(
                    text = currentDate,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Normal
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "71°F · Partly cloudy",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // App icons grid (clean everyday apps)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DecoyAppIcon(
                    label = "Photos",
                    icon = Icons.Default.PhotoLibrary,
                    bgColor = Color(0xFF0EA5E9),
                    onClick = { activeApp = DecoyAppId.PHOTOS }
                )
                DecoyAppIcon(
                    label = "Notes",
                    icon = Icons.Default.Description,
                    bgColor = Color(0xFFF59E0B),
                    onClick = { activeApp = DecoyAppId.NOTES }
                )
                DecoyAppIcon(
                    label = "Clock",
                    icon = Icons.Default.AccessTime,
                    bgColor = Color(0xFF6366F1),
                    onClick = { activeApp = DecoyAppId.CLOCK }
                )
                DecoyAppIcon(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    bgColor = Color(0xFF475569),
                    onClick = { activeApp = DecoyAppId.SETTINGS }
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Search bar pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Search apps & web",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Bottom Dock
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DecoyAppIcon(
                    label = "Phone",
                    icon = Icons.Default.Call,
                    bgColor = Color(0xFF10B981),
                    onClick = { activeApp = DecoyAppId.PHONE }
                )
                DecoyAppIcon(
                    label = "Messages",
                    icon = Icons.Default.Message,
                    bgColor = Color(0xFF2563EB),
                    onClick = { activeApp = DecoyAppId.MESSAGES }
                )
                DecoyAppIcon(
                    label = "Photos",
                    icon = Icons.Default.PhotoLibrary,
                    bgColor = Color(0xFF0284C7),
                    onClick = { activeApp = DecoyAppId.PHOTOS }
                )
                DecoyAppIcon(
                    label = "Calculator",
                    icon = Icons.Default.Calculate,
                    bgColor = Color(0xFF334155),
                    onClick = { activeApp = DecoyAppId.CALCULATOR }
                )
            }
        }
    }
}

@Composable
private fun DecoyAppIcon(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 12.sp
        )
    }
}

private fun formatShortTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun formatHomeDate(): String =
    SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
