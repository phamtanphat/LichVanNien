package app.lichvannien.ui.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.settings.DarkModePref
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class FakeSettingsPrefStore : DataStore<Preferences> {
    private val flow = MutableStateFlow<Preferences>(emptyPreferences())
    override val data: Flow<Preferences> = flow
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val next = transform(flow.value)
        flow.value = next
        return next
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private fun stubReader(): ResourceByteReader = ResourceByteReader { path ->
        when (path.trimStart('/')) {
            "licenses.json" -> """
                [
                  {"id":"org.jetbrains.kotlin:kotlin-stdlib","version":"2.2.21","name":"Kotlin Stdlib","license":"Apache-2.0"},
                  {"id":"app.cash.sqldelight:runtime","version":"2.3.2","name":"SQLDelight","license":"Apache-2.0"}
                ]
            """.trimIndent().encodeToByteArray()
            else -> "[]".encodeToByteArray()
        }
    }

    @Test
    fun preferencesAndLicensesLifecycle_updatesStateAndPersists() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = SettingsRepository(FakeSettingsPrefStore())
            val reader = stubReader()
            val vm = SettingsViewModel(
                settingsRepository = repo,
                themeRepository = ThemeRepository(reader),
                staticContent = StaticContentRepository(reader),
            )
            advanceUntilIdle()

            assertEquals(2, vm.uiState.value.licenses.size)

            vm.onSelectTheme("muc-dem")
            vm.onSelectDarkMode(DarkModePref.DARK)
            vm.onSelectLocale("en")
            vm.onToggleNavIdleDim(true)
            advanceUntilIdle()

            assertEquals("muc-dem", vm.uiState.value.activeThemeId)
            assertEquals(DarkModePref.DARK, vm.uiState.value.darkModePref)
            assertEquals("en", vm.uiState.value.locale)
            assertTrue(vm.uiState.value.navIdleDim)

            vm.onToggleGalleryExpanded()
            assertTrue(vm.uiState.value.isGalleryExpanded)
            vm.onSearchQueryChanged("giay")
            assertEquals("giay", vm.uiState.value.searchQuery)

            vm.onOpenLicenses()
            assertTrue(vm.uiState.value.isLicensesOpen)
            vm.onLicenseSearchChanged("SQLDelight")
            assertEquals(1, vm.uiState.value.filteredLicenses.size)
            vm.onDismissLicenses()
            assertFalse(vm.uiState.value.isLicensesOpen)
            assertEquals("", vm.uiState.value.licenseSearchQuery)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
