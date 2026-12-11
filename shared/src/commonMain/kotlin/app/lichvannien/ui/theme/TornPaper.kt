package app.lichvannien.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Draws a subtle tear-off perforation accent at the top of a calendar sheet when [enabled] is true.
 */
fun Modifier.tornPaperTopEdge(
    dividerColor: Color,
    enabled: Boolean,
): Modifier {
    if (!enabled) return this
    return this.drawBehind {
        val toothWidth = 14f
        val toothHeight = 4f
        val path = Path().apply {
            moveTo(0f, toothHeight)
            var x = 0f
            var up = true
            while (x < size.width) {
                val nextX = (x + toothWidth / 2f).coerceAtMost(size.width)
                lineTo(nextX, if (up) 0f else toothHeight)
                x = nextX
                up = !up
            }
        }
        drawPath(
            path = path,
            color = dividerColor.copy(alpha = 0.55f),
            style = Stroke(width = 1.2f),
        )
        drawLine(
            color = dividerColor.copy(alpha = 0.25f),
            start = Offset(0f, toothHeight + 3f),
            end = Offset(size.width, toothHeight + 3f),
            strokeWidth = 0.8f,
        )
    }
}
