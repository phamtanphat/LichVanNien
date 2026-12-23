package app.lichvannien.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.ui.alarm.AlarmClockScreen
import app.lichvannien.ui.alarm.AlarmClockViewModel
import app.lichvannien.ui.alarm.AlarmEditScreen
import app.lichvannien.ui.alarm.AlarmEditViewModel
import app.lichvannien.ui.convert.ConvertScreen
import app.lichvannien.ui.convert.ConvertViewModel
import app.lichvannien.ui.detail.DayDetailScreen
import app.lichvannien.ui.detail.DayDetailViewModel
import app.lichvannien.ui.events.CalendarSourcesScreen
import app.lichvannien.ui.events.CalendarSourcesViewModel
import app.lichvannien.ui.events.EventEditScreen
import app.lichvannien.ui.events.EventEditViewModel
import app.lichvannien.ui.events.EventImportScreen
import app.lichvannien.ui.events.EventImportViewModel
import app.lichvannien.ui.events.EventViewScreen
import app.lichvannien.ui.events.EventViewViewModel
import app.lichvannien.ui.events.EventsScreen
import app.lichvannien.ui.events.EventsViewModel
import app.lichvannien.ui.events.ImportedEventsScreen
import app.lichvannien.ui.events.ImportedEventsViewModel
import app.lichvannien.ui.events.PastEventsScreen
import app.lichvannien.ui.events.PastEventsViewModel
import app.lichvannien.ui.holidays.HolidaysScreen
import app.lichvannien.ui.holidays.HolidaysViewModel
import app.lichvannien.ui.hours.HoursScreen
import app.lichvannien.ui.hours.HoursViewModel
import app.lichvannien.ui.kienthuc.KnowledgeScreen
import app.lichvannien.ui.kienthuc.KnowledgeViewModel
import app.lichvannien.ui.loichuc.GreetingsScreen
import app.lichvannien.ui.loichuc.GreetingsViewModel
import app.lichvannien.ui.memory.MemoryEditScreen
import app.lichvannien.ui.memory.MemoryEditViewModel
import app.lichvannien.ui.memory.MemoryListScreen
import app.lichvannien.ui.memory.MemoryListViewModel
import app.lichvannien.ui.month.MonthScreen
import app.lichvannien.ui.month.MonthViewModel
import app.lichvannien.ui.notes.NoteEditScreen
import app.lichvannien.ui.notes.NoteEditViewModel
import app.lichvannien.ui.notes.NotesScreen
import app.lichvannien.ui.notes.NotesViewModel
import app.lichvannien.ui.phatday.LoiPhatDayScreen
import app.lichvannien.ui.phatday.LoiPhatDayViewModel
import app.lichvannien.ui.quotes.QuotesScreen
import app.lichvannien.ui.quotes.QuotesViewModel
import app.lichvannien.ui.search.SearchScreen
import app.lichvannien.ui.search.SearchViewModel
import app.lichvannien.ui.settings.PersonalProfileScreen
import app.lichvannien.ui.settings.PersonalProfileViewModel
import app.lichvannien.ui.settings.SettingsScreen
import app.lichvannien.ui.settings.SettingsViewModel
import app.lichvannien.ui.today.TodayScreen
import app.lichvannien.ui.today.TodayViewModel
import app.lichvannien.ui.tools.ToolAction
import app.lichvannien.ui.tools.ToolsScreen
import app.lichvannien.ui.tools.ToolsViewModel
import app.lichvannien.ui.vankhan.PrayerEditScreen
import app.lichvannien.ui.vankhan.PrayerEditViewModel
import app.lichvannien.ui.vankhan.VanKhanScreen
import app.lichvannien.ui.vankhan.VanKhanViewModel
import app.lichvannien.ui.vante.VanTeScreen
import app.lichvannien.ui.vante.VanTeViewModel
import app.lichvannien.ui.week.WeekScreen
import app.lichvannien.ui.week.WeekViewModel
import app.lichvannien.ui.year.YearScreen
import app.lichvannien.ui.year.YearViewModel

