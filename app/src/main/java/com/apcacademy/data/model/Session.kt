package com.apcacademy.data.model

/**
 * Represents a course session in APC Academy.
 * Maps to the Firebase Realtime Database 'sessions' node.
 */
data class Session(
    val id: String = "",
    val name: String = "",
    val price: Int = 0,       // Price in BDT
    val createdAt: String = ""
)
