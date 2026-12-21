package app.lichvannien.di

import app.lichvannien.core.fengshui.ChonNgayDataSource
import app.lichvannien.core.fengshui.NgayHopTuoiUseCase
import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.data.calendar.CalendarSourceRepository
import app.lichvannien.data.culture.GreetingsDataSource
import app.lichvannien.data.culture.GreetingsRepository
import app.lichvannien.data.culture.KnowledgeDataSource
import app.lichvannien.data.culture.KnowledgeRepository
import app.lichvannien.data.culture.PhapCuDataSource
import app.lichvannien.data.culture.PhapCuRepository
import app.lichvannien.data.culture.PrayerDataSource
import app.lichvannien.data.culture.PrayerRepository
import app.lichvannien.data.culture.VanTeDataSource
import app.lichvannien.data.culture.VanTeRepository
import app.lichvannien.data.db.DayUserItemsRepository
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.db.createLichVanNienDb
import app.lichvannien.data.events.AcquaintanceDataSource
import app.lichvannien.data.events.AcquaintanceRepository
import app.lichvannien.data.events.ChecklistDataSource
import app.lichvannien.data.events.ChecklistRepository
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventCategoryRepository
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.EventRepository
import app.lichvannien.data.events.ItemPeopleRepository
import app.lichvannien.data.events.PlanTemplateDataSource
import app.lichvannien.data.events.PlanTemplateRepository
import app.lichvannien.data.events.TodoDataSource
import app.lichvannien.data.events.TodoRepository
import app.lichvannien.data.notes.DayNoteDataSource
import app.lichvannien.data.notes.DayNoteRepository
import app.lichvannien.data.notes.MemoryDataSource
import app.lichvannien.data.notes.MemoryRepository
import app.lichvannien.data.profile.ProfileDataSource
import app.lichvannien.data.profile.ProfileRepository
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.settings.createSettingsDataStore
import app.lichvannien.data.staticdata.ComposeResourceByteReader
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.domain.ai.AiClient
import app.lichvannien.domain.ai.OfflineHeuristicStoryAnalyzer
import app.lichvannien.domain.alarm.AlarmDataSource
import app.lichvannien.domain.alarm.AlarmRepository
import app.lichvannien.domain.alarm.PlatformAlarmScheduler
import app.lichvannien.domain.alarm.createPlatformAlarmScheduler
import app.lichvannien.domain.culture.QuoteFavoritesDataSource
import app.lichvannien.domain.culture.QuoteFavoritesRepository
import app.lichvannien.domain.events.RecurringEditContract
import app.lichvannien.domain.events.RecurringEditService
import app.lichvannien.domain.ics.CalendarImportService
import app.lichvannien.domain.ics.CalendarSyncService
import app.lichvannien.domain.reminder.NotificationSchedulerContract
import app.lichvannien.domain.reminder.createPlatformNotificationScheduler
import app.lichvannien.domain.search.GlobalSearch
import app.lichvannien.platform.IcsHttpFetcher
import app.lichvannien.platform.PlatformShareSheet
import app.lichvannien.platform.PlatformSpeaker
import app.lichvannien.platform.SystemCalendarBridge
import app.lichvannien.platform.createIcsHttpFetcher
import app.lichvannien.platform.createPlatformShareSheet
import app.lichvannien.platform.createPlatformSpeaker
import app.lichvannien.platform.createSystemCalendarBridge
import app.lichvannien.ui.alarm.AlarmClockViewModel
import app.lichvannien.ui.alarm.AlarmEditViewModel
import app.lichvannien.ui.chonngay.ChonNgayViewModel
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
import app.lichvannien.ui.lamnha.LamNhaViewModel
import app.lichvannien.ui.loichuc.GreetingsViewModel
import app.lichvannien.ui.memory.MemoryEditViewModel
import app.lichvannien.ui.memory.MemoryListViewModel
import app.lichvannien.ui.month.MonthViewModel
import app.lichvannien.ui.nav.DateJumpState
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
import app.lichvannien.ui.xemtuoi.XemTuoiViewModel
import app.lichvannien.ui.year.YearViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatformTools

