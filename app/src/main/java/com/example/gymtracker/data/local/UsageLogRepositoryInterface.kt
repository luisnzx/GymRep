package com.example.gymtracker.data.local

import com.example.gymtracker.database.UsageLogEntityDao
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UsageLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository interface for usage log operations
 */
interface UsageLogRepositoryInterface {

    suspend fun insertUsageLog(log: UsageLogEntity)
    
    suspend fun getRecentUsageLogs(): List<UsageLogEntity>
    
    suspend fun getTopPerformersForLeaderboard(machineId: Long): List<UsageLogEntity>

    suspend fun deleteLogsForUserAndMachine(userId: Long, machineId: Long)
    
    suspend fun clearAllData()
}
