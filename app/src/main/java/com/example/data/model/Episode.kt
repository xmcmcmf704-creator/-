package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "episodes")
data class Episode(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val author: String,
    val duration: String,
    val isReleased: Boolean,
    val releaseDate: String,    // For scheduled episodes e.g. "الجمعة القادمة الساعة 12:00 منتصف الليل"
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val viewsCount: Int = 0,
    val themeTag: String = "عام", // e.g. "جن", "مقابر", "بيوت مسكونة"
    val commentCount: Int = 0
)
