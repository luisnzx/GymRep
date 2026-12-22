package com.example.gymtracker.beta25

/**
 * Superset/circuit grouping and round advancement.
 *
 * A group id links consecutive exercises; a blank id means "alone". Round
 * advancement reports the next index and whether the final movement of the
 * current round just finished (rest timer trigger).
 */
object SupersetRounds {

    data class Entry(val exerciseId: Long, val groupId: String? = null)

    fun isValidGroupId(groupId: String?): Boolean = !groupId.isNullOrBlank()

    fun groups(entries: List<Entry>): Map<String, List<Long>> {
        val result = LinkedHashMap<String, MutableList<Long>>()
        entries.forEach { entry ->
            val groupId = entry.groupId
            if (isValidGroupId(groupId)) result.getOrPut(groupId!!) { mutableListOf() } += entry.exerciseId
        }
        return result
    }

    fun unlink(entries: List<Entry>, index: Int): List<Entry> {
        if (index !in entries.indices) return entries
        return entries.toMutableList().apply { this[index] = Entry(this[index].exerciseId, null) }
    }

    /**
     * Next index after [currentIndex] within the same group; when the group ends
     * (or the entry has no group) it wraps to the next round's first exercise of
     * that group, or simply the next index. Returns [index] and [roundFinished].
     */
    fun advance(entries: List<Entry>, currentIndex: Int): Pair<Int, Boolean> {
        if (entries.isEmpty()) return 0 to false
        val current = entries.getOrNull(currentIndex) ?: return 0 to false
        val nextIndex = if (currentIndex + 1 < entries.size) currentIndex + 1 else 0
        val groupId = current.groupId
        val roundFinished = if (!isValidGroupId(groupId)) {
            false
        } else {
            entries.drop(currentIndex + 1).none { it.groupId == groupId }
        }
        return nextIndex to roundFinished
    }

    fun validate(entries: List<Entry>): List<String> =
        entries.mapNotNull { entry ->
            entry.groupId?.takeIf { !isValidGroupId(it) }?.let { "entry has an empty group id" }
        }
}