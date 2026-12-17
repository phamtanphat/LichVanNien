package app.lichvannien.ui.year

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.drawText
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarYearBannerInfo
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.layout.WindowWidthClass
import app.lichvannien.ui.theme.LocalLichTheme

private val MINI_WEEKDAY_HEADERS = listOf("2", "3", "4", "5", "6", "7", "C")

@Composable
fun YearScreen(
    initialYear: Int,
    viewModel: YearViewModel,
    onBack: () -> Unit,
    onOpenInMonth: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(initialYear) {
        viewModel.openYear(initialYear)
    }

    val columns = when (layout.widthClass) {
        WindowWidthClass.Compact -> 2
        WindowWidthClass.Medium -> 3
        WindowWidthClass.Expanded -> 4
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        YearTopBar(
            year = uiState.selectedYear,
            canChiLabel = uiState.overview.banner.canChi.label,
            canStepPrev = uiState.canStepPrevYear,
            canStepNext = uiState.canStepNextYear,
            showCurrentYearChip = !uiState.isCurrentYear,
            onBack = onBack,
            onPrevYear = viewModel::onPreviousYear,
            onNextYear = viewModel::onNextYear,
            onJumpCurrentYear = viewModel::onJumpCurrentYear,
        )
        HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

        Box(
            modifier = Modifier.fillMaxSize(),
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
                item(key = "banner") {
                    YearSummaryBanner(banner = uiState.overview.banner)
                }

                val rows = uiState.overview.months.chunked(columns)
                rows.forEachIndexed { rowIdx, rowMonths ->
                    item(key = "row-$rowIdx") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                        ) {
                            rowMonths.forEach { mini ->
                                MiniMonthCard(
                                    model = mini,
                                    onClick = { onOpenInMonth(mini.firstDayIso) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - rowMonths.size) {
                                Box(Modifier.weight(1f))
                            }
                        }
                    }
                }

                item(key = "bottom-spacer") {
                    Spacer(Modifier.height(layout.spaceLg))
                }
            }
        }
    }
}

@Composable
private fun YearSummaryBanner(banner: LunarYearBannerInfo) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val leapText = banner.leapMonth?.let { "Nhuận tháng $it Âm" } ?: "Không nhuận"
    val tetText = banner.tetDate?.let {
        "Tết Nguyên Đán: ${it.day.toString().padStart(2, '0')}/${it.month.toString().padStart(2, '0')}/${it.year}"
    } ?: "Tết sang đầu năm kế tiếp"

    Surface(
        shape = RoundedCornerShape(layout.surfaceCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.vermilion.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            Text(
                text = "Năm ${banner.gregorianYear} — ${banner.canChi.label} (${banner.napAm.nameVi})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.vermilion,
            )
            Text(
                text = "Hành ${banner.napAm.element.labelVi} (${banner.napAm.meaningVi}) · $leapText · $tetText",
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = colors.ink,
            )
        }
    }
}

@Composable
private fun MiniMonthCard(
    model: MiniMonthModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val textMeasurer = rememberTextMeasurer()
    val numStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = layout.sp(10f),
        fontFeatureSettings = "tnum",
    )
    val boldStyle = numStyle.copy(fontWeight = FontWeight.Bold)

    Surface(
        shape = RoundedCornerShape(layout.cardCornerRadius),
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.8f)),
        modifier = modifier
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.cardCornerRadius))
            .semantics { contentDescription = "Mở ${model.titleVi} năm ${model.year}" }
            .clickable(role = Role.Button, onClick = onClick),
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
                    text = model.titleVi,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                    maxLines = 1,
                )
                Text(
                    text = model.lunarHintVi,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = layout.sp(10f)),
                    color = colors.inkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Single lightweight Canvas drawing weekday headers + 42 numerals + Tết/holiday dots
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(layout.dp(122f)),
            ) {
                val colW = size.width / 7f
                val rowH = size.height / 7f

                MINI_WEEKDAY_HEADERS.forEachIndexed { col, hdr ->
                    val hdrColor = if (col == 6) colors.vermilion else colors.inkFaint
                    val res = textMeasurer.measure(hdr, style = numStyle.copy(color = hdrColor))
                    drawText(
                        textLayoutResult = res,
                        topLeft = Offset(
                            x = col * colW + (colW - res.size.width) / 2f,
                            y = (rowH - res.size.height) / 2f,
                        ),
                    )
                }

                model.cells.forEachIndexed { idx, cell ->
                    val dayNum = cell.dayOfMonth ?: return@forEachIndexed
                    val col = idx % 7
                    val row = (idx / 7) + 1
                    val cx = col * colW + colW / 2f
                    val cy = row * rowH + rowH / 2f

                    if (cell.isToday) {
                        drawCircle(
                            color = colors.vermilion,
                            radius = minOf(colW, rowH) * 0.44f,
                            center = Offset(cx, cy),
                        )
                    } else if (cell.isTetOrMajorHoliday) {
                        drawCircle(
                            color = colors.vermilion.copy(alpha = 0.14f),
                            radius = minOf(colW, rowH) * 0.42f,
                            center = Offset(cx, cy),
                        )
                    }

                    val textColor = when {
                        cell.isToday -> colors.paper
                        cell.isTetOrMajorHoliday || cell.isSunday -> colors.vermilion
                        else -> colors.ink
                    }
                    val chosenStyle = if (cell.isToday || cell.isTetOrMajorHoliday) boldStyle else numStyle
                    val res = textMeasurer.measure(dayNum.toString(), style = chosenStyle.copy(color = textColor))
                    drawText(
                        textLayoutResult = res,
                        topLeft = Offset(cx - res.size.width / 2f, cy - res.size.height / 2f),
                    )
                }
            }
        }
    }
}

@Composable
private fun YearTopBar(
    year: Int,
    canChiLabel: String,
    canStepPrev: Boolean,
    canStepNext: Boolean,
    showCurrentYearChip: Boolean,
    onBack: () -> Unit,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit,
    onJumpCurrentYear: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.paper),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxWidth()
                .defaultMinSize(minHeight = layout.dp(56f))
                .padding(horizontal = layout.screenHorizontalPadding, vertical = layout.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
        ) {
            YearBarButton(LichIcons.ArrowBack, "Quay lại", onBack)

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                YearBarButton(LichIcons.ChevronLeft, "Năm trước", onPrevYear, enabled = canStepPrev)
                Text(
                    text = "$year — $canChiLabel",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = layout.spaceSm),
                )
                YearBarButton(LichIcons.ChevronRight, "Năm sau", onNextYear, enabled = canStepNext)
            }

            if (showCurrentYearChip) {
                Surface(
                    shape = RoundedCornerShape(layout.pillCornerRadius),
                    color = colors.vermilion,
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.minTouchTarget)
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .clickable(role = Role.Button, onClick = onJumpCurrentYear),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = layout.spaceMd),
                    ) {
                        Text(
                            text = "Năm nay",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.paper,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YearBarButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
        modifier = Modifier
            .size(layout.minTouchTarget)
            .alpha(if (enabled) 1f else 0.38f)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = colors.ink,
                modifier = Modifier.size(layout.cornerActionIconSize),
            )
        }
    }
}
