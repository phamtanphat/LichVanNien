package app.lichvannien.ui.convert

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun ConvertScreen(
    initialDate: IsoDate,
    viewModel: ConvertViewModel,
    onBack: () -> Unit,
    onOpenDayDetail: (IsoDate) -> Unit,
    onOpenInMonth: (IsoDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    LaunchedEffect(initialDate) {
        viewModel.seedFromDate(initialDate)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Sticky Top App Bar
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
                horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surface,
                    border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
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
                    text = "Đổi ngày & Tính ngày",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        HorizontalDivider(color = colors.divider.copy(alpha = 0.7f))

        // Main Scrollable Body
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = layout.contentMaxWidth)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = layout.screenHorizontalPadding,
                        vertical = layout.spaceLg,
                    ),
                verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            ) {
                // 3-Mode Soft Segmented Control
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(layout.pillCornerRadius))
                        .background(colors.paperShade)
                        .padding(layout.spaceXs),
                    horizontalArrangement = Arrangement.spacedBy(layout.spaceXs),
                ) {
                    ConvertMode.entries.forEach { mode ->
                        val selected = uiState.mode == mode
                        Surface(
                            shape = RoundedCornerShape(layout.pillCornerRadius),
                            color = if (selected) colors.surface else Color.Transparent,
                            shadowElevation = if (selected) layout.dp(1f) else layout.dp(0f),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = layout.minTouchTarget)
                                .clip(RoundedCornerShape(layout.pillCornerRadius))
                                .clickable(role = Role.Tab) { viewModel.onSelectMode(mode) },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = layout.spaceXs),
                            ) {
                                Text(
                                    text = mode.labelVi,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) colors.ink else colors.inkFaint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                when (uiState.mode) {
                    ConvertMode.SOLAR_LUNAR -> SolarLunarConvertPane(
                        state = uiState,
                        onStepDay = viewModel::onStepDay,
                        onStepMonth = viewModel::onStepMonth,
                        onStepYear = viewModel::onStepYear,
                        onToggleLeapMonth = viewModel::onToggleLeapMonth,
                        onSwapDirection = viewModel::onSwapDirection,
                        onResetToday = viewModel::onResetToToday,
                        onFixDisableLeapMonth = viewModel::onFixDisableLeapMonth,
                        onFixSelectYearLeapMonth = viewModel::onFixSelectYearLeapMonth,
                        onFixClampDay = viewModel::onFixClampDay,
                        onFixClampYear = viewModel::onFixClampYear,
                        onOpenDayDetail = onOpenDayDetail,
                        onOpenInMonth = onOpenInMonth,
                    )

                    ConvertMode.DATE_DISTANCE -> DateDistancePane(
                        state = uiState,
                        onStepStart = viewModel::onStepDistanceStart,
                        onStepEnd = viewModel::onStepDistanceEnd,
                        onToggleIncludeEnd = viewModel::onToggleIncludeEndDate,
                        onStepAddBase = viewModel::onStepAddBaseDate,
                        onSetAddDelta = viewModel::onSetAddDeltaDays,
                        onOpenDayDetail = onOpenDayDetail,
                    )

                    ConvertMode.SEXAGENARY_YEARS -> SexagenaryLookupPane(
                        state = uiState,
                        onSelectCan = viewModel::onSelectCan,
                        onSelectChi = viewModel::onSelectChi,
                        onSelectYear = { year ->
                            viewModel.onSetYear(year)
                            viewModel.onSelectMode(ConvertMode.SOLAR_LUNAR)
                        },
                    )
                }

                Spacer(Modifier.height(layout.spaceLg))
            }
        }
    }
}
