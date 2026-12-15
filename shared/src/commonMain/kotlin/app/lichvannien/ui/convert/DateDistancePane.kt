package app.lichvannien.ui.convert

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

private data class DeltaPreset(val days: Int, val label: String)

private val MEMORIAL_PRESETS = listOf(
    DeltaPreset(49, "+49 ngày (Thất tuần)"),
    DeltaPreset(100, "+100 ngày (Bách nhật)"),
    DeltaPreset(365, "+365 ngày"),
    DeltaPreset(-49, "−49 ngày"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DateDistancePane(
    state: ConvertUiState,
    onStepStart: (Int) -> Unit,
    onStepEnd: (Int) -> Unit,
    onToggleIncludeEnd: (Boolean) -> Unit,
    onStepAddBase: (Int) -> Unit,
    onSetAddDelta: (Int) -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val delta = state.deltaResult

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
    ) {
        // Card 1: Distance between two dates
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
                Text(
                    text = "Khoảng cách giữa 2 ngày",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )

                DateStepperRow("Từ ngày", state.distanceStart, onStepStart)
                DateStepperRow("Đến ngày", state.distanceEnd, onStepEnd)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = layout.minTouchTarget),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Tính cả ngày cuối",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink,
                    )
                    Switch(
                        checked = state.includeEndDate,
                        onCheckedChange = onToggleIncludeEnd,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.paper,
                            checkedTrackColor = colors.vermilion,
                        ),
                    )
                }

                HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

                Text(
                    text = "${delta.totalDays} ngày",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.vermilion,
                )
                Text(
                    text = "${delta.weeks} tuần ${delta.remainderDays} ngày",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = colors.inkFaint,
                )
            }
        }

        // Card 2: Add / subtract days (49-day / 100-day memorial calculation)
        MemorialAddCard(
            state = state,
            onStepAddBase = onStepAddBase,
            onSetAddDelta = onSetAddDelta,
            onOpenDayDetail = onOpenDayDetail,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemorialAddCard(
    state: ConvertUiState,
    onStepAddBase: (Int) -> Unit,
    onSetAddDelta: (Int) -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val add = state.addResult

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
            Text(
                text = "Cộng / Trừ ngày (49 · 100 ngày)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink,
            )

            DateStepperRow("Ngày gốc", state.addBaseDate, onStepAddBase)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                MEMORIAL_PRESETS.forEach { preset ->
                    val selected = state.addDeltaDays == preset.days
                    Surface(
                        shape = RoundedCornerShape(layout.pillCornerRadius),
                        color = if (selected) colors.vermilion else colors.paper,
                        border = BorderStroke(
                            layout.borderStrokeWidth,
                            if (selected) colors.vermilion else colors.divider,
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = layout.minTouchTarget)
                            .clip(RoundedCornerShape(layout.pillCornerRadius))
                            .clickable(role = Role.Button) { onSetAddDelta(preset.days) },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = layout.spaceMd),
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) colors.paper else colors.ink,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallStepChip("−10") { onSetAddDelta(state.addDeltaDays - 10) }
                SmallStepChip("−1") { onSetAddDelta(state.addDeltaDays - 1) }
                Text(
                    text = if (state.addDeltaDays >= 0) "+${state.addDeltaDays} ngày" else "${state.addDeltaDays} ngày",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    modifier = Modifier.weight(1f),
                )
                SmallStepChip("+1") { onSetAddDelta(state.addDeltaDays + 1) }
                SmallStepChip("+10") { onSetAddDelta(state.addDeltaDays + 10) }
            }

            HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

            if (add.target != null && add.targetLunar != null) {
                Text(
                    text = "${add.target.weekdayVi()}, ${add.target.day.toString().padStart(2, '0')}/" +
                        "${add.target.month.toString().padStart(2, '0')}/${add.target.year}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.vermilion,
                )
                Text(
                    text = "Âm lịch: ${add.targetLunar.formatShortVi()} năm ${add.targetLunar.year}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
                ActionButton(
                    label = "Xem Chi tiết ngày kết quả",
                    filled = true,
                    onClick = { onOpenDayDetail(add.target) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    text = "Ngày kết quả vượt ngoài phạm vi 1900–2199.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.seal,
                )
            }
        }
    }
}

@Composable
private fun DateStepperRow(
    label: String,
    date: IsoDate,
    onStepDays: (Int) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val formatted = "${date.day.toString().padStart(2, '0')}/${date.month.toString().padStart(2, '0')}/${date.year}"

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.paper,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceMd, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                )
            }
            SmallStepChip("−30") { onStepDays(-30) }
            SmallStepChip("−1") { onStepDays(-1) }
            SmallStepChip("+1") { onStepDays(1) }
            SmallStepChip("+30") { onStepDays(30) }
        }
    }
}

@Composable
private fun SmallStepChip(
    label: String,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier
            .defaultMinSize(minWidth = layout.minTouchTarget, minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = layout.spaceSm),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.ink,
            )
        }
    }
}
