package com.example.gymtracker.licenses

object LicenseCatalog {
    data class Entry(val id: String, val title: String, val file: String)

    val entries: List<Entry> = listOf(
        Entry("notice", "NOTICE", "notice.txt"),
        Entry("apache_2_0", "Apache License 2.0", "apache_2_0.txt"),
        Entry("bsd_3_clause", "BSD 3-Clause", "bsd_3_clause.txt"),
        Entry("ofl_1_1", "SIL Open Font License 1.1", "ofl_1_1.txt")
    )

    fun ids(): Set<String> = entries.map { it.id }.toSet()
}