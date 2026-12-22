package com.example.gymtracker.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.entities.BodyMeasurementEntity
import com.example.gymtracker.entities.WorkoutSetEntity
import com.example.gymtracker.entities.UsageLogEntity

/**
 * User Entity DAO - Handles user-related database operations
 */
@Dao
interface UserEntityDao {

    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsers(): LiveData<List<UserEntity>>
    
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Long): UserEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long
    
    @Update
    suspend fun updateUser(user: UserEntity)
    
    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: Long)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE googleId = :googleId LIMIT 1")
    suspend fun getUserByGoogleId(googleId: String): UserEntity?
}

/**
 * Machine Entity DAO - Handles machine data operations
 */
@Dao
interface MachineEntityDao {

    @Query("SELECT * FROM machines ORDER BY sortOrder ASC, name ASC")
    fun getAllMachines(): LiveData<List<MachineEntity>>
    
    @Query("SELECT * FROM machines WHERE id = :machineId")
    suspend fun getMachineById(machineId: Long): MachineEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMachine(machine: MachineEntity): Long
    
    @Update
    suspend fun updateMachine(machine: MachineEntity)

    @Query("SELECT * FROM machines WHERE name = :name LIMIT 1")
    suspend fun getMachineByName(name: String): MachineEntity?

    @Query("SELECT * FROM machines WHERE category = :category ORDER BY sortOrder ASC")
    suspend fun getMachinesByCategory(category: String): List<MachineEntity>

    @Query("SELECT * FROM machines ORDER BY id ASC")
    suspend fun getAllMachinesAsync(): List<MachineEntity>
    
    @Transaction
    @Query("""
        SELECT * FROM machines 
        WHERE id IN (SELECT DISTINCT machineId FROM workout_sets)
        ORDER BY sortOrder ASC, name ASC
    """)
    suspend fun getUsedMachines(): List<MachineEntity>
}

/**
 * Workout Set Entity DAO - Handles workout set logging operations
 */