@Stable
private class NavOverlayState(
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

    val hasSettingsOverlay: Boolean
        get() = activeSettingsSection != null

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
            ToolAction.UPCOMING -> isToolsOpen = true
        }
    }
}

@Composable
fun LichVanNienNavHost(
    todayViewModel: TodayViewModel,
    monthViewModel: MonthViewModel,
    dayDetailViewModel: DayDetailViewModel,
    convertViewModel: ConvertViewModel,
    settingsViewModel: SettingsViewModel,
    holidaysViewModel: HolidaysViewModel,
    hoursViewModel: HoursViewModel,
    weekViewModel: WeekViewModel,
    yearViewModel: YearViewModel,
    toolsViewModel: ToolsViewModel,
    eventsViewModel: EventsViewModel,
    eventEditViewModel: EventEditViewModel,
    eventViewViewModel: EventViewViewModel,
    pastEventsViewModel: PastEventsViewModel,
    alarmClockViewModel: AlarmClockViewModel,
    alarmEditViewModel: AlarmEditViewModel,
    notesViewModel: NotesViewModel,
    noteEditViewModel: NoteEditViewModel,
    memoryListViewModel: MemoryListViewModel,
    memoryEditViewModel: MemoryEditViewModel,
    searchViewModel: SearchViewModel,
    eventImportViewModel: EventImportViewModel,
    calendarSourcesViewModel: CalendarSourcesViewModel,
    importedEventsViewModel: ImportedEventsViewModel,
    quotesViewModel: QuotesViewModel,
    greetingsViewModel: GreetingsViewModel,
    knowledgeViewModel: KnowledgeViewModel,
    vanKhanViewModel: VanKhanViewModel,
    prayerEditViewModel: PrayerEditViewModel,
    vanTeViewModel: VanTeViewModel,
    loiPhatDayViewModel: LoiPhatDayViewModel,
    personalProfileViewModel: PersonalProfileViewModel,
    dateJumpState: DateJumpState,
    initialLaunchConvert: Boolean = false,
    initialLaunchNewEvent: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val nav = remember(initialLaunchConvert, initialLaunchNewEvent) {
        NavOverlayState(initialLaunchConvert, initialLaunchNewEvent)
    }

    val jumpToMonth: (IsoDate) -> Unit = { target ->
        dateJumpState.requestJump(target)
        nav.selectedTab = TopDestination.Month
    }

    when {
        nav.hasSettingsOverlay -> SettingsOverlayHost(
            nav = nav,
            personalProfileViewModel = personalProfileViewModel,
            modifier = modifier,
        )

        nav.hasCultureOverlay -> CultureOverlayHost(
            nav = nav,
            quotesViewModel = quotesViewModel,
            greetingsViewModel = greetingsViewModel,
            knowledgeViewModel = knowledgeViewModel,
            vanKhanViewModel = vanKhanViewModel,
            prayerEditViewModel = prayerEditViewModel,
            vanTeViewModel = vanTeViewModel,
            loiPhatDayViewModel = loiPhatDayViewModel,
            modifier = modifier,
        )

        nav.hasEventsOverlay -> EventsOverlayHost(
            nav = nav,
            eventsViewModel = eventsViewModel,
            eventEditViewModel = eventEditViewModel,
            eventViewViewModel = eventViewViewModel,
            pastEventsViewModel = pastEventsViewModel,
            alarmClockViewModel = alarmClockViewModel,
            alarmEditViewModel = alarmEditViewModel,
            notesViewModel = notesViewModel,
            noteEditViewModel = noteEditViewModel,
            memoryListViewModel = memoryListViewModel,
            memoryEditViewModel = memoryEditViewModel,
            eventImportViewModel = eventImportViewModel,
            calendarSourcesViewModel = calendarSourcesViewModel,
            importedEventsViewModel = importedEventsViewModel,
            modifier = modifier,
        )

        nav.hasCalendarOverlay -> CalendarOverlayHost(
            nav = nav,
            dayDetailViewModel = dayDetailViewModel,
            convertViewModel = convertViewModel,
            holidaysViewModel = holidaysViewModel,
            hoursViewModel = hoursViewModel,
            weekViewModel = weekViewModel,
            yearViewModel = yearViewModel,
            toolsViewModel = toolsViewModel,
            searchViewModel = searchViewModel,
            jumpToMonth = jumpToMonth,
            modifier = modifier,
        )

        else -> TopTabsChrome(
            nav = nav,
            todayViewModel = todayViewModel,
            monthViewModel = monthViewModel,
            eventsViewModel = eventsViewModel,
            settingsViewModel = settingsViewModel,
            dateJumpState = dateJumpState,
            modifier = modifier,
        )
    }
}

