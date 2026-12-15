package app.lichvannien.ui.convert

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.CanChi
import app.lichvannien.core.lunar.ConvertResult
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.NapAm
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun SolarLunarConvertPane(
    state: ConvertUiState,
    onStepDay: (Int) -> Unit,
    onStepMonth: (Int) -> Unit,
    onStepYear: (Int) -> Unit,
    onToggleLeapMonth: (Boolean) -> Unit,
    onSwapDirection: () -> Unit,
    onResetToday: () -> Unit,
    onFixDisableLeapMonth: () -> Unit,
    onFixSelectYearLeapMonth: (Int) -> Unit,
    onFixClampDay: (Int) -> Unit,
    onFixClampYear: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    onOpenInMonth: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val isSolarToLunar = state.direction == ConvertDirection.SOLAR_TO_LUNAR

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
    ) {
        // Input Card
        Surface(
            shape = RoundedCornerShape(layout.surfaceCornerRadius),
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.85f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(layout.spaceLg),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                // Direction Header + Swap Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSolarToLunar) "Dương lịch → Âm lịch" else "Âm lịch → Dương lịch",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.ink,
                        )
                        Text(
                            text = "Nhập hoặc bấm + / − để đổi ngày tức thì",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkFaint,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(layout.pillCornerRadius),
                            color = colors.paper,
                            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                            modifier = Modifier
                                .defaultMinSize(minHeight = layout.minTouchTarget)
                                .clip(RoundedCornerShape(layout.pillCornerRadius))
                                .clickable(role = Role.Button, onClick = onResetToday),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = layout.spaceMd),
                            ) {
                                Text(
                                    text = "Hôm nay",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.ink,
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.vermilion,
                            modifier = Modifier
                                .size(layout.minTouchTarget)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onSwapDirection),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = LichIcons.SwapHoriz,
                                    contentDescription = "Đảo chiều đổi lịch",
                                    tint = colors.paper,
                                    modifier = Modifier.size(layout.cornerActionIconSize),
                                )
                            }
                        }
                    }
                }

                // 3-column Date Steppers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    NumberStepperColumn(
                        label = "Ngày",
                        valueText = state.day.toString().padStart(2, '0'),
                        onDecrement = { onStepDay(-1) },
                        onIncrement = { onStepDay(1) },
                        modifier = Modifier.weight(1f),
                    )
                    NumberStepperColumn(
                        label = "Tháng",
                        valueText = state.month.toString().padStart(2, '0'),
                        onDecrement = { onStepMonth(-1) },
                        onIncrement = { onStepMonth(1) },
                        modifier = Modifier.weight(1f),
                    )
                    NumberStepperColumn(
                        label = "Năm",
                        valueText = state.year.toString(),
                        onDecrement = { onStepYear(-1) },
                        onIncrement = { onStepYear(1) },
                        modifier = Modifier.weight(1.15f),
                    )
                }

                // Conditional Leap Month Toggle (only in Lunar -> Solar mode)
                if (!isSolarToLunar) {
                    HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))
                    val hintText = state.yearLeapMonthHint?.let { lm ->
                        "Năm ${state.year} có tháng $lm Nhuận"
                    } ?: "Năm ${state.year} không có tháng nhuận"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = layout.minTouchTarget),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tháng nhuận",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                                color = colors.ink,
                            )
                            Text(
                                text = hintText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.yearLeapMonthHint != null) colors.jade else colors.inkFaint,
                            )
                        }
                        Switch(
                            checked = state.isLeapMonth,
                            onCheckedChange = onToggleLeapMonth,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.paper,
                                checkedTrackColor = colors.vermilion,
                            ),
                        )
                    }
                }
            }
        }

        SolarLunarResultSection(
            state = state,
            isSolarToLunar = isSolarToLunar,
            onResetToday = onResetToday,
            onFixDisableLeapMonth = onFixDisableLeapMonth,
            onFixSelectYearLeapMonth = onFixSelectYearLeapMonth,
            onFixClampDay = onFixClampDay,
            onFixClampYear = onFixClampYear,
            onOpenDayDetail = onOpenDayDetail,
            onOpenInMonth = onOpenInMonth,
        )
    }
}

