package app.lichvannien.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.data.settings.DarkModePref
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenPersonalProfile: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val isEn = uiState.locale == "en"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = layout.screenHorizontalPadding,
                vertical = layout.spaceLg,
            ),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
                    Text(
                        text = if (isEn) "Settings & Appearance" else "Cài đặt & Giao diện",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink,
                    )
                    Text(
                        text = if (isEn) {
                            "Switch between 49 heritage themes, dark mode, and language instantly."
                        } else {
                            "Đổi nhanh 49 chủ đề lịch truyền thống, chế độ sáng tối và ngôn ngữ tức thì."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkFaint,
                    )
                }
            }

            item(key = "personal-profile-entry") {
                PersonalProfileEntryCard(
                    isEn = isEn,
                    onClick = onOpenPersonalProfile,
                )
            }

            item(key = "signature-themes") {
                SignatureThemesCard(
                    themes = uiState.signatureThemes,
                    activeThemeId = uiState.activeThemeId,
                    isEn = isEn,
                    onSelectTheme = viewModel::onSelectTheme,
                )
            }

            item(key = "theme-gallery") {
                ThemeGalleryCard(
                    allThemesCount = uiState.allThemes.size,
                    filteredThemes = uiState.filteredThemes,
                    activeThemeId = uiState.activeThemeId,
                    searchQuery = uiState.searchQuery,
                    isExpanded = uiState.isGalleryExpanded,
                    isEn = isEn,
                    onSearchQueryChange = viewModel::onSearchQueryChanged,
                    onToggleExpanded = viewModel::onToggleGalleryExpanded,
                    onSelectTheme = viewModel::onSelectTheme,
                )
            }

            item(key = "display-preferences") {
                DisplayPreferencesCard(
                    darkModePref = uiState.darkModePref,
                    locale = uiState.locale,
                    navIdleDim = uiState.navIdleDim,
                    isEn = isEn,
                    onSelectDarkMode = viewModel::onSelectDarkMode,
                    onSelectLocale = viewModel::onSelectLocale,
                    onToggleNavIdleDim = viewModel::onToggleNavIdleDim,
                )
            }

            item(key = "about-licenses") {
                AboutAndLicensesCard(
                    licensesCount = uiState.licenses.size,
                    isEn = isEn,
                    onOpenLicenses = viewModel::onOpenLicenses,
                )
            }

            item(key = "bottom-clearance") {
                Spacer(Modifier.height(layout.bottomOverlayClearance))
            }
        }
    }

    if (uiState.isLicensesOpen) {
        LicensesSheet(
            licenses = uiState.filteredLicenses,
            totalCount = uiState.licenses.size,
            searchQuery = uiState.licenseSearchQuery,
            onSearchQueryChange = viewModel::onLicenseSearchChanged,
            onDismiss = viewModel::onDismissLicenses,
        )
    }
}

@Composable
private fun PersonalProfileEntryCard(
    isEn: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.gold),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.surfaceCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
            ) {
                Text(
                    text = if (isEn) "Personal Birth Profile" else "Hồ sơ ngày sinh cá nhân",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                Text(
                    text = if (isEn) {
                        "Bát Tự, Nạp Âm & Cung Phi Bát Trạch stored locally"
                    } else {
                        "Tự điền Bát Tự, Nạp Âm & Cung Phi cho Xem tuổi, La bàn, Tử Vi"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            }
            Icon(
                imageVector = LichIcons.ChevronRight,
                contentDescription = null,
                tint = colors.vermilion,
                modifier = Modifier.size(layout.dp(20f)),
            )
        }
    }
}

