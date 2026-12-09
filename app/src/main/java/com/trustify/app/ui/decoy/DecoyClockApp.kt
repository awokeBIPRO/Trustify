package com.trustify.app.ui.decoy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DecoyClockApp(onBackToHome: () -> Unit) {
    BackHandler { onBackToHome() }

    var tabIndex by remember { mutableIntStateOf(0) }
    var alarm1 by remember { mutableStateOf(true) }
    var alarm2 by remember { mutableStateOf(true) }
    var alarm3 by remember { mutableStateOf(false) }

    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(running) {
        while (running) {
            delay(50L)
            elapsedMs += 50L
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackToHome) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text("Clock", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = Color(0xFF0E1117),
            contentColor = Color(0xFF38BDF8)
        ) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Alarm") })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Stopwatch") })
        }

        when (tabIndex) {
            0 -> {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AlarmCard("06:45", "Mon–Fri · Work", alarm1) { alarm1 = it }
                    AlarmCard("07:00", "Mon–Fri · Backup", alarm2) { alarm2 = it }
                    AlarmCard("09:00", "Sat, Sun · Weekend", alarm3) { alarm3 = it }
                }
            }
            1 -> {
                val secs = (elapsedMs / 1000) % 60
                val mins = (elapsedMs / 60000) % 60
                val centis = (elapsedMs % 1000) / 10
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = String.format(Locale.US, "%02d:%02d.%02d", mins, secs, centis),
                        color = Color.White,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Light
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(onClick = { running = !running }) {
                            Text(if (running) "Pause" else "Start")
                        }
                        OutlinedButton(onClick = {
                            running = false
                            elapsedMs = 0L
                        }) {
                            Text("Reset")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmCard(
    time: String,
    subtitle: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171E2C)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = time,
                    color = if (enabled) Color.White else Color(0xFF64748B),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp
                )
            }
            Switch(checked = enabled, onCheckedChange = onToggle)
        }
    }
}
