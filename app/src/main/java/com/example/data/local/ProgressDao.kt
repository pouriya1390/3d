package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun observeUserProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getUserProgressOnce(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProgress(progress: UserProgressEntity)

    @Query("SELECT * FROM explored_layers")
    fun observeExploredLayers(): Flow<List<ExploredLayerEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExploredLayer(layer: ExploredLayerEntity)

    @Query("SELECT * FROM completed_missions")
    fun observeCompletedMissions(): Flow<List<CompletedMissionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletedMission(mission: CompletedMissionEntity)

    @Query("DELETE FROM explored_layers")
    suspend fun clearExploredLayers()

    @Query("DELETE FROM completed_missions")
    suspend fun clearCompletedMissions()

    @Query("DELETE FROM user_progress")
    suspend fun clearUserProgress()
}
