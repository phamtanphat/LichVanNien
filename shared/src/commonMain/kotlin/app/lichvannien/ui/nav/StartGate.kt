package app.lichvannien.ui.nav

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import app.lichvannien.core.theme.ResolvedTheme
import app.lichvannien.core.theme.ThemeRepository
import app.lichvannien.data.settings.AppSettings
import app.lichvannien.data.settings.DarkModePref
import app.lichvannien.data.settings.SettingsRepository
import app.lichvannien.ui.theme.DefaultGiayDoResolvedTheme
import app.lichvannien.ui.theme.LichVanNienTheme

/**
 * Cold-start gate that resolves persisted [AppSettings] and active [ResolvedTheme]
 * before hosting [LichVanNienNavHost].
 */
@Composable
fun StartGate(
    settingsRepository: SettingsRepository,
    themeRepository: ThemeRepository,
    content: @Composable (AppSettings, ResolvedTheme) -> Unit,
) {
    val settings by settingsRepository.settings.collectAsState(initial = AppSettings())
    val systemDark = isSystemInDarkTheme()
    val useDark = when (settings.darkModePref) {
        DarkModePref.SYSTEM -> systemDark
        DarkModePref.LIGHT -> false
        DarkModePref.DARK -> true
    }

    var resolvedTheme by remember { mutableStateOf(DefaultGiayDoResolvedTheme) }

    LaunchedEffect(settings.themeId, useDark) {
        resolvedTheme = runCatching {
            themeRepository.resolveTheme(settings.themeId, useDark)
        }.getOrDefault(DefaultGiayDoResolvedTheme)
    }

    LichVanNienTheme(resolvedTheme = resolvedTheme) {
        content(settings, resolvedTheme)
    }
}
