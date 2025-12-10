package com.apcacademy.data.repository

import com.apcacademy.data.model.Session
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
 * Repository for Session management operations.
 * Maps to website's session functions in enrollment.ts
 */
@Singleton
class SessionRepository @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val sessionsRef = database.reference.child("sessions")
    
    /**
     * Get all sessions.
     */
    suspend fun getAllSessions(): List<Session> {
        return try {
            val snapshot = sessionsRef.get().await()
            snapshot.children.mapNotNull { child ->
                child.getValue(Session::class.java)?.copy(id = child.key ?: "")
            }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Observe all sessions in real-time.
     */
    fun observeSessions(): Flow<List<Session>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val sessions = snapshot.children.mapNotNull { child ->
                    child.getValue(Session::class.java)?.copy(id = child.key ?: "")
                }.sortedByDescending { it.createdAt }
                trySend(sessions)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        sessionsRef.addValueEventListener(listener)
        
        awaitClose {
            sessionsRef.removeEventListener(listener)
        }
    }
    
    /**
     * Get a session by ID.
     */
    suspend fun getSession(sessionId: String): Session? {
        return try {
            val snapshot = sessionsRef.child(sessionId).get().await()
            if (snapshot.exists()) {
                snapshot.getValue(Session::class.java)?.copy(id = sessionId)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Admin: Create a new session.
     */
    suspend fun createSession(name: String, price: Int): Result<String> {
        return try {
            val newRef = sessionsRef.push()
            val sessionId = newRef.key ?: throw Exception("Failed to generate session ID")
            
            val session = Session(
                id = sessionId,
                name = name.trim(),
                price = price,
                createdAt = Instant.now().toString()
            )
            
            newRef.setValue(session).await()
            Result.success(sessionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Update session details.
     */
    suspend fun updateSession(sessionId: String, name: String? = null, price: Int? = null): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>()
            name?.let { updates["name"] = it.trim() }
            price?.let { updates["price"] = it }
            
            if (updates.isNotEmpty()) {
                sessionsRef.child(sessionId).updateChildren(updates).await()
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Delete a session and its lectures.
     */
    suspend fun deleteSession(sessionId: String): Result<Unit> {
        return try {
            // Delete lectures for this session
            database.reference.child("lectures").child(sessionId).removeValue().await()
            // Delete the session
            sessionsRef.child(sessionId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
