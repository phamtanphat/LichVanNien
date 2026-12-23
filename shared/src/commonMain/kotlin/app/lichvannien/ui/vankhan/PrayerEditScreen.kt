package app.lichvannien.ui.vankhan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun PrayerEditScreen(
    prayerId: String?,
    templateBuiltinId: String?,
    viewModel: PrayerEditViewModel,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(prayerId, templateBuiltinId) {
        viewModel.load(prayerId = prayerId, templateBuiltinId = templateBuiltinId)
    }

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onCompleted()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxSize(),
        ) {
            PrayerEditTopBar(
                isExisting = uiState.isExistingCustom,
                isPreview = uiState.isPreviewMode,
                onBack = onBack,
                onTogglePreview = viewModel::onTogglePreview,
                onSave = viewModel::onSave,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.seal,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (uiState.isPreviewMode) {
                    PrayerPreviewCard(
                        title = uiState.title.ifBlank { "Bài văn khấn gia đình" },
                        occasion = uiState.occasion.ifBlank { "Bài khấn cá nhân" },
                        renderedBody = uiState.previewBody,
                    )
                } else {
                    PrayerFormFields(
                        uiState = uiState,
                        onTitleChanged = viewModel::onTitleChanged,
                        onOccasionChanged = viewModel::onOccasionChanged,
                        onBodyChanged = viewModel::onBodyChanged,
                    )
                }

                if (uiState.isExistingCustom) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = layout.dp(48f))
                            .clip(RoundedCornerShape(layout.cardCornerRadius))
                            .clickable(role = Role.Button, onClick = viewModel::onRequestDelete),
                        shape = RoundedCornerShape(layout.cardCornerRadius),
                        color = colors.surface,
                        border = BorderStroke(layout.dp(1f), colors.seal),
                    ) {
                        Box(
                            modifier = Modifier.padding(layout.spaceMd),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Xóa bài văn khấn này",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.seal,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(layout.dp(24f)))
            }

            if (!uiState.isPreviewMode) {
                PlaceholderChipsBar(
                    onInsert = viewModel::onInsertPlaceholder,
                )
            }
        }
    }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDelete,
            title = { Text("Xóa bài văn khấn?") },
            text = { Text("Bài văn khấn riêng này sẽ được xóa khỏi mục Của tôi.") },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmDelete) {
                    Text("Xóa", color = colors.seal)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDelete) {
                    Text("Hủy")
                }
            },
        )
    }
}

@Composable
private fun PrayerEditTopBar(
    isExisting: Boolean,
    isPreview: Boolean,
    onBack: () -> Unit,
    onTogglePreview: () -> Unit,
    onSave: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = layout.dp(44f), minHeight = layout.dp(44f))
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LichIcons.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = colors.ink,
                    modifier = Modifier.size(layout.dp(22f)),
                )
            }
            Text(
                text = if (isExisting) "Sửa bài khấn" else "Tạo bài khấn",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(38f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Button, onClick = onTogglePreview),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = colors.surface,
                border = BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isPreview) "Soạn thảo" else "Xem trước",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.ink,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(38f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Button, onClick = onSave),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = colors.vermilion,
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Lưu",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.surface,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerFormFields(
    uiState: PrayerEditUiState,
    onTitleChanged: (String) -> Unit,
    onOccasionChanged: (String) -> Unit,
    onBodyChanged: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    OutlinedTextField(
        value = uiState.title,
        onValueChange = onTitleChanged,
        label = { Text("Tiêu đề bài văn khấn") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    OutlinedTextField(
        value = uiState.occasion,
        onValueChange = onOccasionChanged,
        label = { Text("Dịp lễ (vd: Ngày giỗ Tổ, Mùng 1 & Rằm)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        PrayerEditUiState.QUICK_OCCASIONS.forEach { preset ->
            val selected = uiState.occasion.equals(preset, ignoreCase = true)
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(36f))
                    .clip(RoundedCornerShape(layout.dp(16f)))
                    .clickable(role = Role.Button, onClick = { onOccasionChanged(preset) }),
                shape = RoundedCornerShape(layout.dp(16f)),
                color = if (selected) colors.gold.copy(alpha = 0.24f) else colors.surface,
                border = BorderStroke(layout.dp(1f), if (selected) colors.gold else colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = preset,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }

    OutlinedTextField(
        value = uiState.body,
        onValueChange = onBodyChanged,
        label = { Text("Nội dung bài khấn") },
        minLines = 10,
        modifier = Modifier.fillMaxWidth(),
    )

    Text(
        text = "${uiState.charCount} / ${uiState.maxChars} ký tự",
        style = MaterialTheme.typography.labelSmall,
        color = colors.inkFaint,
    )
}

@Composable
private fun PrayerPreviewCard(
    title: String,
    occasion: String,
    renderedBody: String,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1.2f), colors.gold),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = "Xem trước tự động điền ngày hôm nay",
                style = MaterialTheme.typography.labelSmall,
                color = colors.vermilion,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = occasion,
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkFaint,
            )
            Text(
                text = renderedBody.ifBlank { "(Chưa có nội dung để xem trước)" },
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = layout.sp(19f),
                    lineHeight = layout.sp(32f),
                ),
                color = colors.ink,
            )
        }
    }
}

@Composable
private fun PlaceholderChipsBar(
    onInsert: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.paperShade,
        border = BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Chèn nhanh:",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
                fontWeight = FontWeight.SemiBold,
            )
            PrayerEditUiState.PLACEHOLDER_CHIPS.forEach { chip ->
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = layout.dp(48f), minHeight = layout.dp(44f))
                        .clip(RoundedCornerShape(layout.dp(18f)))
                        .clickable(role = Role.Button, onClick = { onInsert(chip.token) }),
                    shape = RoundedCornerShape(layout.dp(18f)),
                    color = colors.surface,
                    border = BorderStroke(layout.dp(1f), colors.gold),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = chip.labelVi,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.ink,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
