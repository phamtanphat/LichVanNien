package app.lichvannien.ui.kienthuc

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.data.culture.KnowledgeArticle
import app.lichvannien.data.culture.KnowledgeTopic
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun KnowledgeScreen(
    viewModel: KnowledgeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val openArticle = uiState.selectedArticle

    BackHandler(enabled = openArticle != null) {
        viewModel.onCloseArticle()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (openArticle != null) {
            KnowledgeArticleReader(
                article = openArticle,
                isBookmarked = openArticle.id in uiState.bookmarkedIds,
                bodyFontSp = uiState.bodyFontSp,
                canDecreaseFont = uiState.canDecreaseFont,
                canIncreaseFont = uiState.canIncreaseFont,
                onBackToCatalog = viewModel::onCloseArticle,
                onDecreaseFont = viewModel::onDecreaseFont,
                onIncreaseFont = viewModel::onIncreaseFont,
                onToggleBookmark = { viewModel.onToggleBookmark(openArticle.id) },
                onShare = { viewModel.onShareArticle(openArticle) },
            )
        } else {
            KnowledgeCatalogContent(
                uiState = uiState,
                onBack = onBack,
                onSearchQueryChanged = viewModel::onSearchQueryChanged,
                onSelectTopic = viewModel::onSelectTopic,
                onOpenArticle = viewModel::onOpenArticle,
                onToggleBookmark = viewModel::onToggleBookmark,
            )
        }
    }
}

@Composable
private fun KnowledgeCatalogContent(
    uiState: KnowledgeUiState,
    onBack: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onSelectTopic: (KnowledgeTopic) -> Unit,
    onOpenArticle: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(
        modifier = Modifier
            .widthIn(max = layout.contentMaxWidth)
            .fillMaxSize(),
    ) {
        KnowledgeTopBar(onBack = onBack)

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChanged,
            label = { Text("Tìm kiến thức tiết khí, tháng nhuận, can chi...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceLg),
        )

        TopicFilterRow(
            selected = uiState.selectedTopic,
            onSelect = onSelectTopic,
        )

        if (!uiState.isLoading && uiState.articles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(layout.spaceXl),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (uiState.selectedTopic == KnowledgeTopic.BOOKMARKS) {
                        "Chưa có bài viết đã lưu. Hãy mở bài viết và chạm biểu tượng đánh dấu."
                    } else {
                        "Không tìm thấy bài viết phù hợp với từ khóa."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkFaint,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                items(uiState.articles, key = { it.id }) { article ->
                    KnowledgeArticleCard(
                        article = article,
                        isBookmarked = article.id in uiState.bookmarkedIds,
                        onOpen = { onOpenArticle(article.id) },
                        onToggleBookmark = { onToggleBookmark(article.id) },
                    )
                }
                item(key = "knowledge_bottom_pad") {
                    Spacer(Modifier.height(layout.dp(32f)))
                }
            }
        }
    }
}

@Composable
private fun KnowledgeTopBar(onBack: () -> Unit) {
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
        Column {
            Text(
                text = "Kiến thức Lịch & Văn hóa",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Thiên văn lịch pháp · 24 Tiết khí · Phong tục Việt",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun TopicFilterRow(
    selected: KnowledgeTopic,
    onSelect: (KnowledgeTopic) -> Unit,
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
        KnowledgeTopic.entries.forEach { topic ->
            val isSelected = topic == selected
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(36f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(topic) }),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = if (isSelected) colors.vermilion else colors.surface,
                border = if (isSelected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = topic.labelVi,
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
private fun KnowledgeArticleCard(
    article: KnowledgeArticle,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onOpen),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.dp(1f), colors.divider),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = KnowledgeTopic.labelForCode(article.topic),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.vermilion,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        shape = RoundedCornerShape(layout.dp(10f)),
                        color = colors.paperShade,
                    ) {
                        Text(
                            text = "${article.readingMinutes} phút đọc",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkFaint,
                            modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(2f)),
                        )
                    }
                }

                Icon(
                    imageVector = if (isBookmarked) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                    contentDescription = "Lưu bài viết",
                    tint = if (isBookmarked) colors.vermilion else colors.inkFaint,
                    modifier = Modifier
                        .size(layout.dp(20f))
                        .clickable(role = Role.Button, onClick = onToggleBookmark),
                )
            }

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkFaint,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun KnowledgeArticleReader(
    article: KnowledgeArticle,
    isBookmarked: Boolean,
    bodyFontSp: Float,
    canDecreaseFont: Boolean,
    canIncreaseFont: Boolean,
    onBackToCatalog: () -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val readerMaxColumnWidth = layout.dp(620f)
    val lineHeightSp = bodyFontSp * 1.65f

    Column(
        modifier = Modifier
            .widthIn(max = readerMaxColumnWidth)
            .fillMaxSize(),
    ) {
        ReaderToolbar(
            isBookmarked = isBookmarked,
            canDecreaseFont = canDecreaseFont,
            canIncreaseFont = canIncreaseFont,
            onBack = onBackToCatalog,
            onDecreaseFont = onDecreaseFont,
            onIncreaseFont = onIncreaseFont,
            onToggleBookmark = onToggleBookmark,
            onShare = onShare,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
            verticalArrangement = Arrangement.spacedBy(layout.spaceLg),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = KnowledgeTopic.labelForCode(article.topic),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.vermilion,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "· ${article.readingMinutes} phút đọc",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkFaint,
                )
            }

            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(layout.cardCornerRadius),
                color = colors.surface,
                border = BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = layout.sp(bodyFontSp),
                        lineHeight = layout.sp(lineHeightSp),
                    ),
                    color = colors.ink,
                    modifier = Modifier.padding(layout.spaceMd),
                )
            }

            article.sections.forEach { section ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    Text(
                        text = section.heading,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = layout.sp(bodyFontSp + 2f),
                        ),
                        color = colors.ink,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = section.body,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = layout.sp(bodyFontSp),
                            lineHeight = layout.sp(lineHeightSp),
                        ),
                        color = colors.ink,
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(layout.cardCornerRadius),
                color = colors.paperShade,
                border = BorderStroke(layout.dp(1.2f), colors.gold),
            ) {
                Column(
                    modifier = Modifier.padding(layout.spaceLg),
                    verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
                ) {
                    Text(
                        text = "Điểm cốt lõi",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.vermilion,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = article.keyTakeaway,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = layout.sp(bodyFontSp),
                            lineHeight = layout.sp(lineHeightSp),
                        ),
                        color = colors.ink,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(Modifier.height(layout.dp(32f)))
        }
    }
}

