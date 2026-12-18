package app.lichvannien.data.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.core.lunar.LunarDate
import app.lichvannien.data.db.DayUserItemsRepository
import app.lichvannien.db.Event
import app.lichvannien.db.LichVanNienDb
import app.lichvannien.domain.events.EventDraft
import app.lichvannien.domain.events.EventOccurrences
import app.lichvannien.domain.events.PastEventRecord
import app.lichvannien.domain.events.RecurrenceSpec
import app.lichvannien.domain.events.RepeatRule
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
    suspend fun listActiveEventRecords(): List<PastEventRecord> = emptyList()
    suspend fun getEventDraft(eventId: String): EventDraft?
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

    override suspend fun listActiveEventRecords(): List<PastEventRecord> =
        db.eventQueries.allActiveEvents().executeAsList().map { row ->
            val anchorDate = row.all_day_date?.let(IsoDate::parseIsoOrNull) ?: utcMillisToIsoDate(row.start_utc)
            PastEventRecord(
                id = row.id,
                title = row.title,
                location = row.location,
                notes = row.notes,
                anchorDate = anchorDate,
                isLunar = row.is_lunar != 0L,
                lunarDay = row.lunar_day?.toInt(),
                lunarMonth = row.lunar_month?.toInt(),
                lunarLeap = (row.lunar_leap ?: 0L) == 1L,
                repeatRule = RepeatRule.fromStored(row.repeat_rule),
                repeatDaysMask = row.repeat_days?.toInt(),
                repeatUntilDays = row.repeat_until_days?.toInt(),
                excludedOccurrences = parseExcludedKeys(row.excluded_occurrences),
                categoryId = row.category_id,
            )
        }

    override suspend fun getEventDraft(eventId: String): EventDraft? {
        val row = db.eventQueries.eventById(eventId).executeAsOneOrNull() ?: return null
        val pinned = db.eventQueries.allCountdownEventIds().executeAsList().toSet()
        val anchorDate = row.all_day_date?.let(IsoDate::parseIsoOrNull) ?: utcMillisToIsoDate(row.start_utc)
        return EventDraft(
            id = row.id,
            title = row.title,
            location = row.location,
            notes = row.notes,
            date = anchorDate,
            isAllDay = row.is_all_day != 0L,
            isLunar = row.is_lunar != 0L,
            lunarDay = row.lunar_day?.toInt(),
            lunarMonth = row.lunar_month?.toInt(),
            lunarLeap = (row.lunar_leap ?: 0L) == 1L,
            repeatRule = RepeatRule.fromStored(row.repeat_rule),
            repeatDaysMask = row.repeat_days?.toInt(),
            reminderMinutesBefore = row.reminder_min?.toInt(),
            categoryId = row.category_id,
            pinCountdown = row.id in pinned,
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
        val anchorDate = row.all_day_date?.let(IsoDate::parseIsoOrNull) ?: utcMillisToIsoDate(row.start_utc)
        val spec = RecurrenceSpec(
            anchorDate = anchorDate,
            isLunar = isLunar,
            lunarDay = row.lunar_day?.toInt(),
            lunarMonth = row.lunar_month?.toInt(),
            lunarLeap = (row.lunar_leap ?: 0L) == 1L,
            repeatRule = RepeatRule.fromStored(row.repeat_rule),
            repeatDaysMask = row.repeat_days?.toInt(),
            repeatUntilDays = row.repeat_until_days?.toInt(),
            excludedOccurrences = parseExcludedKeys(row.excluded_occurrences),
        )
        val resolvedDate = EventOccurrences.nextOccurrenceOnOrAfter(
            spec = spec,
            fromDate = today,
            horizonDays = (maxJdn - today.jdn).coerceAtLeast(1),
        ) ?: return null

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
