package com.trustify.app.data

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.UUID

class DecoyRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getPhotos(): List<DecoyPhoto> {
        val raw = prefs.getString(KEY_PHOTOS, null) ?: return defaultPhotos()
        return try {
            val type = object : TypeToken<List<DecoyPhoto>>() {}.type
            val parsed: List<DecoyPhoto>? = gson.fromJson(raw, type)
            if (parsed.isNullOrEmpty()) defaultPhotos() else parsed
        } catch (_: Exception) {
            defaultPhotos()
        }
    }

    fun savePhotos(photos: List<DecoyPhoto>) {
        prefs.edit().putString(KEY_PHOTOS, gson.toJson(photos)).apply()
    }

    fun importUserPhoto(uri: Uri, album: String = "Camera"): DecoyPhoto? {
        return try {
            val dir = File(context.filesDir, "decoy_photos")
            if (!dir.exists()) dir.mkdirs()
            val fileName = "decoy_${UUID.randomUUID()}.jpg"
            val destFile = File(dir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            val newPhoto = DecoyPhoto(
                title = "IMG_${System.currentTimeMillis() % 100000}",
                album = album,
                dateLabel = "Today",
                artKey = null,
                localFilePath = destFile.absolutePath
            )
            val updated = listOf(newPhoto) + getPhotos()
            savePhotos(updated)
            newPhoto
        } catch (_: Exception) {
            null
        }
    }

    fun deletePhoto(photoId: String) {
        val current = getPhotos()
        val target = current.firstOrNull { it.id == photoId }
        target?.localFilePath?.let { path ->
            runCatching { File(path).delete() }
        }
        val remaining = current.filterNot { it.id == photoId }
        savePhotos(remaining)
    }

    fun getMessageThreads(): List<DecoyMessageThread> {
        val raw = prefs.getString(KEY_MESSAGES, null) ?: return defaultMessageThreads()
        return try {
            val type = object : TypeToken<List<DecoyMessageThread>>() {}.type
            val parsed: List<DecoyMessageThread>? = gson.fromJson(raw, type)
            if (parsed.isNullOrEmpty()) defaultMessageThreads() else parsed
        } catch (_: Exception) {
            defaultMessageThreads()
        }
    }

    fun saveMessageThreads(threads: List<DecoyMessageThread>) {
        prefs.edit().putString(KEY_MESSAGES, gson.toJson(threads)).apply()
    }

    fun addDecoyThread(senderName: String, previewText: String) {
        val thread = DecoyMessageThread(
            senderName = senderName.ifBlank { "Contact" },
            phoneNumber = "+1 (555) 019-${(1000..9999).random()}",
            avatarColorHex = listOf(0xFF0EA5E9, 0xFF10B981, 0xFF8B5CF6, 0xFFF59E0B).random(),
            lastTime = "Just now",
            unreadCount = 0,
            messages = listOf(
                DecoyChatMessage(
                    text = previewText.ifBlank { "Hey, sounds good!" },
                    timestamp = "Just now",
                    isFromMe = false
                )
            )
        )
        saveMessageThreads(listOf(thread) + getMessageThreads())
    }

    fun deleteThread(threadId: String) {
        saveMessageThreads(getMessageThreads().filterNot { it.id == threadId })
    }

    fun getNotes(): List<DecoyNote> {
        val raw = prefs.getString(KEY_NOTES, null) ?: return defaultNotes()
        return try {
            val type = object : TypeToken<List<DecoyNote>>() {}.type
            val parsed: List<DecoyNote>? = gson.fromJson(raw, type)
            if (parsed.isNullOrEmpty()) defaultNotes() else parsed
        } catch (_: Exception) {
            defaultNotes()
        }
    }

    fun saveNotes(notes: List<DecoyNote>) {
        prefs.edit().putString(KEY_NOTES, gson.toJson(notes)).apply()
    }

    fun addNote(title: String, body: String) {
        val note = DecoyNote(
            title = title.ifBlank { "Untitled note" },
            body = body,
            updatedLabel = "Just now"
        )
        saveNotes(listOf(note) + getNotes())
    }

    fun deleteNote(noteId: String) {
        saveNotes(getNotes().filterNot { it.id == noteId })
    }

    fun getCallLogs(): List<DecoyCallLog> = defaultCallLogs()

    fun resetToDefaults() {
        prefs.edit()
            .remove(KEY_PHOTOS)
            .remove(KEY_MESSAGES)
            .remove(KEY_NOTES)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "trustify_decoy_content"
        private const val KEY_PHOTOS = "decoy_photos"
        private const val KEY_MESSAGES = "decoy_messages"
        private const val KEY_NOTES = "decoy_notes"

        fun defaultPhotos(): List<DecoyPhoto> = listOf(
            DecoyPhoto(
                id = "p1",
                title = "Evening sky",
                album = "Camera",
                dateLabel = "Yesterday, 6:42 PM",
                artKey = "sunset_hills"
            ),
            DecoyPhoto(
                id = "p2",
                title = "Morning coffee",
                album = "Camera",
                dateLabel = "Mon, 8:15 AM",
                artKey = "morning_coffee"
            ),
            DecoyPhoto(
                id = "p3",
                title = "Weekend trail",
                album = "Camera",
                dateLabel = "Sun, 2:10 PM",
                artKey = "mountain_lake"
            ),
            DecoyPhoto(
                id = "p4",
                title = "Desk plant",
                album = "Camera",
                dateLabel = "Last week",
                artKey = "potted_plant"
            ),
            DecoyPhoto(
                id = "p5",
                title = "Park walk",
                album = "Camera",
                dateLabel = "Last week",
                artKey = "park_walk"
            ),
            DecoyPhoto(
                id = "p6",
                title = "Beach trip",
                album = "Downloads",
                dateLabel = "2 weeks ago",
                artKey = "ocean_horizon"
            ),
            DecoyPhoto(
                id = "p7",
                title = "Downtown view",
                album = "Downloads",
                dateLabel = "3 weeks ago",
                artKey = "city_evening"
            ),
            DecoyPhoto(
                id = "p8",
                title = "Forecast screenshot",
                album = "Screenshots",
                dateLabel = "Mon, 7:30 AM",
                artKey = "weather_screenshot"
            )
        )

        fun defaultMessageThreads(): List<DecoyMessageThread> = listOf(
            DecoyMessageThread(
                id = "m1",
                senderName = "Mom",
                phoneNumber = "+1 (555) 234-8910",
                avatarColorHex = 0xFF10B981,
                lastTime = "10:24 AM",
                unreadCount = 0,
                messages = listOf(
                    DecoyChatMessage("c1", "Hey! Can you pick up milk on your way home?", "9:50 AM", false),
                    DecoyChatMessage("c2", "Sure thing, need anything else?", "10:12 AM", true),
                    DecoyChatMessage("c3", "Just milk and bread, thanks!", "10:24 AM", false)
                )
            ),
            DecoyMessageThread(
                id = "m2",
                senderName = "Package Alert",
                phoneNumber = "28491",
                avatarColorHex = 0xFF0EA5E9,
                lastTime = "Yesterday",
                unreadCount = 0,
                messages = listOf(
                    DecoyChatMessage("c4", "Your package #TRK-40928 is out for delivery today by 8:00 PM.", "Yesterday", false),
                    DecoyChatMessage("c5", "Delivered: Left at front porch.", "Yesterday", false)
                )
            ),
            DecoyMessageThread(
                id = "m3",
                senderName = "Alex",
                phoneNumber = "+1 (555) 842-1192",
                avatarColorHex = 0xFF6366F1,
                lastTime = "Mon",
                unreadCount = 0,
                messages = listOf(
                    DecoyChatMessage("c6", "Are we still on for lunch at 1?", "Mon", false),
                    DecoyChatMessage("c7", "Yep, see you there!", "Mon", true),
                    DecoyChatMessage("c8", "Cool, grabbing a table now.", "Mon", false)
                )
            ),
            DecoyMessageThread(
                id = "m4",
                senderName = "Dental Clinic",
                phoneNumber = "+1 (555) 390-4400",
                avatarColorHex = 0xFFF59E0B,
                lastTime = "Last week",
                unreadCount = 0,
                messages = listOf(
                    DecoyChatMessage("c9", "Reminder: Your routine checkup is scheduled for Thursday at 3:00 PM. Reply C to confirm.", "Last week", false),
                    DecoyChatMessage("c10", "C", "Last week", true)
                )
            ),
            DecoyMessageThread(
                id = "m5",
                senderName = "Carrier Info",
                phoneNumber = "611",
                avatarColorHex = 0xFF64748B,
                lastTime = "2w ago",
                unreadCount = 0,
                messages = listOf(
                    DecoyChatMessage("c11", "Your monthly bill is ready. AutoPay will process on the 15th.", "2w ago", false)
                )
            )
        )

        fun defaultNotes(): List<DecoyNote> = listOf(
            DecoyNote(
                id = "n1",
                title = "Groceries",
                body = "- Oat milk\n- Eggs (12)\n- Sourdough bread\n- Bananas\n- Coffee beans\n- Pasta sauce",
                updatedLabel = "Today, 9:15 AM"
            ),
            DecoyNote(
                id = "n2",
                title = "Weekend errands",
                body = "1. Drop off dry cleaning\n2. Pick up parcel from lobby\n3. Water plants\n4. Renew library book",
                updatedLabel = "Yesterday"
            ),
            DecoyNote(
                id = "n3",
                title = "Books to read",
                body = "- Atomic Habits\n- Project Hail Mary\n- Designing Data-Intensive Applications",
                updatedLabel = "Last week"
            )
        )

        fun defaultCallLogs(): List<DecoyCallLog> = listOf(
            DecoyCallLog("cl1", "Mom", "+1 (555) 234-8910", "Today, 10:15 AM", "INCOMING"),
            DecoyCallLog("cl2", "Alex", "+1 (555) 842-1192", "Yesterday, 12:48 PM", "OUTGOING"),
            DecoyCallLog("cl3", "Spam Likely", "+1 (800) 555-0142", "Mon, 4:02 PM", "MISSED"),
            DecoyCallLog("cl4", "Dental Clinic", "+1 (555) 390-4400", "Last week", "INCOMING")
        )
    }
}
