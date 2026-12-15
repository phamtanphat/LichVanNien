package app.lichvannien.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.core.lunar.FullDayAlmanac
import app.lichvannien.data.db.UserDayItem
import app.lichvannien.data.db.UserItemKind
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

private const val COLLAPSED_STARS_LIMIT = 5

/**
 * Block 4: 12 Trực (Nên/Kỵ) & 28 Mansions (Nhị Thập Bát Tú) with collapsible classical poetry.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrucAndMansionCard(
    almanac: FullDayAlmanac,
    isMansionExpanded: Boolean,
    onToggleMansionExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val trucName = almanac.base.trucAndTaboo.trucName
    val star28 = almanac.base.star28

    AlmanacCardShell(
        title = "Trực & Nhị Thập Bát Tú",
        subtitle = "Trực $trucName",
        modifier = modifier,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
            Text(
                text = "Nên làm",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.jade,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                almanac.suitableActivities.forEach { act ->
                    AlmanacTag(text = act, accent = colors.jade)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
            Text(
                text = "Kiêng kỵ",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.seal,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                almanac.tabooActivities.forEach { act ->
                    AlmanacTag(text = act, accent = colors.seal)
                }
            }
        }

        if (star28 != null) {
            HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))
            val isGoodMansion = star28.verdict.contains("Tốt", ignoreCase = true)
            val verdictColor = if (isGoodMansion) colors.jade else colors.seal

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sao ${star28.name}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.ink,
                    )
                    Text(
                        text = star28.nickname,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                    )
                }
                AlmanacTag(text = star28.verdict, accent = verdictColor)
            }

            if (isMansionExpanded) {
                Surface(
                    shape = RoundedCornerShape(layout.cardCornerRadius),
                    color = colors.paper,
                    border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = star28.body,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = layout.sp(13.5f),
                            lineHeight = layout.sp(22f), // >= 1.5x line height for classical Vietnamese poetry
                        ),
                        color = colors.ink,
                        modifier = Modifier.padding(layout.spaceMd),
                    )
                }
            }

            DisclosureToggleButton(
                label = if (isMansionExpanded) "Thu gọn luận giải" else "Xem luận giải & bài thơ cổ",
                onClick = onToggleMansionExpanded,
            )
        }
    }
}

/**
 * Block 5: Good Stars (Cát Tinh) & Bad Stars (Hung Tinh) 2-column card with collapse beyond 5 items.
 */
@Composable
fun StarsAlmanacCard(
    goodStars: List<String>,
    badStars: List<String>,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val hasOverflow = goodStars.size > COLLAPSED_STARS_LIMIT || badStars.size > COLLAPSED_STARS_LIMIT
    val visibleGood = if (isExpanded) goodStars else goodStars.take(COLLAPSED_STARS_LIMIT)
    val visibleBad = if (isExpanded) badStars else badStars.take(COLLAPSED_STARS_LIMIT)
    val totalCount = goodStars.size + badStars.size

    AlmanacCardShell(
        title = "Cát Tinh & Hung Tinh",
        subtitle = "Ngọc Hạp Thông Thư · ${goodStars.size} sao tốt, ${badStars.size} sao xấu",
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(layout.spaceMd),
            verticalAlignment = Alignment.Top,
        ) {
            StarColumn(
                header = "Sao Tốt (${goodStars.size})",
                items = visibleGood,
                emptyLabel = "Không có sao nổi bật",
                accent = colors.jade,
                modifier = Modifier.weight(1f),
            )
            StarColumn(
                header = "Sao Xấu (${badStars.size})",
                items = visibleBad,
                emptyLabel = "Không có sao hung nổi bật",
                accent = colors.seal,
                modifier = Modifier.weight(1f),
            )
        }

        if (hasOverflow) {
            DisclosureToggleButton(
                label = if (isExpanded) "Thu gọn danh sách sao" else "Xem tất cả ($totalCount sao)",
                onClick = onToggleExpanded,
            )
        }
    }
}

