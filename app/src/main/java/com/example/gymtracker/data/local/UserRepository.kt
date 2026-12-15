package com.example.gymtracker.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.gymtracker.database.UserEntityDao
import com.example.gymtracker.database.UserRepository
import com.example.gymtracker.entities.UserEntity
import com.example.gymtracker.database.WorkoutSetEntityDao
import com.example.gymtracker.database.MachineEntityDao
import com.example.gymtracker.database.UsageLogEntityDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

private const val DATA_STORE_NAME = "app_settings"

val Context.dataStore: DataStore<Preferences> by lazy {
    DataStore(this, dataStoreFile(DATA_STORE_NAME))
}

/**
 * User Repository - Business logic for user operations
 */
class UserRepository(
    private val userDao: UserEntityDao,
    context: Context
) : UserRepositoryInterface {

    companion object {
        const val LOCAL_USER = "local_user" // Using email as identifier
    }

    private val currentUserKey = stringPreferencesKey("current_user_id")
    private val userAvatarKey = stringPreferencesKey("user_avatar_url")
    private val useRoundsKey = booleanPreferencesKey("use_rounds_system")
    private val fitnessGoalKey = stringPreferencesKey("fitness_goal")
    private val heightCmKey = intPreferencesKey("height_cm")
    private val weightKgKey = doublePreferencesKey("weight_kg")

    override suspend fun getCurrentUser(): UserEntity? {
        return try {
            context.dataStore.data.await().let { preferences ->
                preferences[currentUserKey]?.let { userId ->
                    userDao.getUserById(userId.toLong())
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun setUser(
        user: UserEntity,
        localOnly: Boolean = false
    ) {
        try {
            if (localOnly) {
                // Just persist to DataStore without updating database
                context.dataStore.edit { preferences ->
                    preferences[currentUserKey] = user.id.toString()
                    preferences[userAvatarKey] = user.avatarUrl ?: ""
                    preferences[heightCmKey] = user.heightCm?.toInt() ?: 0
                    preferences[weightKgKey] = (user.weightKg ?: 0.0).toInt()
                    preferences[useRoundsKey] = user.useRoundsSystem
                    preferences[fitnessGoalKey] = user.fitnessGoal ?: "Build muscle"
                }
            } else {
                // Save to database and DataStore
                userDao.insertUser(user)
                context.dataStore.edit { preferences ->
                    preferences[currentUserKey] = user.id.toString()
                    preferences[userAvatarKey] = user.avatarUrl ?: ""
                    preferences[heightCmKey] = user.heightCm?.toInt() ?: 0
                    preferences[weightKgKey] = (user.weightKg ?: 0.0).toInt()
                    preferences[useRoundsKey] = user.useRoundsSystem
                    preferences[fitnessGoalKey] = user.fitnessGoal ?: "Build muscle"
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun removeUserFromDataStore() {
        context.dataStore.edit { preferences ->
            preferences[currentUserKey] = null
            preferences[userAvatarKey] = null
            preferences[heightCmKey] = 0
            preferences[weightKgKey] = 0
            preferences[useRoundsKey] = false
            preferences[fitnessGoalKey] = "Build muscle"
        }
    }

    override suspend fun getSavedSettings() : Map<String, Any> {
        return try {
            context.dataStore.data.await().mapValues {
                when (it.key) {
                    currentUserKey -> it.value?.toLongOrNull()?.toString()
                    userAvatarKey -> it.value.toString()
                    useRoundsKey -> it.value == true
                    fitnessGoalKey -> it.value.toString()
                    heightCmKey -> it.value.toInt().toString()
                    weightKgKey -> (it.value as? Number)?.toFloat()?.toString() ?: "0"
                    else -> null
                }
            }.filterValues { it != null }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    override suspend fun clearDataStore() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    // Getter delegates to DataStore directly
    override suspend fun getUseRoundsSystem(): Boolean = 
        context.dataStore.data.first { it[useRoundsKey] } ?: false
    
    override suspend fun setUseRoundsSystem(enabled: Boolean) =
        context.dataStore.edit { it[useRoundsKey] = enabled }
    
    override suspend fun getFitnessGoal(): String = 
        context.dataStore.data.first { it[fitnessGoalKey] } ?: "Build muscle"
    
    override suspend fun setFitnessGoal(goal: String) =
        context.dataStore.edit { it[fitnessGoalKey] = goal }
    
    override suspend fun getHeightCm(): Int = 
        context.dataStore.data.first { it[heightCmKey] }?.toIntOrNull() ?: 0
    
    override suspend fun setHeightCm(cm: Int) =
        context.dataStore.edit { it[heightCmKey] = cm }
    
    override suspend fun getWeightKg(): Float = 
        context.dataStore.data.first { (it[weightKgKey] as? Number)?.toFloat() } ?: 0f
    
    override suspend fun setWeightKg(kg: Float) =
        context.dataStore.edit { it[weightKgKey] = kg.toLong() }

    override suspend fun getAvatarUrl(): String = 
        context.dataStore.data.first { it[userAvatarKey] } ?: ""
    
    override suspend fun setAvatarUrl(url: String) =
        context.dataStore.edit { it[userAvatarKey] = url }
}
