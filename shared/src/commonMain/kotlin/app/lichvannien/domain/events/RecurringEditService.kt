package app.lichvannien.domain.events

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.db.DayUserItemsRepository
import app.lichvannien.data.events.ChecklistDataSource
import app.lichvannien.data.events.ChecklistDraftItem
import app.lichvannien.data.events.ItemPeopleRepository
import app.lichvannien.db.Event
import app.lichvannien.db.LichVanNienDb
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

enum class SeriesEditScope(val labelVi: String) {
    THIS_ONLY("Chỉ lần này"),
    THIS_AND_FOLLOWING("Từ lần này trở đi"),
    ALL_IN_SERIES("Tất cả chuỗi"),
}

data class EventDraft(
    val id: String? = null,
    val title: String,
    val location: String? = null,
    val notes: String? = null,
    val date: IsoDate,
    val isAllDay: Boolean = true,
    val isLunar: Boolean = false,
    val lunarDay: Int? = null,
    val lunarMonth: Int? = null,
    val lunarLeap: Boolean = false,
    val repeatRule: RepeatRule = RepeatRule.NONE,
    val repeatDaysMask: Int? = null,
    val reminderMinutesBefore: Int? = 60,
    val categoryId: String? = "gia-dinh",
    val pinCountdown: Boolean = false,
    val checklistItems: List<ChecklistDraftItem> = emptyList(),
)

interface RecurringEditContract {
    suspend fun saveNewEvent(draft: EventDraft): String
    suspend fun saveEditedEvent(
        existingEventId: String,
        occurrenceDate: IsoDate,
        updated: EventDraft,
        scope: SeriesEditScope,
    ): String

    suspend fun deleteOccurrence(
        eventId: String,
        occurrenceDate: IsoDate,
        scope: SeriesEditScope,
    )
}

