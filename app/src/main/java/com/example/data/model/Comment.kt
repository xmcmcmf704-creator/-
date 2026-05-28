package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val episodeId: Int,
    val username: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val likedByUsers: String = "", // Comma-separated usernames who liked this comment
    val isApproved: Boolean = true, // To identify if moderated / blocked
    val isReported: Boolean = false  // User flag for inappropriate content
)