@Composable
private fun SettingsOverlayHost(
    nav: NavOverlayState,
    personalProfileViewModel: PersonalProfileViewModel,
    modifier: Modifier,
) {
    when (nav.activeSettingsSection) {
        "profile" -> PersonalProfileScreen(
            viewModel = personalProfileViewModel,
            onBack = { nav.activeSettingsSection = null },
            modifier = modifier,
        )
    }
}

@Composable
private fun CultureOverlayHost(
    nav: NavOverlayState,
    quotesViewModel: QuotesViewModel,
    greetingsViewModel: GreetingsViewModel,
    knowledgeViewModel: KnowledgeViewModel,
    vanKhanViewModel: VanKhanViewModel,
    prayerEditViewModel: PrayerEditViewModel,
    vanTeViewModel: VanTeViewModel,
    loiPhatDayViewModel: LoiPhatDayViewModel,
    modifier: Modifier,
) {
    when {
        nav.isPrayerEditOpen -> PrayerEditScreen(
            prayerId = nav.editingPrayerId,
            templateBuiltinId = nav.cloningPrayerTemplateId,
            viewModel = prayerEditViewModel,
            onBack = {
                nav.isPrayerEditOpen = false
                nav.editingPrayerId = null
                nav.cloningPrayerTemplateId = null
            },
            onCompleted = {
                nav.isPrayerEditOpen = false
                nav.editingPrayerId = null
                nav.cloningPrayerTemplateId = null
                vanKhanViewModel.refresh()
            },
            modifier = modifier,
        )

        nav.isQuotesOpen -> QuotesScreen(
            viewModel = quotesViewModel,
            onBack = { nav.isQuotesOpen = false },
            modifier = modifier,
        )

        nav.isGreetingsOpen -> GreetingsScreen(
            viewModel = greetingsViewModel,
            onBack = { nav.isGreetingsOpen = false },
            modifier = modifier,
        )

        nav.isKnowledgeOpen -> KnowledgeScreen(
            viewModel = knowledgeViewModel,
            onBack = { nav.isKnowledgeOpen = false },
            modifier = modifier,
        )

        nav.isVanKhanOpen -> VanKhanScreen(
            viewModel = vanKhanViewModel,
            initialPrayerId = nav.initialVanKhanPrayerId,
            onBack = {
                nav.isVanKhanOpen = false
                nav.initialVanKhanPrayerId = null
            },
            onOpenPrayerEdit = { prayerId, templateId ->
                nav.editingPrayerId = prayerId
                nav.cloningPrayerTemplateId = templateId
                nav.isPrayerEditOpen = true
            },
            modifier = modifier,
        )

        nav.isVanTeOpen -> VanTeScreen(
            viewModel = vanTeViewModel,
            onBack = { nav.isVanTeOpen = false },
            modifier = modifier,
        )

        nav.isLoiPhatDayOpen -> LoiPhatDayScreen(
            viewModel = loiPhatDayViewModel,
            onBack = { nav.isLoiPhatDayOpen = false },
            modifier = modifier,
        )
    }
}

