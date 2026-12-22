package com.example.gymtracker.beta24

import androidx.room.Database
import com.example.gymtracker.database.GymTrackerDatabase
import com.example.gymtracker.entities.BodyMeasurementEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Beta24DatabaseTest {

    @Test
    fun `database exposes the body measurement dao`() {
        val method = GymTrackerDatabase::class.java.methods.firstOrNull { it.name == "bodyMeasurementDao" }
        assertNotNull("GymTrackerDatabase must expose bodyMeasurementDao()", method)
    }

    @Test
    fun `body measurement entity has the expected columns`() {
        val columns = BodyMeasurementEntity::class.java.declaredFields.map { it.name }.toSet()
        listOf("id", "userId", "dateMillis", "weightKg", "waistCm", "chestCm", "armCm", "thighCm", "note").forEach { column ->
            assertTrue("missing column $column", column in columns)
        }
    }
}