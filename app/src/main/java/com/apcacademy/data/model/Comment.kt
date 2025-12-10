package com.apcacademy.data.model

/**
 * Represents a comment on a lecture.
 * Maps to the Firebase Realtime Database 'comments/{lectureId}' node.
 */
data class Comment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPicture: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
    val votes: Map<String, String> = emptyMap(), // userId -> "like" or "dislike"
    val replies: List<Reply> = emptyList(),
    val isHidden: Boolean = false
) {
    val likeCount: Int get() = votes.values.count { it == "like" }
    val dislikeCount: Int get() = votes.values.count { it == "dislike" }
    val netVotes: Int get() = likeCount - dislikeCount
}

/**
 * Represents a reply to a comment.
 */
data class Reply(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPicture: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
    val isHidden: Boolean = false
)
