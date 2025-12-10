package com.apcacademy.data.model

/**
 * Represents a live class session.
 * Maps to the Firebase Realtime Database 'liveClasses/{sessionId}' node.
 */
data class LiveClass(
    val id: String = "",
    val title: String = "",
    val chapterId: Int = 0,
    val youtubeUrl: String = "",     // Full embed URL or Video ID
    val sessionId: String = "",
    val isLive: Boolean = false,     // true if currently broadcasting
    val timestamp: Long = 0L
)
