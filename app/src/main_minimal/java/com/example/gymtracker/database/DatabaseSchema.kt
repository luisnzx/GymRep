package com.example.gymtracker.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.gymtracker.dao.*
import com.example.gymtracker.entities.*

/**
 * Main database schema for GymTracker
 */
@Database(
    entities = [UserEntity::class, MachineEntity::class, WorkoutSetEntity::class, UsageLogEntity::class, BodyMeasurementEntity::class],
        version = 11,
    exportSchema = true
)
@TypeConverters(StringListConverters::class)
abstract class GymTrackerDatabase : RoomDatabase() {

    abstract fun userDao(): UserEntityDao
    
    abstract fun machineDao(): MachineEntityDao
    
    abstract fun workoutSetDao(): WorkoutSetEntityDao
    
    abstract fun usageLogDao(): UsageLogEntityDao
    
    abstract fun bodyMeasurementDao(): BodyMeasurementDao

    companion object {
        @Volatile
        private var INSTANCE: GymTrackerDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN passwordHash TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN provider TEXT NOT NULL DEFAULT 'email'")
                db.execSQL("ALTER TABLE users ADD COLUMN googleId TEXT")
                db.execSQL("ALTER TABLE users ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN syncId TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN repsPerSetCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN onboardingCompleted INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE users ADD COLUMN experienceLevel TEXT")
                db.execSQL("ALTER TABLE users ADD COLUMN daysPerWeek INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE users ADD COLUMN sessionMinutes INTEGER NOT NULL DEFAULT 60")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN healthConsentAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN sex TEXT")
                db.execSQL("ALTER TABLE users ADD COLUMN activityLevel TEXT")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
                    override fun migrate(db: SupportSQLiteDatabase) {
                        db.execSQL("ALTER TABLE users ADD COLUMN firebaseUid TEXT")
                    }
                }

                private val MIGRATION_10_11 = object : Migration(10, 11) {
                    override fun migrate(db: SupportSQLiteDatabase) {
                        // Additive optional RPE/RIR; existing rows stay NULL and all history is preserved.
                        db.execSQL("ALTER TABLE workout_sets ADD COLUMN rpe INTEGER")
                        db.execSQL("ALTER TABLE workout_sets ADD COLUMN rir INTEGER")
                    }
                }

                private val MIGRATION_9_10 = object : Migration(9, 10) {
                    override fun migrate(db: SupportSQLiteDatabase) {
                        // Additive only: new table, existing workout history untouched.
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `body_measurements` (" +
                                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                "`userId` INTEGER NOT NULL, " +
                                "`dateMillis` INTEGER NOT NULL, " +
                                "`weightKg` REAL, " +
                                "`waistCm` REAL, " +
                                "`chestCm` REAL, " +
                                "`armCm` REAL, " +
                                "`thighCm` REAL, " +
                                "`note` TEXT)"
                        )
                        db.execSQL(
                            "CREATE INDEX IF NOT EXISTS `index_body_measurements_userId_dateMillis` " +
                                "ON `body_measurements` (`userId`, `dateMillis`)"
                        )
                    }
                }

                private val MIGRATION_8_9 = object : Migration(8, 9) {
                    override fun migrate(db: SupportSQLiteDatabase) {
                        // setType/note default for every existing row; old documents still load.
                        db.execSQL("ALTER TABLE workout_sets ADD COLUMN setType TEXT NOT NULL DEFAULT 'NORMAL'")
                                        db.execSQL("ALTER TABLE workout_sets ADD COLUMN setTypesCsv TEXT NOT NULL DEFAULT ''")
                                        db.execSQL("ALTER TABLE workout_sets ADD COLUMN note TEXT NOT NULL DEFAULT ''")
                    }
                }

                fun getDatabase(context: Context): GymTrackerDatabase {
                    return INSTANCE ?: synchronized(this) {
                        Room.databaseBuilder(
                            context.applicationContext,
                            GymTrackerDatabase::class.java,
                            "gymtracker_db"
                        )
                            .addMigrations(
                                MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                                MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11
                            )
                            .build()
                            .also { INSTANCE = it }
                    }
                }
    }
}

// We already defined these entities in Entities.kt and DAOs in DatabaseDao.kt
// The @TypeConverters should be on the entities file