@Composable
private fun EventsOverlayHost(
    nav: NavOverlayState,
    eventsViewModel: EventsViewModel,
    eventEditViewModel: EventEditViewModel,
    eventViewViewModel: EventViewViewModel,
    pastEventsViewModel: PastEventsViewModel,
    alarmClockViewModel: AlarmClockViewModel,
    alarmEditViewModel: AlarmEditViewModel,
    notesViewModel: NotesViewModel,
    noteEditViewModel: NoteEditViewModel,
    memoryListViewModel: MemoryListViewModel,
    memoryEditViewModel: MemoryEditViewModel,
    eventImportViewModel: EventImportViewModel,
    calendarSourcesViewModel: CalendarSourcesViewModel,
    importedEventsViewModel: ImportedEventsViewModel,
    modifier: Modifier,
) {
    when {
        nav.isEventEditOpen -> EventEditScreen(
            eventId = nav.editingEventId,
            occurrenceIso = nav.editingOccurrenceIso,
            viewModel = eventEditViewModel,
            onBack = nav::closeEventEdit,
            onSaved = {
                nav.closeEventEdit()
                eventsViewModel.refreshAll()
                nav.selectedTab = TopDestination.Events
            },
            modifier = modifier,
        )

        nav.viewingEventId != null -> EventViewScreen(
            eventId = nav.viewingEventId.orEmpty(),
            occurrenceIso = nav.viewingOccurrenceIso,
            viewModel = eventViewViewModel,
            onBack = {
                nav.closeEventView()
                eventsViewModel.refreshAll()
            },
            onEdit = { id, occIso ->
                nav.closeEventView()
                nav.editingEventId = id
                nav.editingOccurrenceIso = occIso
                nav.isEventEditOpen = true
            },
            onDeleted = {
                nav.closeEventView()
                eventsViewModel.refreshAll()
            },
            onOpenPrayer = { prayerId ->
                nav.initialVanKhanPrayerId = prayerId
                nav.isVanKhanOpen = true
            },
            modifier = modifier,
        )

        nav.isPastEventsOpen -> PastEventsScreen(
            viewModel = pastEventsViewModel,
            onBack = { nav.isPastEventsOpen = false },
            onOpenEvent = { id, occIso ->
                nav.viewingEventId = id
                nav.viewingOccurrenceIso = occIso
            },
            modifier = modifier,
        )

        nav.isEventImportOpen -> EventImportScreen(
            viewModel = eventImportViewModel,
            onBack = { nav.isEventImportOpen = false },
            onImportCompleted = {
                nav.isEventImportOpen = false
                eventsViewModel.refreshAll()
            },
            modifier = modifier,
        )

        nav.isCalendarSourcesOpen -> CalendarSourcesScreen(
            viewModel = calendarSourcesViewModel,
            onBack = { nav.isCalendarSourcesOpen = false },
            onOpenImportIcs = { nav.isEventImportOpen = true },
            modifier = modifier,
        )

        nav.isImportedEventsOpen -> ImportedEventsScreen(
            viewModel = importedEventsViewModel,
            onBack = { nav.isImportedEventsOpen = false },
            onOpenSources = { nav.isCalendarSourcesOpen = true },
            modifier = modifier,
        )

        nav.isAlarmEditOpen -> AlarmEditScreen(
            alarmId = nav.editingAlarmId,
            viewModel = alarmEditViewModel,
            onBack = {
                nav.isAlarmEditOpen = false
                nav.editingAlarmId = null
            },
            onCompleted = {
                nav.isAlarmEditOpen = false
                nav.editingAlarmId = null
            },
            modifier = modifier,
        )

        nav.isAlarmClockOpen -> AlarmClockScreen(
            viewModel = alarmClockViewModel,
            onBack = { nav.isAlarmClockOpen = false },
            onOpenAlarmEdit = { id ->
                nav.editingAlarmId = id
                nav.isAlarmEditOpen = true
            },
            modifier = modifier,
        )

        nav.editingNoteIso != null -> NoteEditScreen(
            date = IsoDate.parseIsoOrNull(nav.editingNoteIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = noteEditViewModel,
            onBack = {
                nav.editingNoteIso = null
                notesViewModel.refresh()
            },
            modifier = modifier,
        )

        nav.isNotesOpen -> NotesScreen(
            viewModel = notesViewModel,
            onBack = { nav.isNotesOpen = false },
            onOpenNoteEdit = { targetDate -> nav.editingNoteIso = targetDate.formatIso() },
            modifier = modifier,
        )

        nav.isMemoryEditOpen -> MemoryEditScreen(
            memoryId = nav.editingMemoryId,
            viewModel = memoryEditViewModel,
            onBack = {
                nav.isMemoryEditOpen = false
                nav.editingMemoryId = null
            },
            onCompleted = {
                nav.isMemoryEditOpen = false
                nav.editingMemoryId = null
                memoryListViewModel.refresh()
            },
            modifier = modifier,
        )

        nav.isMemoryListOpen -> MemoryListScreen(
            viewModel = memoryListViewModel,
            onBack = { nav.isMemoryListOpen = false },
            onOpenMemoryEdit = { id ->
                nav.editingMemoryId = id
                nav.isMemoryEditOpen = true
            },
            modifier = modifier,
        )
    }
}

@Composable
private fun CalendarOverlayHost(
    nav: NavOverlayState,
    dayDetailViewModel: DayDetailViewModel,
    convertViewModel: ConvertViewModel,
    holidaysViewModel: HolidaysViewModel,
    hoursViewModel: HoursViewModel,
    weekViewModel: WeekViewModel,
    yearViewModel: YearViewModel,
    toolsViewModel: ToolsViewModel,
    searchViewModel: SearchViewModel,
    jumpToMonth: (IsoDate) -> Unit,
    modifier: Modifier,
) {
    when {
        nav.isSearchOpen -> SearchScreen(
            viewModel = searchViewModel,
            onBack = { nav.isSearchOpen = false },
            onOpenDayDetail = { target ->
                nav.isSearchOpen = false
                nav.dayDetailIso = target.formatIso()
            },
            onJumpToMonth = { target ->
                nav.isSearchOpen = false
                jumpToMonth(target)
            },
            onOpenEvent = { id, occIso ->
                nav.isSearchOpen = false
                nav.viewingEventId = id
                nav.viewingOccurrenceIso = occIso
            },
            onOpenNoteEdit = { target ->
                nav.isSearchOpen = false
                nav.editingNoteIso = target.formatIso()
            },
            onOpenMemoryEdit = { id ->
                nav.isSearchOpen = false
                nav.editingMemoryId = id
                nav.isMemoryEditOpen = true
            },
            onOpenTool = { tool ->
                nav.isSearchOpen = false
                nav.openToolAction(tool.action)
            },
            modifier = modifier,
        )

        nav.yearOverviewYear != null -> YearScreen(
            initialYear = nav.yearOverviewYear ?: IsoDate.todayInVietnam().year,
            viewModel = yearViewModel,
            onBack = { nav.yearOverviewYear = null },
            onOpenInMonth = { target ->
                nav.yearOverviewYear = null
                jumpToMonth(target)
            },
            modifier = modifier,
        )

        nav.dayDetailIso != null -> DayDetailScreen(
            initialDate = IsoDate.parseIsoOrNull(nav.dayDetailIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = dayDetailViewModel,
            onBack = { nav.dayDetailIso = null },
            modifier = modifier,
        )

        nav.convertInitialIso != null -> ConvertScreen(
            initialDate = IsoDate.parseIsoOrNull(nav.convertInitialIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = convertViewModel,
            onBack = { nav.convertInitialIso = null },
            onOpenDayDetail = { target ->
                nav.convertInitialIso = null
                nav.dayDetailIso = target.formatIso()
            },
            onOpenInMonth = { target ->
                nav.convertInitialIso = null
                jumpToMonth(target)
            },
            modifier = modifier,
        )

        nav.weekInitialIso != null -> WeekScreen(
            initialDate = IsoDate.parseIsoOrNull(nav.weekInitialIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = weekViewModel,
            onBack = { nav.weekInitialIso = null },
            onOpenDayDetail = { target -> nav.dayDetailIso = target.formatIso() },
            onOpenInMonth = { target ->
                nav.weekInitialIso = null
                jumpToMonth(target)
            },
            modifier = modifier,
        )

        nav.hoursInitialIso != null -> HoursScreen(
            initialDate = IsoDate.parseIsoOrNull(nav.hoursInitialIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = hoursViewModel,
            onBack = { nav.hoursInitialIso = null },
            onOpenDayDetail = { target -> nav.dayDetailIso = target.formatIso() },
            modifier = modifier,
        )

        nav.isHolidaysOpen -> HolidaysScreen(
            viewModel = holidaysViewModel,
            onBack = { nav.isHolidaysOpen = false },
            onOpenDayDetail = { target -> nav.dayDetailIso = target.formatIso() },
            modifier = modifier,
        )

        nav.isToolsOpen -> ToolsScreen(
            viewModel = toolsViewModel,
            onBack = { nav.isToolsOpen = false },
            onOpenAction = nav::openToolAction,
            modifier = modifier,
        )
    }
}

@Composable
private fun TopTabsChrome(
    nav: NavOverlayState,
    todayViewModel: TodayViewModel,
    monthViewModel: MonthViewModel,
    eventsViewModel: EventsViewModel,
    settingsViewModel: SettingsViewModel,
    dateJumpState: DateJumpState,
    modifier: Modifier,
) {
    AdaptiveNavChrome(
        selectedTab = nav.selectedTab,
        onSelectTab = { nav.selectedTab = it },
        modifier = modifier,
    ) {
        when (nav.selectedTab) {
            TopDestination.Today -> TodayScreen(
                viewModel = todayViewModel,
                dateJumpState = dateJumpState,
                onOpenDayDetail = { nav.dayDetailIso = it.formatIso() },
                onOpenConverter = { nav.convertInitialIso = it.formatIso() },
                onOpenHolidays = { nav.isHolidaysOpen = true },
                onOpenHours = { nav.hoursInitialIso = it.formatIso() },
                onOpenWeek = { nav.weekInitialIso = it.formatIso() },
                onOpenYear = { nav.yearOverviewYear = it },
                onOpenToolsHub = { nav.isToolsOpen = true },
                onOpenSearch = { nav.isSearchOpen = true },
                onOpenQuotes = { nav.isQuotesOpen = true },
            )

            TopDestination.Month -> MonthScreen(
                viewModel = monthViewModel,
                dateJumpState = dateJumpState,
                onOpenDayDetail = { nav.dayDetailIso = it.formatIso() },
                onOpenConverter = { nav.convertInitialIso = it.formatIso() },
                onOpenYearOverview = { nav.yearOverviewYear = it },
                onOpenSearch = { nav.isSearchOpen = true },
            )

            TopDestination.Events -> EventsScreen(
                viewModel = eventsViewModel,
                onOpenCreateEvent = {
                    nav.editingEventId = null
                    nav.editingOccurrenceIso = IsoDate.todayInVietnam().formatIso()
                    nav.isEventEditOpen = true
                },
                onOpenEvent = { item: UpcomingEventItem ->
                    nav.viewingEventId = item.id
                    nav.viewingOccurrenceIso = item.occurrenceDate.formatIso()
                },
                onOpenPastEvents = { nav.isPastEventsOpen = true },
                onOpenAlarmClock = { nav.isAlarmClockOpen = true },
                onOpenSearch = { nav.isSearchOpen = true },
            )

            TopDestination.Settings -> SettingsScreen(
                viewModel = settingsViewModel,
                onOpenPersonalProfile = { nav.activeSettingsSection = "profile" },
            )
        }
    }
}
