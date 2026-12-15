package app.lichvannien.ui.settings

import app.lichvannien.data.settings.AppSettings
import app.lichvannien.data.settings.DarkModePref
import app.lichvannien.data.staticdata.LicenseEntry

data class BuiltinThemeSummary(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val descriptionVi: String,
    val isDark: Boolean,
    val paperColor: Long,
    val surfaceColor: Long,
    val vermilionColor: Long,
    val inkColor: Long,
)

data class SettingsUiState(
    val activeThemeId: String = AppSettings.DEFAULT_THEME_ID,
    val darkModePref: DarkModePref = DarkModePref.SYSTEM,
    val locale: String = AppSettings.DEFAULT_LOCALE,
    val navIdleDim: Boolean = false,
    val signatureThemes: List<BuiltinThemeSummary> = emptyList(),
    val allThemes: List<BuiltinThemeSummary> = emptyList(),
    val searchQuery: String = "",
    val isGalleryExpanded: Boolean = false,
    val licenses: List<LicenseEntry> = emptyList(),
    val isLicensesOpen: Boolean = false,
    val licenseSearchQuery: String = "",
) {
    val filteredThemes: List<BuiltinThemeSummary>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return allThemes
            return allThemes.filter { theme ->
                theme.nameVi.contains(q, ignoreCase = true) ||
                    theme.nameEn.contains(q, ignoreCase = true) ||
                    theme.id.contains(q, ignoreCase = true) ||
                    theme.descriptionVi.contains(q, ignoreCase = true)
            }
        }

    val filteredLicenses: List<LicenseEntry>
        get() {
            val q = licenseSearchQuery.trim()
            if (q.isEmpty()) return licenses
            return licenses.filter { lic ->
                lic.name.contains(q, ignoreCase = true) ||
                    lic.id.contains(q, ignoreCase = true) ||
                    lic.license.contains(q, ignoreCase = true)
            }
        }
}
