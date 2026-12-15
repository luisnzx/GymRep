package com.example.gymtracker.data.local

import com.example.gymtracker.entities.UserEntity

/**
 * Repository interface for user operations
 */
interface UserRepositoryInterface {

    suspend fun getCurrentUser(): UserEntity?
    
    suspend fun setUser(user: UserEntity, localOnly: Boolean = false)
    
    suspend fun removeUserFromDataStore()
    
    suspend fun getSavedSettings(): Map<String, Any>
    
    suspend fun clearDataStore()

    // Getter methods for individual settings
    suspend fun getUseRoundsSystem(): Boolean
    
    suspend fun setUseRoundsSystem(enabled: Boolean)
    
    suspend fun getFitnessGoal(): String
    
    suspend fun setFitnessGoal(goal: String)
    
    suspend fun getHeightCm(): Int
    
    suspend fun setHeightCm(cm: Int)
    
    suspend fun getWeightKg(): Float
    
    suspend fun setWeightKg(kg: Float)
    
    suspend fun getAvatarUrl(): String
    
    suspend fun setAvatarUrl(url: String)
}
