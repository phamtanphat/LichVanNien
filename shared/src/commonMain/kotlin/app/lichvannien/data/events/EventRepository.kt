package app.lichvannien.data.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.db.DayUserItemsRepository
import app.lichvannien.db.Event
import app.lichvannien.db.LichVanNienDb
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

data class UpcomingEventItem(
    val id: String,
    val title: String,
    val location: String?,
    val notes: String?,
    val occurrenceDate: IsoDate,
    val lunarDate: LunarDate,
    val daysRemaining: Int,
    val isLunar: Boolean,
    val isAllDay: Boolean,
    val repeatRule: String,
    val categoryId: String?,
    val reminderMinutesBefore: Int?,
    val isCountdownPinned: Boolean,
    val triggerStartUtcMillis: Long,
)

interface EventDataSource {
    suspend fun listUpcomingEvents(today: IsoDate, horizonDays: Int = DEFAULT_HORIZON_DAYS): List<UpcomingEventItem>
    suspend fun toggleCountdownPin(eventId: String): Boolean
    suspend fun insertQuickEvent(
        id: String,
        title: String,
        date: IsoDate,
        isLunar: Boolean = false,
        repeatRule: String = "NONE",
        categoryId: String? = "gia-dinh",
        reminderMinutesBefore: Int? = 60,
        pinCountdown: Boolean = false,
    )

    companion object {
        const val DEFAULT_HORIZON_DAYS = 400
    }
}

