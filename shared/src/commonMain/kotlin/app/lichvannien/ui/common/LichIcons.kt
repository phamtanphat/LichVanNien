package app.lichvannien.ui.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp 24dp vector icon set for Lịch Vạn Niên (zero emojis as UI icons).
 */
object LichIcons {

    private fun icon(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    private val stroke = SolidColor(Color.Black)

    val Menu: ImageVector by lazy {
        icon("Menu") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
            }
        }
    }

    val Share: ImageVector by lazy {
        icon("Share") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 15f); lineTo(12f, 4f)
                moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
                moveTo(5f, 14f); lineTo(5f, 19f); lineTo(19f, 19f); lineTo(19f, 14f)
            }
        }
    }

    val CalendarToday: ImageVector by lazy {
        icon("CalendarToday") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 5f); lineTo(19f, 5f); lineTo(19f, 20f); lineTo(5f, 20f); close()
                moveTo(8f, 3f); lineTo(8f, 6f)
                moveTo(16f, 3f); lineTo(16f, 6f)
                moveTo(5f, 10f); lineTo(19f, 10f)
            }
            path(fill = stroke, pathFillType = PathFillType.NonZero) {
                moveTo(10.5f, 13.5f); lineTo(13.5f, 13.5f); lineTo(13.5f, 16.5f); lineTo(10.5f, 16.5f); close()
            }
        }
    }

    val CalendarMonth: ImageVector by lazy {
        icon("CalendarMonth") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 20f); lineTo(4f, 20f); close()
                moveTo(4f, 10f); lineTo(20f, 10f)
                moveTo(9f, 10f); lineTo(9f, 20f)
                moveTo(15f, 10f); lineTo(15f, 20f)
                moveTo(4f, 15f); lineTo(20f, 15f)
            }
        }
    }

    val Events: ImageVector by lazy {
        icon("Events") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 20f); lineTo(12f, 16f); lineTo(6f, 20f); close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        icon("Settings") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 8.5f)
                arcTo(3.5f, 3.5f, 0f, true, true, 11.99f, 8.5f)
                moveTo(12f, 3f); lineTo(12f, 5f)
                moveTo(12f, 19f); lineTo(12f, 21f)
                moveTo(3f, 12f); lineTo(5f, 12f)
                moveTo(19f, 12f); lineTo(21f, 12f)
                moveTo(5.6f, 5.6f); lineTo(7.1f, 7.1f)
                moveTo(16.9f, 16.9f); lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f); lineTo(16.9f, 7.1f)
                moveTo(7.1f, 16.9f); lineTo(5.6f, 18.4f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        icon("ChevronLeft") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 6f); lineTo(9f, 12f); lineTo(15f, 18f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        icon("Clock") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
                moveTo(12f, 7f); lineTo(12f, 12f); lineTo(15.5f, 14f)
            }
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        icon("Palette") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, false, 21f, 12f)
                curveTo(21f, 9.5f, 18.5f, 9.5f, 17.5f, 10.5f)
                curveTo(16.5f, 11.5f, 16.5f, 14f, 14.5f, 14f)
                lineTo(12f, 14f)
            }
        }
    }

    val SwapHoriz: ImageVector by lazy {
        icon("SwapHoriz") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7f, 8f); lineTo(19f, 8f)
                moveTo(15f, 4f); lineTo(19f, 8f); lineTo(15f, 12f)
                moveTo(17f, 16f); lineTo(5f, 16f)
                moveTo(9f, 12f); lineTo(5f, 16f); lineTo(9f, 20f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        icon("Plus") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        icon("ArrowBack") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 12f); lineTo(5f, 12f)
                moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
            }
        }
    }

    val Bookmark: ImageVector by lazy {
        icon("Bookmark") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 20f); lineTo(12f, 15.5f); lineTo(6f, 20f); close()
            }
        }
    }

    val BookmarkFilled: ImageVector by lazy {
        icon("BookmarkFilled") {
            path(fill = stroke, pathFillType = PathFillType.NonZero) {
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 20f); lineTo(12f, 15.5f); lineTo(6f, 20f); close()
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 4f)
                arcTo(7f, 7f, 0f, true, true, 10.99f, 4f)
                moveTo(16.2f, 16.2f); lineTo(20f, 20f)
            }
        }
    }

    val Grid: ImageVector by lazy {
        icon("Grid") {
            path(stroke = stroke, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
                moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
                moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
                moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
            }
        }
    }

    val Compass: ImageVector by lazy {
        icon("Compass") {
            path(stroke = stroke, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, true, 11.99f, 3f)
                moveTo(15.5f, 8.5f); lineTo(13.5f, 13.5f); lineTo(8.5f, 15.5f); lineTo(10.5f, 10.5f); close()
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        icon("Sparkles") {
            path(stroke = stroke, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); lineTo(13.8f, 9.2f); lineTo(20f, 11f); lineTo(13.8f, 12.8f)
                lineTo(12f, 19f); lineTo(10.2f, 12.8f); lineTo(4f, 11f); lineTo(10.2f, 9.2f); close()
            }
        }
    }

    val Book: ImageVector by lazy {
        icon("Book") {
            path(stroke = stroke, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 5.5f); lineTo(11.5f, 5.5f); lineTo(12f, 7f); lineTo(12f, 19.5f); lineTo(4f, 18.5f); close()
                moveTo(20f, 5.5f); lineTo(12.5f, 5.5f); lineTo(12f, 7f); lineTo(12f, 19.5f); lineTo(20f, 18.5f); close()
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            path(stroke = stroke, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7.5f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        icon("Bell") {
            path(stroke = stroke, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 16.5f); lineTo(18f, 16.5f)
                moveTo(7.5f, 16.5f); lineTo(7.5f, 10.5f)
                arcTo(4.5f, 4.5f, 0f, false, true, 16.5f, 10.5f)
                lineTo(16.5f, 16.5f)
                moveTo(10f, 19.5f); lineTo(14f, 19.5f)
            }
        }
    }

    val Mic: ImageVector by lazy {
        icon("Mic") {
            path(stroke = stroke, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                arcTo(3f, 3f, 0f, false, true, 15f, 6f)
                lineTo(15f, 11f)
                arcTo(3f, 3f, 0f, false, true, 9f, 11f)
                lineTo(9f, 6f)
                arcTo(3f, 3f, 0f, false, true, 12f, 3f)
                moveTo(6f, 11f)
                arcTo(6f, 6f, 0f, false, false, 18f, 11f)
                moveTo(12f, 17f); lineTo(12f, 21f)
                moveTo(9f, 21f); lineTo(15f, 21f)
            }
        }
    }

    val Play: ImageVector by lazy {
        icon("Play") {
            path(fill = stroke, pathFillType = PathFillType.NonZero) {
                moveTo(7f, 5f); lineTo(19f, 12f); lineTo(7f, 19f); close()
            }
        }
    }

    val Stop: ImageVector by lazy {
        icon("Stop") {
            path(fill = stroke, pathFillType = PathFillType.NonZero) {
                moveTo(6f, 6f); lineTo(18f, 6f); lineTo(18f, 18f); lineTo(6f, 18f); close()
            }
        }
    }
}
