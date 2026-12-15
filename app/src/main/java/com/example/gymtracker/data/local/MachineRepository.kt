package com.example.gymtracker.data.local

import com.example.gymtracker.database.MachineEntityDao
import com.example.gymtracker.database.WorkoutSetEntityDao
import com.example.gymtracker.database.UsageLogEntityDao
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.UsageLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Machine Repository - Business logic for machine operations
 */
class MachineRepository(
    private val machineDao: MachineEntityDao,
    private val workoutSetDao: WorkoutSetEntityDao,
    private val usageLogDao: UsageLogEntityDao
) : MachineRepositoryInterface {

    override fun getAllMachines(): Flow<List<MachineEntity>> = 
        machineDao.getAllMachines() as Flow<List<MachineEntity>> // LiveData to Flow conversion

    override suspend fun getMachineById(machineId: Long): MachineEntity? = 
        machineDao.getMachineById(machineId)

    override suspend fun insertMachine(machine: MachineEntity) =
        machineDao.insertMachine(machine)

    override suspend fun updateMachine(machine: MachineEntity) =
        machineDao.updateMachine(machine)

    override suspend fun getMachinesByCategory(category: String): List<MachineEntity> =
        machineDao.getMachinesByCategory(category)
    
    override suspend fun getUsedMachines(): List<MachineEntity> =
        machineDao.getUsedMachines()

    /**
     * Calculate best performance for ranking
     */
    override suspend fun calculateStrengthScore(
        weightKg: Int, 
        reps: Int?,
        avgWeightOnMachine: Double?
    ): Float {
        return if (reps == null || reps <= 0) {
            0f
        } else {
            val normalizedAvg = (avgWeightOnMachine ?: 100.0) / 100.0
            val repFactor = (reps - 1).coerceAtMost(29) / 30f // Normalize to 0-1 range
            // Epley formula with additional rep scaling
            ((weightKg * (1 + repFactor)) / normalizedAvg + 1) * 25f
        }
    }

    override suspend fun calculateRepMax(weight: Int, reps: Int): Float {
        if (reps <= 1 || weight <= 0) return 0f
        // Estimate 1RM using Epley formula
        val oneRepMax = weight * (1 + (reps - 1) / 30.0).toFloat()
        return oneRepMax
    }

    override suspend fun getBestWorkoutOnMachine(machineId: Long): WorkoutSetEntity? =
        workoutSetDao.getBestWorkoutOnMachine(machineId)

    override suspend fun getWorkoutSetsForLeaderboard(machineId: Long): List<WorkoutSetEntity> =
        workoutSetDao.getWorkoutSetsForLeaderboard(machineId)

    override suspend fun getRankedWorkoutSetsForMachine(machineId: Long): List<WorkoutSetEntity> =
        workoutSetDao.getRankedWorkoutSetsForMachine(machineId)

    override suspend fun insertUsageLog(log: UsageLogEntity) =
        usageLogDao.insertUsageLog(log)

    override suspend fun getRecentUsageLogs(): List<UsageLogEntity> =
        usageLogDao.getRecentUsageLogs()

    override suspend fun getTopPerformersForLeaderboard(machineId: Long): List<UsageLogEntity> =
        usageLogDao.getTopPerformersForLeaderboard(machineId)

    override suspend fun deleteWorkoutsForUserAndMachine(userId: Long, machineId: Long) =
        workoutSetDao.deleteWorkoutsForUserAndMachine(userId, machineId)

    override suspend fun deleteLogsForUserAndMachine(userId: Long, machineId: Long) =
        usageLogDao.deleteLogsForUserAndMachine(userId, machineId)
    
    override suspend fun clearAllData() = 
        workoutSetDao.clearAllWorkoutSets() && usageLogDao.clearAllUsageLogs()
}
