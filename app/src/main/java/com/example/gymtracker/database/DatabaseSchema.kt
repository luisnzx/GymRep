package com.example.gymtracker.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.gymtracker.dao.*
import com.example.gymtracker.entities.*

/**
 * Main database schema for GymTracker
 */
@Database(
    entities = [UserEntity::class, MachineEntity::class, WorkoutSetEntity::class, UsageLogEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(StringListConverters::class)
abstract class GymTrackerDatabase : RoomDatabase() {

    abstract fun userDao(): UserEntityDao
    
    abstract fun machineDao(): MachineEntityDao
    
    abstract fun workoutSetDao(): WorkoutSetEntityDao
    
    abstract fun usageLogDao(): UsageLogEntityDao

    companion object {
        @Volatile
        private var INSTANCE: GymTrackerDatabase? = null
        
        fun getDatabase(context: Context): GymTrackerDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GymTrackerDatabase::class.java,
                    "gymtracker_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

// We already defined these entities in Entities.kt and DAOs in DatabaseDao.kt
// The @TypeConverters should be on the entities file