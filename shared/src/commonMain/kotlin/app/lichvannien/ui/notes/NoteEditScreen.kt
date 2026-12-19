package app.lichvannien.ui.notes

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.domain.note.BlockType
import app.lichvannien.domain.note.InlineStyle
import app.lichvannien.domain.note.RichNote
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun NoteEditScreen(
    date: IsoDate,
    viewModel: NoteEditViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(date) {
        viewModel.loadDate(date)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.saveNow() }
    }

    val annotated = buildRichAnnotatedString(uiState.note, colors.gold.copy(alpha = 0.28f))
    val fieldValue = TextFieldValue(
        annotatedString = annotated,
        selection = TextRange(
            uiState.selectionStart.coerceIn(0, annotated.length),
            uiState.selectionEnd.coerceIn(0, annotated.length),
        ),
    )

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
            NoteEditTopBar(
                uiState = uiState,
                onBack = {
                    viewModel.saveNow()
                    onBack()
                },
                onShare = viewModel::onSharePlainText,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
            ) {
                if (uiState.note.text.isEmpty()) {
                    Text(
                        text = "Viết ghi chú cho ngày ${uiState.date.formatDisplayVi()}…",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 26.sp),
                        color = colors.inkFaint,
                    )
                }
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { next ->
                        viewModel.onTextChanged(
                            newText = next.text,
                            selStart = next.selection.start,
                            selEnd = next.selection.end,
                        )
                    },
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
            FormattingToolbar(
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                onToggleStyle = viewModel::onToggleInlineStyle,
                onToggleBlock = viewModel::onToggleBlockType,
                onUndo = viewModel::onUndo,
                onRedo = viewModel::onRedo,
            )
        }
    }
}

@Composable
private fun NoteEditTopBar(
    uiState: NoteEditUiState,
    onBack: () -> Unit,
    onShare: () -> Unit,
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
            Column {
                Text(
                    text = uiState.date.formatDisplayVi(),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                )
                val lunar = uiState.lunarDate
                val sub = buildString {
                    if (lunar != null) {
                        append("Âm ${lunar.day}/${lunar.month}")
                        append(" · ")
                    }
                    append(uiState.saveStatus.labelVi)
                }
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkFaint,
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .size(layout.minTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onShare),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = LichIcons.Share,
                    contentDescription = "Chia sẻ ghi chú",
                    tint = colors.ink,
                    modifier = Modifier.size(layout.cornerActionIconSize),
                )
            }
        }
    }
}

@Composable
private fun FormattingToolbar(
    canUndo: Boolean,
    canRedo: Boolean,
    onToggleStyle: (InlineStyle) -> Unit,
    onToggleBlock: (BlockType) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToolbarChip("H1") { onToggleBlock(BlockType.H1) }
        ToolbarChip("B") { onToggleStyle(InlineStyle.BOLD) }
        ToolbarChip("I") { onToggleStyle(InlineStyle.ITALIC) }
        ToolbarChip("U") { onToggleStyle(InlineStyle.UNDERLINE) }
        ToolbarChip("Nổi bật") { onToggleStyle(InlineStyle.HIGHLIGHT) }
        ToolbarChip("• Danh sách") { onToggleBlock(BlockType.UL) }
        ToolbarChip("[ ] Việc") { onToggleBlock(BlockType.TODO) }
        ToolbarChip("Hoàn tác", enabled = canUndo, onClick = onUndo)
        ToolbarChip("Làm lại", enabled = canRedo, onClick = onRedo)
    }
}

@Composable
private fun ToolbarChip(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = colors.paper,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = Modifier
            .defaultMinSize(minWidth = layout.dp(44f), minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = layout.spaceSm),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) colors.ink else colors.inkFaint.copy(alpha = 0.45f),
            )
        }
    }
}

private fun buildRichAnnotatedString(
    note: RichNote,
    highlightBg: androidx.compose.ui.graphics.Color,
): AnnotatedString = buildAnnotatedString {
    append(note.text)
    val len = note.text.length
    note.spans.forEach { span ->
        val s = span.start.coerceIn(0, len)
        val e = span.end.coerceIn(0, len)
        if (e > s) {
            val decorations = buildList {
                if (span.underline) add(TextDecoration.Underline)
                if (span.strike) add(TextDecoration.LineThrough)
            }
            addStyle(
                style = SpanStyle(
                    fontWeight = if (span.bold) FontWeight.Bold else null,
                    fontStyle = if (span.italic) FontStyle.Italic else null,
                    textDecoration = if (decorations.isNotEmpty()) TextDecoration.combine(decorations) else null,
                    background = if (span.highlight) highlightBg else androidx.compose.ui.graphics.Color.Unspecified,
                ),
                start = s,
                end = e,
            )
        }
    }
}
