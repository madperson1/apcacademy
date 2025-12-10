package com.apcacademy.data.repository

import com.apcacademy.data.model.LiveClass
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Live Class operations.
 * Maps to website's LivePage.tsx functionality
 */
@Singleton
class LiveClassRepository @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val liveClassesRef = database.reference.child("liveClasses")
    
    /**
     * Observe live class for a session in real-time.
     */
    fun observeLiveClass(sessionId: String): Flow<LiveClass?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val liveClass = if (snapshot.exists()) {
                    snapshot.getValue(LiveClass::class.java)?.copy(id = snapshot.key ?: "")
                } else null
                trySend(liveClass)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        liveClassesRef.child(sessionId).addValueEventListener(listener)
        
        awaitClose {
            liveClassesRef.child(sessionId).removeEventListener(listener)
        }
    }
    
    /**
     * Get current live class for a session.
     */
    suspend fun getLiveClass(sessionId: String): LiveClass? {
        return try {
            val snapshot = liveClassesRef.child(sessionId).get().await()
            if (snapshot.exists()) {
                snapshot.getValue(LiveClass::class.java)?.copy(id = sessionId)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Admin: Start a live class.
     */
    suspend fun startLiveClass(liveClass: LiveClass): Result<Unit> {
        return try {
            val data = mapOf(
                "id" to liveClass.sessionId,
                "title" to liveClass.title,
                "chapterId" to liveClass.chapterId,
                "youtubeUrl" to liveClass.youtubeUrl,
                "sessionId" to liveClass.sessionId,
                "isLive" to true,
                "timestamp" to System.currentTimeMillis()
            )
            
            liveClassesRef.child(liveClass.sessionId).setValue(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: End a live class.
     */
    suspend fun endLiveClass(sessionId: String): Result<Unit> {
        return try {
            liveClassesRef.child(sessionId).child("isLive").setValue(false).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Delete live class data.
     */
    suspend fun deleteLiveClass(sessionId: String): Result<Unit> {
        return try {
            liveClassesRef.child(sessionId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
