package app.lichvannien.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.lichvannien.shared.generated.resources.Res
import app.lichvannien.shared.generated.resources.be_vietnam_pro_bold
import app.lichvannien.shared.generated.resources.be_vietnam_pro_medium
import app.lichvannien.shared.generated.resources.be_vietnam_pro_regular
import app.lichvannien.shared.generated.resources.be_vietnam_pro_semibold
import app.lichvannien.shared.generated.resources.inter_bold
import app.lichvannien.shared.generated.resources.inter_medium
import app.lichvannien.shared.generated.resources.inter_regular
import app.lichvannien.shared.generated.resources.inter_semibold
import app.lichvannien.shared.generated.resources.playfair_display_italic
import app.lichvannien.shared.generated.resources.playfair_display_regular
import org.jetbrains.compose.resources.Font

@Composable
fun interFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, FontWeight.Normal),
    Font(Res.font.inter_medium, FontWeight.Medium),
    Font(Res.font.inter_semibold, FontWeight.SemiBold),
    Font(Res.font.inter_bold, FontWeight.Bold),
)

@Composable
fun beVietnamProFontFamily(): FontFamily = FontFamily(
    Font(Res.font.be_vietnam_pro_regular, FontWeight.Normal),
    Font(Res.font.be_vietnam_pro_medium, FontWeight.Medium),
    Font(Res.font.be_vietnam_pro_semibold, FontWeight.SemiBold),
    Font(Res.font.be_vietnam_pro_bold, FontWeight.Bold),
)

@Composable
fun playfairDisplayFontFamily(): FontFamily = FontFamily(
    Font(Res.font.playfair_display_regular, FontWeight.Normal),
    Font(Res.font.playfair_display_regular, FontWeight.SemiBold),
    Font(Res.font.playfair_display_regular, FontWeight.Bold),
    Font(Res.font.playfair_display_italic, FontWeight.Normal, FontStyle.Italic),
)

/**
 * Resolves a `slots.v2.json` font slug into a bundled Compose [FontFamily].
 * Approved v3 default is crisp Vietnamese-optimized `Inter`.
 */
@Composable
fun resolveFontFamily(slug: String?): FontFamily = when (slug) {
    "be-vietnam-pro" -> beVietnamProFontFamily()
    "playfair-display" -> playfairDisplayFontFamily()
    else -> interFontFamily()
}

@Composable
fun rememberLichTypography(
    displayFamily: FontFamily = interFontFamily(),
    bodyFamily: FontFamily = interFontFamily(),
): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 84.sp,
        lineHeight = 88.sp,
        letterSpacing = (-2).sp,
        fontFeatureSettings = "tnum",
    ),
    displayMedium = TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        fontFeatureSettings = "tnum",
    ),
    headlineSmall = TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)
