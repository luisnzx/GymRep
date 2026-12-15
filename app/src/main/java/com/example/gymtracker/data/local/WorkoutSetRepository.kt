package com.example.gymtracker.data.local

import com.example.gymtracker.database.WorkoutSetEntityDao
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UsageLogEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository for workout set operations (alternative simple implementation)
 */
class WorkoutSetRepository(
    private val workoutSetDao: WorkoutSetEntityDao
) : WorkoutSetRepositoryInterface {

    override suspend fun insertWorkoutSet(workoutSet: WorkoutSetEntity): Long =
        workoutSetDao.insertWorkoutSet(workoutSet)
    
    override suspend fun insertAllWorkoutSets(sets: List<WorkoutSetEntity>) = 
        sets.forEach { insertWorkoutSet(it) }
    
    override suspend fun deleteWorkoutSet(workoutSet: WorkoutSetEntity) =
        workoutSetDao.deleteWorkoutSet(workoutSet)

    override suspend fun getAllWorkoutSetsForUser(userId: Long): List<WorkoutSetEntity> =
        workoutSetDao.getAllWorkoutSetsForUser(userId)
    
    override suspend fun getWorkoutSetsForMachine(
        userId: Long, 
        machineId: Long
    ): List<WorkoutSetEntity> =
        workoutSetDao.getWorkoutSetsForMachine(userId, machineId)

    override suspend fun deleteWorkoutsForUserAndMachine(
        userId: Long, 
        machineId: Long
    ) = workoutSetDao.deleteWorkoutsForUserAndMachine(userId, machineId)

    override suspend fun getBestWorkoutOnMachine(machineId: Long): WorkoutSetEntity? =
        workoutSetDao.getBestWorkoutOnMachine(machineId)
    
    override suspend fun getRankedWorkoutSetsForMachine(
        machineId: Long
    ): List<WorkoutSetEntity> = workoutSetDao.getRankedWorkoutSetsForMachine(machineId)
}
