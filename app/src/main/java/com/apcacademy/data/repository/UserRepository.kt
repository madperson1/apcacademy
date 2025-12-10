package com.apcacademy.data.repository

import com.apcacademy.data.model.PaymentRecord
import com.apcacademy.data.model.User
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for User profile and session management operations.
 * Maps to website's enrollment.ts
 */
@Singleton
class UserRepository @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val usersRef = database.reference.child("users")
    
    /**
     * Get user profile by UID.
     */
    suspend fun getUserProfile(uid: String): User? {
        return try {
            val snapshot = usersRef.child(uid).get().await()
            if (snapshot.exists()) {
                snapshot.getValue(User::class.java)?.copy(uid = uid)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Observe user profile changes in real-time.
     */
    fun observeUserProfile(uid: String): Flow<User?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = if (snapshot.exists()) {
                    snapshot.getValue(User::class.java)?.copy(uid = uid)
                } else null
                trySend(user)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        usersRef.child(uid).addValueEventListener(listener)
        
        awaitClose {
            usersRef.child(uid).removeEventListener(listener)
        }
    }
    
    /**
     * Register a new user.
     */
    suspend fun registerUser(user: User): Result<Unit> {
        return try {
            val profileData = mapOf(
                "uid" to user.uid,
                "name" to user.name,
                "email" to user.email,
                "picture" to user.picture,
                "institution" to (user.institution ?: ""),
                "phone" to (user.phone ?: ""),
                "purchasedSessions" to user.purchasedSessions,
                "payments" to user.payments,
                "isAdmin" to (user.email == User.ADMIN_EMAIL),
                "isBanned" to false,
                "lastLogin" to Instant.now().toString(),
                "createdAt" to Instant.now().toString()
            )
            
            usersRef.child(user.uid).updateChildren(profileData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update user profile fields.
     */
    suspend fun updateUserProfile(uid: String, updates: Map<String, Any?>): Result<Unit> {
        return try {
            usersRef.child(uid).updateChildren(updates.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update last login timestamp.
     */
    suspend fun updateLastLogin(uid: String) {
        try {
            usersRef.child(uid).child("lastLogin").setValue(Instant.now().toString()).await()
        } catch (e: Exception) {
            // Silent fail for login timestamp
        }
    }
    
    /**
     * Purchase a session for a user.
     */
    suspend fun purchaseSession(uid: String, sessionId: String, payment: PaymentRecord): Result<Unit> {
        return try {
            val userSnapshot = usersRef.child(uid).get().await()
            val currentPurchased = userSnapshot.child("purchasedSessions")
                .children.mapNotNull { it.getValue(String::class.java) }
                .toMutableList()
            
            if (!currentPurchased.contains(sessionId)) {
                currentPurchased.add(sessionId)
                
                val currentPayments = userSnapshot.child("payments")
                    .children.mapNotNull { it.getValue(PaymentRecord::class.java) }
                    .toMutableList()
                currentPayments.add(payment)
                
                usersRef.child(uid).updateChildren(mapOf(
                    "purchasedSessions" to currentPurchased,
                    "payments" to currentPayments
                )).await()
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Get all users.
     */
    suspend fun getAllUsers(): List<User> {
        return try {
            val snapshot = usersRef.get().await()
            snapshot.children.mapNotNull { child ->
                child.getValue(User::class.java)?.copy(uid = child.key ?: "")
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Admin: Get users by session.
     */
    suspend fun getUsersBySession(sessionId: String): List<User> {
        return getAllUsers().filter { user ->
            user.purchasedSessions.contains(sessionId)
        }
    }
    
    /**
     * Admin: Grant session access to a user.
     */
    suspend fun grantSessionAccess(uid: String, sessionId: String): Result<Unit> {
        return try {
            val snapshot = usersRef.child(uid).child("purchasedSessions").get().await()
            val currentSessions = snapshot.children
                .mapNotNull { it.getValue(String::class.java) }
                .toMutableList()
            
            if (!currentSessions.contains(sessionId)) {
                currentSessions.add(sessionId)
                usersRef.child(uid).child("purchasedSessions").setValue(currentSessions).await()
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Revoke session access from a user.
     */
    suspend fun revokeSessionAccess(uid: String, sessionId: String): Result<Unit> {
        return try {
            val snapshot = usersRef.child(uid).child("purchasedSessions").get().await()
            val currentSessions = snapshot.children
                .mapNotNull { it.getValue(String::class.java) }
                .filter { it != sessionId }
            
            usersRef.child(uid).child("purchasedSessions").setValue(currentSessions).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Toggle user ban status.
     */
    suspend fun toggleUserBan(uid: String, currentBanStatus: Boolean): Result<Unit> {
        return try {
            usersRef.child(uid).child("isBanned").setValue(!currentBanStatus).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
