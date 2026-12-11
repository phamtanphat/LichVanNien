package app.lichvannien.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import app.lichvannien.core.theme.ResolvedColorPalette
import app.lichvannien.core.theme.ResolvedShapes
import app.lichvannien.core.theme.ResolvedTexture
import app.lichvannien.core.theme.ResolvedTheme
import app.lichvannien.core.theme.ResolvedTypography
import app.lichvannien.core.theme.LocalizedText

@Immutable
data class LichColorTokens(
    val paper: Color,
    val paperShade: Color,
    val ink: Color,
    val inkFaint: Color,
    val vermilion: Color,
    val seal: Color,
    val jade: Color,
    val gold: Color,
    val divider: Color,
    val surface: Color,
    val onSurface: Color,
) {
    fun byTokenName(name: String?): Color? = when (name) {
        "paper" -> paper
        "paperShade" -> paperShade
        "ink" -> ink
        "inkFaint" -> inkFaint
        "vermilion" -> vermilion
        "seal" -> seal
        "jade" -> jade
        "gold" -> gold
        "divider" -> divider
        "surface" -> surface
        "onSurface" -> onSurface
        else -> null
    }

    companion object {
        fun fromPalette(p: ResolvedColorPalette): LichColorTokens = LichColorTokens(
            paper = Color(p.paper),
            paperShade = Color(p.paperShade),
            ink = Color(p.ink),
            inkFaint = Color(p.inkFaint),
            vermilion = Color(p.vermilion),
            seal = Color(p.seal),
            jade = Color(p.jade),
            gold = Color(p.gold),
            divider = Color(p.divider),
            surface = Color(p.surface),
            onSurface = Color(p.onSurface),
        )
    }
}

@Immutable
data class LichThemeState(
    val theme: ResolvedTheme,
    val colors: LichColorTokens,
)

val DefaultGiayDoResolvedTheme = ResolvedTheme(
    id = "giay-do",
    name = LocalizedText(vi = "Giấy dó", en = "Do Paper"),
    description = LocalizedText(vi = "Giấy dó ngà tĩnh tại"),
    isDark = false,
    palette = ResolvedColorPalette(
        paper = 0xFFF6F0E2,
        paperShade = 0xFFEAE2CF,
        ink = 0xFF33302A,
        inkFaint = 0xFF716B60,
        vermilion = 0xFFB5453A,
        seal = 0xFF8E3229,
        jade = 0xFF627156,
        gold = 0xFFB39247,
        divider = 0xFFD8CDB4,
        surface = 0xFFFBF7EC,
        onSurface = 0xFF33302A,
    ),
    typography = ResolvedTypography("inter", "inter", 1f, 1f),
    texture = ResolvedTexture(0.05f, 0.03f, 0.4f, true, "tram-cham", 0.05f, 1f),
    shapes = ResolvedShapes(20f, 1f, 1f),
    phoneBlocks = emptyList(),
    tabletBlocks = null,
)

val LocalLichTheme = staticCompositionLocalOf {
    LichThemeState(
        theme = DefaultGiayDoResolvedTheme,
        colors = LichColorTokens.fromPalette(DefaultGiayDoResolvedTheme.palette),
    )
}

@Composable
fun LichVanNienTheme(
    resolvedTheme: ResolvedTheme = DefaultGiayDoResolvedTheme,
    content: @Composable () -> Unit,
) {
    val tokens = LichColorTokens.fromPalette(resolvedTheme.palette)
    // Approved v3 Calm Modern Heritage uses Inter as the primary UI font; heritage presets remain selectable.
    val inter = interFontFamily()
    val typography = rememberLichTypography(displayFamily = inter, bodyFamily = inter)

    val colorScheme = if (resolvedTheme.isDark) {
        darkColorScheme(
            primary = tokens.vermilion,
            onPrimary = tokens.paper,
            secondary = tokens.jade,
            tertiary = tokens.gold,
            background = tokens.paper,
            onBackground = tokens.ink,
            surface = tokens.surface,
            onSurface = tokens.onSurface,
            surfaceVariant = tokens.paperShade,
            onSurfaceVariant = tokens.inkFaint,
            outline = tokens.divider,
        )
    } else {
        lightColorScheme(
            primary = tokens.vermilion,
            onPrimary = tokens.surface,
            secondary = tokens.jade,
            tertiary = tokens.gold,
            background = tokens.paper,
            onBackground = tokens.ink,
            surface = tokens.surface,
            onSurface = tokens.onSurface,
            surfaceVariant = tokens.paperShade,
            onSurfaceVariant = tokens.inkFaint,
            outline = tokens.divider,
        )
    }

    CompositionLocalProvider(
        LocalLichTheme provides LichThemeState(resolvedTheme, tokens),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
