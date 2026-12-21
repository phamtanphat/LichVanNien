package app.lichvannien.ui.vante

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import app.lichvannien.platform.KeepScreenAwakeEffect
import app.lichvannien.platform.SpeakerVoiceStatus
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun VanTeScreen(
    viewModel: VanTeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    KeepScreenAwakeEffect(enabled = uiState.keepScreenAwake)

    DisposableEffect(Unit) {
        onDispose {
            viewModel.onStopSpeech()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxSize(),
        ) {
            VanTeTopBar(
                canDecreaseFont = uiState.canDecreaseFont,
                canIncreaseFont = uiState.canIncreaseFont,
                onBack = {
                    viewModel.onStopSpeech()
                    onBack()
                },
                onDecreaseFont = viewModel::onDecreaseFont,
                onIncreaseFont = viewModel::onIncreaseFont,
                onShare = viewModel::onShareActive,
            )

            OrationTabStrip(
                titles = uiState.orations.map { it.title },
                selectedIndex = uiState.selectedIndex,
                onSelect = viewModel::onSelectOration,
            )

            if (uiState.voiceStatus == SpeakerVoiceStatus.MISSING_VIETNAMESE_PACK) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = layout.spaceLg, vertical = layout.spaceXs),
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = colors.paperShade,
                    border = BorderStroke(layout.dp(1f), colors.seal),
                ) {
                    Text(
                        text = "Thiết bị chưa cài gói giọng đọc tiếng Việt (vi-VN). Bạn vẫn có thể đọc trực tiếp văn bản bên dưới.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.ink,
                        modifier = Modifier.padding(layout.spaceMd),
                    )
                }
            }

            val active = uiState.activeOration
            if (active != null) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
                ) {
                    Text(
                        text = active.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.ink,
                        fontWeight = FontWeight.Bold,
                    )

                    active.stanzas.forEachIndexed { idx, stanza ->
                        StanzaCard(
                            text = stanza,
                            fontSizeSp = uiState.fontSizeSp.toFloat(),
                            isHighlighted = uiState.activeStanzaIndex == idx,
                            onTapToSpeak = { viewModel.onTogglePlay(startIndex = idx) },
                        )
                    }

                    if (active.notes.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(layout.cardCornerRadius),
                            color = colors.paperShade,
                            border = BorderStroke(layout.dp(1f), colors.gold),
                        ) {
                            Column(
                                modifier = Modifier.padding(layout.spaceLg),
                                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                            ) {
                                Text(
                                    text = "Chú thích cổ truyền",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.vermilion,
                                    fontWeight = FontWeight.Bold,
                                )
                                active.notes.forEachIndexed { nIdx, note ->
                                    Text(
                                        text = "[${nIdx + 1}] $note",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.ink,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(layout.dp(24f)))
                }
            } else {
                Spacer(Modifier.weight(1f))
            }

            TtsPlayerBar(
                isSpeaking = uiState.isSpeaking,
                speechRate = uiState.speechRate,
                onTogglePlay = { viewModel.onTogglePlay(0) },
                onStop = viewModel::onStopSpeech,
                onSelectRate = viewModel::onSelectSpeechRate,
            )
        }
    }
}

@Composable
private fun VanTeTopBar(
    canDecreaseFont: Boolean,
    canIncreaseFont: Boolean,
    onBack: () -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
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
                text = "Văn tế cổ truyền",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            VanTeMiniChip(label = "A-", enabled = canDecreaseFont, onClick = onDecreaseFont)
            VanTeMiniChip(label = "A+", enabled = canIncreaseFont, onClick = onIncreaseFont)
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = layout.dp(40f), minHeight = layout.dp(40f))
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onShare),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LichIcons.Share,
                    contentDescription = "Chia sẻ văn tế",
                    tint = colors.ink,
                    modifier = Modifier.size(layout.dp(20f)),
                )
            }
        }
    }
}

@Composable
private fun OrationTabStrip(
    titles: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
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
        titles.forEachIndexed { idx, title ->
            val selected = idx == selectedIndex
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(38f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(idx) }),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = if (selected) colors.vermilion else colors.surface,
                border = if (selected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = title.removePrefix("Văn tế (hoặc khấn) ").replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.surface else colors.ink,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun StanzaCard(
    text: String,
    fontSizeSp: Float,
    isHighlighted: Boolean,
    onTapToSpeak: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val bgColor = if (isHighlighted) colors.gold.copy(alpha = 0.10f) else colors.surface

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onTapToSpeak),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = bgColor,
        border = BorderStroke(
            width = layout.dp(1f),
            color = if (isHighlighted) colors.gold else colors.divider,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            if (isHighlighted) {
                Box(
                    modifier = Modifier
                        .width(layout.dp(2f))
                        .fillMaxHeight()
                        .background(colors.gold),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = layout.sp(fontSizeSp),
                    lineHeight = layout.sp(fontSizeSp * 1.7f),
                ),
                color = colors.ink,
                modifier = Modifier.padding(layout.spaceLg),
            )
        }
    }
}

@Composable
private fun TtsPlayerBar(
    isSpeaking: Boolean,
    speechRate: Float,
    onTogglePlay: () -> Unit,
    onStop: () -> Unit,
    onSelectRate: (Float) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
        border = BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = layout.dp(48f), minHeight = layout.dp(48f))
                        .clip(RoundedCornerShape(layout.dp(24f)))
                        .clickable(role = Role.Button, onClick = onTogglePlay),
                    shape = RoundedCornerShape(layout.dp(24f)),
                    color = colors.vermilion,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) LichIcons.Stop else LichIcons.Play,
                            contentDescription = if (isSpeaking) "Dừng đọc" else "Đọc văn tế",
                            tint = colors.surface,
                            modifier = Modifier.size(layout.dp(18f)),
                        )
                        Text(
                            text = if (isSpeaking) "Dừng đọc" else "Đọc văn tế",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.surface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (isSpeaking) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = layout.dp(48f), minHeight = layout.dp(48f))
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onStop),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LichIcons.Stop,
                            contentDescription = "Dừng hẳn",
                            tint = colors.ink,
                            modifier = Modifier.size(layout.dp(18f)),
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VanTeUiState.CADENCE_RATES.forEach { rate ->
                    val selected = rate == speechRate
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minWidth = layout.dp(44f), minHeight = layout.dp(36f))
                            .clip(RoundedCornerShape(layout.dp(12f)))
                            .clickable(role = Role.Tab, onClick = { onSelectRate(rate) }),
                        shape = RoundedCornerShape(layout.dp(12f)),
                        color = if (selected) colors.gold.copy(alpha = 0.24f) else colors.paper,
                        border = BorderStroke(layout.dp(1f), if (selected) colors.gold else colors.divider),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = layout.spaceSm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${rate}x",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.ink,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VanTeMiniChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = layout.dp(40f), minHeight = layout.dp(34f))
            .clip(RoundedCornerShape(layout.dp(10f)))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(layout.dp(10f)),
        color = colors.surface,
        border = BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = layout.spaceSm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) colors.ink else colors.inkFaint,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
