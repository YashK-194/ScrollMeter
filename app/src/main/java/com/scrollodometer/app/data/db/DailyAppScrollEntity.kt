package com.scrollodometer.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_app_scroll")
data class DailyAppScrollEntity(
    @PrimaryKey val id: String,
    val dateString: String,
    val packageName: String,
    val appName: String,
    val scrollDistanceMeters: Double,
    val scrollPixels: Long,
    val reelsSwiped: Int,
    val eventCount: Long,
    val lastUpdatedMs: Long,
    val swipesCount: Int = 0
)
