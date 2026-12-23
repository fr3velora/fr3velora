package id.fr3velora

/** Mengartikan versionName berbentuk tanggal ("2026.12.23") menjadi "23 Desember 2026". */
internal object ReleaseDate {
    private val MONTHS = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember",
    )
    private val PATTERN = Regex("""(\d{4})\.(\d{2})\.(\d{2})(?:\.\d{1,2})?""")

    fun format(versionName: String): String {
        val m = PATTERN.matchEntire(versionName) ?: return versionName
        val (year, month, day) = m.destructured
        val monthName = MONTHS.getOrNull(month.toInt() - 1) ?: return versionName
        return "${day.toInt()} $monthName $year"
    }
}
