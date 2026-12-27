package com.scrollodometer.app.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MilestoneReachedDao {

    @Query("SELECT * FROM milestone_reached WHERE dateString = :dateString")
    fun getMilestonesReachedForDate(dateString: String): Flow<List<MilestoneReachedEntity>>

    @Query("SELECT * FROM milestone_reached WHERE dateString = :dateString")
    suspend fun getMilestonesReachedListForDate(dateString: String): List<MilestoneReachedEntity>

    @Upsert
    suspend fun upsertMilestoneReached(entity: MilestoneReachedEntity)

    @Upsert
    suspend fun upsertMilestoneReachedList(entities: List<MilestoneReachedEntity>)

    @Query("DELETE FROM milestone_reached WHERE dateString = :dateString")
    suspend fun deleteMilestonesForDate(dateString: String)

    @Query("DELETE FROM milestone_reached")
    suspend fun deleteAllMilestones()
}