val appModule: Module = module {
    single<ResourceByteReader> { ComposeResourceByteReader() }
    single { StaticContentRepository(get()) }
    single { createSettingsDataStore() }
    single { SettingsRepository(get()) }
    single<ProfileDataSource> { ProfileRepository(get()) }
    single<QuoteFavoritesDataSource> { QuoteFavoritesRepository(get()) }
    single<GreetingsDataSource> { GreetingsRepository(reader = get(), dataStore = get()) }
    single<KnowledgeDataSource> { KnowledgeRepository(reader = get(), dataStore = get()) }
    single<PrayerDataSource> { PrayerRepository(reader = get(), db = get(), dataStore = get()) }
    single<VanTeDataSource> { VanTeRepository(reader = get()) }
    single<PhapCuDataSource> { PhapCuRepository(reader = get(), dataStore = get()) }
    single { createLichVanNienDb() }
    single<DayUserItemsSource> { DayUserItemsRepository(get()) }
    single<EventDataSource> { EventRepository(get()) }
    single<TodoDataSource> { TodoRepository(get()) }
    single<DayNoteDataSource> { DayNoteRepository(get()) }
    single<MemoryDataSource> { MemoryRepository(get()) }
    single<CalendarSourceDataSource> { CalendarSourceRepository(get()) }
    single<IcsHttpFetcher> { createIcsHttpFetcher() }
    single<SystemCalendarBridge> { createSystemCalendarBridge() }
    single { CalendarImportService(eventRepository = get(), calendarSourceRepository = get()) }
    single { CalendarSyncService(sourceRepository = get(), httpFetcher = get()) }
    single<AiClient> { OfflineHeuristicStoryAnalyzer() }
    single<EventCategoryDataSource> { EventCategoryRepository(get()) }
    single<ChecklistDataSource> { ChecklistRepository(get()) }
    single<PlanTemplateDataSource> { PlanTemplateRepository(get()) }
    single { AcquaintanceRepository(get()) }
    single<AcquaintanceDataSource> { get<AcquaintanceRepository>() }
    single { ItemPeopleRepository(get()) }
    single<RecurringEditContract> {
        RecurringEditService(
            db = get(),
            checklistRepository = get(),
            itemPeopleRepository = get(),
        )
    }
    single<NotificationSchedulerContract> { createPlatformNotificationScheduler() }
    single<PlatformShareSheet> { createPlatformShareSheet() }
    single<PlatformSpeaker> { createPlatformSpeaker() }
    single<AlarmDataSource> { AlarmRepository(get()) }
    single<PlatformAlarmScheduler> { createPlatformAlarmScheduler() }
    single { LunarAlmanac(get()) }
    single<ChonNgayDataSource> { NgayHopTuoiUseCase(reader = get(), staticContent = get()) }
    single {
        val staticContent: StaticContentRepository = get()
        GlobalSearch(
            eventRepository = get(),
            todoRepository = get(),
            dayNoteRepository = get(),
            memoryRepository = get(),
            holidayProvider = { staticContent.getHolidays() },
        )
    }
    single { ThemeRepository(get()) }
    single { DateJumpState() }
    viewModel { TodayViewModel(almanac = get(), settingsRepository = get()) }
    viewModel {
        MonthViewModel(
            almanac = get(),
            staticContent = get(),
            userItemsSource = get(),
        )
    }
    viewModel {
        DayDetailViewModel(
            almanac = get(),
            userItemsSource = get(),
            settingsRepository = get(),
        )
    }
    viewModel { ConvertViewModel() }
    viewModel {
        SettingsViewModel(
            settingsRepository = get(),
            themeRepository = get(),
            staticContent = get(),
        )
    }
    viewModel {
        HolidaysViewModel(
            staticContent = get(),
            settingsRepository = get(),
        )
    }
    viewModel { HoursViewModel() }
    viewModel {
        WeekViewModel(
            staticContent = get(),
            userItemsSource = get(),
        )
    }
    viewModel { YearViewModel() }
    viewModel { ToolsViewModel(settingsRepository = get()) }
    viewModel {
        EventsViewModel(
            eventRepository = get(),
            todoRepository = get(),
            categoryRepository = get(),
            notificationScheduler = get(),
        )
    }
    viewModel {
        EventEditViewModel(
            eventRepository = get(),
            recurringEditService = get(),
            checklistRepository = get(),
            categoryRepository = get(),
            templateRepository = get(),
        )
    }
    viewModel {
        EventViewViewModel(
            eventRepository = get(),
            checklistRepository = get(),
            categoryRepository = get(),
            recurringEditService = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        PastEventsViewModel(
            eventRepository = get(),
            categoryRepository = get(),
        )
    }
    viewModel {
        AlarmClockViewModel(
            alarmRepository = get(),
            alarmScheduler = get(),
        )
    }
    viewModel {
        AlarmEditViewModel(
            alarmRepository = get(),
            alarmScheduler = get(),
        )
    }
    viewModel { NotesViewModel(noteRepository = get()) }
    viewModel {
        NoteEditViewModel(
            noteRepository = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        MemoryListViewModel(
            memoryRepository = get(),
            aiClient = get(),
        )
    }
    viewModel {
        MemoryEditViewModel(
            memoryRepository = get(),
            aiClient = get(),
        )
    }
    viewModel {
        SearchViewModel(
            globalSearch = get(),
        )
    }
    viewModel {
        EventImportViewModel(
            importService = get(),
        )
    }
    viewModel {
        CalendarSourcesViewModel(
            sourceRepository = get(),
            syncService = get(),
            systemCalendarBridge = get(),
        )
    }
    viewModel {
        ImportedEventsViewModel(
            sourceRepository = get(),
            eventRepository = get(),
        )
    }
    viewModel {
        val staticContent: StaticContentRepository = get()
        QuotesViewModel(
            quoteProvider = { staticContent.getQuotes() },
            favoritesRepository = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        GreetingsViewModel(
            repository = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        KnowledgeViewModel(
            repository = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        VanKhanViewModel(
            repository = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        PrayerEditViewModel(
            repository = get(),
        )
    }
    viewModel {
        VanTeViewModel(
            repository = get(),
            speaker = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        LoiPhatDayViewModel(
            repository = get(),
            speaker = get(),
            shareSheet = get(),
        )
    }
    viewModel {
        PersonalProfileViewModel(
            repository = get(),
        )
    }
    viewModel {
        XemTuoiViewModel(
            profileRepository = get(),
            acquaintanceRepository = get(),
        )
    }
    viewModel {
        ChonNgayViewModel(
            useCase = get(),
            profileRepository = get(),
        )
    }
    viewModel {
        LamNhaViewModel(
            profileRepository = get(),
        )
    }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (KoinPlatformTools.defaultContext().getOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(appModule)
    }
}
