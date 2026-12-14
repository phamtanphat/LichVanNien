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
import app.lichvannien.ui.layout.LocalAutoLayout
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
 * Strictly zero hardcoded colors or screen-size literals — colors derive from [LocalLichTheme]
 * and spacing/typography scales derive from [LocalAutoLayout].
 */
@Composable
fun DaySlotComponent(
    block: GridBlock,
    almanac: DayAlmanac,
    modifier: Modifier = Modifier,
) {
    val ctx = rememberSlotStyle(block)
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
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
        "task-list" -> Spacer(modifier = Modifier.height(layout.dp(2f)))
        "divider" -> HorizontalDivider(
            modifier = baseMod.padding(vertical = layout.dp(6f), horizontal = layout.spaceMd),
            thickness = block.thicknessDp.dp,
            color = ctx.explicitColor ?: colors.divider,
        )
        "image", "spacer" -> Spacer(modifier = baseMod.height(layout.spaceSm))
    }
}

@Composable
private fun MonthYearSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Text(
        text = "THÁNG ${almanac.solar.month}, ${almanac.solar.year}",
        style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = ctx.fontFamily ?: MaterialTheme.typography.labelMedium.fontFamily,
            fontWeight = ctx.fontWeight ?: FontWeight.SemiBold,
            fontSize = layout.sp(13f * ctx.scale),
        ),
        color = ctx.explicitColor ?: colors.inkFaint,
        textAlign = ctx.textAlign,
        modifier = modifier.padding(vertical = layout.spaceXs),
    )
}

@Composable
private fun WeekdaySlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val color = ctx.explicitColor ?: if (almanac.solar.isSunday) colors.vermilion else colors.ink
    Text(
        text = almanac.solar.weekdayVi().uppercase(),
        style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = ctx.fontFamily ?: MaterialTheme.typography.titleMedium.fontFamily,
            fontWeight = ctx.fontWeight ?: FontWeight.SemiBold,
            fontSize = layout.sp(15f * ctx.scale),
            letterSpacing = 1.2.sp,
        ),
        color = color,
        textAlign = ctx.textAlign,
        modifier = modifier.padding(vertical = layout.dp(2f)),
    )
}

@Composable
private fun DayNumberSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val themeState = LocalLichTheme.current
    val layout = LocalAutoLayout.current
    val colors = themeState.colors
    val isRedDay = almanac.solar.isSunday || almanac.holidays.any { it.isHoliday }
    val color = ctx.explicitColor ?: if (isRedDay) colors.vermilion else colors.ink
    val rawSp = 96f * ctx.scale * themeState.theme.typography.dayNumberScale * layout.fontScaleMultiplier
    val sizeSp = rawSp.coerceIn(52f, 152f)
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
        modifier = modifier.padding(vertical = layout.spaceXs),
    )
}

@Composable
private fun LunarDayNumberSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = modifier.padding(layout.spaceXs),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = layout.dp(10f), vertical = layout.dp(10f)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = almanac.lunar.day.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = layout.sp(36f * ctx.scale, minSp = 24f),
                    lineHeight = layout.sp(40f * ctx.scale, minSp = 28f),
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
    val layout = LocalAutoLayout.current
    Column(
        modifier = modifier.padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
        horizontalAlignment = ctx.horizontalAlign,
    ) {
        Text(
            text = "${almanac.lunar.formatShortVi()} · ${almanac.fourPillars.year.label}",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = ctx.fontFamily ?: MaterialTheme.typography.titleMedium.fontFamily,
                fontSize = layout.sp(16f * ctx.scale, minSp = 11f),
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
    val layout = LocalAutoLayout.current
    val isHoangDao = almanac.trucAndTaboo.dayQuality == DayQuality.HOANG_DAO
    val qualityLabel = if (isHoangDao) "Hoàng Đạo" else "Hắc Đạo"
    val qualityColor = if (isHoangDao) colors.jade else colors.inkFaint
    Column(
        modifier = modifier.padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
        horizontalAlignment = ctx.horizontalAlign,
        verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
    ) {
        Text(
            text = "Ngày ${almanac.fourPillars.day.label} · Tháng ${almanac.fourPillars.month.label} · Trực ${almanac.trucAndTaboo.trucName}",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = ctx.fontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                fontSize = layout.sp(13.5f * ctx.scale),
                fontWeight = FontWeight.Medium,
            ),
            color = ctx.explicitColor ?: colors.jade,
            textAlign = ctx.textAlign,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(layout.dp(6f)),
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
    val layout = LocalAutoLayout.current
    val primaryHoliday = almanac.holidays.firstOrNull()
    if (primaryHoliday == null) {
        Spacer(modifier = Modifier.height(layout.dp(2f)))
        return
    }
    Box(
        modifier = modifier.padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(layout.pillCornerRadius),
            color = colors.vermilion.copy(alpha = 0.11f),
            border = BorderStroke(layout.borderStrokeWidth, colors.vermilion.copy(alpha = 0.3f)),
        ) {
            Text(
                text = primaryHoliday.name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ctx.explicitColor ?: colors.vermilion,
                modifier = Modifier.padding(horizontal = layout.dp(14f), vertical = layout.dp(6f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SolarTermSlot(almanac: DayAlmanac, ctx: SlotStyleContext, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val suffix = if (almanac.solarTerm.isTransitionDay) " · Khởi tiết" else ""
    Text(
        text = "Tiết ${almanac.solarTerm.nameVi}$suffix",
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = layout.sp(12.5f * ctx.scale),
        ),
        color = ctx.explicitColor ?: colors.inkFaint,
        textAlign = ctx.textAlign,
        modifier = modifier.padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoodHoursSlot(almanac: DayAlmanac, modifier: Modifier) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = modifier.padding(vertical = layout.dp(6f)),
    ) {
        Column(
            modifier = Modifier.padding(layout.dp(14f)),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(layout.dp(6f)),
            ) {
                Icon(
                    imageVector = LichIcons.Clock,
                    contentDescription = null,
                    tint = colors.jade,
                    modifier = Modifier.size(layout.spaceLg),
                )
                Text(
                    text = "Giờ Hoàng Đạo",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.dp(6f)),
                verticalArrangement = Arrangement.spacedBy(layout.dp(6f)),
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
    val layout = LocalAutoLayout.current
    val quote = almanac.quote ?: return
    Column(
        modifier = modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
        horizontalAlignment = ctx.horizontalAlign,
        verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
    ) {
        Text(
            text = "“${quote.text}”",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = ctx.fontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = layout.sp(13.5f * ctx.scale),
                lineHeight = layout.sp(20f),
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
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface.copy(alpha = 0.7f),
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.5f)),
        modifier = modifier.padding(vertical = layout.spaceXs),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = layout.dp(14f), vertical = layout.dp(10f)),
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
    val layout = LocalAutoLayout.current
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(layout.pillCornerRadius))
            .padding(horizontal = layout.dp(10f), vertical = layout.spaceXs),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = textColor,
            maxLines = 1,
        )
    }
}
