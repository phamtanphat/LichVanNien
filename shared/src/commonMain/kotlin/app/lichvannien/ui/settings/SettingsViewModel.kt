package app.lichvannien.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.theme.ResolvedTheme
import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.settings.DarkModePref
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val themeRepository: ThemeRepository,
    private val staticContent: StaticContentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update {
                    it.copy(
                        activeThemeId = settings.themeId,
                        darkModePref = settings.darkModePref,
                        locale = settings.locale,
                        navIdleDim = settings.navIdleDim,
                    )
                }
            }
        }
        viewModelScope.launch {
            val builtins = runCatching {
                themeRepository.resolveAllBuiltins(useDark = false).map { it.toSummary() }
            }.getOrDefault(emptyList())
            val signatures = SIGNATURE_IDS.mapNotNull { id -> builtins.firstOrNull { it.id == id } }
            val licenses = runCatching { staticContent.getLicenses() }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    signatureThemes = signatures,
                    allThemes = builtins,
                    licenses = licenses,
                )
            }
        }
    }

    fun onSelectTheme(themeId: String) {
        viewModelScope.launch {
            settingsRepository.setThemeId(themeId)
        }
    }

    fun onSelectDarkMode(pref: DarkModePref) {
        viewModelScope.launch {
            settingsRepository.setDarkModePref(pref)
        }
    }

    fun onSelectLocale(locale: String) {
        val safe = if (locale == "en") "en" else "vi"
        viewModelScope.launch {
            settingsRepository.setLocale(safe)
        }
    }

    fun onToggleNavIdleDim(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNavIdleDim(enabled)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onToggleGalleryExpanded() {
        _uiState.update { it.copy(isGalleryExpanded = !it.isGalleryExpanded) }
    }

    fun onOpenLicenses() {
        _uiState.update { it.copy(isLicensesOpen = true) }
    }

    fun onDismissLicenses() {
        _uiState.update { it.copy(isLicensesOpen = false, licenseSearchQuery = "") }
    }

    fun onLicenseSearchChanged(query: String) {
        _uiState.update { it.copy(licenseSearchQuery = query) }
    }

    private fun ResolvedTheme.toSummary(): BuiltinThemeSummary = BuiltinThemeSummary(
        id = id,
        nameVi = name.vi,
        nameEn = name.en?.takeIf { it.isNotBlank() } ?: name.vi,
        descriptionVi = description.vi,
        isDark = isDark,
        paperColor = palette.paper,
        surfaceColor = palette.surface,
        vermilionColor = palette.vermilion,
        inkColor = palette.ink,
    )

    companion object {
        val SIGNATURE_IDS = listOf("giay-do", "lich-bloc", "muc-dem")
    }
}
