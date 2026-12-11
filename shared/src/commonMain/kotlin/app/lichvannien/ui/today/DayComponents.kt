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

/**
 * Renders all 15 component types declared in `slots.v2.json`.
 * Strictly zero hardcoded colors — all colors derive from [LocalLichTheme].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DaySlotComponent(
    block: GridBlock,
    almanac: DayAlmanac,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalLichTheme.current
    val colors = themeState.colors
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
    val fontFamily = block.fontSlug?.let { resolveFontFamily(it) }
    val explicitColor = colors.byTokenName(block.colorToken)
    val scale = block.scale.coerceIn(0.7f, 1.4f)
    val fontWeight = when (block.weight) {
        "bold" -> FontWeight.Bold
        "semibold" -> FontWeight.SemiBold
        "medium" -> FontWeight.Medium
        else -> null
    }

    val baseMod = modifier
        .fillMaxWidth()
        .alpha(block.opacity)
        .let { if (block.rotationDeg != 0) it.rotate(block.rotationDeg.toFloat()) else it }

    when (block.type) {
        "month-year" -> {
            val label = "THÁNG ${almanac.solar.month}, ${almanac.solar.year}"
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = fontFamily ?: MaterialTheme.typography.labelMedium.fontFamily,
                    fontWeight = fontWeight ?: FontWeight.SemiBold,
                    fontSize = (13f * scale).coerceAtLeast(10f).sp,
                ),
                color = explicitColor ?: colors.inkFaint,
                textAlign = textAlign,
                modifier = baseMod.padding(vertical = 4.dp),
            )
        }

        "weekday" -> {
            val isSunday = almanac.solar.isSunday
            val color = explicitColor ?: if (isSunday) colors.vermilion else colors.ink
            Text(
                text = almanac.solar.weekdayVi().uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = fontFamily ?: MaterialTheme.typography.titleMedium.fontFamily,
                    fontWeight = fontWeight ?: FontWeight.SemiBold,
                    fontSize = (15f * scale).coerceAtLeast(10f).sp,
                    letterSpacing = 1.2.sp,
                ),
                color = color,
                textAlign = textAlign,
                modifier = baseMod.padding(vertical = 2.dp),
            )
        }

        "day-number" -> {
            val isRedDay = almanac.solar.isSunday || almanac.holidays.any { it.isHoliday }
            val color = explicitColor ?: if (isRedDay) colors.vermilion else colors.ink
            val sizeSp = (96f * scale * themeState.theme.typography.dayNumberScale).coerceIn(52f, 136f)
            Text(
                text = almanac.solar.day.toString().padStart(2, '0'),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = fontFamily ?: MaterialTheme.typography.displayLarge.fontFamily,
                    fontWeight = fontWeight ?: FontWeight.Bold,
                    fontSize = sizeSp.sp,
                    lineHeight = (sizeSp * 1.04f).sp,
                ),
                color = color,
                textAlign = textAlign,
                modifier = baseMod.padding(vertical = 4.dp),
            )
        }

        "lunar-day-number" -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider),
                modifier = baseMod.padding(4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = almanac.lunar.day.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = (36f * scale).coerceAtLeast(24f).sp,
                            lineHeight = (40f * scale).coerceAtLeast(28f).sp,
                        ),
                        color = explicitColor ?: colors.ink,
                    )
                    Text(
                        text = "THÁNG ${almanac.lunar.month}${if (almanac.lunar.isLeap) " NHUẬN" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                    )
                }
            }
        }

        "lunar-date" -> {
            Column(
                modifier = baseMod.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = horizontalAlign,
            ) {
                Text(
                    text = "${almanac.lunar.formatShortVi()} · ${almanac.fourPillars.year.label}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = fontFamily ?: MaterialTheme.typography.titleMedium.fontFamily,
                        fontSize = (16f * scale).coerceAtLeast(11f).sp,
                    ),
                    color = explicitColor ?: colors.ink,
                    textAlign = textAlign,
                )
                Text(
                    text = almanac.lunar.formatMonthLabelVi(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkFaint,
                    textAlign = textAlign,
                )
            }
        }

        "can-chi" -> {
            val qualityLabel = if (almanac.trucAndTaboo.dayQuality == DayQuality.HOANG_DAO) {
                "Hoàng Đạo"
            } else {
                "Hắc Đạo"
            }
            val qualityColor = if (almanac.trucAndTaboo.dayQuality == DayQuality.HOANG_DAO) {
                colors.jade
            } else {
                colors.inkFaint
            }
            Column(
                modifier = baseMod.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = horizontalAlign,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Ngày ${almanac.fourPillars.day.label} · Tháng ${almanac.fourPillars.month.label} · Trực ${almanac.trucAndTaboo.trucName}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = fontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                        fontSize = (13.5f * scale).coerceAtLeast(10f).sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = explicitColor ?: colors.jade,
                    textAlign = textAlign,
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

        "holiday-banner" -> {
            val primaryHoliday = almanac.holidays.firstOrNull()
            if (primaryHoliday != null) {
                Box(
                    modifier = baseMod.padding(horizontal = 8.dp, vertical = 4.dp),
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
                            color = explicitColor ?: colors.vermilion,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }
        }

        "solar-term" -> {
            val suffix = if (almanac.solarTerm.isTransitionDay) " · Khởi tiết" else ""
            Text(
                text = "Tiết ${almanac.solarTerm.nameVi}$suffix",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = (12.5f * scale).coerceAtLeast(10f).sp,
                ),
                color = explicitColor ?: colors.inkFaint,
                textAlign = textAlign,
                modifier = baseMod.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        "good-hours" -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.divider.copy(alpha = 0.7f)),
                modifier = baseMod.padding(vertical = 6.dp),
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

        "quote" -> {
            val quote = almanac.quote
            if (quote != null) {
                Column(
                    modifier = baseMod.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = horizontalAlign,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "“${quote.text}”",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = fontFamily ?: MaterialTheme.typography.bodyMedium.fontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = (13.5f * scale).coerceAtLeast(10f).sp,
                            lineHeight = 20.sp,
                        ),
                        color = explicitColor ?: colors.ink,
                        textAlign = textAlign,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!quote.author.isNullOrBlank()) {
                        Text(
                            text = "— ${quote.author}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkFaint,
                            textAlign = textAlign,
                        )
                    }
                }
            }
        }

        "event-list" -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surface.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, colors.divider.copy(alpha = 0.5f)),
                modifier = baseMod.padding(vertical = 4.dp),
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

        "task-list" -> {
            Spacer(modifier = Modifier.height(2.dp))
        }

        "divider" -> {
            HorizontalDivider(
                modifier = baseMod.padding(vertical = 6.dp, horizontal = 12.dp),
                thickness = block.thicknessDp.dp,
                color = explicitColor ?: colors.divider,
            )
        }

        "image", "spacer" -> {
            Spacer(modifier = baseMod.height(8.dp))
        }
    }
}

@Composable
private fun SmallTagPill(
    text: String,
    textColor: androidx.compose.ui.graphics.Color,
    bgColor: androidx.compose.ui.graphics.Color,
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
