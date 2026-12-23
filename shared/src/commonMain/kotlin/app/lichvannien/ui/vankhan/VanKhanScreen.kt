package app.lichvannien.ui.vankhan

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import app.lichvannien.data.culture.PrayerItem
import app.lichvannien.platform.KeepScreenAwakeEffect
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun VanKhanScreen(
    viewModel: VanKhanViewModel,
    onBack: () -> Unit,
    initialPrayerId: String? = null,
    onOpenPrayerEdit: ((prayerId: String?, templateBuiltinId: String?) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val openPrayer = uiState.selectedPrayer

    LaunchedEffect(initialPrayerId, uiState.isLoading) {
        if (!uiState.isLoading && !initialPrayerId.isNullOrBlank()) {
            viewModel.onOpenPrayer(initialPrayerId)
        }
    }

    BackHandler(enabled = openPrayer != null) {
        viewModel.onClosePrayer()
    }

    KeepScreenAwakeEffect(
        enabled = openPrayer != null && uiState.prefs.keepScreenAwake,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (openPrayer != null) {
            VanKhanReaderContent(
                prayer = openPrayer,
                uiState = uiState,
                renderedBody = viewModel.renderActiveBody(openPrayer, uiState.selectedPartIndex),
                onBackToCatalog = viewModel::onClosePrayer,
                onSelectPart = viewModel::onSelectPart,
                onDecreaseFont = viewModel::onDecreaseFont,
                onIncreaseFont = viewModel::onIncreaseFont,
                onToggleKeepAwake = viewModel::onToggleKeepAwake,
                onToggleAutoFill = viewModel::onToggleAutoFill,
                onOpenHousehold = viewModel::onOpenHouseholdDialog,
                onShare = { viewModel.onSharePrayer(openPrayer, uiState.selectedPartIndex) },
                onOpenEditOrClone = onOpenPrayerEdit?.let { callback ->
                    {
                        if (openPrayer.isCustom) {
                            callback(openPrayer.id, null)
                        } else {
                            callback(null, openPrayer.id)
                        }
                    }
                },
            )
        } else {
            VanKhanCatalogContent(
                uiState = uiState,
                onBack = onBack,
                onSearchChanged = viewModel::onSearchQueryChanged,
                onSelectCategory = viewModel::onSelectCategory,
                onOpenPrayer = viewModel::onOpenPrayer,
                onOpenHousehold = viewModel::onOpenHouseholdDialog,
                onCreateCustom = onOpenPrayerEdit?.let { callback -> { callback(null, null) } },
            )
        }
    }

    if (uiState.isHouseholdDialogOpen) {
        HouseholdInfoDialog(
            initialName = uiState.prefs.householdName,
            initialAddress = uiState.prefs.householdAddress,
            onDismiss = viewModel::onDismissHouseholdDialog,
            onSave = viewModel::onSaveHouseholdInfo,
        )
    }
}

@Composable
private fun VanKhanCatalogContent(
    uiState: VanKhanUiState,
    onBack: () -> Unit,
    onSearchChanged: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenPrayer: (String) -> Unit,
    onOpenHousehold: () -> Unit,
    onCreateCustom: (() -> Unit)?,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(
        modifier = Modifier
            .widthIn(max = layout.contentMaxWidth)
            .fillMaxSize(),
    ) {
        VanKhanTopBar(
            onBack = onBack,
            onCreateCustom = onCreateCustom,
        )

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChanged,
            label = { Text("Tìm văn khấn Mùng 1, Rằm, Giao thừa, Nhập trạch...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceLg),
        )

        CategoryFilterRow(
            categories = uiState.categories,
            selectedId = uiState.selectedCategoryId,
            onSelect = onSelectCategory,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = layout.spaceLg, vertical = layout.spaceSm),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            item(key = "ritual_today_banner") {
                RitualTodayBanner(
                    todaySummary = uiState.todayRitualSummary,
                    householdName = uiState.prefs.householdName,
                    recommended = uiState.recommendedToday,
                    onOpenHousehold = onOpenHousehold,
                    onOpenRecommended = { uiState.recommendedToday?.let { onOpenPrayer(it.id) } },
                )
            }

            if (!uiState.isLoading && uiState.prayers.isEmpty()) {
                item(key = "empty_prayers") {
                    Text(
                        text = "Chưa có bài văn khấn trong mục này.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkFaint,
                        modifier = Modifier.padding(vertical = layout.spaceLg),
                    )
                }
            } else {
                items(uiState.prayers, key = { "${it.isCustom}:${it.id}" }) { item ->
                    PrayerCatalogCard(
                        item = item,
                        onClick = { onOpenPrayer(item.id) },
                    )
                }
            }

            item(key = "vankhan_bottom_pad") {
                Spacer(Modifier.height(layout.dp(32f)))
            }
        }
    }
}

@Composable
private fun VanKhanTopBar(
    onBack: () -> Unit,
    onCreateCustom: (() -> Unit)?,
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
                text = "Văn khấn cổ truyền",
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )
        }

        if (onCreateCustom != null) {
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(38f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Button, onClick = onCreateCustom),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = colors.vermilion,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                ) {
                    Icon(
                        imageVector = LichIcons.Plus,
                        contentDescription = null,
                        tint = colors.surface,
                        modifier = Modifier.size(layout.dp(16f)),
                    )
                    Text(
                        text = "Tạo bài khấn",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.surface,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<PrayerCategoryChip>,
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
        categories.forEach { cat ->
            val isSelected = cat.id == selectedId
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = layout.dp(36f))
                    .clip(RoundedCornerShape(layout.dp(18f)))
                    .clickable(role = Role.Tab, onClick = { onSelect(cat.id) }),
                shape = RoundedCornerShape(layout.dp(18f)),
                color = if (isSelected) colors.vermilion else colors.surface,
                border = if (isSelected) null else BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = cat.labelVi,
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
private fun RitualTodayBanner(
    todaySummary: String,
    householdName: String,
    recommended: PrayerItem?,
    onOpenHousehold: () -> Unit,
    onOpenRecommended: () -> Unit,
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
            Text(
                text = "Tự động điền ngày Âm lịch hôm nay",
                style = MaterialTheme.typography.labelSmall,
                color = colors.vermilion,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = todaySummary,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (householdName.isBlank()) {
                        "Điền sẵn tên tín chủ & địa chỉ gia đình"
                    } else {
                        "Tín chủ: $householdName"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.vermilion,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(layout.dp(8f)))
                        .clickable(role = Role.Button, onClick = onOpenHousehold)
                        .padding(vertical = layout.spaceXs),
                )
                if (recommended != null) {
                    Text(
                        text = "Mở: ${recommended.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.jade,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(layout.dp(8f)))
                            .clickable(role = Role.Button, onClick = onOpenRecommended)
                            .padding(vertical = layout.spaceXs),
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerCatalogCard(
    item: PrayerItem,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = layout.dp(1f),
            color = if (item.isCustom) colors.gold else colors.divider,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
            ) {
                Text(
                    text = item.categoryLabelVi,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isCustom) colors.jade else colors.vermilion,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.occasionVi,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
            Icon(
                imageVector = LichIcons.ChevronRight,
                contentDescription = null,
                tint = colors.inkFaint,
                modifier = Modifier.size(layout.dp(20f)),
            )
        }
    }
}

@Composable
private fun VanKhanReaderContent(
    prayer: PrayerItem,
    uiState: VanKhanUiState,
    renderedBody: String,
    onBackToCatalog: () -> Unit,
    onSelectPart: (Int) -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onToggleKeepAwake: (Boolean) -> Unit,
    onToggleAutoFill: (Boolean) -> Unit,
    onOpenHousehold: () -> Unit,
    onShare: () -> Unit,
    onOpenEditOrClone: (() -> Unit)?,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val fontSp = uiState.prefs.fontSizeSp.toFloat()
    val lineHeightSp = fontSp * 1.7f

    Column(
        modifier = Modifier
            .widthIn(max = layout.dp(660f))
            .fillMaxSize(),
    ) {
        ReaderHeaderBar(
            canDecrease = uiState.canDecreaseFont,
            canIncrease = uiState.canIncreaseFont,
            onBack = onBackToCatalog,
            onDecreaseFont = onDecreaseFont,
            onIncreaseFont = onIncreaseFont,
            onShare = onShare,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Text(
                text = "${prayer.categoryLabelVi} · ${prayer.occasionVi}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.vermilion,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = prayer.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )

            ReaderControlsStrip(
                keepAwake = uiState.prefs.keepScreenAwake,
                autoFill = uiState.prefs.autoFillEnabled,
                onToggleKeepAwake = onToggleKeepAwake,
                onToggleAutoFill = onToggleAutoFill,
                onOpenHousehold = onOpenHousehold,
                editButtonLabel = if (prayer.isCustom) "Sửa bài khấn" else "Tùy chỉnh bản sao",
                onOpenEditOrClone = onOpenEditOrClone,
            )

            if (prayer.parts.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                ) {
                    prayer.parts.forEachIndexed { index, part ->
                        val selected = index == uiState.selectedPartIndex
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = layout.dp(38f))
                                .clip(RoundedCornerShape(layout.dp(18f)))
                                .clickable(role = Role.Tab, onClick = { onSelectPart(index) }),
                            shape = RoundedCornerShape(layout.dp(18f)),
                            color = if (selected) colors.vermilion else colors.surface,
                            border = if (selected) null else BorderStroke(layout.dp(1f), colors.divider),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = layout.spaceMd, vertical = layout.spaceXs),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = part.labelVi ?: "Phần ${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.surface else colors.ink,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(layout.cardCornerRadius),
                color = colors.surface,
                border = BorderStroke(layout.dp(1f), colors.divider),
            ) {
                Text(
                    text = renderedBody,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = layout.sp(fontSp),
                        lineHeight = layout.sp(lineHeightSp),
                    ),
                    color = colors.ink,
                    modifier = Modifier.padding(layout.spaceLg),
                )
            }

            if (prayer.notes.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = colors.paperShade,
                    border = BorderStroke(layout.dp(1f), colors.gold),
                ) {
                    Column(
                        modifier = Modifier.padding(layout.spaceMd),
                        verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
                    ) {
                        Text(
                            text = "Lưu ý nghi lễ",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.vermilion,
                            fontWeight = FontWeight.Bold,
                        )
                        prayer.notes.forEach { note ->
                            Text(
                                text = "• $note",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(layout.dp(40f)))
        }
    }
}

@Composable
private fun ReaderHeaderBar(
    canDecrease: Boolean,
    canIncrease: Boolean,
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
                text = "Danh sách",
                style = MaterialTheme.typography.labelLarge,
                color = colors.ink,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
        ) {
            ReaderPillButton(label = "A-", enabled = canDecrease, onClick = onDecreaseFont)
            ReaderPillButton(label = "A+", enabled = canIncrease, onClick = onIncreaseFont)
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = layout.dp(40f), minHeight = layout.dp(40f))
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onShare),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LichIcons.Share,
                    contentDescription = "Chia sẻ bài khấn",
                    tint = colors.ink,
                    modifier = Modifier.size(layout.dp(20f)),
                )
            }
        }
    }
}

