package app.lichvannien.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.events.UpcomingEventItem
import app.lichvannien.ui.convert.ConvertScreen
import app.lichvannien.ui.convert.ConvertViewModel
import app.lichvannien.ui.detail.DayDetailScreen
import app.lichvannien.ui.detail.DayDetailViewModel
import app.lichvannien.ui.events.EventEditScreen
import app.lichvannien.ui.events.EventEditViewModel
import app.lichvannien.ui.events.EventViewScreen
import app.lichvannien.ui.events.EventViewViewModel
import app.lichvannien.ui.events.EventsScreen
import app.lichvannien.ui.events.EventsViewModel
import app.lichvannien.ui.holidays.HolidaysScreen
import app.lichvannien.ui.holidays.HolidaysViewModel
import app.lichvannien.ui.hours.HoursScreen
import app.lichvannien.ui.hours.HoursViewModel
import app.lichvannien.ui.month.MonthScreen
import app.lichvannien.ui.month.MonthViewModel
import app.lichvannien.ui.settings.SettingsScreen
import app.lichvannien.ui.settings.SettingsViewModel
import app.lichvannien.ui.today.TodayScreen
import app.lichvannien.ui.today.TodayViewModel
import app.lichvannien.ui.tools.ToolsScreen
import app.lichvannien.ui.tools.ToolsViewModel
import app.lichvannien.ui.week.WeekScreen
import app.lichvannien.ui.week.WeekViewModel
import app.lichvannien.ui.year.YearScreen
import app.lichvannien.ui.year.YearViewModel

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
    dateJumpState: DateJumpState,
    initialLaunchConvert: Boolean = false,
    initialLaunchNewEvent: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(TopDestination.Today) }
    var dayDetailIso by rememberSaveable { mutableStateOf<String?>(null) }
    var convertInitialIso by rememberSaveable {
        mutableStateOf(if (initialLaunchConvert) IsoDate.todayInVietnam().formatIso() else null)
    }
    var isHolidaysOpen by rememberSaveable { mutableStateOf(false) }
    var hoursInitialIso by rememberSaveable { mutableStateOf<String?>(null) }
    var weekInitialIso by rememberSaveable { mutableStateOf<String?>(null) }
    var yearOverviewYear by rememberSaveable { mutableStateOf<Int?>(null) }
    var isToolsOpen by rememberSaveable { mutableStateOf(false) }
    var isEventEditOpen by rememberSaveable { mutableStateOf(initialLaunchNewEvent) }
    var editingEventId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingOccurrenceIso by rememberSaveable { mutableStateOf<String?>(null) }
    var viewingEventId by rememberSaveable { mutableStateOf<String?>(null) }
    var viewingOccurrenceIso by rememberSaveable { mutableStateOf<String?>(null) }

    val jumpToMonth: (IsoDate) -> Unit = { target ->
        dateJumpState.requestJump(target)
        selectedTab = TopDestination.Month
    }

    when {
        isEventEditOpen -> EventEditScreen(
            eventId = editingEventId,
            occurrenceIso = editingOccurrenceIso,
            viewModel = eventEditViewModel,
            onBack = {
                isEventEditOpen = false
                editingEventId = null
                editingOccurrenceIso = null
            },
            onSaved = {
                isEventEditOpen = false
                editingEventId = null
                editingOccurrenceIso = null
                eventsViewModel.refreshAll()
                selectedTab = TopDestination.Events
            },
            modifier = modifier,
        )

        viewingEventId != null -> EventViewScreen(
            eventId = viewingEventId.orEmpty(),
            occurrenceIso = viewingOccurrenceIso,
            viewModel = eventViewViewModel,
            onBack = {
                viewingEventId = null
                viewingOccurrenceIso = null
                eventsViewModel.refreshAll()
            },
            onEdit = { id, occIso ->
                viewingEventId = null
                viewingOccurrenceIso = null
                editingEventId = id
                editingOccurrenceIso = occIso
                isEventEditOpen = true
            },
            onDeleted = {
                viewingEventId = null
                viewingOccurrenceIso = null
                eventsViewModel.refreshAll()
            },
            modifier = modifier,
        )

        yearOverviewYear != null -> YearScreen(
            initialYear = yearOverviewYear ?: IsoDate.todayInVietnam().year,
            viewModel = yearViewModel,
            onBack = { yearOverviewYear = null },
            onOpenInMonth = { target ->
                yearOverviewYear = null
                jumpToMonth(target)
            },
            modifier = modifier,
        )

        dayDetailIso != null -> DayDetailScreen(
            initialDate = IsoDate.parseIsoOrNull(dayDetailIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = dayDetailViewModel,
            onBack = { dayDetailIso = null },
            modifier = modifier,
        )

        convertInitialIso != null -> ConvertScreen(
            initialDate = IsoDate.parseIsoOrNull(convertInitialIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = convertViewModel,
            onBack = { convertInitialIso = null },
            onOpenDayDetail = { target ->
                convertInitialIso = null
                dayDetailIso = target.formatIso()
            },
            onOpenInMonth = { target ->
                convertInitialIso = null
                jumpToMonth(target)
            },
            modifier = modifier,
        )

        weekInitialIso != null -> WeekScreen(
            initialDate = IsoDate.parseIsoOrNull(weekInitialIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = weekViewModel,
            onBack = { weekInitialIso = null },
            onOpenDayDetail = { target -> dayDetailIso = target.formatIso() },
            onOpenInMonth = { target ->
                weekInitialIso = null
                jumpToMonth(target)
            },
            modifier = modifier,
        )

        hoursInitialIso != null -> HoursScreen(
            initialDate = IsoDate.parseIsoOrNull(hoursInitialIso.orEmpty()) ?: IsoDate.todayInVietnam(),
            viewModel = hoursViewModel,
            onBack = { hoursInitialIso = null },
            onOpenDayDetail = { target -> dayDetailIso = target.formatIso() },
            modifier = modifier,
        )

        isHolidaysOpen -> HolidaysScreen(
            viewModel = holidaysViewModel,
            onBack = { isHolidaysOpen = false },
            onOpenDayDetail = { target -> dayDetailIso = target.formatIso() },
            modifier = modifier,
        )

        isToolsOpen -> {
            val today = IsoDate.todayInVietnam()
            ToolsScreen(
                viewModel = toolsViewModel,
                onBack = { isToolsOpen = false },
                onOpenConverter = { convertInitialIso = today.formatIso() },
                onOpenHolidays = { isHolidaysOpen = true },
                onOpenHours = { hoursInitialIso = today.formatIso() },
                onOpenWeek = { weekInitialIso = today.formatIso() },
                onOpenYear = { yearOverviewYear = today.year },
                modifier = modifier,
            )
        }

        else -> TopTabsChrome(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it },
            todayViewModel = todayViewModel,
            monthViewModel = monthViewModel,
            eventsViewModel = eventsViewModel,
            settingsViewModel = settingsViewModel,
            dateJumpState = dateJumpState,
            onOpenDayDetail = { dayDetailIso = it.formatIso() },
            onOpenConverter = { convertInitialIso = it.formatIso() },
            onOpenHolidays = { isHolidaysOpen = true },
            onOpenHours = { hoursInitialIso = it.formatIso() },
            onOpenWeek = { weekInitialIso = it.formatIso() },
            onOpenYear = { yearOverviewYear = it },
            onOpenToolsHub = { isToolsOpen = true },
            onOpenCreateEvent = {
                editingEventId = null
                editingOccurrenceIso = IsoDate.todayInVietnam().formatIso()
                isEventEditOpen = true
            },
            onOpenEvent = { item ->
                viewingEventId = item.id
                viewingOccurrenceIso = item.occurrenceDate.formatIso()
            },
            modifier = modifier,
        )
    }
}

@Composable
private fun TopTabsChrome(
    selectedTab: TopDestination,
    onSelectTab: (TopDestination) -> Unit,
    todayViewModel: TodayViewModel,
    monthViewModel: MonthViewModel,
    eventsViewModel: EventsViewModel,
    settingsViewModel: SettingsViewModel,
    dateJumpState: DateJumpState,
    onOpenDayDetail: (IsoDate) -> Unit,
    onOpenConverter: (IsoDate) -> Unit,
    onOpenHolidays: () -> Unit,
    onOpenHours: (IsoDate) -> Unit,
    onOpenWeek: (IsoDate) -> Unit,
    onOpenYear: (Int) -> Unit,
    onOpenToolsHub: () -> Unit,
    onOpenCreateEvent: () -> Unit,
    onOpenEvent: (UpcomingEventItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptiveNavChrome(
        selectedTab = selectedTab,
        onSelectTab = onSelectTab,
        modifier = modifier,
    ) {
        when (selectedTab) {
            TopDestination.Today -> TodayScreen(
                viewModel = todayViewModel,
                dateJumpState = dateJumpState,
                onOpenDayDetail = onOpenDayDetail,
                onOpenConverter = onOpenConverter,
                onOpenHolidays = onOpenHolidays,
                onOpenHours = onOpenHours,
                onOpenWeek = onOpenWeek,
                onOpenYear = onOpenYear,
                onOpenToolsHub = onOpenToolsHub,
            )

            TopDestination.Month -> MonthScreen(
                viewModel = monthViewModel,
                dateJumpState = dateJumpState,
                onOpenDayDetail = onOpenDayDetail,
                onOpenConverter = onOpenConverter,
                onOpenYearOverview = onOpenYear,
            )

            TopDestination.Events -> EventsScreen(
                viewModel = eventsViewModel,
                onOpenCreateEvent = onOpenCreateEvent,
                onOpenEvent = onOpenEvent,
            )

            TopDestination.Settings -> SettingsScreen(
                viewModel = settingsViewModel,
            )
        }
    }
}
