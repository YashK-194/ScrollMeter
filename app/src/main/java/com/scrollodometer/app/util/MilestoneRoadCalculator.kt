package com.scrollodometer.app.util

import com.scrollodometer.app.engine.CountingEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MilestoneRoadItem(
    val id: String,
    val name: String,
    val thresholdMeters: Double,
    val isPassed: Boolean,
    val reachedTimestampMs: Long? = null,
    val remainingDistanceMeters: Double = 0.0
)

data class MilestoneRoadState(
    val recentPassed: List<MilestoneRoadItem>,
    val currentDistanceMeters: Double,
    val totalSwipes: Int,
    val upcoming: List<MilestoneRoadItem>,
    val nextLandmark: CountingEngine.MilestoneDefinition?,
    val distanceToNextLandmarkMeters: Double,
    val progressToNextLandmarkRatio: Float
)

object MilestoneRoadCalculator {

    val LANDMARK_LADDER = CountingEngine.ALL_MILESTONES

    fun calculateRoadState(
        totalMeters: Double,
        totalSwipes: Int,
        reachedTimestamps: Map<String, Long> = emptyMap()
    ): MilestoneRoadState {
        val passedList = LANDMARK_LADDER.filter { it.thresholdMeters <= totalMeters }
        val upcomingList = LANDMARK_LADDER.filter { it.thresholdMeters > totalMeters }

        // Take up to 3 most recent passed (closest to current distance)
        val recentPassedLandmarks = passedList.takeLast(3).map { milestone ->
            MilestoneRoadItem(
                id = milestone.id,
                name = milestone.name,
                thresholdMeters = milestone.thresholdMeters,
                isPassed = true,
                reachedTimestampMs = reachedTimestamps[milestone.id]
            )
        }

        // Take up to 3 upcoming (closest higher thresholds)
        val upcomingLandmarks = upcomingList.take(3).map { milestone ->
            MilestoneRoadItem(
                id = milestone.id,
                name = milestone.name,
                thresholdMeters = milestone.thresholdMeters,
                isPassed = false,
                remainingDistanceMeters = milestone.thresholdMeters - totalMeters
            )
        }

        val nextLandmark = upcomingList.firstOrNull()
        val prevLandmark = passedList.lastOrNull()

        val distanceToNext = if (nextLandmark != null) {
            (nextLandmark.thresholdMeters - totalMeters).coerceAtLeast(0.0)
        } else {
            0.0
        }

        val progressRatio = if (nextLandmark != null) {
            val startMeters = prevLandmark?.thresholdMeters ?: 0.0
            val range = nextLandmark.thresholdMeters - startMeters
            if (range > 0) {
                ((totalMeters - startMeters) / range).toFloat().coerceIn(0f, 1f)
            } else 1f
        } else {
            1f
        }

        return MilestoneRoadState(
            recentPassed = recentPassedLandmarks,
            currentDistanceMeters = totalMeters,
            totalSwipes = totalSwipes,
            upcoming = upcomingLandmarks,
            nextLandmark = nextLandmark,
            distanceToNextLandmarkMeters = distanceToNext,
            progressToNextLandmarkRatio = progressRatio
        )
    }

    fun formatTimestamp(timestampMs: Long): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.US)
        return "Reached " + sdf.format(Date(timestampMs))
    }
}
