package com.trustify.app.data

import java.util.UUID

data class DecoyPhoto(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val album: String, // "Camera", "Screenshots", "Downloads"
    val dateLabel: String,
    val artKey: String? = null, // Bundled harmless procedural scene
    val localFilePath: String? = null // User-imported photo stored in app filesDir
)

data class DecoyChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timestamp: String,
    val isFromMe: Boolean
)

data class DecoyMessageThread(
    val id: String = UUID.randomUUID().toString(),
    val senderName: String,
    val phoneNumber: String,
    val avatarColorHex: Long,
    val lastTime: String,
    val unreadCount: Int = 0,
    val messages: List<DecoyChatMessage>
)

data class DecoyNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val updatedLabel: String
)

data class DecoyCallLog(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val number: String,
    val timeLabel: String,
    val type: String // "INCOMING", "OUTGOING", "MISSED"
)
