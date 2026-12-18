package app.lichvannien.domain.ics

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.events.EventDataSource
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

enum class ImportTargetMode(val labelVi: String) {
    PERSONAL_EVENTS("Lưu vào Sự kiện cá nhân"),
    EXTERNAL_SOURCE("Lưu thành Nguồn lịch ngoài"),
}

data class ImportCommitSummary(
    val importedCount: Int,
    val targetMode: ImportTargetMode,
)

class CalendarImportService(
    private val eventRepository: EventDataSource,
    private val calendarSourceRepository: CalendarSourceDataSource,
) {
    fun previewIcsText(
        rawContent: String,
        referenceDate: IsoDate = IsoDate.todayInVietnam(),
        existingUids: Set<String> = emptySet(),
    ): IcsParseResult = IcsParser.parse(
        rawContent = rawContent,
        referenceDate = referenceDate,
        existingUids = existingUids,
    )

    @OptIn(ExperimentalTime::class)
    suspend fun commitImport(
        events: List<ParsedIcsEvent>,
        targetMode: ImportTargetMode,
        sourceName: String,
        sourceUrl: String = "local://import/${Clock.System.now().toEpochMilliseconds()}",
        rawContent: String? = null,
    ): ImportCommitSummary {
        if (events.isEmpty()) return ImportCommitSummary(0, targetMode)

        return when (targetMode) {
            ImportTargetMode.PERSONAL_EVENTS -> {
                val now = Clock.System.now().toEpochMilliseconds()
                events.forEachIndexed { idx, ev ->
                    val id = "ics_${now}_${idx}_${Random.nextInt(100, 999)}"
                    eventRepository.insertQuickEvent(
                        id = id,
                        title = ev.title,
                        date = ev.startDate,
                        isLunar = false,
                        repeatRule = "NONE",
                        categoryId = "cong-viec",
                        reminderMinutesBefore = ev.reminderMinutesBefore ?: 60,
                        pinCountdown = false,
                    )
                }
                ImportCommitSummary(events.size, targetMode)
            }

            ImportTargetMode.EXTERNAL_SOURCE -> {
                calendarSourceRepository.saveSourceWithOccurrences(
                    url = sourceUrl,
                    name = sourceName.ifBlank { "Lịch .ics đã nhập" },
                    rawContent = rawContent,
                    events = events,
                )
                ImportCommitSummary(events.size, targetMode)
            }
        }
    }
}
