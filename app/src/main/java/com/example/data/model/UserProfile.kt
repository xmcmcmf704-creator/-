package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single profile row
    val username: String = "زائر مجهول",
    val email: String = "guest@midnighthorror.com",
    val loginMethod: String = "Guest", // "Google", "Facebook", "Guest"
    val profilePic: String = "",
    val isLoggedIn: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis()
)