class EventRepository(
    private val db: LichVanNienDb,
) : EventDataSource {

    override suspend fun listUpcomingEvents(
        today: IsoDate,
        horizonDays: Int,
    ): List<UpcomingEventItem> {
        val rows = db.eventQueries.allActiveEvents().executeAsList()
        if (rows.isEmpty()) return emptyList()
        val pinnedIds = db.eventQueries.allCountdownEventIds().executeAsList().toSet()
        val maxJdn = today.jdn + horizonDays.coerceAtLeast(1)

        return rows
            .mapNotNull { row -> projectNextOccurrence(row, today, maxJdn, row.id in pinnedIds) }
            .sortedWith(
                compareBy<UpcomingEventItem> { it.occurrenceDate.jdn }
                    .thenBy { it.triggerStartUtcMillis }
                    .thenBy { it.title },
            )
    }

    override suspend fun toggleCountdownPin(eventId: String): Boolean {
        val pinned = db.eventQueries.allCountdownEventIds().executeAsList().toSet()
        return if (eventId in pinned) {
            db.eventQueries.deleteCountdown(eventId)
            false
        } else {
            db.eventQueries.insertCountdown(eventId)
            true
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun insertQuickEvent(
        id: String,
        title: String,
        date: IsoDate,
        isLunar: Boolean,
        repeatRule: String,
        categoryId: String?,
        reminderMinutesBefore: Int?,
        pinCountdown: Boolean,
    ) {
        val now = Clock.System.now().toEpochMilliseconds()
        val startUtc = DayUserItemsRepository.startOfDayUtcMillis(date) + DEFAULT_MORNING_HOUR_MS
        val lunar = LunarCalendar.solarToLunar(date)
        db.eventQueries.insertEvent(
            id = id,
            title = title.trim(),
            location = null,
            notes = null,
            is_all_day = 1L,
            start_utc = startUtc,
            end_utc = null,
            is_lunar = if (isLunar) 1L else 0L,
            lunar_day = if (isLunar) lunar.day.toLong() else null,
            lunar_month = if (isLunar) lunar.month.toLong() else null,
            lunar_leap = if (isLunar) (if (lunar.isLeap) 1L else 0L) else null,
            repeat_rule = repeatRule,
            reminder_min = reminderMinutesBefore?.toLong(),
            category_id = categoryId,
            system_event_id = null,
            updated_at = now,
            deleted = 0L,
            member_id = null,
            all_day_date = if (isLunar) null else date.formatIso(),
            repeat_days = null,
            repeat_until_days = null,
            excluded_occurrences = null,
            series_id = null,
            original_occurrence = null,
        )
        if (pinCountdown) {
            db.eventQueries.insertCountdown(id)
        }
    }

    private fun projectNextOccurrence(
        row: Event,
        today: IsoDate,
        maxJdn: Int,
        isPinned: Boolean,
    ): UpcomingEventItem? {
        val isLunar = row.is_lunar != 0L
        val excluded = parseExcludedKeys(row.excluded_occurrences)
        val resolvedDate = if (isLunar) {
            resolveNextLunarOccurrence(row, today, excluded)
        } else {
            resolveNextSolarOccurrence(row, today, excluded)
        } ?: return null

        if (resolvedDate.jdn < today.jdn || resolvedDate.jdn > maxJdn) return null

        val lunar = LunarCalendar.solarToLunar(resolvedDate)
        val baseStartUtc = if (row.is_all_day != 0L) {
            DayUserItemsRepository.startOfDayUtcMillis(resolvedDate) + DEFAULT_MORNING_HOUR_MS
        } else {
            alignTimeOfDayToDate(row.start_utc, resolvedDate)
        }

        return UpcomingEventItem(
            id = row.id,
            title = row.title,
            location = row.location,
            notes = row.notes,
            occurrenceDate = resolvedDate,
            lunarDate = lunar,
            daysRemaining = resolvedDate.jdn - today.jdn,
            isLunar = isLunar,
            isAllDay = row.is_all_day != 0L,
            repeatRule = row.repeat_rule,
            categoryId = row.category_id,
            reminderMinutesBefore = row.reminder_min?.toInt(),
            isCountdownPinned = isPinned,
            triggerStartUtcMillis = baseStartUtc,
        )
    }

    private fun resolveNextLunarOccurrence(
        row: Event,
        today: IsoDate,
        excluded: Set<String>,
    ): IsoDate? {
        val lDay = row.lunar_day?.toInt() ?: return null
        val lMonth = row.lunar_month?.toInt() ?: return null
        val lLeap = (row.lunar_leap ?: 0L) == 1L
        val candidateYears = listOf(today.year - 1, today.year, today.year + 1)
        return candidateYears
            .mapNotNull { yr ->
                LunarCalendar.lunarToSolar(
                    lunarDay = lDay,
                    lunarMonth = lMonth,
                    lunarYear = yr,
                    isLeap = lLeap,
                ) ?: LunarCalendar.lunarToSolar(
                    lunarDay = lDay,
                    lunarMonth = lMonth,
                    lunarYear = yr,
                    isLeap = false,
                )
            }
            .firstOrNull { it.jdn >= today.jdn && it.formatIso() !in excluded }
    }

    private fun resolveNextSolarOccurrence(
        row: Event,
        today: IsoDate,
        excluded: Set<String>,
    ): IsoDate? {
        val anchor = row.all_day_date?.let(IsoDate::parseIsoOrNull)
            ?: utcMillisToIsoDate(row.start_utc)
        return when (row.repeat_rule) {
            "YEARLY" -> listOf(today.year, today.year + 1)
                .mapNotNull { yr -> safeSolarDate(yr, anchor.month, anchor.day) }
                .firstOrNull { it.jdn >= today.jdn && it.formatIso() !in excluded }

            "MONTHLY" -> (0..14)
                .mapNotNull { offset ->
                    val totalMonths = (today.year * 12 + (today.month - 1)) + offset
                    safeSolarDate(totalMonths / 12, (totalMonths % 12) + 1, anchor.day)
                }
                .firstOrNull { it.jdn >= today.jdn && it.formatIso() !in excluded }

            "DAILY" -> (0..30)
                .map { today.plusDays(it) }
                .firstOrNull { it.jdn >= anchor.jdn && it.formatIso() !in excluded }

            else -> anchor.takeIf { it.jdn >= today.jdn && it.formatIso() !in excluded }
        }
    }

    private fun safeSolarDate(year: Int, month: Int, day: Int): IsoDate? {
        val clampedDay = day.coerceAtMost(IsoDate.daysInMonth(year, month))
        return if (year in IsoDate.MIN_YEAR..IsoDate.MAX_YEAR) {
            IsoDate(year, month, clampedDay)
        } else {
            null
        }
    }

    private fun parseExcludedKeys(raw: String?): Set<String> =
        raw?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()

    @OptIn(ExperimentalTime::class)
    private fun utcMillisToIsoDate(epochMillis: Long): IsoDate {
        val ldt = Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(VN_TZ)
        return IsoDate(
            year = ldt.year.coerceIn(IsoDate.MIN_YEAR, IsoDate.MAX_YEAR),
            month = ldt.month.number,
            day = ldt.day,
        )
    }

    @OptIn(ExperimentalTime::class)
    private fun alignTimeOfDayToDate(anchorUtcMillis: Long, targetDate: IsoDate): Long {
        val ldt = Instant.fromEpochMilliseconds(anchorUtcMillis).toLocalDateTime(VN_TZ)
        val msInDay = ((ldt.hour * 3600L) + (ldt.minute * 60L) + ldt.second) * 1000L
        return DayUserItemsRepository.startOfDayUtcMillis(targetDate) + msInDay
    }

    companion object {
        private val VN_TZ: TimeZone = TimeZone.of("Asia/Ho_Chi_Minh")
        private const val DEFAULT_MORNING_HOUR_MS = 8L * 3600_000L
    }
}
