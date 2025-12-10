package com.apcacademy.data.repository

import com.apcacademy.data.model.Comment
import com.apcacademy.data.model.Reply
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
 * Repository for Comment and Reply operations.
 * Maps to website's interaction.ts
 */
@Singleton
class CommentRepository @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val commentsRef = database.reference.child("comments")
    
    /**
     * Observe comments for a lecture in real-time.
     */
    fun observeComments(lectureId: String): Flow<List<Comment>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val comments = snapshot.children.mapNotNull { commentSnapshot ->
                    val comment = commentSnapshot.getValue(Comment::class.java)?.copy(
                        id = commentSnapshot.key ?: ""
                    )
                    
                    // Parse replies
                    val replies = commentSnapshot.child("replies").children.mapNotNull { replySnapshot ->
                        replySnapshot.getValue(Reply::class.java)?.copy(
                            id = replySnapshot.key ?: ""
                        )
                    }.sortedBy { it.timestamp }
                    
                    comment?.copy(replies = replies)
                }.sortedByDescending { it.timestamp }
                
                trySend(comments)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        commentsRef.child(lectureId).addValueEventListener(listener)
        
        awaitClose {
            commentsRef.child(lectureId).removeEventListener(listener)
        }
    }
    
    /**
     * Add a new comment.
     */
    suspend fun addComment(lectureId: String, comment: Comment): Result<String> {
        return try {
            val newRef = commentsRef.child(lectureId).push()
            val commentId = newRef.key ?: throw Exception("Failed to generate comment ID")
            
            val commentData = mapOf(
                "userId" to comment.userId,
                "userName" to comment.userName,
                "userPicture" to comment.userPicture,
                "text" to comment.text,
                "timestamp" to System.currentTimeMillis(),
                "votes" to emptyMap<String, String>(),
                "isHidden" to false
            )
            
            newRef.setValue(commentData).await()
            Result.success(commentId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add a reply to a comment.
     */
    suspend fun addReply(lectureId: String, commentId: String, reply: Reply): Result<String> {
        return try {
            val newRef = commentsRef.child(lectureId).child(commentId).child("replies").push()
            val replyId = newRef.key ?: throw Exception("Failed to generate reply ID")
            
            val replyData = mapOf(
                "userId" to reply.userId,
                "userName" to reply.userName,
                "userPicture" to reply.userPicture,
                "text" to reply.text,
                "timestamp" to System.currentTimeMillis(),
                "isHidden" to false
            )
            
            newRef.setValue(replyData).await()
            Result.success(replyId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Vote on a comment (like/dislike).
     */
    suspend fun voteComment(lectureId: String, commentId: String, userId: String, voteType: String): Result<Unit> {
        return try {
            val voteRef = commentsRef.child(lectureId).child(commentId).child("votes").child(userId)
            
            val currentVote = voteRef.get().await().getValue(String::class.java)
            
            if (currentVote == voteType) {
                // Remove vote if same type
                voteRef.removeValue().await()
            } else {
                // Set or change vote
                voteRef.setValue(voteType).await()
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Delete a comment.
     */
    suspend fun deleteComment(lectureId: String, commentId: String): Result<Unit> {
        return try {
            commentsRef.child(lectureId).child(commentId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Toggle comment visibility.
     */
    suspend fun toggleCommentVisibility(lectureId: String, commentId: String, currentHidden: Boolean): Result<Unit> {
        return try {
            commentsRef.child(lectureId).child(commentId).child("isHidden")
                .setValue(!currentHidden).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Admin: Delete a reply.
     */
    suspend fun deleteReply(lectureId: String, commentId: String, replyId: String): Result<Unit> {
        return try {
            commentsRef.child(lectureId).child(commentId).child("replies").child(replyId)
                .removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