@Composable
private fun SignatureThemesCard(
    themes: List<BuiltinThemeSummary>,
    activeThemeId: String,
    isEn: Boolean,
    onSelectTheme: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    SettingsCardShell(
        title = if (isEn) "Signature Themes" else "Chủ đề tiêu biểu",
        subtitle = if (isEn) "Three core heritage presets" else "3 phong cách lịch đặc trưng",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
            themes.forEach { theme ->
                val selected = theme.id == activeThemeId
                Surface(
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = if (selected) colors.vermilion.copy(alpha = 0.09f) else colors.paper,
                    border = BorderStroke(
                        width = if (selected) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
                        color = if (selected) colors.vermilion else colors.divider.copy(alpha = 0.8f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.cardCornerRadius))
                        .clickable(role = Role.RadioButton) { onSelectTheme(theme.id) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = layout.spaceMd, vertical = layout.spaceMd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
                    ) {
                        ThemeSwatchStrip(theme)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) theme.nameEn else theme.nameVi,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) colors.vermilion else colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (theme.descriptionVi.isNotBlank()) {
                                Text(
                                    text = theme.descriptionVi,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkFaint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (selected) {
                            Text(
                                text = if (isEn) "Active" else "Đang dùng",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.vermilion,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeGalleryCard(
    allThemesCount: Int,
    filteredThemes: List<BuiltinThemeSummary>,
    activeThemeId: String,
    searchQuery: String,
    isExpanded: Boolean,
    isEn: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleExpanded: () -> Unit,
    onSelectTheme: (String) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    SettingsCardShell(
        title = if (isEn) "Theme Gallery ($allThemesCount)" else "Kho chủ đề ($allThemesCount giao diện)",
        subtitle = if (isEn) "Tap any theme to apply live" else "Chạm chủ đề bất kỳ để áp dụng ngay",
    ) {
        Surface(
            shape = RoundedCornerShape(layout.pillCornerRadius),
            color = colors.paper,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .clickable(role = Role.Button, onClick = onToggleExpanded),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = layout.spaceLg),
            ) {
                Text(
                    text = when {
                        isExpanded && isEn -> "Collapse theme gallery"
                        isExpanded -> "Thu gọn kho chủ đề"
                        isEn -> "Browse all $allThemesCount themes"
                        else -> "Mở kho $allThemesCount chủ đề"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.vermilion,
                )
            }
        }

        if (isExpanded) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        if (isEn) "Search themes..." else "Tìm kiếm chủ đề...",
                        color = colors.inkFaint,
                    )
                },
                shape = RoundedCornerShape(layout.cardCornerRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.vermilion,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                filteredThemes.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                    ) {
                        GalleryThemeTile(pair[0], pair[0].id == activeThemeId, isEn, onSelectTheme, Modifier.weight(1f))
                        if (pair.size > 1) {
                            GalleryThemeTile(pair[1], pair[1].id == activeThemeId, isEn, onSelectTheme, Modifier.weight(1f))
                        } else {
                            Box(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryThemeTile(
    theme: BuiltinThemeSummary,
    selected: Boolean,
    isEn: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = if (selected) colors.vermilion.copy(alpha = 0.09f) else colors.paper,
        border = BorderStroke(
            width = if (selected) layout.selectedBorderStrokeWidth else layout.borderStrokeWidth,
            color = if (selected) colors.vermilion else colors.divider.copy(alpha = 0.7f),
        ),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .clickable(role = Role.RadioButton) { onSelect(theme.id) },
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceMd),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            ThemeSwatchStrip(theme)
            Text(
                text = if (isEn) theme.nameEn else theme.nameVi,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (selected) colors.vermilion else colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (theme.isDark) {
                    if (isEn) "Dark" else "Nền tối"
                } else {
                    if (isEn) "Light" else "Nền sáng"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkFaint,
            )
        }
    }
}

@Composable
private fun ThemeSwatchStrip(theme: BuiltinThemeSummary) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val swatches = listOf(
        Color(theme.paperColor),
        Color(theme.surfaceColor),
        Color(theme.vermilionColor),
        Color(theme.inkColor),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(layout.dp(4f))) {
        swatches.forEach { swatchColor ->
            Surface(
                shape = CircleShape,
                color = swatchColor,
                border = BorderStroke(layout.borderStrokeWidth, colors.divider),
                modifier = Modifier.size(layout.dp(16f)),
            ) {}
        }
    }
}

@Composable
private fun DisplayPreferencesCard(
    darkModePref: DarkModePref,
    locale: String,
    navIdleDim: Boolean,
    isEn: Boolean,
    onSelectDarkMode: (DarkModePref) -> Unit,
    onSelectLocale: (String) -> Unit,
    onToggleNavIdleDim: (Boolean) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    SettingsCardShell(
        title = if (isEn) "Display & Language" else "Hiển thị & Ngôn ngữ",
    ) {
        Text(
            text = if (isEn) "Appearance Mode" else "Chế độ Sáng / Tối",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.ink,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .background(colors.paperShade)
                .padding(layout.spaceXs),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            val darkOptions = listOf(
                DarkModePref.SYSTEM to (if (isEn) "System" else "Hệ thống"),
                DarkModePref.LIGHT to (if (isEn) "Light" else "Sáng"),
                DarkModePref.DARK to (if (isEn) "Dark" else "Tối"),
            )
            darkOptions.forEach { (pref, label) ->
                SettingsSegmentOption(
                    label = label,
                    selected = darkModePref == pref,
                    onClick = { onSelectDarkMode(pref) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))

        Text(
            text = if (isEn) "Language" else "Ngôn ngữ",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.ink,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(layout.pillCornerRadius))
                .background(colors.paperShade)
                .padding(layout.spaceXs),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            SettingsSegmentOption(
                label = "Tiếng Việt",
                selected = locale == "vi",
                onClick = { onSelectLocale("vi") },
                modifier = Modifier.weight(1f),
            )
            SettingsSegmentOption(
                label = "English",
                selected = locale == "en",
                onClick = { onSelectLocale("en") },
                modifier = Modifier.weight(1f),
            )
        }

        HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = layout.minTouchTarget),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEn) "Dim navigation bar when idle" else "Thu mờ thanh điều hướng khi rảnh",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = colors.ink,
                )
                Text(
                    text = if (isEn) "Keeps focus on the calendar page" else "Tập trung tối đa vào tờ lịch ngày",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkFaint,
                )
            }
            Switch(
                checked = navIdleDim,
                onCheckedChange = onToggleNavIdleDim,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.paper,
                    checkedTrackColor = colors.vermilion,
                ),
            )
        }
    }
}

@Composable
private fun AboutAndLicensesCard(
    licensesCount: Int,
    isEn: Boolean,
    onOpenLicenses: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    SettingsCardShell(
        title = if (isEn) "About & Licenses" else "Thông tin & Giấy phép",
    ) {
        Surface(
            shape = RoundedCornerShape(layout.cardCornerRadius),
            color = colors.paper,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = layout.minTouchTarget)
                .clip(RoundedCornerShape(layout.cardCornerRadius))
                .clickable(role = Role.Button, onClick = onOpenLicenses),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.spaceMd, vertical = layout.spaceMd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) "Open-source licenses" else "Giấy phép mã nguồn mở",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink,
                    )
                    Text(
                        text = if (isEn) "$licensesCount libraries" else "$licensesCount thư viện mã nguồn mở",
                        style = MaterialTheme.typography.labelSmall,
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
}

@Composable
private fun SettingsSegmentOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = if (selected) colors.surface else Color.Transparent,
        shadowElevation = if (selected) layout.dp(1f) else layout.dp(0f),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = layout.spaceXs)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) colors.ink else colors.inkFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsCardShell(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.85f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkFaint,
                    )
                }
            }
            content()
        }
    }
}
