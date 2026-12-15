package com.example.gymtracker.data.local

import com.example.gymtracker.database.WorkoutSetEntityDao
import com.example.gymtracker.entities.WorkoutSetEntity

/**
 * Repository interface for workout set operations
 */
interface WorkoutSetRepositoryInterface {

    suspend fun insertWorkoutSet(workoutSet: WorkoutSetEntity): Long
    
    suspend fun insertAllWorkoutSets(sets: List<WorkoutSetEntity>)
    
    suspend fun deleteWorkoutSet(workoutSet: WorkoutSetEntity)

    suspend fun getAllWorkoutSetsForUser(userId: Long): List<WorkoutSetEntity>
    
    suspend fun getWorkoutSetsForMachine(userId: Long, machineId: Long): List<WorkoutSetEntity>

    suspend fun deleteWorkoutsForUserAndMachine(userId: Long, machineId: Long)

    suspend fun getBestWorkoutOnMachine(machineId: Long): WorkoutSetEntity?
    
    suspend fun getRankedWorkoutSetsForMachine(machineId: Long): List<WorkoutSetEntity>
}
