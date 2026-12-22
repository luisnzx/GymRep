package com.example.gymtracker.beta24

/**
 * Body-measurement math (pure, no Android).
 *
 * Weight is only meaningful as a trend, so every summary uses averages over a
 * fixed window instead of single daily readings.
 */
object BodyStats {

    data class Reading(
        val dateMillis: Long,
        val weightKg: Double? = null,
        val waistCm: Double? = null,
        val chestCm: Double? = null,
        val armCm: Double? = null,
        val thighCm: Double? = null,
        val note: String? = null
    )

    private const val DAY_MS = 86_400_000L

    fun latest(readings: List<Reading>, now: Long): Reading? =
        readings.filter { it.dateMillis <= now }.maxByOrNull { it.dateMillis }

    fun average(readings: List<Reading>, from: Long, to: Long): Double? {
        val values = readings.filter { it.dateMillis in from..to }.mapNotNull { it.weightKg }.filter { it > 0.0 }
        return if (values.isEmpty()) null else values.average()
    }

    /** Simple mean of the readings inside the trailing [windowDays] days. */
    fun movingAverageWeight(readings: List<Reading>, now: Long, windowDays: Int = 7): Double? =
        average(readings, now - windowDays * DAY_MS, now)

    /** Mean weight over the 7 days ending [daysAgo] days ago, for a stable delta. */
    fun averageBefore(readings: List<Reading>, now: Long, daysAgo: Int, windowDays: Int = 7): Double? =
        average(readings, now - (daysAgo + windowDays) * DAY_MS, now - daysAgo * DAY_MS)

    fun deltaVsDaysAgo(readings: List<Reading>, now: Long, daysAgo: Int = 7): Double? {
        val current = movingAverageWeight(readings, now)
        val previous = averageBefore(readings, now, daysAgo)
        return if (current != null && previous != null) current - previous else null
    }

    /** Change against the single reading closest to [daysAgo] days ago (falls back to null). */
    fun changeSince(readings: List<Reading>, now: Long, daysAgo: Int): Double? {
        val target = now - daysAgo * DAY_MS
        val older = readings.filter { it.dateMillis <= target }.maxByOrNull { it.dateMillis }
        val latest = latest(readings, now) ?: return null
        val a = older?.weightKg ?: return null
        val b = latest.weightKg ?: return null
        if (a <= 0.0 || b <= 0.0) return null
        return b - a
    }

    /** One point per day using the newest reading of that day, for a clean trend line. */
    fun dailyTrend(readings: List<Reading>, now: Long, days: Int = 14): List<Pair<Long, Double>> {
        val start = now - days * DAY_MS
        val byDay = LinkedHashMap<Long, Double>()
        readings.filter { it.dateMillis in start..now }.forEach { r ->
            r.weightKg?.let { w -> if (w > 0.0) byDay[r.dateMillis / DAY_MS] = maxOf(byDay[r.dateMillis / DAY_MS] ?: 0.0, w) }
        }
        return byDay.entries.sortedBy { it.key }.map { (day, weight) -> (day * DAY_MS) to weight }
    }

    fun measurementValue(reading: Reading, field: Field): Double? = when (field) {
        Field.Weight -> reading.weightKg
        Field.Waist -> reading.waistCm
        Field.Chest -> reading.chestCm
        Field.Arm -> reading.armCm
        Field.Thigh -> reading.thighCm
    }

    enum class Field(val label: String) {
        Weight("weight"),
        Waist("waist"),
        Chest("chest"),
        Arm("arm"),
        Thigh("thigh")
    }
}