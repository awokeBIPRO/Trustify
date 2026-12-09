package com.trustify.app.ui.dashboard

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trustify.app.data.DecoyMessageThread
import com.trustify.app.data.DecoyNote
import com.trustify.app.data.DecoyPhoto
import com.trustify.app.data.DecoyPhotoRenderer
import com.trustify.app.data.DecoyRepository
import com.trustify.app.security.DeadScreenWakeTarget
import com.trustify.app.security.GestureStep
import com.trustify.app.security.SecurityManager
import com.trustify.app.security.TilePanicAction

@Composable
fun DashboardScreen(
    securityManager: SecurityManager,
    decoyRepository: DecoyRepository,
    onLaunchDecoyMode: () -> Unit,
    onLaunchFakeDead: () -> Unit,
    onLaunchLockscreen: () -> Unit,
    onReturnToRealPhone: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var photos by remember { mutableStateOf(decoyRepository.getPhotos()) }
    var threads by remember { mutableStateOf(decoyRepository.getMessageThreads()) }
    var notes by remember { mutableStateOf(decoyRepository.getNotes()) }

    var screenPinning by remember { mutableStateOf(securityManager.isScreenPinningEnabled()) }
    var hapticWake by remember { mutableStateOf(securityManager.isHapticOnSecretWake()) }
    var secretPattern by remember { mutableStateOf(securityManager.getSecretPattern()) }
    var tileAction by remember { mutableStateOf(securityManager.getTilePanicAction()) }
    var wakeTarget by remember { mutableStateOf(securityManager.getDeadScreenWakeTarget()) }

    var showAddMessageDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var pinDialogMode by remember { mutableStateOf<String?>(null) } // "REAL" or "DECOY"
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val added = decoyRepository.importUserPhoto(uri)
            if (added != null) {
                photos = decoyRepository.getPhotos()
                statusBanner = "Added harmless photo to Decoy Gallery."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Trustify",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Real Mode · Protected",
                        color = Color(0xFF34D399),
                        fontSize = 12.sp
                    )
                }
            }
            OutlinedButton(
                onClick = onReturnToRealPhone,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Real Phone", fontSize = 12.sp)
            }
        }

        statusBanner?.let { msg ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { statusBanner = null }, modifier = Modifier.size(20.dp)) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Panic") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Decoy Data") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Security") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        PanicActionCard(
                            icon = Icons.Default.PhonelinkLock,
                            accent = Color(0xFF0EA5E9),
                            title = "Hand Over in Decoy Mode",
                            subtitle = "Opens the clean boring phone immediately. Real gallery, messages & apps stay hidden.",
                            buttonLabel = "Launch Decoy Phone",
                            onClick = onLaunchDecoyMode
                        )
                    }
                    item {
                        PanicActionCard(
                            icon = Icons.Default.PowerSettingsNew,
                            accent = Color(0xFF818CF8),
                            title = "Fake \"Phone is Off\"",
                            subtitle = "Turns screen pitch black like battery is dead. Wakes only for: ${GestureStep.formatReadable(secretPattern)}",
                            buttonLabel = "Arm Dead Screen",
                            onClick = onLaunchFakeDead
                        )
                    }
                    item {
                        PanicActionCard(
                            icon = Icons.Default.Lock,
                            accent = Color(0xFF34D399),
                            title = "Unified Dual-PIN Lockscreen",
                            subtitle = "Enter your Decoy PIN if forced to unlock — boots the clean phone. Real PIN unlocks Trustify.",
                            buttonLabel = "Open Lockscreen",
                            onClick = onLaunchLockscreen
                        )
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "How to Exit Decoy Mode",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "• Long-press the top-left status bar clock on the Decoy Home Screen, OR\n" +
                                        "• Open Decoy Settings → About phone → tap \"Build number\" 5 times.\n" +
                                        "Then enter your Real PIN on the lockscreen.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tip: Add the \"Panic Mode\" tile to your Android Quick Settings shade for 1-tap activation from anywhere.",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Decoy Photos section
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Decoy Gallery (${photos.size})",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 16.sp
                            )
                            Button(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Photo", fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(photos, key = { it.id }) { photo ->
                                Box(
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    DecoyPhotoRenderer(photo = photo, modifier = Modifier.fillMaxSize())
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .clickable {
                                                decoyRepository.deletePhoto(photo.id)
                                                photos = decoyRepository.getPhotos()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Remove",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Decoy Messages section
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Decoy Messages (${threads.size})",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 16.sp
                            )
                            TextButton(onClick = { showAddMessageDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Thread")
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            threads.forEach { thread ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(thread.senderName, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 14.sp)
                                            Text(
                                                thread.messages.lastOrNull()?.text.orEmpty(),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 12.sp,
                                                maxLines = 1
                                            )
                                        }
                                        IconButton(onClick = {
                                            decoyRepository.deleteThread(thread.id)
                                            threads = decoyRepository.getMessageThreads()
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF94A3B8))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Decoy Notes section
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Decoy Notes (${notes.size})",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 16.sp
                            )
                            TextButton(onClick = { showAddNoteDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Note")
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            notes.forEach { note ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(note.title, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 14.sp)
                                            Text(
                                                note.body.replace("\n", " "),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 12.sp,
                                                maxLines = 1
                                            )
                                        }
                                        IconButton(onClick = {
                                            decoyRepository.deleteNote(note.id)
                                            notes = decoyRepository.getNotes()
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFF94A3B8))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                decoyRepository.resetToDefaults()
                                photos = decoyRepository.getPhotos()
                                threads = decoyRepository.getMessageThreads()
                                notes = decoyRepository.getNotes()
                                statusBanner = "Decoy content restored to defaults."
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Decoy Content to Defaults")
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Dual PINs", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { pinDialogMode = "REAL" },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Change Real PIN", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { pinDialogMode = "DECOY" },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Change Decoy PIN", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Secret Black-Screen Pattern", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = GestureStep.formatReadable(secretPattern),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val preset1 = GestureStep.DEFAULT_PATTERN
                                    val preset2 = listOf(GestureStep.HOLD, GestureStep.TAP, GestureStep.HOLD)
                                    val preset3 = listOf(GestureStep.TAP, GestureStep.HOLD, GestureStep.TAP, GestureStep.HOLD)
                                    FilterChip(
                                        selected = secretPattern == preset1,
                                        onClick = {
                                            secretPattern = preset1
                                            securityManager.setSecretPattern(preset1)
                                        },
                                        label = { Text("T-T-H-T", fontSize = 12.sp) }
                                    )
                                    FilterChip(
                                        selected = secretPattern == preset2,
                                        onClick = {
                                            secretPattern = preset2
                                            securityManager.setSecretPattern(preset2)
                                        },
                                        label = { Text("H-T-H", fontSize = 12.sp) }
                                    )
                                    FilterChip(
                                        selected = secretPattern == preset3,
                                        onClick = {
                                            secretPattern = preset3
                                            securityManager.setSecretPattern(preset3)
                                        },
                                        label = { Text("T-H-T-H", fontSize = 12.sp) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Screen Pinning in Decoy Mode", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                        Text("Prevents friends from swiping out to your real apps.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                    }
                                    Switch(
                                        checked = screenPinning,
                                        onCheckedChange = {
                                            screenPinning = it
                                            securityManager.setScreenPinningEnabled(it)
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Subtle Haptic on Secret Wake", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                        Text("Brief vibration when your black-screen tap pattern matches.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                                    }
                                    Switch(
                                        checked = hapticWake,
                                        onCheckedChange = {
                                            hapticWake = it
                                            securityManager.setHapticOnSecretWake(it)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Quick Settings Tile Action", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TilePanicAction.entries.forEach { action ->
                                        FilterChip(
                                            selected = tileAction == action,
                                            onClick = {
                                                tileAction = action
                                                securityManager.setTilePanicAction(action)
                                            },
                                            label = {
                                                Text(
                                                    when (action) {
                                                        TilePanicAction.DECOY_MODE -> "Decoy"
                                                        TilePanicAction.FAKE_DEAD -> "Fake Off"
                                                        TilePanicAction.LOCKSCREEN -> "Lock"
                                                    },
                                                    fontSize = 12.sp
                                                )
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Text("Dead Screen Secret Wake Opens", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DeadScreenWakeTarget.entries.forEach { target ->
                                        FilterChip(
                                            selected = wakeTarget == target,
                                            onClick = {
                                                wakeTarget = target
                                                securityManager.setDeadScreenWakeTarget(target)
                                            },
                                            label = {
                                                Text(
                                                    if (target == DeadScreenWakeTarget.LOCKSCREEN) "Lockscreen" else "Real Mode",
                                                    fontSize = 12.sp
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMessageDialog) {
        var sender by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddMessageDialog = false },
            title = { Text("Add Decoy Message") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = sender, onValueChange = { sender = it }, label = { Text("Sender name") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Boring message text") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    decoyRepository.addDecoyThread(sender, body)
                    threads = decoyRepository.getMessageThreads()
                    showAddMessageDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddMessageDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddNoteDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = { Text("Add Decoy Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Note title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Note body") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    decoyRepository.addNote(title, body)
                    notes = decoyRepository.getNotes()
                    showAddNoteDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) { Text("Cancel") }
            }
        )
    }

    pinDialogMode?.let { mode ->
        var newPin by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { pinDialogMode = null },
            title = { Text(if (mode == "REAL") "Change Real PIN" else "Change Decoy PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { newPin = it; err = null } },
                        label = { Text("New PIN (4–6 digits)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true
                    )
                    err?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPin.length < 4) {
                        err = "PIN must be at least 4 digits."
                    } else {
                        val ok = if (mode == "REAL") {
                            securityManager.updateRealPin(newPin)
                        } else {
                            securityManager.updateDecoyPin(newPin)
                        }
                        if (ok) {
                            statusBanner = if (mode == "REAL") "Real PIN updated." else "Decoy PIN updated."
                            pinDialogMode = null
                        } else {
                            err = "Real PIN and Decoy PIN cannot be identical."
                        }
                    }
                }) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { pinDialogMode = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PanicActionCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(buttonLabel, color = Color(0xFF06131F), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