@Dao
interface WorkoutSetEntityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSet(workoutSet: WorkoutSetEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWorkoutSets(sets: List<WorkoutSetEntity>)
    
    @Delete
    suspend fun deleteWorkoutSet(workoutSet: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE userId = :userId")
    suspend fun deleteWorkoutSetsForUser(userId: Long)

    @Transaction
    @Query("""
        SELECT w.*, m.name as machineName, m.category, m.iconName 
        FROM workout_sets w
        INNER JOIN machines m ON w.machineId = m.id
        WHERE w.userId = :userId
        ORDER BY w.date DESC, w.roundNumber ASC
    """)
    suspend fun getAllWorkoutSetsForUser(userId: Long): List<WorkoutSetEntity>
    
    @Query("""
        SELECT * FROM workout_sets 
        WHERE userId = :userId AND machineId = :machineId 
        ORDER BY date DESC, roundNumber ASC
    """)
    suspend fun getWorkoutSetsForMachine(
        userId: Long, 
        machineId: Long
    ): List<WorkoutSetEntity>

    @Query("DELETE FROM workout_sets WHERE userId = :userId AND machineId = :machineId")
    suspend fun deleteWorkoutsForUserAndMachine(userId: Long, machineId: Long)

    /**
     * Get best performance on a machine for leaderboard
     */
    @Transaction
    @Query("""
        SELECT w.*, m.name as machineName, m.iconName 
        FROM workout_sets w
        INNER JOIN machines m ON w.machineId = m.id
        WHERE w.machineId = :machineId
        ORDER BY w.weightKg DESC, w.reps DESC, w.isPersonalRecord DESC
        LIMIT 1
    """)
    suspend fun getBestWorkoutOnMachine(machineId: Long): WorkoutSetEntity?

    /**
     * Get all workout sets for a specific machine (for leaderboard)
     */
    @Transaction
    @Query("""
        SELECT w.*, m.iconName 
        FROM workout_sets w
        INNER JOIN machines m ON w.machineId = m.id
        WHERE w.machineId = :machineId
        ORDER BY w.weightKg DESC, w.reps DESC, w.isPersonalRecord DESC
    """)
    suspend fun getWorkoutSetsForLeaderboard(machineId: Long): List<WorkoutSetEntity>

    /**
     * Calculate strength score for ranking (Epley Formula)
     */
    @Query("""
        SELECT w.*, m.name as machineName, m.iconName,
               CASE 
                   WHEN w.reps IS NOT NULL AND w.reps > 0 THEN 
                         ((w.weightKg * (1 + ((w.reps - 1.0) / 30.0))) / 
                        (COALESCE((SELECT AVG(sets.weightKg) FROM workout_sets sets WHERE sets.machineId = w.machineId), 1.0)) + 1) * 25
                  ELSE 0.0
               END as strengthScore,
               CASE 
                   WHEN COALESCE((SELECT MAX(weightKg) FROM workout_sets ss 
                                  WHERE ss.machineId = w.machineId AND ss.userId = w.userId), 0) < w.weightKg 
                      AND (COALESCE((SELECT MAX(sets.reps) FROM workout_sets sets 
                                    WHERE sets.machineId = w.machineId AND sets.userId = w.userId), 0) = 0 OR 
                               w.reps > COALESCE((SELECT MAX(sets.reps) FROM workout_sets sets 
                                                WHERE sets.machineId = w.machineId AND sets.userId = w.userId), 0))
                  THEN true 
                   ELSE false
               END as isPersonalBest
        FROM workout_sets w
        INNER JOIN machines m ON w.machineId = m.id
        WHERE w.machineId = :machineId
        ORDER BY strengthScore DESC, date DESC
    """)
    suspend fun getRankedWorkoutSetsForMachine(machineId: Long): List<WorkoutSetEntity>

    @Query("DELETE FROM workout_sets")
    suspend fun clearAllWorkoutSets()

    @Query("SELECT * FROM workout_sets WHERE userId = :userId AND syncId = :syncId LIMIT 1")
    suspend fun getSetBySyncId(userId: Long, syncId: String): WorkoutSetEntity?

    @Query("SELECT * FROM workout_sets WHERE userId = :userId ORDER BY date ASC")
    suspend fun getAllWorkoutSetsForUserAll(userId: Long): List<WorkoutSetEntity>

    @Update
    suspend fun updateWorkoutSet(workoutSet: WorkoutSetEntity)
}

/**
 * Usage Log Entity DAO - Handles aggregated usage data
 */
@Dao
interface UsageLogEntityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageLog(log: UsageLogEntity): Long
    
    @Update
    suspend fun updateUsageLog(log: UsageLogEntity)

    @Query("DELETE FROM usage_logs WHERE userId = :userId")
    suspend fun deleteUsageLogsForUser(userId: Long)

    @Transaction
    @Query("""
        SELECT ul.*, 
               m.name as machineName, m.iconName, m.category
        FROM usage_logs ul
        INNER JOIN machines m ON ul.machineId = m.id
        ORDER BY ul.date DESC, ul.strengthScore DESC
    """)
    suspend fun getRecentUsageLogs(): List<UsageLogEntity>

    @Transaction
    @Query("""
        SELECT ul.*, 
               m.name as machineName, m.iconName
        FROM usage_logs ul
        INNER JOIN machines m ON ul.machineId = m.id
        WHERE ul.userId = :userId AND ul.machineId = :machineId
        ORDER BY ul.strengthScore DESC
    """)
    suspend fun getUsageLogsForMachine(
        userId: Long, 
        machineId: Long
    ): List<UsageLogEntity>

    /**
     * Get top users for a leaderboard (most recent strong performance)
     */
    @Query("""
        SELECT ul.*, 
               m.name as machineName, m.iconName, m.category, m.maxWeightCapacityKg,
               u.email as userEmail, u.name as userName, u.avatarUrl as userAvatarUrl
        FROM usage_logs ul
        INNER JOIN machines m ON ul.machineId = m.id
        INNER JOIN users u ON ul.userId = u.id
        WHERE ul.machineId = :machineId
        ORDER BY ul.strengthScore DESC, ul.date DESC
        LIMIT 100
    """)
    suspend fun getTopPerformersForLeaderboard(machineId: Long): List<UsageLogEntity>

    @Query("DELETE FROM usage_logs WHERE userId = :userId AND machineId = :machineId")
    suspend fun deleteLogsForUserAndMachine(userId: Long, machineId: Long)

    @Query("DELETE FROM usage_logs")
    suspend fun clearAllUsageLogs()
}

@Dao
interface BodyMeasurementDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurementEntity): Long

    @Update
    suspend fun updateMeasurement(measurement: BodyMeasurementEntity)

    @Delete
    suspend fun deleteMeasurement(measurement: BodyMeasurementEntity)

    @Query("SELECT * FROM body_measurements WHERE userId = :userId ORDER BY dateMillis DESC")
    fun observeMeasurements(userId: Long): LiveData<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements WHERE userId = :userId ORDER BY dateMillis DESC")
    suspend fun getMeasurements(userId: Long): List<BodyMeasurementEntity>

    @Query("DELETE FROM body_measurements WHERE userId = :userId")
    suspend fun deleteMeasurementsForUser(userId: Long)
}
