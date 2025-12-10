package com.apcacademy.data.repository

import com.apcacademy.data.model.Lecture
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
 * Repository for Lecture management operations.
 * Maps to website's contentManagement.ts
 */
@Singleton
class LectureRepository @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val lecturesRef = database.reference.child("lectures")
    
    /**
     * Get all lectures for a session.
     */
    suspend fun getLecturesBySession(sessionId: String): List<Lecture> {
        return try {
            val snapshot = lecturesRef.child(sessionId).get().await()
            snapshot.children.mapNotNull { child ->
                child.getValue(Lecture::class.java)?.copy(id = child.key ?: "")
            }.sortedBy { it.timestamp }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Get lectures for a specific chapter in a session.
     */
    suspend fun getLecturesByChapter(sessionId: String, chapterId: Int): List<Lecture> {
        return getLecturesBySession(sessionId).filter { it.chapterId == chapterId }
    }
    
    /**
     * Observe lectures for a session in real-time.
     */
    fun observeLectures(sessionId: String): Flow<List<Lecture>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lectures = snapshot.children.mapNotNull { child ->
                    child.getValue(Lecture::class.java)?.copy(id = child.key ?: "")
                }.sortedBy { it.timestamp }
                trySend(lectures)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        lecturesRef.child(sessionId).addValueEventListener(listener)
        
        awaitClose {
            lecturesRef.child(sessionId).removeEventListener(listener)
        }
    }
    
    /**
     * Get a specific lecture by ID.
     */
    suspend fun getLecture(sessionId: String, lectureId: String): Lecture? {
        return try {
            val snapshot = lecturesRef.child(sessionId).child(lectureId).get().await()
            if (snapshot.exists()) {
                snapshot.getValue(Lecture::class.java)?.copy(id = lectureId)
            } else null
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Observe a specific lecture in real-time.
     */
    fun observeLecture(sessionId: String, lectureId: String): Flow<Lecture?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lecture = if (snapshot.exists()) {
                    snapshot.getValue(Lecture::class.java)?.copy(id = lectureId)
                } else null
                trySend(lecture)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        lecturesRef.child(sessionId).child(lectureId).addValueEventListener(listener)
        
        awaitClose {
            lecturesRef.child(sessionId).child(lectureId).removeEventListener(listener)
        }
    }
    
    /**
     * Admin: Add a new lecture.
     */
    suspend fun addLecture(sessionId: String, lecture: Lecture): Result<String> {
        return try {
            val newRef = lecturesRef.child(sessionId).push()
            val lectureId = newRef.key ?: throw Exception("Failed to generate lecture ID")
            
            val lectureData = lecture.copy(
                id = lectureId,
                timestamp = System.currentTimeMillis()
            )
            
            newRef.setValue(lectureData).await()
            Result.success(lectureId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Update a lecture.
     */
    suspend fun updateLecture(sessionId: String, lectureId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            lecturesRef.child(sessionId).child(lectureId).updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Delete a lecture.
     */
    suspend fun deleteLecture(sessionId: String, lectureId: String): Result<Unit> {
        return try {
            lecturesRef.child(sessionId).child(lectureId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Increment view count for a lecture.
     */
    suspend fun incrementViewCount(sessionId: String, lectureId: String) {
        try {
            val ref = lecturesRef.child(sessionId).child(lectureId).child("viewCount")
            val snapshot = ref.get().await()
            val currentCount = snapshot.getValue(Int::class.java) ?: 0
            ref.setValue(currentCount + 1).await()
        } catch (e: Exception) {
            // Silent fail for view count
        }
    }
}