@Composable
private fun StarColumn(
    header: String,
    items: List<String>,
    emptyLabel: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(layout.dp(6f)),
    ) {
        Text(
            text = header,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
        )
        if (items.isEmpty()) {
            Text(
                text = emptyLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkFaint,
            )
        } else {
            items.forEach { star ->
                Text(
                    text = "• $star",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = layout.sp(19f)),
                    color = colors.ink,
                )
            }
        }
    }
}

/**
 * Block 6: Holidays (with pin toggle), local SQLite events/todos/notes, and daily quote.
 */
@Composable
fun HolidaysAndNotesCard(
    almanac: FullDayAlmanac,
    userItems: List<UserDayItem>,
    pinnedHolidayIds: Set<Int>,
    onToggleHolidayPin: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val holidays = almanac.base.holidays
    val quote = almanac.base.quote

    AlmanacCardShell(
        title = "Ngày Lễ & Ghi Chú Trong Ngày",
        modifier = modifier,
    ) {
        if (holidays.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                holidays.forEach { holiday ->
                    val isPinned = holiday.id in pinnedHolidayIds
                    Surface(
                        shape = RoundedCornerShape(layout.cardCornerRadius),
                        color = colors.paper,
                        border = BorderStroke(
                            layout.borderStrokeWidth,
                            if (holiday.isHoliday) colors.vermilion.copy(alpha = 0.4f) else colors.divider.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = layout.spaceMd, end = layout.spaceXs, top = layout.spaceXs, bottom = layout.spaceXs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = holiday.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (holiday.isHoliday) colors.vermilion else colors.ink,
                                )
                                Text(
                                    text = if (holiday.isLunar) "Ngày lễ Âm lịch" else "Ngày lễ Dương lịch",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkFaint,
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(layout.minTouchTarget)
                                    .clip(RoundedCornerShape(layout.cardCornerRadius))
                                    .clickable(role = Role.Checkbox) { onToggleHolidayPin(holiday.id) },
                            ) {
                                Icon(
                                    imageVector = if (isPinned) LichIcons.BookmarkFilled else LichIcons.Bookmark,
                                    contentDescription = if (isPinned) "Bỏ ghim ${holiday.name}" else "Ghim ${holiday.name}",
                                    tint = if (isPinned) colors.vermilion else colors.inkFaint,
                                    modifier = Modifier.size(layout.dp(20f)),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (userItems.isEmpty()) {
            Text(
                text = "Chưa có sự kiện, việc cần làm hay ghi chú nào cho ngày này.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkFaint,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceSm)) {
                userItems.forEach { item ->
                    val kindTag = when (item.kind) {
                        UserItemKind.EVENT -> "Sự kiện"
                        UserItemKind.TODO -> "Việc cần làm"
                        UserItemKind.NOTE -> "Ghi chú"
                    }
                    val kindColor = when (item.kind) {
                        UserItemKind.EVENT -> colors.vermilion
                        UserItemKind.TODO -> colors.gold
                        UserItemKind.NOTE -> colors.jade
                    }
                    Surface(
                        shape = RoundedCornerShape(layout.cardCornerRadius),
                        color = colors.paper,
                        border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(layout.spaceMd),
                            verticalArrangement = Arrangement.spacedBy(layout.dp(3f)),
                        ) {
                            Text(
                                text = kindTag,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = kindColor,
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!item.subtitle.isNullOrBlank()) {
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkFaint,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (quote != null) {
            HorizontalDivider(color = colors.divider.copy(alpha = 0.6f))
            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
                Text(
                    text = "“${quote.text}”",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        lineHeight = layout.sp(22f),
                    ),
                    color = colors.ink,
                )
                if (!quote.author.isNullOrBlank()) {
                    Text(
                        text = "— ${quote.author}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DisclosureToggleButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    Surface(
        shape = RoundedCornerShape(layout.pillCornerRadius),
        color = colors.paper,
        border = BorderStroke(layout.borderStrokeWidth, colors.divider),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = layout.minTouchTarget)
            .clip(RoundedCornerShape(layout.pillCornerRadius))
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = layout.spaceLg, vertical = layout.spaceSm),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.vermilion,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
