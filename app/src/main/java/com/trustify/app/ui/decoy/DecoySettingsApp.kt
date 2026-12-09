package com.trustify.app.ui.decoy

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DecoySettingsApp(
    onBackToHome: () -> Unit,
    onSecretExitRequested: () -> Unit
) {
    var showAboutPhone by remember { mutableStateOf(false) }
    var buildTapCount by remember { mutableIntStateOf(0) }

    BackHandler {
        if (showAboutPhone) showAboutPhone = false else onBackToHome()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (showAboutPhone) showAboutPhone = false else onBackToHome()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = if (showAboutPhone) "About phone" else "Settings",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (showAboutPhone) {
            AboutRow("Device name", Build.MODEL ?: "Android Phone")
            AboutRow("Android version", Build.VERSION.RELEASE ?: "14")
            AboutRow("Security update", "November 5, 2026")
            AboutRow("Model", Build.DEVICE ?: "generic")
            AboutRow(
                title = "Build number",
                value = "AP3A.241105.008",
                onClick = {
                    buildTapCount++
                    if (buildTapCount >= 5) {
                        buildTapCount = 0
                        onSecretExitRequested()
                    }
                }
            )
        } else {
            SettingsRow(Icons.Default.Wifi, "Network & internet", "Wi-Fi, mobile, hotspot")
            SettingsRow(Icons.Default.Bluetooth, "Connected devices", "Bluetooth, Cast")
            SettingsRow(Icons.Default.Notifications, "Notifications", "Notification history, conversations")
            SettingsRow(Icons.Default.BatteryStd, "Battery", "74% · Should last until 11:30 PM")
            SettingsRow(Icons.Default.Storage, "Storage", "68.4 GB used of 128 GB")
            SettingsRow(Icons.Default.Brightness6, "Display", "Dark theme, adaptive brightness")
            SettingsRow(
                icon = Icons.Default.Info,
                title = "About phone",
                subtitle = Build.MODEL ?: "Android Phone",
                onClick = { showAboutPhone = true }
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(18.dp))
        Column {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Normal)
            Text(subtitle, color = Color(0xFF94A3B8), fontSize = 13.sp)
        }
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
}

@Composable
private fun AboutRow(
    title: String,
    value: String,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(value, color = Color(0xFF94A3B8), fontSize = 13.sp)
    }
    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
}
