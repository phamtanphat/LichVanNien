package app.lichvannien.ui.quotes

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import app.lichvannien.data.staticdata.QuoteEntry
import app.lichvannien.domain.culture.QuoteTopicFilter
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun QuotesScreen(
    viewModel: QuotesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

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
            QuotesTopBar(onBack = onBack)

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                label = { Text("Tìm danh ngôn, ca dao, tác giả...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.spaceLg),
            )

            QuoteTopicChipsRow(
                selected = uiState.selectedTopic,
                onSelect = viewModel::onSelectTopic,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                val hero = uiState.dailyQuote
                if (hero != null && uiState.searchQuery.isBlank() && uiState.selectedTopic == QuoteTopicFilter.ALL) {
                    item(key = "hero_daily_quote") {
                        DailyHeroQuoteCard(
                            quote = hero,
                            isFavorite = hero.id in uiState.favoriteIds,
                            onToggleFavorite = { viewModel.onToggleFavorite(hero.id) },
                            onOpenCalligraphy = { viewModel.onOpenCalligraphy(hero) },
                        )
                    }
                }

                items(uiState.quotes, key = { "q_${it.id}" }) { quote ->
                    QuoteItemCard(
                        quote = quote,
                        isFavorite = quote.id in uiState.favoriteIds,
                        onToggleFavorite = { viewModel.onToggleFavorite(quote.id) },
                        onOpenCalligraphy = { viewModel.onOpenCalligraphy(quote) },
                        onShare = { viewModel.onShareQuote(quote) },
                    )
                }

                item(key = "quotes_bottom_pad") {
                    Spacer(Modifier.height(layout.dp(32f)))
                }
            }
        }
    }

    val preview = uiState.calligraphyPreviewQuote
    if (preview != null) {
        CalligraphySheet(
            quote = preview,
            onShare = { viewModel.onShareQuote(preview) },
            onDismiss = { viewModel.onOpenCalligraphy(null) },
        )
    }
}

@Composable
private fun QuotesTopBar(onBack: () -> Unit) {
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
            text = "Danh ngôn & Ca dao Việt",
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun QuoteTopicChipsRow(
    selected: QuoteTopicFilter,
    onSelect: (QuoteTopicFilter) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
    ) {
        QuoteTopicFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(36f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(filter) }),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = if (isSelected) colors.vermilion else colors.surface,
                border = if (isSelected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = filter.labelVi,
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
private fun DailyHeroQuoteCard(
    quote: QuoteEntry,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenCalligraphy: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val author = quote.author?.takeIf { it.isNotBlank() } ?: "Ca dao · Tục ngữ Việt Nam"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1.5f), colors.gold),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = "CÂU NÓI HÔM NAY",
                style = MaterialTheme.typography.labelSmall,
                color = colors.vermilion,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = quote.text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = layout.sp(19f),
                    lineHeight = layout.sp(29f),
                    fontStyle = FontStyle.Italic,
                ),
                color = colors.ink,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "— $author",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                    Text(
                        text = "Xem bản Thư Pháp",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.vermilion,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(layout.dp(8f)))
                            .clickable(role = Role.Button, onClick = onOpenCalligraphy)
                            .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
                    )
                    Icon(
                        imageVector = if (isFavorite) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                        contentDescription = "Lưu yêu thích",
                        tint = if (isFavorite) colors.vermilion else colors.inkFaint,
                        modifier = Modifier
                            .size(layout.dp(24f))
                            .clickable(role = Role.Button, onClick = onToggleFavorite),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteItemCard(
    quote: QuoteEntry,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenCalligraphy: () -> Unit,
    onShare: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val author = quote.author?.takeIf { it.isNotBlank() } ?: "Ca dao · Tục ngữ Việt Nam"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Text(
                text = quote.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = layout.sp(18f),
                    lineHeight = layout.sp(28f),
                    fontStyle = FontStyle.Italic,
                ),
                color = colors.ink,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "— $author",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Thư pháp",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.vermilion,
                        modifier = Modifier
                            .clip(RoundedCornerShape(layout.dp(8f)))
                            .clickable(role = Role.Button, onClick = onOpenCalligraphy)
                            .padding(horizontal = layout.spaceXs, vertical = layout.dp(2f)),
                    )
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
                        contentDescription = "Yêu thích",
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