@Composable
private fun ReaderControlsStrip(
    keepAwake: Boolean,
    autoFill: Boolean,
    onToggleKeepAwake: (Boolean) -> Unit,
    onToggleAutoFill: (Boolean) -> Unit,
    onOpenHousehold: () -> Unit,
    editButtonLabel: String,
    onOpenEditOrClone: (() -> Unit)?,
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
            modifier = Modifier.padding(layout.spaceMd),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Giữ sáng màn hình khi hành lễ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
                Switch(
                    checked = keepAwake,
                    onCheckedChange = onToggleKeepAwake,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.paper,
                        checkedTrackColor = colors.vermilion,
                    ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tự điền ngày Can Chi & tín chủ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink,
                )
                Switch(
                    checked = autoFill,
                    onCheckedChange = onToggleAutoFill,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.paper,
                        checkedTrackColor = colors.vermilion,
                    ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Cập nhật tín chủ",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.vermilion,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(layout.dp(8f)))
                        .clickable(role = Role.Button, onClick = onOpenHousehold)
                        .padding(vertical = layout.spaceXs),
                )
                if (onOpenEditOrClone != null) {
                    Text(
                        text = editButtonLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.jade,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(layout.dp(8f)))
                            .clickable(role = Role.Button, onClick = onOpenEditOrClone)
                            .padding(vertical = layout.spaceXs),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderPillButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = layout.dp(42f), minHeight = layout.dp(36f))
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

@Composable
private fun HouseholdInfoDialog(
    initialName: String,
    initialAddress: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var address by remember(initialAddress) { mutableStateOf(initialAddress) }
    val layout = LocalAutoLayout.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thông tin tín chủ (lưu trên thiết bị)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Họ tên tín chủ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Địa chỉ ngụ tại") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, address) }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        },
    )
}
