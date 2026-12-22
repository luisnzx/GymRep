package com.example.gymtracker.beta25

/**
 * Deterministic reorder/swap helpers that never duplicate or drop entries.
 * The caller passes the logged-set ids so reordering keeps history intact.
 */
object SwapReorder {

    fun move(list: List<Long>, from: Int, to: Int): List<Long> {
        if (list.isEmpty()) return list
        if (from !in list.indices || to !in list.indices) return list
        if (from == to) return list
        val copy = list.toMutableList()
        val value = copy.removeAt(from)
        copy.add(to, value)
        return copy
    }

    fun swap(list: List<Long>, from: Int, to: Int): List<Long> {
        if (list.isEmpty()) return list
        if (from !in list.indices || to !in list.indices) return list
        if (from == to) return list
        val copy = list.toMutableList()
        val tmp = copy[from]
        copy[from] = copy[to]
        copy[to] = tmp
        return copy
    }

    /** Swaps with the next exercise in the same primary muscle group, if any. */
    fun swapSameMuscle(
        list: List<Long>,
        from: Int,
        muscleOf: (Long) -> String?
    ): Pair<List<Long>, Long?> {
        if (from !in list.indices) return list to null
        val muscle = muscleOf(list[from]) ?: return list to null
        for (offset in 1 until list.size) {
            val candidate = (from + offset) % list.size
            if (candidate == from) break
            if (muscleOf(list[candidate]) == muscle) return swap(list, from, candidate) to list[candidate]
        }
        return list to null
    }

    fun stableShuffleCheck(list: List<Long>): Boolean = list.toSet().size == list.size
}