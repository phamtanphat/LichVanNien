package app.lichvannien.ui.memory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.platform.rememberVoiceDictationHandle
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun MemoryEditScreen(
    memoryId: String?,
    viewModel: MemoryEditViewModel,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val voiceHandle = rememberVoiceDictationHandle()

    LaunchedEffect(memoryId) { viewModel.load(memoryId) }
    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            viewModel.consumeCompletion()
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
            MemoryEditTopBar(
                isEditing = uiState.isEditing,
                onBack = onBack,
                onSave = viewModel::onSave,
            )

            MemoryTagSelectorRow(
                selectedTag = uiState.selectedTag,
                onSelectTag = viewModel::onSelectTag,
            )

            if (uiState.validationError != null) {
                Text(
                    text = uiState.validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.seal,
                    modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceXs),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
            ) {
                if (uiState.content.isEmpty()) {
                    Text(
                        text = "Ghi nhanh suy nghĩ, giấc mơ hoặc điều biết ơn hôm nay…",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 26.sp),
                        color = colors.inkFaint,
                    )
                }
                BasicTextField(
                    value = uiState.content,
                    onValueChange = viewModel::onContentChanged,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = colors.ink,
                        fontSize = 16.sp,
                        lineHeight = 26.sp,
                    ),
                    cursorBrush = SolidColor(colors.vermilion),
                    modifier = Modifier.fillMaxSize(),
                )
            }

            HorizontalDivider(color = colors.divider)
            MemoryPromptSuggestionBar(
                suggestions = uiState.suggestions,
                onMicClick = {
                    voiceHandle.launch(
                        onResult = viewModel::onVoiceDictationResult,
                        onUnavailable = viewModel::onVoiceDictationUnavailable,
                    )
                },
                onAppendPrompt = viewModel::onAppendPrompt,
            )
        }
    }

    val notice = uiState.statusNotice
    if (notice != null) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissNotice,
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.inkFaint,
            title = { Text("Nhập giọng nói", style = MaterialTheme.typography.titleMedium) },
            text = { Text(notice, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissNotice) {
                    Text("Đóng", color = colors.vermilion)
                }
            },
        )
    }
}

@Composable
private fun MemoryTagSelectorRow(
    selectedTag: MemoryTag,
    onSelectTag: (MemoryTag) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceXs),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        MemoryTag.entries.forEach { tag ->
            val selected = selectedTag == tag
            Surface(
                shape = RoundedCornerShape(layout.pillCornerRadius),
                color = if (selected) colors.vermilion else colors.surface,
                border = BorderStroke(
                    width = layout.borderStrokeWidth,
                    color = if (selected) colors.vermilion else colors.divider,
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(40f))
                    .clip(RoundedCornerShape(layout.pillCornerRadius))
                    .clickable(role = Role.Tab) { onSelectTag(tag) },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = layout.spaceMd),
                ) {
                    Text(
                        text = tag.labelVi,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.surface else colors.ink,
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryPromptSuggestionBar(
    suggestions: List<String>,
    onMicClick: () -> Unit,
    onAppendPrompt: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
    ) {
        Surface(
            shape = CircleShape,
            color = colors.paper,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onMicClick),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = LichIcons.Mic,
                    contentDescription = "Nhập bằng giọng nói",
                    tint = colors.vermilion,
                    modifier = Modifier.size(layout.cornerActionIconSize),
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            suggestions.forEach { prompt ->
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.paper,
                    border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button) { onAppendPrompt(prompt) },
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceSm),
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.ink,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryEditTopBar(
    isEditing: Boolean,
    onBack: () -> Unit,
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
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Surface(
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                modifier = Modifier
                    .size(layout.minTouchTarget)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onBack),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = LichIcons.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = colors.ink,
                        modifier = Modifier.size(layout.cornerActionIconSize),
                    )
                }
            }
            Text(
                text = if (isEditing) "Sửa ký ức" else "Ghi nhanh mới",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
            )
        }

        Surface(
            shape = RoundedCornerShape(layout.pillCornerRadius),
            color = colors.vermilion,
            modifier = Modifier
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .clickable(role = Role.Button, onClick = onSave),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = layout.spaceLg),
            ) {
                Text(
                    text = "Lưu",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.surface,
                )
            }
        }
    }
}