@Composable
private fun SolarLunarResultSection(
    state: ConvertUiState,
    isSolarToLunar: Boolean,
    onResetToday: () -> Unit,
    onFixDisableLeapMonth: () -> Unit,
    onFixSelectYearLeapMonth: (Int) -> Unit,
    onFixClampDay: (Int) -> Unit,
    onFixClampYear: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    onOpenInMonth: (IsoDate) -> Unit,
) {
    when (val result = state.convertResult) {
        is ConvertResult.Ok -> {
            ConvertResultCard(
                result = result,
                isSolarToLunar = isSolarToLunar,
                onOpenDayDetail = { onOpenDayDetail(result.solar) },
                onOpenInMonth = { onOpenInMonth(result.solar) },
            )
        }

        is ConvertResult.DayTooLarge -> {
            ValidationErrorCard(
                title = "Tháng này chỉ có ${result.actualDays} ngày",
                message = "Không tồn tại ngày ${state.day} trong tháng ${state.month}/${state.year}.",
                primaryFixLabel = "Chọn ngày ${result.actualDays}",
                onPrimaryFix = { onFixClampDay(result.actualDays) },
            )
        }

        is ConvertResult.NoSuchLeapMonth -> {
            val msg = if (result.yearLeapMonthNum != null) {
                "Năm ${state.year} không nhuận tháng ${state.month} (chỉ nhuận tháng ${result.yearLeapMonthNum})."
            } else {
                "Năm ${state.year} không có tháng nhuận."
            }
            ValidationErrorCard(
                title = "Tháng nhuận không tồn tại",
                message = msg,
                primaryFixLabel = "Tắt 'Tháng nhuận'",
                onPrimaryFix = onFixDisableLeapMonth,
                secondaryFixLabel = result.yearLeapMonthNum?.let { "Chọn tháng $it Nhuận" },
                onSecondaryFix = result.yearLeapMonthNum?.let { lm -> { onFixSelectYearLeapMonth(lm) } },
            )
        }

        is ConvertResult.OutOfRange -> {
            ValidationErrorCard(
                title = "Ngoài phạm vi tra cứu",
                message = "Lịch Vạn Niên hỗ trợ từ năm ${result.minYear} đến ${result.maxYear}.",
                primaryFixLabel = "Về khoảng ${result.minYear}–${result.maxYear}",
                onPrimaryFix = onFixClampYear,
            )
        }

        ConvertResult.Invalid -> {
            ValidationErrorCard(
                title = "Ngày không hợp lệ",
                message = "Vui lòng kiểm tra lại ngày, tháng, năm đã nhập.",
                primaryFixLabel = "Về ngày hôm nay",
                onPrimaryFix = onResetToday,
            )
        }
    }
}

@Composable
private fun NumberStepperColumn(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = layout.spaceSm, horizontal = layout.spaceXs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.ink,
                maxLines = 1,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StepperButton("−", "Giảm $label", onDecrement)
                StepperButton("+", "Tăng $label", onIncrement)
            }
        }
    }
}

@Composable
private fun StepperButton(
    symbol: String,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier
            .size(layout.minTouchTarget)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.ink,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ConvertResultCard(
    result: ConvertResult.Ok,
    isSolarToLunar: Boolean,
    onOpenDayDetail: () -> Unit,
    onOpenInMonth: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val pillars = CanChi.fourPillars(result.jdn, result.lunar)
    val dayNapAm = NapAm.forCanChi(pillars.day)
    val leapTag = if (result.lunar.isLeap) " (Nhuận)" else ""
    val primaryTitle = if (isSolarToLunar) {
        "${result.lunar.formatShortVi()} · ${pillars.year.label}"
    } else {
        "${result.solar.weekdayVi()}, ${result.solar.day.toString().padStart(2, '0')}/" +
            "${result.solar.month.toString().padStart(2, '0')}/${result.solar.year}"
    }
    val secondarySubtitle = if (isSolarToLunar) {
        "Dương lịch: ${result.solar.weekdayVi()}, ${result.solar.day}/${result.solar.month}/${result.solar.year} · Tháng Âm ${result.lunar.monthLength} ngày"
    } else {
        "Âm lịch: Ngày ${result.lunar.day} tháng ${result.lunar.month}$leapTag năm ${pillars.year.label}"
    }

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.jade.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Text(
                text = if (isSolarToLunar) "KẾT QUẢ ÂM LỊCH" else "KẾT QUẢ DƯƠNG LỊCH",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.jade,
            )
            Text(
                text = primaryTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.vermilion,
            )
            Text(
                text = secondarySubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink,
            )
            Text(
                text = "Ngày ${pillars.day.label} (${dayNapAm.nameVi} · ${dayNapAm.element.labelVi}) · Tháng ${pillars.month.label} · JDN ${result.jdn}",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.inkFaint,
            )

            HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                ActionButton(
                    label = "Chi tiết ngày",
                    filled = true,
                    onClick = onOpenDayDetail,
                    modifier = Modifier.weight(1f),
                )
                ActionButton(
                    label = "Mở Lịch Tháng",
                    filled = false,
                    onClick = onOpenInMonth,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ValidationErrorCard(
    title: String,
    message: String,
    primaryFixLabel: String,
    onPrimaryFix: () -> Unit,
    secondaryFixLabel: String? = null,
    onSecondaryFix: (() -> Unit)? = null,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.seal.copy(alpha = 0.08f),
        border = BorderStroke(layout.borderStrokeWidth, colors.seal.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.seal,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                ActionButton(
                    label = primaryFixLabel,
                    filled = true,
                    onClick = onPrimaryFix,
                    modifier = Modifier.weight(1f),
                )
                if (secondaryFixLabel != null && onSecondaryFix != null) {
                    ActionButton(
                        label = secondaryFixLabel,
                        filled = false,
                        onClick = onSecondaryFix,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ActionButton(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (filled) colors.vermilion else colors.paper,
        border = if (filled) null else BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = layout.spaceMd),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (filled) colors.paper else colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
