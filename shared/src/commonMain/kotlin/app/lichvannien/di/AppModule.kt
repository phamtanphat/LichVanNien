package app.lichvannien.di

import app.lichvannien.core.lunar.LunarAlmanac
import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.db.DayUserItemsRepository
import app.lichvannien.data.db.DayUserItemsSource
import app.lichvannien.data.db.createLichVanNienDb
import app.lichvannien.data.events.EventCategoryDataSource
import app.lichvannien.data.events.EventCategoryRepository
import app.lichvannien.data.events.EventDataSource
import app.lichvannien.data.events.EventRepository
import app.lichvannien.data.events.TodoDataSource
import app.lichvannien.data.events.TodoRepository
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.settings.createSettingsDataStore
import app.lichvannien.data.staticdata.ComposeResourceByteReader
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import app.lichvannien.domain.reminder.NotificationSchedulerContract
import app.lichvannien.domain.reminder.createPlatformNotificationScheduler
import app.lichvannien.ui.convert.ConvertViewModel
import app.lichvannien.ui.detail.DayDetailViewModel
import app.lichvannien.ui.events.EventsViewModel
import app.lichvannien.ui.holidays.HolidaysViewModel
import app.lichvannien.ui.hours.HoursViewModel
import app.lichvannien.ui.month.MonthViewModel
import app.lichvannien.ui.nav.DateJumpState
import app.lichvannien.ui.settings.SettingsViewModel
import app.lichvannien.ui.today.TodayViewModel
import app.lichvannien.ui.tools.ToolsViewModel
import app.lichvannien.ui.week.WeekViewModel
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
    single { createLichVanNienDb() }
    single<DayUserItemsSource> { DayUserItemsRepository(get()) }
    single<EventDataSource> { EventRepository(get()) }
    single<TodoDataSource> { TodoRepository(get()) }
    single<EventCategoryDataSource> { EventCategoryRepository(get()) }
    single<NotificationSchedulerContract> { createPlatformNotificationScheduler() }
    single { LunarAlmanac(get()) }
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
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (KoinPlatformTools.defaultContext().getOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(appModule)
    }
}