@Composable
private fun ReaderToolbar(
    isBookmarked: Boolean,
    canDecreaseFont: Boolean,
    canIncreaseFont: Boolean,
    onBack: () -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
            modifier = Modifier
                .clip(RoundedCornerShape(layout.dp(18f)))
                .clickable(role = Role.Button, onClick = onBack)
                .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
        ) {
            Icon(
                imageVector = LichIcons.ArrowBack,
                contentDescription = "Quay lại danh mục",
                tint = colors.ink,
                modifier = Modifier.size(layout.dp(20f)),
            )
            Text(
                text = "Danh mục",
                style = MaterialTheme.typography.labelLarge,
                color = colors.ink,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            FontStepButton(
                label = "A-",
                enabled = canDecreaseFont,
                onClick = onDecreaseFont,
            )
            FontStepButton(
                label = "A+",
                enabled = canIncreaseFont,
                onClick = onIncreaseFont,
            )
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = layout.dp(38f), minHeight = layout.dp(38f))
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onToggleBookmark),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isBookmarked) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                    contentDescription = "Đánh dấu bài viết",
                    tint = if (isBookmarked) colors.vermilion else colors.ink,
                    modifier = Modifier.size(layout.dp(20f)),
                )
            }
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = layout.dp(38f), minHeight = layout.dp(38f))
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onShare),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LichIcons.Share,
                    contentDescription = "Chia sẻ bài viết",
                    tint = colors.ink,
                    modifier = Modifier.size(layout.dp(20f)),
                )
            }
        }
    }
}

@Composable
private fun FontStepButton(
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
            modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(4f)),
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
