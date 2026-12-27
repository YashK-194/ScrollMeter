package com.scrollodometer.app.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HourlyScrollDao {

    @Query("SELECT * FROM hourly_scroll WHERE dateString = :dateString")
    fun getHourlyScrollsForDate(dateString: String): Flow<List<HourlyScrollEntity>>

    @Query("SELECT * FROM hourly_scroll WHERE dateString = :dateString")
    suspend fun getHourlyScrollsListForDate(dateString: String): List<HourlyScrollEntity>

    @Upsert
    suspend fun upsertHourlyScroll(entity: HourlyScrollEntity)

    @Upsert
    suspend fun upsertHourlyScrolls(entities: List<HourlyScrollEntity>)

    @Query("DELETE FROM hourly_scroll WHERE dateString = :dateString")
    suspend fun deleteHourlyScrollsForDate(dateString: String)

    @Query("DELETE FROM hourly_scroll")
    suspend fun deleteAllHourlyScrolls()
}
