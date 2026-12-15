package app.lichvannien.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import app.lichvannien.core.lunar.MoonPhaseInfo
import app.lichvannien.ui.theme.LocalLichTheme
import kotlin.math.abs

/**
 * Custom vector Moon Phase glyph rendered via Compose Canvas (zero Unicode moon emojis).
 */
@Composable
fun MoonPhaseGlyph(
    moonPhase: MoonPhaseInfo,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val litColor = colors.gold
    val shadowColor = colors.inkFaint.copy(alpha = 0.22f)
    val rimColor = colors.inkFaint.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Pha trăng: ${moonPhase.phase.labelVi}" },
    ) {
        val diameter = this.size.minDimension
        val radius = diameter / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val discBounds = Rect(
            offset = Offset(center.x - radius, center.y - radius),
            size = Size(diameter, diameter),
        )

        val clipCircle = Path().apply { addOval(discBounds) }

        // Base unlit moon disc
        drawCircle(color = shadowColor, radius = radius, center = center)

        // Illuminated portion clipped cleanly to the lunar disc
        val f = moonPhase.illuminationFraction.coerceIn(0f, 1f)
        if (f > 0.02f) {
            clipPath(clipCircle) {
                if (f >= 0.98f) {
                    drawCircle(color = litColor, radius = radius, center = center)
                } else {
                    // Draw lit half on the waxing (right) or waning (left) side
                    val halfLeft = if (moonPhase.isWaxing) center.x else center.x - radius
                    drawRect(
                        color = litColor,
                        topLeft = Offset(halfLeft, center.y - radius),
                        size = Size(radius, diameter),
                    )
                    // Terminator ellipse adjusts crescent (<0.5) vs gibbous (>0.5)
                    val terminatorHalfWidth = radius * abs(1f - 2f * f)
                    val terminatorColor = if (f < 0.5f) shadowColor else litColor
                    drawOval(
                        color = terminatorColor,
                        topLeft = Offset(center.x - terminatorHalfWidth, center.y - radius),
                        size = Size(terminatorHalfWidth * 2f, diameter),
                    )
                }
            }
        }

        drawCircle(
            color = rimColor,
            radius = radius - 0.75f,
            center = center,
            style = Stroke(width = 1.5f),
        )
    }
}
