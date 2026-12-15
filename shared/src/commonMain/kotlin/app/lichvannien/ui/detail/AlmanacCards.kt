package app.lichvannien.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.DayQuality
import app.lichvannien.core.lunar.FullDayAlmanac
import app.lichvannien.core.lunar.FullHourSlot
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
internal fun AlmanacCardShell(
    title: String? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.85f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            if (title != null) {
                Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink,
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkFaint,
                        )
                    }
                }
            }
            content()
        }
    }
}

@Composable
internal fun AlmanacTag(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(layout.borderStrokeWidth, accent.copy(alpha = 0.3f)),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.dp(5f)),
        )
    }
}

/**
 * Block 1: Dual Hero Summary Card (Solar + Lunar + Moon Phase + Day Quality / Solar Term / Taboo strip).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DualHeroAlmanacCard(
    almanac: FullDayAlmanac,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val base = almanac.base
    val solar = base.solar
    val lunar = base.lunar
    val isHoangDao = base.trucAndTaboo.dayQuality == DayQuality.HOANG_DAO
    val qualityAccent = if (isHoangDao) colors.jade else colors.seal
    val qualityText = if (isHoangDao) {
        "Hoàng Đạo · ${base.trucAndTaboo.dayDeityName}"
    } else {
        "Hắc Đạo · ${base.trucAndTaboo.dayDeityName}"
    }
    val lunarDayText = if (lunar.day <= 10) "Mùng ${lunar.day}" else "${lunar.day}"
    val monthLengthTag = if (lunar.monthLength >= 30) "Đủ" else "Thiếu"
    val leapSuffix = if (lunar.isLeap) " Nhuận" else ""

    AlmanacCardShell(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
            verticalAlignment = Alignment.Top,
        ) {
            // Left: Solar Calendar
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
            ) {
                Text(
                    text = "DƯƠNG LỊCH · ${solar.weekdayVi().uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = solar.day.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = layout.sp(42f),
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (solar.isSunday) colors.vermilion else colors.vermilion,
                )
                Text(
                    text = "Tháng ${solar.month}, ${solar.year}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.ink,
                )
                Text(
                    text = "JDN ${solar.jdn}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.inkFaint,
                )
            }

            // Right: Lunar Calendar + Vector Moon Phase
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
            ) {
                Text(
                    text = "ÂM LỊCH",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.inkFaint,
                )
                Text(
                    text = lunarDayText,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = layout.sp(34f),
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    maxLines = 1,
                )
                Text(
                    text = "Tháng ${lunar.month}$leapSuffix ($monthLengthTag) · ${base.fourPillars.year.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                ) {
                    MoonPhaseGlyph(
                        moonPhase = almanac.moonPhase,
                        size = layout.dp(18f),
                    )
                    Text(
                        text = almanac.moonPhase.phase.labelVi,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            AlmanacTag(text = qualityText, accent = qualityAccent)
            AlmanacTag(text = "Tiết ${base.solarTerm.nameVi}", accent = colors.gold)
            AlmanacTag(
                text = "Lục Nhâm: ${almanac.dayLucNham.nameVi}",
                accent = if (almanac.dayLucNham.isAuspicious) colors.jade else colors.seal,
            )
            if (base.trucAndTaboo.taboos.isEmpty()) {
                AlmanacTag(text = "Không phạm ngày kỵ", accent = colors.jade)
            } else {
                base.trucAndTaboo.taboos.forEach { taboo ->
                    AlmanacTag(text = "Phạm $taboo", accent = colors.seal)
                }
            }
        }
    }
}

/**
 * Block 2: 4-Pillar Can Chi, Ngũ Hành Nạp Âm, Tuổi Xung/Hợp & Hướng Xuất Hành.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PillarsAndDirectionsCard(
    almanac: FullDayAlmanac,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val pillars = almanac.base.fourPillars
    val dir = almanac.directionsAndClash

    AlmanacCardShell(
        title = "Can Chi, Nạp Âm & Xuất Hành",
        subtitle = "Ngày ${pillars.day.label} — ${almanac.dayNapAm.nameVi} (${almanac.dayNapAm.meaningVi}) · Hành ${almanac.dayNapAm.element.labelVi}",
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            PillarTile("Năm", pillars.year.label, almanac.yearNapAm.element.labelVi, false, Modifier.weight(1f))
            PillarTile("Tháng", pillars.month.label, almanac.monthNapAm.element.labelVi, false, Modifier.weight(1f))
            PillarTile("Ngày", pillars.day.label, almanac.dayNapAm.element.labelVi, true, Modifier.weight(1f))
            PillarTile("Giờ Tý", pillars.hourTy.label, almanac.hourTyNapAm.element.labelVi, false, Modifier.weight(1f))
        }

        HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))

        Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
            Text(
                text = "Tuổi Hợp & Tuổi Xung",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                AlmanacTag(text = "Lục hợp: ${dir.lucHopChi}", accent = colors.jade)
                AlmanacTag(text = "Tam hợp: ${dir.tamHopChis.joinToString(", ")}", accent = colors.jade)
                dir.clashingAges.forEach { age ->
                    AlmanacTag(text = "Xung: $age", accent = colors.seal)
                }
            }
        }

        HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            DirectionBox("Hỷ Thần", dir.hyThan, colors.vermilion, Modifier.weight(1f))
            DirectionBox("Tài Thần", dir.taiThan, colors.gold, Modifier.weight(1f))
        }
    }
}

@Composable
private fun PillarTile(
    label: String,
    canChi: String,
    element: String,
    emphasized: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val bg = if (emphasized) colors.vermilion.copy(alpha = 0.10f) else colors.paper
    val border = if (emphasized) colors.vermilion.copy(alpha = 0.5f) else colors.divider.copy(alpha = 0.7f)

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = bg,
        border = BorderStroke(layout.borderStrokeWidth, border),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(10f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.dp(2f)),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
                maxLines = 1,
            )
            Text(
                text = canChi,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (emphasized) colors.vermilion else colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Hành $element",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DirectionBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.paper,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
            verticalArrangement = Arrangement.spacedBy(layout.dp(2f)),
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = accent,
                maxLines = 1,
            )
        }
    }
}

/**
 * Block 3: 6 vs 12 Hours (Hoàng Đạo / Hắc Đạo) & 6-Palace Lục Nhâm grid.
 */
