package com.example.gymtracker.data.local

import com.example.gymtracker.database.UsageLogEntityDao
import com.example.gymtracker.entities.MachineEntity
import com.example.gymtracker.entities.UsageLogEntity

/**
 * Repository for usage log operations
 */
class UsageLogRepository(
    private val usageLogDao: UsageLogEntityDao
) : UsageLogRepositoryInterface {

    override suspend fun insertUsageLog(log: UsageLogEntity) =
        usageLogDao.insertUsageLog(log)
    
    override suspend fun getRecentUsageLogs(): List<UsageLogEntity> =
        usageLogDao.getRecentUsageLogs()
    
    override suspend fun getTopPerformersForLeaderboard(machineId: Long): List<UsageLogEntity> =
        usageLogDao.getTopPerformersForLeaderboard(machineId)

    override suspend fun deleteLogsForUserAndMachine(userId: Long, machineId: Long) =
        usageLogDao.deleteLogsForUserAndMachine(userId, machineId)
    
    override suspend fun clearAllData() = usageLogDao.clearAllUsageLogs()
}
