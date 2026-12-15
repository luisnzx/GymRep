package com.example.gymtracker.di

import android.content.Context
import androidx.room.Room
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.data.local.*
import com.google.hilt.android.HiltAndroidApp
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Module - Provides database and repositories
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(context: Context): GymTrackerDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            GymTrackerDatabase::class.java,
            "gymtracker_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: GymTrackerDatabase): UserEntityDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideMachineDao(database: GymTrackerDatabase): MachineEntityDao {
        return database.machineDao()
    }

    @Provides
    @Singleton
    fun provideWorkoutSetDao(database: GymTrackerDatabase): WorkoutSetEntityDao {
        return database.workoutSetDao()
    }

    @Provides
    @Singleton
    fun provideUsageLogDao(database: GymTrackerDatabase): UsageLogEntityDao {
        return database.usageLogDao()
    }
}

/**
 * Hilt Module - Provides repositories
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideUserRepository(
        userDao: UserEntityDao,
        context: Context
    ): UserRepositoryInterface {
        return UserRepository(userDao, context)
    }

    @Provides
    @Singleton
    fun provideMachineRepository(
        machineDao: MachineEntityDao,
        workoutSetDao: WorkoutSetEntityDao,
        usageLogDao: UsageLogEntityDao
    ): MachineRepositoryInterface {
        return MachineRepository(machineDao, workoutSetDao, usageLogDao)
    }

    @Provides
    @Singleton
    fun provideWorkoutSetRepository(
        workoutSetDao: WorkoutSetEntityDao
    ): WorkoutSetRepositoryInterface {
        return WorkoutSetRepository(workoutSetDao)
    }

    @Provides
    @Singleton
    fun provideUsageLogRepository(
        usageLogDao: UsageLogEntityDao
    ): UsageLogRepositoryInterface {
        return UsageLogRepository(usageLogDao)
    }
}
