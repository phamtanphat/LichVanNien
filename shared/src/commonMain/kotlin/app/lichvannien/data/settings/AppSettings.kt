package app.lichvannien.data.settings

enum class DarkModePref {
    SYSTEM,
    LIGHT,
    DARK,
}

data class ToolUsageStat(
    val openCount: Int,
    val lastOpenedJdn: Int,
)

data class AppSettings(
    val themeId: String = DEFAULT_THEME_ID,
    val darkModePref: DarkModePref = DarkModePref.SYSTEM,
    val locale: String = DEFAULT_LOCALE,
    val navIdleDim: Boolean = false,
    val pinnedHolidayIds: Set<Int> = emptySet(),
    val pinnedToolIds: Set<String> = emptySet(),
    val toolUsage: Map<String, ToolUsageStat> = emptyMap(),
) {
    companion object {
        const val DEFAULT_THEME_ID = "giay-do"
        const val DEFAULT_LOCALE = "vi"
    }
}
