package app.lichvannien.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.lichvannien.core.lunar.DayAlmanac
import app.lichvannien.core.lunar.DayQuality
import app.lichvannien.core.theme.GridBlock
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.theme.LocalLichTheme
import app.lichvannien.ui.theme.resolveFontFamily

private data class SlotStyleContext(
    val textAlign: TextAlign,
    val horizontalAlign: Alignment.Horizontal,
    val fontFamily: FontFamily?,
    val explicitColor: Color?,
    val scale: Float,
    val fontWeight: FontWeight?,
)

@Composable
private fun rememberSlotStyle(block: GridBlock): SlotStyleContext {
    val colors = LocalLichTheme.current.colors
    val textAlign = when (block.align) {
        "start", "left" -> TextAlign.Start
        "end", "right" -> TextAlign.End
        else -> TextAlign.Center
    }
    val horizontalAlign = when (block.align) {
        "start", "left" -> Alignment.Start
        "end", "right" -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    val fontWeight = when (block.weight) {
        "bold" -> FontWeight.Bold
        "semibold" -> FontWeight.SemiBold
        "medium" -> FontWeight.Medium
        else -> null
    }
    return SlotStyleContext(
        textAlign = textAlign,
        horizontalAlign = horizontalAlign,
        fontFamily = block.fontSlug?.let { resolveFontFamily(it) },
        explicitColor = colors.byTokenName(block.colorToken),
        scale = block.scale.coerceIn(0.7f, 1.4f),
        fontWeight = fontWeight,
    )
}

/**
 * Renders all 15 component types declared in `slots.v2.json`.
 * Strictly zero hardcoded colors — all colors derive from [LocalLichTheme].
 */
@Composable
fun DaySlotComponent(
    block: GridBlock,
    almanac: DayAlmanac,
    modifier: Modifier = Modifier,
) {
    val ctx = rememberSlotStyle(block)
    val colors = LocalLichTheme.current.colors
    val baseMod = modifier
        .fillMaxWidth()
        .alpha(block.opacity)
        .let { if (block.rotationDeg != 0) it.rotate(block.rotationDeg.toFloat()) else it }

    when (block.type) {
        "month-year" -> MonthYearSlot(almanac, ctx, baseMod)
        "weekday" -> WeekdaySlot(almanac, ctx, baseMod)
        "day-number" -> DayNumberSlot(almanac, ctx, baseMod)
        "lunar-day-number" -> LunarDayNumberSlot(almanac, ctx, baseMod)
        "lunar-date" -> LunarDateSlot(almanac, ctx, baseMod)
        "can-chi" -> CanChiSlot(almanac, ctx, baseMod)
        "holiday-banner" -> HolidayBannerSlot(almanac, ctx, baseMod)
        "solar-term" -> SolarTermSlot(almanac, ctx, baseMod)
        "good-hours" -> GoodHoursSlot(almanac, baseMod)
        "quote" -> QuoteSlot(almanac, ctx, baseMod)
        "event-list" -> EventListSlot(baseMod)
        "task-list" -> Spacer(modifier = Modifier.height(2.dp))
        "divider" -> HorizontalDivider(
            modifier = baseMod.padding(vertical = 6.dp, horizontal = 12.dp),
            thickness = block.thicknessDp.dp,
            color = ctx.explicitColor ?: colors.divider,
        )
        "image", "spacer" -> Spacer(modifier = baseMod.height(8.dp))
    }
}

@Composable
private fun MonthYearSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    Text(
        text = "THÁNG ${almanac.solar.month}, ${almanac.solar.year}",
        style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = ctx.fontFamily ?: MaterialTheme.typography.labelMedium.fontFamily,
            fontWeight = ctx.fontWeight ?: FontWeight.SemiBold,
            fontSize = (13f * ctx.scale).coerceAtLeast(10f).sp,
        ),
        color = ctx.explicitColor ?: colors.inkFaint,
        textAlign = ctx.textAlign,
        modifier = modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun WeekdaySlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val color = ctx.explicitColor ?: if (almanac.solar.isSunday) colors.vermilion else colors.ink
    Text(
        text = almanac.solar.weekdayVi().uppercase(),
        style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = ctx.fontFamily ?: MaterialTheme.typography.titleMedium.fontFamily,
            fontWeight = ctx.fontWeight ?: FontWeight.SemiBold,
            fontSize = (15f * ctx.scale).coerceAtLeast(10f).sp,
            letterSpacing = 1.2.sp,
        ),
        color = color,
        textAlign = ctx.textAlign,
        modifier = modifier.padding(vertical = 2.dp),
    )
}

