package com.scrollodometer.app.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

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

    @Upsert
    suspend fun upsertAppScroll(entity: DailyAppScrollEntity)

    @Upsert
    suspend fun upsertAppScrolls(entities: List<DailyAppScrollEntity>)

    @Query("DELETE FROM daily_app_scroll WHERE dateString = :dateString")
    suspend fun deleteTodayData(dateString: String)

    @Query("DELETE FROM daily_app_scroll")
    suspend fun deleteAllData()
}
