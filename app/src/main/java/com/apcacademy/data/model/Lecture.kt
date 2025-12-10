package com.apcacademy.data.model

/**
 * Represents a video lecture in a chapter.
 * Maps to the Firebase Realtime Database 'lectures/{sessionId}' node.
 */
data class Lecture(
    val id: String = "",          // Database key
    val videoId: String = "",     // YouTube Video ID
    val title: String = "",
    val chapterId: Int = 0,
    val timestamp: Long = 0L,
    val viewCount: Int = 0
)
