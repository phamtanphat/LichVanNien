package app.lichvannien

import androidx.compose.runtime.Composable
import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.ui.alarm.AlarmClockViewModel
import app.lichvannien.ui.alarm.AlarmEditViewModel
import app.lichvannien.ui.convert.ConvertViewModel
import app.lichvannien.ui.detail.DayDetailViewModel
import app.lichvannien.ui.events.CalendarSourcesViewModel
import app.lichvannien.ui.events.EventEditViewModel
import app.lichvannien.ui.events.EventImportViewModel
import app.lichvannien.ui.events.EventViewViewModel
import app.lichvannien.ui.events.EventsViewModel
import app.lichvannien.ui.events.ImportedEventsViewModel
import app.lichvannien.ui.events.PastEventsViewModel
import app.lichvannien.ui.holidays.HolidaysViewModel
import app.lichvannien.ui.hours.HoursViewModel
import app.lichvannien.ui.kienthuc.KnowledgeViewModel
import app.lichvannien.ui.loichuc.GreetingsViewModel
import app.lichvannien.ui.memory.MemoryEditViewModel
import app.lichvannien.ui.memory.MemoryListViewModel
import app.lichvannien.ui.month.MonthViewModel
import app.lichvannien.ui.nav.DateJumpState
import app.lichvannien.ui.nav.LichVanNienNavHost
import app.lichvannien.ui.nav.StartGate
import app.lichvannien.ui.notes.NoteEditViewModel
import app.lichvannien.ui.notes.NotesViewModel
import app.lichvannien.ui.phatday.LoiPhatDayViewModel
import app.lichvannien.ui.quotes.QuotesViewModel
import app.lichvannien.ui.search.SearchViewModel
import app.lichvannien.ui.settings.PersonalProfileViewModel
import app.lichvannien.ui.settings.SettingsViewModel
import app.lichvannien.ui.today.TodayViewModel
import app.lichvannien.ui.tools.ToolsViewModel
import app.lichvannien.ui.vankhan.PrayerEditViewModel
import app.lichvannien.ui.vankhan.VanKhanViewModel
import app.lichvannien.ui.vante.VanTeViewModel
import app.lichvannien.ui.week.WeekViewModel
import app.lichvannien.ui.year.YearViewModel
import org.koin.compose.KoinContext
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LichVanNienApp(
    initialLaunchConvert: Boolean = false,
    initialLaunchNewEvent: Boolean = false,
) {
    KoinContext {
        val settingsRepository: SettingsRepository = koinInject()
        val themeRepository: ThemeRepository = koinInject()
        val dateJumpState: DateJumpState = koinInject()
        val todayViewModel: TodayViewModel = koinViewModel()
        val monthViewModel: MonthViewModel = koinViewModel()
        val dayDetailViewModel: DayDetailViewModel = koinViewModel()
        val convertViewModel: ConvertViewModel = koinViewModel()
        val settingsViewModel: SettingsViewModel = koinViewModel()
        val holidaysViewModel: HolidaysViewModel = koinViewModel()
        val hoursViewModel: HoursViewModel = koinViewModel()
        val weekViewModel: WeekViewModel = koinViewModel()
        val yearViewModel: YearViewModel = koinViewModel()
        val toolsViewModel: ToolsViewModel = koinViewModel()
        val eventsViewModel: EventsViewModel = koinViewModel()
        val eventEditViewModel: EventEditViewModel = koinViewModel()
        val eventViewViewModel: EventViewViewModel = koinViewModel()
        val pastEventsViewModel: PastEventsViewModel = koinViewModel()
        val alarmClockViewModel: AlarmClockViewModel = koinViewModel()
        val alarmEditViewModel: AlarmEditViewModel = koinViewModel()
        val notesViewModel: NotesViewModel = koinViewModel()
        val noteEditViewModel: NoteEditViewModel = koinViewModel()
        val memoryListViewModel: MemoryListViewModel = koinViewModel()
        val memoryEditViewModel: MemoryEditViewModel = koinViewModel()
        val searchViewModel: SearchViewModel = koinViewModel()
        val eventImportViewModel: EventImportViewModel = koinViewModel()
        val calendarSourcesViewModel: CalendarSourcesViewModel = koinViewModel()
        val importedEventsViewModel: ImportedEventsViewModel = koinViewModel()
        val quotesViewModel: QuotesViewModel = koinViewModel()
        val greetingsViewModel: GreetingsViewModel = koinViewModel()
        val knowledgeViewModel: KnowledgeViewModel = koinViewModel()
        val vanKhanViewModel: VanKhanViewModel = koinViewModel()
        val prayerEditViewModel: PrayerEditViewModel = koinViewModel()
        val vanTeViewModel: VanTeViewModel = koinViewModel()
        val loiPhatDayViewModel: LoiPhatDayViewModel = koinViewModel()
        val personalProfileViewModel: PersonalProfileViewModel = koinViewModel()

        StartGate(
            settingsRepository = settingsRepository,
            themeRepository = themeRepository,
        ) { _, _ ->
            LichVanNienNavHost(
                todayViewModel = todayViewModel,
                monthViewModel = monthViewModel,
                dayDetailViewModel = dayDetailViewModel,
                convertViewModel = convertViewModel,
                settingsViewModel = settingsViewModel,
                holidaysViewModel = holidaysViewModel,
                hoursViewModel = hoursViewModel,
                weekViewModel = weekViewModel,
                yearViewModel = yearViewModel,
                toolsViewModel = toolsViewModel,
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
                searchViewModel = searchViewModel,
                eventImportViewModel = eventImportViewModel,
                calendarSourcesViewModel = calendarSourcesViewModel,
                importedEventsViewModel = importedEventsViewModel,
                quotesViewModel = quotesViewModel,
                greetingsViewModel = greetingsViewModel,
                knowledgeViewModel = knowledgeViewModel,
                vanKhanViewModel = vanKhanViewModel,
                prayerEditViewModel = prayerEditViewModel,
                vanTeViewModel = vanTeViewModel,
                loiPhatDayViewModel = loiPhatDayViewModel,
                personalProfileViewModel = personalProfileViewModel,
                dateJumpState = dateJumpState,
                initialLaunchConvert = initialLaunchConvert,
                initialLaunchNewEvent = initialLaunchNewEvent,
            )
        }
    }
}
