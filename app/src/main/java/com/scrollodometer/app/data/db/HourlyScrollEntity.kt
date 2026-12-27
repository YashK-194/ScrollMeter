package com.scrollodometer.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hourly_scroll")
data class HourlyScrollEntity(
    @PrimaryKey val id: String,
    val dateString: String,
    val hour: Int,
    val packageName: String,
    val distanceMeters: Double,
    val swipesCount: Int
)
