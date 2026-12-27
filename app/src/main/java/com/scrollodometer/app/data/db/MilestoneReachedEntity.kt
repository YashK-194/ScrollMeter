package com.scrollodometer.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milestone_reached")
data class MilestoneReachedEntity(
    @PrimaryKey val id: String,
    val dateString: String,
    val milestoneId: String,
    val reachedTimestampMs: Long
)
