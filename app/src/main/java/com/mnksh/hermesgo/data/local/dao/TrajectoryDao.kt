package com.mnksh.hermesgo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mnksh.hermesgo.data.local.entity.TrajectoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrajectoryDao {

    @Query("SELECT * FROM trajectories ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TrajectoryEntity>>

    @Upsert
    suspend fun upsertAll(trajectories: List<TrajectoryEntity>)

    @Query("DELETE FROM trajectories WHERE createdAt < :olderThan")
    suspend fun pruneOlderThan(olderThan: Long)

    @Query("DELETE FROM trajectories")
    suspend fun deleteAll()
}
