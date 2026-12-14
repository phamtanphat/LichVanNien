package app.lichvannien.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import app.lichvannien.perf.PerfTier

/**
 * Lightweight procedural paper grain & subtle Giấy Dó fiber specks.
 * Automatically disables drawing on [PerfTier.LOW] or when [grainAlpha] <= 0.
 */
fun Modifier.paperTexture(
    inkColor: Color,
    grainAlpha: Float,
    perfTier: PerfTier = PerfTier.STANDARD,
): Modifier {
    if (perfTier == PerfTier.LOW || grainAlpha <= 0.005f) return this
    return this.drawBehind {
        val alpha = (grainAlpha * 0.45f).coerceIn(0f, 0.12f)
        val dotColor = inkColor.copy(alpha = alpha)
        val step = 36f
        val cols = (size.width / step).toInt().coerceAtMost(40)
        val rows = (size.height / step).toInt().coerceAtMost(60)
        for (r in 0..rows) {
            for (c in 0..cols) {
                val hash = ((r * 73856093) xor (c * 19349663)) and 0xFF
                if (hash < 48) {
                    val dx = ((hash * 13) % 29).toFloat()
                    val dy = ((hash * 7) % 29).toFloat()
                    val radius = if (hash < 16) 1.4f else 0.9f
                    drawCircle(
                        color = dotColor,
                        radius = radius,
                        center = Offset(c * step + dx, r * step + dy),
                    )
                }
            }
        }
    }
}
