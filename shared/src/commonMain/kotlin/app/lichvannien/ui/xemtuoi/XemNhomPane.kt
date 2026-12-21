package app.lichvannien.ui.xemtuoi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.lichvannien.core.fengshui.CompatibilityTone
import app.lichvannien.core.fengshui.GroupCompatibilityResult
import app.lichvannien.core.fengshui.NhomSoTuoiEngine
import app.lichvannien.core.fengshui.ProfileGender
import app.lichvannien.data.events.AcquaintanceModel
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
internal fun XemNhomPane(
    state: XemTuoiUiState,
    onUpdateDraft: (String?, String?, String?, String?, ProfileGender?) -> Unit,
    onAddManual: () -> Unit,
    onAddAcquaintance: (AcquaintanceModel) -> Unit,
    onRemoveMember: (String) -> Unit,
    onSelectPair: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GroupMembersCard(
            state = state,
            onRemoveMember = onRemoveMember,
            onAddAcquaintance = onAddAcquaintance,
            onUpdateDraft = onUpdateDraft,
            onAddManual = onAddManual,
        )

        val result = state.groupResult
        if (result == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.divider, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text(
                    text = "Cần ít nhất ${NhomSoTuoiEngine.MIN_MEMBERS} thành viên để tính ma trận hợp tuổi nhóm.",
                    style = typography.bodyMedium,
                    color = colors.inkFaint,
                )
            }
        } else {
            GroupHeroSummaryCard(result = result)
            GroupMatrixCard(
                result = result,
                selectedPairKey = state.selectedGroupPairKey,
                onSelectPair = onSelectPair,
            )
        }
    }
}

@Composable
private fun GroupMembersCard(
    state: XemTuoiUiState,
    onRemoveMember: (String) -> Unit,
    onAddAcquaintance: (AcquaintanceModel) -> Unit,
    onUpdateDraft: (String?, String?, String?, String?, ProfileGender?) -> Unit,
    onAddManual: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.divider, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Thành viên nhóm (${state.groupMembers.size}/${NhomSoTuoiEngine.MAX_MEMBERS})",
            style = typography.titleMedium,
            color = colors.ink,
        )

        state.groupMembers.forEachIndexed { idx, member ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.paperShade)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${idx + 1}. ${member.name} · ${member.birthDate.year} (${member.gender.labelVi})",
                    style = typography.bodyMedium,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { onRemoveMember(member.id) },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = LichIcons.Close,
                        contentDescription = "Xóa thành viên",
                        tint = colors.inkFaint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        if (state.savedAcquaintances.isNotEmpty() && state.groupMembers.size < NhomSoTuoiEngine.MAX_MEMBERS) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.savedAcquaintances.forEach { acq ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.paperShade)
                            .border(1.dp, colors.divider, RoundedCornerShape(999.dp))
                            .clickable { onAddAcquaintance(acq) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "+ ${acq.name}",
                            style = typography.labelMedium,
                            color = colors.ink,
                        )
                    }
                }
            }
        }

        if (state.groupMembers.size < NhomSoTuoiEngine.MAX_MEMBERS) {
            OutlinedTextField(
                value = state.newMemberName,
                onValueChange = { onUpdateDraft(it, null, null, null, null) },
                label = { Text("Tên thành viên mới") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.newMemberDay,
                    onValueChange = { onUpdateDraft(null, null, null, it.filter(Char::isDigit).take(2), null) },
                    label = { Text("Ngày") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = state.newMemberMonth,
                    onValueChange = { onUpdateDraft(null, null, it.filter(Char::isDigit).take(2), null, null) },
                    label = { Text("Tháng") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = state.newMemberYear,
                    onValueChange = { onUpdateDraft(null, it.filter(Char::isDigit).take(4), null, null, null) },
                    label = { Text("Năm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1.3f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileGender.entries.forEach { g ->
                    val selected = state.newMemberGender == g
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) colors.vermilion else colors.paperShade)
                            .clickable { onUpdateDraft(null, null, null, null, g) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = g.labelVi,
                            style = typography.labelMedium,
                            color = if (selected) colors.paper else colors.ink,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onAddManual,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.vermilion,
                        contentColor = colors.paper,
                    ),
                ) {
                    Text("Thêm người")
                }
            }
        }
    }
}

@Composable
private fun GroupHeroSummaryCard(result: GroupCompatibilityResult) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography
    val accent = when (result.verdict.tone) {
        CompatibilityTone.GOOD -> colors.jade
        CompatibilityTone.NEUTRAL -> colors.gold
        CompatibilityTone.CAUTION -> colors.vermilion
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "${result.averageScore}/100",
                style = typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = accent,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.verdict.labelVi,
                    style = typography.titleMedium,
                    color = colors.ink,
                )
                Text(
                    text = "Trung bình ${result.pairs.size} cặp đối chiếu",
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
        }
        Text(
            text = result.adviceVi,
            style = typography.bodyMedium,
            color = colors.ink,
        )
    }
}

@Composable
private fun GroupMatrixCard(
    result: GroupCompatibilityResult,
    selectedPairKey: String?,
    onSelectPair: (Int, Int) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val typography = MaterialTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.divider, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Ma trận hợp tuổi từng cặp",
            style = typography.titleMedium,
            color = colors.ink,
        )
        Column(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.width(68.dp).height(44.dp))
                result.members.indices.forEach { idx ->
                    Box(
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 44.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "N${idx + 1}",
                            style = typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.inkFaint,
                        )
                    }
                }
            }
            result.members.forEachIndexed { rowIdx, member ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.width(68.dp).height(44.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "N${rowIdx + 1} ${member.person.name.take(5)}",
                            style = typography.bodySmall,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    result.members.indices.forEach { colIdx ->
                        if (rowIdx == colIdx) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.paperShade),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("—", style = typography.bodySmall, color = colors.inkFaint)
                            }
                        } else {
                            val pair = result.scoreBetween(rowIdx, colIdx)
                            val score = pair?.totalScore ?: 0
                            val tone = pair?.verdict?.tone ?: CompatibilityTone.NEUTRAL
                            val cellColor = when (tone) {
                                CompatibilityTone.GOOD -> colors.jade
                                CompatibilityTone.NEUTRAL -> colors.gold
                                CompatibilityTone.CAUTION -> colors.vermilion
                            }
                            val pairKey = "${minOf(rowIdx, colIdx)}-${maxOf(rowIdx, colIdx)}"
                            val isSelected = selectedPairKey == pairKey
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellColor.copy(alpha = if (isSelected) 0.25f else 0.12f))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = cellColor.copy(alpha = if (isSelected) 0.9f else 0.35f),
                                        shape = RoundedCornerShape(8.dp),
                                    )
                                    .clickable { onSelectPair(rowIdx, colIdx) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$score",
                                    style = typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = cellColor,
                                )
                            }
                        }
                    }
                }
            }
        }

        val selectedPair = selectedPairKey?.let { key ->
            val parts = key.split('-')
            if (parts.size == 2) {
                result.scoreBetween(parts[0].toIntOrNull() ?: -1, parts[1].toIntOrNull() ?: -1)
            } else {
                null
            }
        }
        if (selectedPair != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.paperShade)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${selectedPair.personA.person.name} & ${selectedPair.personB.person.name} · " +
                        "${selectedPair.totalScore}/100",
                    style = typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                Text(
                    text = selectedPair.adviceVi,
                    style = typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
        }
    }
}
