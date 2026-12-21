package app.lichvannien.ui.nav

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.tools.ToolAction

@Stable
internal class NavOverlayState(
    initialLaunchConvert: Boolean,
    initialLaunchNewEvent: Boolean,
) {
    var selectedTab by mutableStateOf(TopDestination.Today)
    var dayDetailIso by mutableStateOf<String?>(null)
    var convertInitialIso by mutableStateOf(
        if (initialLaunchConvert) IsoDate.todayInVietnam().formatIso() else null,
    )
    var isHolidaysOpen by mutableStateOf(false)
    var hoursInitialIso by mutableStateOf<String?>(null)
    var weekInitialIso by mutableStateOf<String?>(null)
    var yearOverviewYear by mutableStateOf<Int?>(null)
    var isToolsOpen by mutableStateOf(false)
    var isEventEditOpen by mutableStateOf(initialLaunchNewEvent)
    var editingEventId by mutableStateOf<String?>(null)
    var editingOccurrenceIso by mutableStateOf<String?>(null)
    var viewingEventId by mutableStateOf<String?>(null)
    var viewingOccurrenceIso by mutableStateOf<String?>(null)
    var isPastEventsOpen by mutableStateOf(false)
    var isAlarmClockOpen by mutableStateOf(false)
    var isAlarmEditOpen by mutableStateOf(false)
    var editingAlarmId by mutableStateOf<String?>(null)
    var isNotesOpen by mutableStateOf(false)
    var editingNoteIso by mutableStateOf<String?>(null)
    var isMemoryListOpen by mutableStateOf(false)
    var isMemoryEditOpen by mutableStateOf(false)
    var editingMemoryId by mutableStateOf<String?>(null)
    var isSearchOpen by mutableStateOf(false)
    var isEventImportOpen by mutableStateOf(false)
    var isCalendarSourcesOpen by mutableStateOf(false)
    var isImportedEventsOpen by mutableStateOf(false)
    var isQuotesOpen by mutableStateOf(false)
    var isGreetingsOpen by mutableStateOf(false)
    var isKnowledgeOpen by mutableStateOf(false)
    var isVanKhanOpen by mutableStateOf(false)
    var initialVanKhanPrayerId by mutableStateOf<String?>(null)
    var isPrayerEditOpen by mutableStateOf(false)
    var editingPrayerId by mutableStateOf<String?>(null)
    var cloningPrayerTemplateId by mutableStateOf<String?>(null)
    var isVanTeOpen by mutableStateOf(false)
    var isLoiPhatDayOpen by mutableStateOf(false)
    var activeSettingsSection by mutableStateOf<String?>(null)
    var isXemTuoiOpen by mutableStateOf(false)
    var isChonNgayOpen by mutableStateOf(false)
    var isLamNhaOpen by mutableStateOf(false)

    val hasSettingsOverlay: Boolean
        get() = activeSettingsSection != null

    val hasFengShuiOverlay: Boolean
        get() = isXemTuoiOpen || isChonNgayOpen || isLamNhaOpen

    val hasCultureOverlay: Boolean
        get() = isQuotesOpen ||
            isGreetingsOpen ||
            isKnowledgeOpen ||
            isPrayerEditOpen ||
            isVanKhanOpen ||
            isVanTeOpen ||
            isLoiPhatDayOpen

    val hasEventsOverlay: Boolean
        get() = isEventEditOpen ||
            viewingEventId != null ||
            isPastEventsOpen ||
            isEventImportOpen ||
            isCalendarSourcesOpen ||
            isImportedEventsOpen ||
            isAlarmEditOpen ||
            isAlarmClockOpen ||
            editingNoteIso != null ||
            isNotesOpen ||
            isMemoryEditOpen ||
            isMemoryListOpen

    val hasCalendarOverlay: Boolean
        get() = isSearchOpen ||
            yearOverviewYear != null ||
            dayDetailIso != null ||
            convertInitialIso != null ||
            weekInitialIso != null ||
            hoursInitialIso != null ||
            isHolidaysOpen ||
            isToolsOpen

    fun closeEventEdit() {
        isEventEditOpen = false
        editingEventId = null
        editingOccurrenceIso = null
    }

    fun closeEventView() {
        viewingEventId = null
        viewingOccurrenceIso = null
    }

    fun openToolAction(action: ToolAction) {
        val today = IsoDate.todayInVietnam()
        when (action) {
            ToolAction.OPEN_CONVERTER -> convertInitialIso = today.formatIso()
            ToolAction.OPEN_HOLIDAYS -> isHolidaysOpen = true
            ToolAction.OPEN_HOURS -> hoursInitialIso = today.formatIso()
            ToolAction.OPEN_WEEK -> weekInitialIso = today.formatIso()
            ToolAction.OPEN_YEAR -> yearOverviewYear = today.year
            ToolAction.OPEN_ALARM_CLOCK -> isAlarmClockOpen = true
            ToolAction.OPEN_NOTES -> isNotesOpen = true
            ToolAction.OPEN_MEMORY -> isMemoryListOpen = true
            ToolAction.OPEN_EVENT_IMPORT -> isEventImportOpen = true
            ToolAction.OPEN_CALENDAR_SOURCES -> isCalendarSourcesOpen = true
            ToolAction.OPEN_IMPORTED_EVENTS -> isImportedEventsOpen = true
            ToolAction.OPEN_QUOTES -> isQuotesOpen = true
            ToolAction.OPEN_GREETINGS -> isGreetingsOpen = true
            ToolAction.OPEN_KNOWLEDGE -> isKnowledgeOpen = true
            ToolAction.OPEN_VAN_KHAN -> {
                initialVanKhanPrayerId = null
                isVanKhanOpen = true
            }
            ToolAction.OPEN_VAN_TE -> isVanTeOpen = true
            ToolAction.OPEN_LOI_PHAT_DAY -> isLoiPhatDayOpen = true
            ToolAction.OPEN_XEM_TUOI -> isXemTuoiOpen = true
            ToolAction.OPEN_CHON_NGAY -> isChonNgayOpen = true
            ToolAction.OPEN_LAM_NHA -> isLamNhaOpen = true
            ToolAction.UPCOMING -> isToolsOpen = true
        }
    }
}
