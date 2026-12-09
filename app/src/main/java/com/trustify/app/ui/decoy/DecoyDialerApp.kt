package com.trustify.app.ui.decoy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trustify.app.data.DecoyCallLog

@Composable
fun DecoyDialerApp(
    callLogs: List<DecoyCallLog>,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    var tabIndex by remember { mutableIntStateOf(0) }
    var dialedNumber by remember { mutableStateOf("") }
    var callStatus by remember { mutableStateOf<String?>(null) }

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
            Text("Phone", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = Color(0xFF0E1117),
            contentColor = Color(0xFF38BDF8)
        ) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Recents") })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Keypad") })
        }

        when (tabIndex) {
            0 -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(callLogs, key = { it.id }) { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val (icon, tint) = when (log.type) {
                                "MISSED" -> Icons.AutoMirrored.Filled.CallMissed to Color(0xFFF87171)
                                "OUTGOING" -> Icons.AutoMirrored.Filled.CallMade to Color(0xFF38BDF8)
                                else -> Icons.AutoMirrored.Filled.CallReceived to Color(0xFF34D399)
                            }
                            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(log.name, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                                Text("${log.number} · ${log.timeLabel}", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                    }
                }
            }
            1 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = dialedNumber.ifEmpty { " " },
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Light
                    )
                    callStatus?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(it, color = Color(0xFF94A3B8), fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("*", "0", "#")
                    )
                    rows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            row.forEach { d ->
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF171E2C))
                                        .clickable {
                                            if (dialedNumber.length < 15) {
                                                dialedNumber += d
                                                callStatus = null
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(d, color = Color.White, fontSize = 26.sp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(28.dp)
                    ) {
                        Spacer(modifier = Modifier.size(48.dp))
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                                .clickable {
                                    if (dialedNumber.isNotEmpty()) {
                                        callStatus = "No SIM signal / Airplane mode"
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = Color.White)
                        }
                        IconButton(onClick = {
                            if (dialedNumber.isNotEmpty()) dialedNumber = dialedNumber.dropLast(1)
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Delete",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