class RecurringEditService(
    private val db: LichVanNienDb,
    private val checklistRepository: ChecklistDataSource,
    private val itemPeopleRepository: ItemPeopleRepository,
) : RecurringEditContract {

    @OptIn(ExperimentalTime::class)
    override suspend fun saveNewEvent(draft: EventDraft): String {
        val now = Clock.System.now().toEpochMilliseconds()
        val id = draft.id?.takeIf { it.isNotBlank() } ?: generateEventUuid(now)
        writeEventRow(
            id = id,
            draft = draft,
            now = now,
            excludedOccurrences = null,
            repeatUntilDays = null,
            seriesId = null,
            originalOccurrence = null,
        )
        if (draft.checklistItems.isNotEmpty()) {
            checklistRepository.replaceForEvent(id, draft.checklistItems)
        }
        return id
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun saveEditedEvent(
        existingEventId: String,
        occurrenceDate: IsoDate,
        updated: EventDraft,
        scope: SeriesEditScope,
    ): String {
        val existing = db.eventQueries.eventById(existingEventId).executeAsOneOrNull()
            ?: return saveNewEvent(updated.copy(id = existingEventId))
        val now = Clock.System.now().toEpochMilliseconds()

        return when (scope) {
            SeriesEditScope.ALL_IN_SERIES -> {
                writeEventRow(
                    id = existing.id,
                    draft = updated,
                    now = now,
                    excludedOccurrences = existing.excluded_occurrences,
                    repeatUntilDays = existing.repeat_until_days,
                    seriesId = existing.series_id,
                    originalOccurrence = existing.original_occurrence,
                )
                if (updated.checklistItems.isNotEmpty()) {
                    checklistRepository.replaceForEvent(existing.id, updated.checklistItems)
                }
                existing.id
            }

            SeriesEditScope.THIS_ONLY -> {
                val occKey = occurrenceDate.formatIso()
                val nextExcluded = appendExcludedKey(existing.excluded_occurrences, occKey)
                val detachedId = generateEventUuid(now)
                db.transaction {
                    db.eventQueries.updateEventExcludedOccurrences(
                        excludedOccurrences = nextExcluded,
                        updatedAt = now,
                        id = existing.id,
                    )
                    writeEventRow(
                        id = detachedId,
                        draft = updated.copy(repeatRule = RepeatRule.NONE),
                        now = now,
                        excludedOccurrences = null,
                        repeatUntilDays = null,
                        seriesId = existing.id,
                        originalOccurrence = occKey,
                    )
                }
                if (updated.checklistItems.isNotEmpty()) {
                    checklistRepository.replaceForEvent(detachedId, updated.checklistItems)
                } else {
                    checklistRepository.copyChecklist(existing.id, detachedId)
                }
                itemPeopleRepository.copyPeople("event:${existing.id}", "event:$detachedId")
                detachedId
            }

            SeriesEditScope.THIS_AND_FOLLOWING -> {
                val parentAnchor = resolveAnchorDate(existing)
                val newSeriesId = generateEventUuid(now)
                db.transaction {
                    if (occurrenceDate.jdn <= parentAnchor.jdn) {
                        db.eventQueries.softDeleteEvent(updatedAt = now, id = existing.id)
                    } else {
                        val untilDays = (occurrenceDate.jdn - parentAnchor.jdn - 1).toLong()
                        db.eventQueries.updateEventRepeatUntilDays(
                            repeatUntilDays = untilDays,
                            updatedAt = now,
                            id = existing.id,
                        )
                    }
                    writeEventRow(
                        id = newSeriesId,
                        draft = updated,
                        now = now,
                        excludedOccurrences = null,
                        repeatUntilDays = null,
                        seriesId = existing.id,
                        originalOccurrence = occurrenceDate.formatIso(),
                    )
                }
                if (updated.checklistItems.isNotEmpty()) {
                    checklistRepository.replaceForEvent(newSeriesId, updated.checklistItems)
                } else {
                    checklistRepository.copyChecklist(existing.id, newSeriesId)
                }
                itemPeopleRepository.copyPeople("event:${existing.id}", "event:$newSeriesId")
                newSeriesId
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun deleteOccurrence(
        eventId: String,
        occurrenceDate: IsoDate,
        scope: SeriesEditScope,
    ) {
        val existing = db.eventQueries.eventById(eventId).executeAsOneOrNull() ?: return
        val now = Clock.System.now().toEpochMilliseconds()
        when (scope) {
            SeriesEditScope.ALL_IN_SERIES ->
                db.eventQueries.softDeleteEvent(updatedAt = now, id = existing.id)

            SeriesEditScope.THIS_ONLY -> {
                val nextExcluded = appendExcludedKey(existing.excluded_occurrences, occurrenceDate.formatIso())
                db.eventQueries.updateEventExcludedOccurrences(
                    excludedOccurrences = nextExcluded,
                    updatedAt = now,
                    id = existing.id,
                )
            }

            SeriesEditScope.THIS_AND_FOLLOWING -> {
                val parentAnchor = resolveAnchorDate(existing)
                if (occurrenceDate.jdn <= parentAnchor.jdn) {
                    db.eventQueries.softDeleteEvent(updatedAt = now, id = existing.id)
                } else {
                    val untilDays = (occurrenceDate.jdn - parentAnchor.jdn - 1).toLong()
                    db.eventQueries.updateEventRepeatUntilDays(
                        repeatUntilDays = untilDays,
                        updatedAt = now,
                        id = existing.id,
                    )
                }
            }
        }
    }

    private fun writeEventRow(
        id: String,
        draft: EventDraft,
        now: Long,
        excludedOccurrences: String?,
        repeatUntilDays: Long?,
        seriesId: String?,
        originalOccurrence: String?,
    ) {
        val lunar = LunarCalendar.solarToLunar(draft.date)
        val lDay = if (draft.isLunar) (draft.lunarDay ?: lunar.day).toLong() else null
        val lMonth = if (draft.isLunar) (draft.lunarMonth ?: lunar.month).toLong() else null
        val lLeap = if (draft.isLunar) (if (draft.lunarLeap) 1L else 0L) else null
        val startUtc = DayUserItemsRepository.startOfDayUtcMillis(draft.date) + DEFAULT_MORNING_MS

        db.eventQueries.insertEvent(
            id = id,
            title = draft.title.trim(),
            location = draft.location?.trim()?.takeIf { it.isNotEmpty() },
            notes = draft.notes?.trim()?.takeIf { it.isNotEmpty() },
            is_all_day = if (draft.isAllDay) 1L else 0L,
            start_utc = startUtc,
            end_utc = null,
            is_lunar = if (draft.isLunar) 1L else 0L,
            lunar_day = lDay,
            lunar_month = lMonth,
            lunar_leap = lLeap,
            repeat_rule = draft.repeatRule.name,
            reminder_min = draft.reminderMinutesBefore?.toLong(),
            category_id = draft.categoryId,
            system_event_id = null,
            updated_at = now,
            deleted = 0L,
            member_id = null,
            all_day_date = if (draft.isLunar) null else draft.date.formatIso(),
            repeat_days = draft.repeatDaysMask?.toLong(),
            repeat_until_days = repeatUntilDays,
            excluded_occurrences = excludedOccurrences,
            series_id = seriesId,
            original_occurrence = originalOccurrence,
        )
        if (draft.pinCountdown) {
            db.eventQueries.insertCountdown(id)
        } else {
            db.eventQueries.deleteCountdown(id)
        }
    }

    private fun resolveAnchorDate(row: Event): IsoDate =
        row.all_day_date?.let(IsoDate::parseIsoOrNull)
            ?: IsoDate.fromJdn(
                (row.start_utc / MILLIS_PER_DAY).toInt() + EPOCH_JDN,
            ).coerceIn(IsoDate.MIN_DATE, IsoDate.MAX_DATE)

    private fun appendExcludedKey(existing: String?, key: String): String {
        val current = existing
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toMutableSet()
            ?: mutableSetOf()
        current.add(key)
        return current.sorted().joinToString(",")
    }

    private fun generateEventUuid(nowMillis: Long): String {
        val hi = nowMillis.toString(16).padStart(12, '0').takeLast(12)
        val a = Random.nextInt(0x1000, 0xFFFF).toString(16)
        val b = Random.nextInt(0x1000, 0xFFFF).toString(16)
        val c = Random.nextLong(0x100000000000L, 0xFFFFFFFFFFFFL).toString(16)
        return "${hi.take(8)}-${hi.takeLast(4)}-4${a.drop(1)}-a${b.drop(1)}-$c"
    }

    companion object {
        private const val DEFAULT_MORNING_MS = 8L * 3600_000L
        private const val MILLIS_PER_DAY = 86_400_000L
        private const val EPOCH_JDN = 2_440_588
    }
}
