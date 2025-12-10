package com.apcacademy.data.model

/**
 * Represents a user in the APC Academy system.
 * Maps to the Firebase Realtime Database 'users' node.
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val picture: String = "",
    val institution: String? = null,
    val phone: String? = null,
    val purchasedSessions: List<String> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val isAdmin: Boolean = false,
    val isBanned: Boolean = false,
    val lastLogin: String? = null,
    val createdAt: String? = null
) {
    companion object {
        const val ADMIN_EMAIL = "arifsuki5@gmail.com"
    }
    
    /**
     * Check if user has access to a specific session
     */
    fun hasAccessToSession(sessionId: String): Boolean {
        if (isAdmin) return true
        return purchasedSessions.contains(sessionId)
    }
    
    /**
     * Get the first purchased session ID
     */
    fun getActiveSession(): String? {
        return purchasedSessions.firstOrNull()
    }
}

/**
 * Represents a payment record for session purchases.
 */
data class PaymentRecord(
    val id: String = "",           // Transaction ID (TRX-...)
    val amount: String = "",
    val date: String = "",
    val item: String = "",         // Session name (e.g., "SSC 26")
    val sessionId: String = "",    // Session ID that was purchased
    val method: String = "bKash"   // Payment method
)
