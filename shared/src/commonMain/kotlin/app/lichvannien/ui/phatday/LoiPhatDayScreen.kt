package app.lichvannien.ui.phatday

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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import app.lichvannien.data.culture.PhapCuVerse
import app.lichvannien.data.culture.UposathaDayInfo
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun LoiPhatDayScreen(
    viewModel: LoiPhatDayViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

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
            LoiPhatDayTopBar(
                onBack = {
                    viewModel.onStopSpeech()
                    onBack()
                },
            )

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                label = { Text("Tìm kệ Pháp Cú theo từ khóa hoặc số kệ...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.spaceLg),
            )

            ChapterFilterRow(
                chapters = uiState.chapters,
                selectedId = uiState.selectedChapterId,
                onSelect = viewModel::onSelectChapter,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                val daily = uiState.verseOfDay
                if (daily != null && uiState.searchQuery.isBlank()) {
                    item(key = "daily_phap_cu") {
                        DailyVerseHeroCard(
                            verse = daily,
                            uposatha = uiState.uposatha,
                            isSpeaking = uiState.isSpeaking,
                            isFavorite = daily.number in uiState.favoriteNumbers,
                            onSpeak = { viewModel.onToggleSpeakVerse(daily) },
                            onShare = { viewModel.onShareVerse(daily) },
                            onToggleFavorite = { viewModel.onToggleFavorite(daily.number) },
                        )
                    }
                }

                items(uiState.verses, key = { it.number }) { verse ->
                    VerseListCard(
                        verse = verse,
                        isFavorite = verse.number in uiState.favoriteNumbers,
                        onSpeak = { viewModel.onToggleSpeakVerse(verse) },
                        onShare = { viewModel.onShareVerse(verse) },
                        onToggleFavorite = { viewModel.onToggleFavorite(verse.number) },
                    )
                }

                item(key = "phatday_bottom_pad") {
                    Spacer(Modifier.height(layout.dp(32f)))
                }
            }
        }
    }
}

@Composable
private fun LoiPhatDayTopBar(onBack: () -> Unit) {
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
                text = "Lời Phật Dạy · Kinh Pháp Cú",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Kệ chiêm nghiệm hằng ngày & lịch Ngày Trai",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun ChapterFilterRow(
    chapters: List<PhapCuChapterChip>,
    selectedId: String,
    onSelect: (String) -> Unit,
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
        chapters.forEach { chip ->
            val selected = chip.id == selectedId
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(36f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(chip.id) }),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = if (selected) colors.vermilion else colors.surface,
                border = if (selected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = chip.labelVi,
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
private fun DailyVerseHeroCard(
    verse: PhapCuVerse,
    uposatha: UposathaDayInfo?,
    isSpeaking: Boolean,
    isFavorite: Boolean,
    onSpeak: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.paperShade,
        border = BorderStroke(layout.dp(1.2f), colors.gold),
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
                Text(
                    text = "Kệ Pháp Cú hôm nay · Số ${verse.number}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.vermilion,
                    fontWeight = FontWeight.Bold,
                )
                if (uposatha?.isUposatha == true && uposatha.labelVi != null) {
                    Surface(
                        shape = RoundedCornerShape(layout.dp(12f)),
                        color = colors.jade.copy(alpha = 0.14f),
                        border = BorderStroke(layout.dp(1f), colors.jade),
                    ) {
                        Text(
                            text = uposatha.labelVi,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.jade,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = layout.spaceSm, vertical = layout.dp(3f)),
                        )
                    }
                }
            }

            Text(
                text = "“${verse.verse}”",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = layout.sp(18f),
                    lineHeight = layout.sp(29f),
                    fontStyle = FontStyle.Italic,
                ),
                color = colors.ink,
            )

            Text(
                text = verse.reflection,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkFaint,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                    modifier = Modifier
                        .clip(RoundedCornerShape(layout.dp(14f)))
                        .clickable(role = Role.Button, onClick = onSpeak)
                        .padding(horizontal = layout.spaceSm, vertical = layout.spaceXs),
                ) {
                    Icon(
                        imageVector = if (isSpeaking) LichIcons.Stop else LichIcons.Play,
                        contentDescription = if (isSpeaking) "Dừng đọc" else "Nghe kệ",
                        tint = colors.vermilion,
                        modifier = Modifier.size(layout.dp(16f)),
                    )
                    Text(
                        text = if (isSpeaking) "Dừng nghe" else "Nghe kệ",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.vermilion,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(layout.spaceMd)) {
                    Icon(
                        imageVector = LichIcons.Share,
                        contentDescription = "Chia sẻ kệ",
                        tint = colors.inkFaint,
                        modifier = Modifier
                            .size(layout.dp(20f))
                            .clickable(role = Role.Button, onClick = onShare),
                    )
                    Icon(
                        imageVector = if (isFavorite) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                        contentDescription = "Lưu kệ yêu thích",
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

@Composable
private fun VerseListCard(
    verse: PhapCuVerse,
    isFavorite: Boolean,
    onSpeak: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${verse.chapterVi} · Kệ ${verse.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.vermilion,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(layout.spaceMd)) {
                    Icon(
                        imageVector = LichIcons.Play,
                        contentDescription = "Nghe kệ",
                        tint = colors.inkFaint,
                        modifier = Modifier
                            .size(layout.dp(18f))
                            .clickable(role = Role.Button, onClick = onSpeak),
                    )
                    Icon(
                        imageVector = LichIcons.Share,
                        contentDescription = "Chia sẻ",
                        tint = colors.inkFaint,
                        modifier = Modifier
                            .size(layout.dp(18f))
                            .clickable(role = Role.Button, onClick = onShare),
                    )
                    Icon(
                        imageVector = if (isFavorite) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                        contentDescription = "Yêu thích",
                        tint = if (isFavorite) colors.vermilion else colors.inkFaint,
                        modifier = Modifier
                            .size(layout.dp(18f))
                            .clickable(role = Role.Button, onClick = onToggleFavorite),
                    )
                }
            }

            Text(
                text = verse.verse,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = layout.sp(16f),
                    lineHeight = layout.sp(26f),
                ),
                color = colors.ink,
            )

            Text(
                text = verse.reflection,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkFaint,
            )
        }
    }
}