@Composable
fun HoursAlmanacCard(
    allHours: List<FullHourSlot>,
    showAllTwelve: Boolean,
    onToggleAllTwelve: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val visibleHours = if (showAllTwelve) allHours else allHours.filter { it.slot.isHoangDao }

    AlmanacCardShell(
        title = "Giờ Hoàng Đạo & Lục Nhâm",
        subtitle = if (showAllTwelve) "Hiển thị đủ 12 giờ trong ngày" else "6 khung giờ tốt trong ngày",
        modifier = modifier,
    ) {
        // Soft segmented control (>= 48dp height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .background(colors.paperShade)
                .padding(layout.spaceXs),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            SegmentButton(
                label = "6 Giờ Hoàng Đạo",
                selected = !showAllTwelve,
                onClick = { if (showAllTwelve) onToggleAllTwelve() },
                modifier = Modifier.weight(1f),
            )
            SegmentButton(
                label = "Tất cả 12 giờ",
                selected = showAllTwelve,
                onClick = { if (!showAllTwelve) onToggleAllTwelve() },
                modifier = Modifier.weight(1f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
            visibleHours.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    HourAlmanacTile(pair[0], Modifier.weight(1f))
                    if (pair.size > 1) {
                        HourAlmanacTile(pair[1], Modifier.weight(1f))
                    } else {
                        Box(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.surface else Color.Transparent,
        shadowElevation = if (selected) layout.dp(1f) else layout.dp(0f),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = layout.spaceSm)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) colors.ink else colors.inkFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HourAlmanacTile(
    item: FullHourSlot,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val accent = if (item.slot.isHoangDao) colors.jade else colors.seal

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.paper,
        border = BorderStroke(
            layout.borderStrokeWidth,
            if (item.slot.isHoangDao) colors.jade.copy(alpha = 0.45f) else colors.divider.copy(alpha = 0.7f),
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.dp(10f)),
            verticalArrangement = Arrangement.spacedBy(layout.dp(3f)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.canChi.label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 1,
                )
                Text(
                    text = item.slot.rangeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.inkFaint,
                    maxLines = 1,
                )
            }
            Text(
                text = "${item.slot.deityName} · ${if (item.slot.isHoangDao) "Hoàng Đạo" else "Hắc Đạo"}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Lục Nhâm: ${item.lucNham.nameVi}",
                style = MaterialTheme.typography.labelSmall,
                color = if (item.lucNham.isAuspicious) colors.jade else colors.inkFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
