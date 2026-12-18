package app.lichvannien.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.convert.ConvertScreen
import app.lichvannien.ui.convert.ConvertViewModel
import app.lichvannien.ui.detail.DayDetailScreen
import app.lichvannien.ui.detail.DayDetailViewModel
import app.lichvannien.ui.events.EventEditScreen
import app.lichvannien.ui.events.EventEditViewModel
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

        else -> AdaptiveNavChrome(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it },
            modifier = modifier,
        ) {
            when (selectedTab) {
                TopDestination.Today -> TodayScreen(
                    viewModel = todayViewModel,
                    dateJumpState = dateJumpState,
                    onOpenDayDetail = { dayDetailIso = it.formatIso() },
                    onOpenConverter = { convertInitialIso = it.formatIso() },
                    onOpenHolidays = { isHolidaysOpen = true },
                    onOpenHours = { hoursInitialIso = it.formatIso() },
                    onOpenWeek = { weekInitialIso = it.formatIso() },
                    onOpenYear = { yearOverviewYear = it },
                    onOpenToolsHub = { isToolsOpen = true },
                )

                TopDestination.Month -> MonthScreen(
                    viewModel = monthViewModel,
                    dateJumpState = dateJumpState,
                    onOpenDayDetail = { dayDetailIso = it.formatIso() },
                    onOpenConverter = { convertInitialIso = it.formatIso() },
                    onOpenYearOverview = { yearOverviewYear = it },
                )

                TopDestination.Events -> EventsScreen(
                    viewModel = eventsViewModel,
                    onOpenCreateEvent = {
                        editingEventId = null
                        editingOccurrenceIso = IsoDate.todayInVietnam().formatIso()
                        isEventEditOpen = true
                    },
                )

                TopDestination.Settings -> SettingsScreen(
                    viewModel = settingsViewModel,
                )
            }
        }
    }
}
