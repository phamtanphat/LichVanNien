package app.lichvannien.ui.nav

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.convert.ConvertScreen
import app.lichvannien.ui.convert.ConvertViewModel
import app.lichvannien.ui.detail.DayDetailScreen
import app.lichvannien.ui.detail.DayDetailViewModel
import app.lichvannien.ui.holidays.HolidaysScreen
import app.lichvannien.ui.holidays.HolidaysViewModel
import app.lichvannien.ui.hours.HoursScreen
import app.lichvannien.ui.hours.HoursViewModel
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.month.MonthScreen
import app.lichvannien.ui.month.MonthViewModel
import app.lichvannien.ui.settings.SettingsScreen
import app.lichvannien.ui.settings.SettingsViewModel
import app.lichvannien.ui.theme.LocalLichTheme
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
    dateJumpState: DateJumpState,
    initialLaunchConvert: Boolean = false,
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

    val jumpToMonth: (IsoDate) -> Unit = { target ->
        dateJumpState.requestJump(target)
        selectedTab = TopDestination.Month
    }

    when {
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

                TopDestination.Events -> UpcomingPhaseStub(
                    title = "Sự kiện & Kỷ niệm",
                    subtitle = "Quản lý sự kiện Dương/Âm lịch và nhắc nhở sẽ ra mắt ở Phase 12.",
                )

                TopDestination.Settings -> SettingsScreen(
                    viewModel = settingsViewModel,
                )
            }
        }
    }
}

@Composable
private fun UpcomingPhaseStub(
    title: String,
    subtitle: String,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(layout.spaceXl),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(layout.surfaceCornerRadius),
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier.widthIn(max = layout.contentMaxWidth),
        ) {
            Column(
                modifier = Modifier.padding(layout.spaceXl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(layout.dp(10f)),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkFaint,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
