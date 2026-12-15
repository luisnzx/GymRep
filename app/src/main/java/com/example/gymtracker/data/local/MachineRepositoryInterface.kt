package com.example.gymtracker.data.local

import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.UsageLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for machine operations
 */
interface MachineRepositoryInterface {

    fun getAllMachines(): Flow<List<MachineEntity>>
    
    suspend fun getMachineById(machineId: Long): MachineEntity?
    
    suspend fun insertMachine(machine: MachineEntity)
    
    suspend fun updateMachine(machine: MachineEntity)
    
    suspend fun getMachinesByCategory(category: String): List<MachineEntity>
    
    suspend fun getUsedMachines(): List<MachineEntity>

    /**
     * Calculate strength score for ranking
     */
    suspend fun calculateStrengthScore(
        weightKg: Int, 
        reps: Int?,
        avgWeightOnMachine: Double? = null
    ): Float
    
    suspend fun calculateRepMax(weight: Int, reps: Int): Float

    suspend fun getBestWorkoutOnMachine(machineId: Long): WorkoutSetEntity?
    
    suspend fun getWorkoutSetsForLeaderboard(machineId: Long): List<WorkoutSetEntity>
    
    suspend fun getRankedWorkoutSetsForMachine(machineId: Long): List<WorkoutSetEntity>

    suspend fun insertUsageLog(log: UsageLogEntity)
    
    suspend fun getRecentUsageLogs(): List<UsageLogEntity>
    
    suspend fun getTopPerformersForLeaderboard(machineId: Long): List<UsageLogEntity>

    suspend fun deleteWorkoutsForUserAndMachine(userId: Long, machineId: Long)
    
    suspend fun deleteLogsForUserAndMachine(userId: Long, machineId: Long)
    
    suspend fun clearAllData()
}