@Composable
private fun DayNumberSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val themeState = LocalLichTheme.current
    val colors = themeState.colors
    val isRedDay = almanac.solar.isSunday || almanac.holidays.any { it.isHoliday }
    val color = ctx.explicitColor ?: if (isRedDay) colors.vermilion else colors.ink
    val sizeSp = (96f * ctx.scale * themeState.theme.typography.dayNumberScale).coerceIn(52f, 136f)
    Text(
        text = almanac.solar.day.toString().padStart(2, '0'),
        style = MaterialTheme.typography.displayLarge.copy(
            fontFamily = ctx.fontFamily ?: MaterialTheme.typography.displayLarge.fontFamily,
            fontWeight = ctx.fontWeight ?: FontWeight.Bold,
            fontSize = sizeSp.sp,
            lineHeight = (sizeSp * 1.04f).sp,
        ),
        color = color,
        textAlign = ctx.textAlign,
        modifier = modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun LunarDayNumberSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.divider),
        modifier = modifier.padding(4.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = almanac.lunar.day.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = (36f * ctx.scale).coerceAtLeast(24f).sp,
                    lineHeight = (40f * ctx.scale).coerceAtLeast(28f).sp,
                ),
                color = ctx.explicitColor ?: colors.ink,
            )
            Text(
                text = "THÁNG ${almanac.lunar.month}${if (almanac.lunar.isLeap) " NHUẬN" else ""}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun LunarDateSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = ctx.horizontalAlign,
    ) {
        Text(
            text = "${almanac.lunar.formatShortVi()} · ${almanac.fourPillars.year.label}",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = ctx.fontFamily ?: MaterialTheme.typography.titleMedium.fontFamily,
                fontSize = (16f * ctx.scale).coerceAtLeast(11f).sp,
            ),
            color = ctx.explicitColor ?: colors.ink,
            textAlign = ctx.textAlign,
        )
        Text(
            text = almanac.lunar.formatMonthLabelVi(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkFaint,
            textAlign = ctx.textAlign,
        )
    }
}

@Composable
private fun CanChiSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val isHoangDao = almanac.trucAndTaboo.dayQuality == DayQuality.HOANG_DAO
    val qualityLabel = if (isHoangDao) "Hoàng Đạo" else "Hắc Đạo"
    val qualityColor = if (isHoangDao) colors.jade else colors.inkFaint
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = ctx.horizontalAlign,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "Ngày ${almanac.fourPillars.day.label} · Tháng ${almanac.fourPillars.month.label} · Trực ${almanac.trucAndTaboo.trucName}",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = ctx.fontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                fontSize = (13.5f * ctx.scale).coerceAtLeast(10f).sp,
                fontWeight = FontWeight.Medium,
            ),
            color = ctx.explicitColor ?: colors.jade,
            textAlign = ctx.textAlign,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallTagPill(
                text = "$qualityLabel (${almanac.trucAndTaboo.dayDeityName})",
                textColor = qualityColor,
                bgColor = qualityColor.copy(alpha = 0.12f),
            )
            almanac.trucAndTaboo.taboos.take(2).forEach { taboo ->
                SmallTagPill(
                    text = taboo,
                    textColor = colors.vermilion,
                    bgColor = colors.vermilion.copy(alpha = 0.10f),
                )
            }
        }
    }
}

@Composable
private fun HolidayBannerSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val primaryHoliday = almanac.holidays.firstOrNull()
    if (primaryHoliday == null) {
        Spacer(modifier = Modifier.height(2.dp))
        return
    }
    Box(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.vermilion.copy(alpha = 0.11f),
            border = BorderStroke(1.dp, colors.vermilion.copy(alpha = 0.3f)),
        ) {
            Text(
                text = primaryHoliday.name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ctx.explicitColor ?: colors.vermilion,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SolarTermSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val suffix = if (almanac.solarTerm.isTransitionDay) " · Khởi tiết" else ""
    Text(
        text = "Tiết ${almanac.solarTerm.nameVi}$suffix",
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = (12.5f * ctx.scale).coerceAtLeast(10f).sp,
        ),
        color = ctx.explicitColor ?: colors.inkFaint,
        textAlign = ctx.textAlign,
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoodHoursSlot(almanac: DayAlmanac, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.divider.copy(alpha = 0.7f)),
        modifier = modifier.padding(vertical = 6.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = LichIcons.Clock,
                    contentDescription = null,
                    tint = colors.jade,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Giờ Hoàng Đạo",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                almanac.goodHours.forEach { slot ->
                    SmallTagPill(
                        text = "${slot.chiName} ${slot.rangeLabel}",
                        textColor = colors.ink,
                        bgColor = colors.paperShade.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val quote = almanac.quote ?: return
    Column(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = ctx.horizontalAlign,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "“${quote.text}”",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = ctx.fontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = (13.5f * ctx.scale).coerceAtLeast(10f).sp,
                lineHeight = 20.sp,
            ),
            color = ctx.explicitColor ?: colors.ink,
            textAlign = ctx.textAlign,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (!quote.author.isNullOrBlank()) {
            Text(
                text = "— ${quote.author}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
                textAlign = ctx.textAlign,
            )
        }
    }
}

@Composable
private fun EventListSlot(modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, colors.divider.copy(alpha = 0.5f)),
        modifier = modifier.padding(vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Sự kiện hôm nay",
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink,
            )
            Text(
                text = "Không có sự kiện",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun SmallTagPill(
    text: String,
    textColor: Color,
    bgColor: Color,
) {
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = textColor,
            maxLines = 1,
        )
    }
}
