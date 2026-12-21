package app.lichvannien.ui.loichuc

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import app.lichvannien.data.culture.GreetingEntry
import app.lichvannien.data.culture.GreetingOccasion
import app.lichvannien.data.culture.GreetingTone
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun GreetingsScreen(
    viewModel: GreetingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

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
            GreetingsTopBar(onBack = onBack)

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                label = { Text("Tìm lời chúc, câu đối, đối tượng...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.spaceLg),
            )

            OccasionFilterRow(
                selected = uiState.selectedOccasion,
                onSelect = viewModel::onSelectOccasion,
            )

            ToneFilterRow(
                selected = uiState.selectedTone,
                onSelect = viewModel::onSelectTone,
            )

            if (uiState.copiedNotice != null) {
                Text(
                    text = uiState.copiedNotice.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.jade,
                    modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceXs),
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                items(uiState.greetings, key = { it.id }) { item ->
                    GreetingCard(
                        entry = item,
                        isFavorite = item.id in uiState.favoriteIds,
                        onCopy = {
                            @Suppress("DEPRECATION")
                            clipboard.setText(AnnotatedString(item.text))
                            viewModel.onNotifyCopied()
                        },
                        onShare = { viewModel.onShareGreeting(item) },
                        onToggleFavorite = { viewModel.onToggleFavorite(item.id) },
                    )
                }
                item(key = "greetings_bottom_pad") {
                    Spacer(Modifier.height(layout.dp(32f)))
                }
            }
        }
    }
}

@Composable
private fun GreetingsTopBar(onBack: () -> Unit) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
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
            text = "Kho Lời chúc & Câu đối",
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun OccasionFilterRow(
    selected: GreetingOccasion,
    onSelect: (GreetingOccasion) -> Unit,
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
        GreetingOccasion.entries.forEach { occ ->
            val isSelected = occ == selected
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(36f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(occ) }),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = if (isSelected) colors.vermilion else colors.surface,
                border = if (isSelected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = occ.labelVi,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) colors.surface else colors.ink,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToneFilterRow(
    selected: GreetingTone,
    onSelect: (GreetingTone) -> Unit,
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
        GreetingTone.entries.forEach { tone ->
            val isSelected = tone == selected
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(32f))
                    .clip(RoundedCornerShape(layout.dp(14f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(tone) }),
                shape = RoundedCornerShape(layout.dp(14f)),
                color = if (isSelected) colors.gold.copy(alpha = 0.22f) else colors.paper,
                border = BorderStroke(layout.dp(1f), if (isSelected) colors.gold else colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.dp(4f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tone.labelVi,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun GreetingCard(
    entry: GreetingEntry,
    isFavorite: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = if (entry.isCouplet) layout.dp(1.5f) else layout.dp(1f),
            color = if (entry.isCouplet) colors.gold else colors.divider,
        ),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            horizontalAlignment = if (entry.isCouplet) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            Text(
                text = entry.recipientVi,
                style = MaterialTheme.typography.labelSmall,
                color = colors.vermilion,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = entry.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = if (entry.isCouplet) layout.sp(19f) else layout.sp(16f),
                    lineHeight = if (entry.isCouplet) layout.sp(30f) else layout.sp(25f),
                    fontStyle = if (entry.isCouplet) FontStyle.Italic else FontStyle.Normal,
                    fontWeight = if (entry.isCouplet) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = colors.ink,
                textAlign = if (entry.isCouplet) TextAlign.Center else TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Sao chép",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.vermilion,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(layout.dp(8f)))
                        .clickable(role = Role.Button, onClick = onCopy)
                        .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = LichIcons.Share,
                        contentDescription = "Chia sẻ",
                        tint = colors.inkFaint,
                        modifier = Modifier
                            .size(layout.dp(20f))
                            .clickable(role = Role.Button, onClick = onShare),
                    )
                    Icon(
                        imageVector = if (isFavorite) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                        contentDescription = "Lưu yêu thích",
                        tint = if (isFavorite) colors.vermilion else colors.inkFaint,
                        modifier = Modifier
                            .size(layout.dp(20f))
                            .clickable(role = Role.Button, onClick = onToggleFavorite),
                    )
                }
            }
        }
    }
}
