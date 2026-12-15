package app.lichvannien.ui.convert

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import app.lichvannien.core.lunar.CanChi
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SexagenaryLookupPane(
    state: ConvertUiState,
    onSelectCan: (Int) -> Unit,
    onSelectChi: (Int) -> Unit,
    onSelectYear: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val match = state.sexagenaryMatch

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
    ) {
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
                    text = "Chọn Thiên Can",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    CanChi.CAN.forEachIndexed { idx, name ->
                        PickerChip(
                            label = name,
                            selected = idx == state.selectedCanIndex,
                            onClick = { onSelectCan(idx) },
                        )
                    }
                }

                HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))

                Text(
                    text = "Chọn Địa Chi",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    CanChi.CHI.forEachIndexed { idx, name ->
                        PickerChip(
                            label = name,
                            selected = idx == state.selectedChiIndex,
                            onClick = { onSelectChi(idx) },
                        )
                    }
                }
            }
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
                    text = "Năm ${match.canChi.label}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.vermilion,
                )
                Text(
                    text = "${match.napAm.nameVi} (${match.napAm.meaningVi}) · Hành ${match.napAm.element.labelVi}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
                Text(
                    text = "Các năm đồng Can Chi trong giai đoạn 1900–2199 (chạm năm để đổi lịch):",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    match.years.forEach { yr ->
                        Surface(
                            shape = RoundedCornerShape(layout.pillCornerRadius),
                            color = colors.paper,
                            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                            modifier = Modifier
                                .defaultMinSize(minWidth = layout.dp(72f), minHeight = layout.minTouchTarget)
                                .clip(RoundedCornerShape(layout.pillCornerRadius))
                                .clickable(role = Role.Button) { onSelectYear(yr) },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = layout.spaceMd),
                            ) {
                                Text(
                                    text = yr.toString(),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = colors.ink,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.vermilion else colors.paper,
        border = BorderStroke(
            layout.borderStrokeWidth,
            if (selected) colors.vermilion else colors.divider,
        ),
        modifier = Modifier
            .defaultMinSize(minWidth = layout.dp(62f), minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.RadioButton, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = layout.spaceMd),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) colors.paper else colors.ink,
            )
        }
    }
}
