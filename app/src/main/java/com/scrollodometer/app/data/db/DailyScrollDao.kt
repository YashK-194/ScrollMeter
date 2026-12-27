package com.scrollodometer.app.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class DailyTotalAggregate(
    val dateString: String,
    val totalDistanceMeters: Double,
    val totalReelsSwiped: Int,
    val totalScrollPixels: Long,
    val totalSwipesCount: Int = 0
)

@Dao
interface DailyScrollDao {

    @Query("SELECT * FROM daily_app_scroll WHERE dateString = :dateString")
    fun getTodayAppTotals(dateString: String): Flow<List<DailyAppScrollEntity>>

    @Query("SELECT * FROM daily_app_scroll WHERE dateString = :dateString")
    suspend fun getTodayAppTotalsList(dateString: String): List<DailyAppScrollEntity>

    @Query("SELECT SUM(scrollDistanceMeters) FROM daily_app_scroll WHERE dateString = :dateString")
    fun getTodayTotalDistance(dateString: String): Flow<Double?>

    @Query("SELECT SUM(scrollDistanceMeters) FROM daily_app_scroll WHERE dateString = :dateString")
    suspend fun getTodayTotalDistanceValue(dateString: String): Double?

    @Query("SELECT dateString, SUM(scrollDistanceMeters) AS totalDistanceMeters, SUM(reelsSwiped) AS totalReelsSwiped, SUM(scrollPixels) AS totalScrollPixels, SUM(swipesCount) AS totalSwipesCount FROM daily_app_scroll GROUP BY dateString ORDER BY dateString DESC LIMIT :limit")
    fun getPastDaysTotals(limit: Int): Flow<List<DailyTotalAggregate>>

    @Upsert
    suspend fun upsertAppScroll(entity: DailyAppScrollEntity)

    @Upsert
    suspend fun upsertAppScrolls(entities: List<DailyAppScrollEntity>)

    @Query("DELETE FROM daily_app_scroll WHERE dateString = :dateString")
    suspend fun deleteTodayData(dateString: String)

    @Query("DELETE FROM daily_app_scroll")
    suspend fun deleteAllData()
}
