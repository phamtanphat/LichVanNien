package app.lichvannien.ui.quotes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextAlign
import app.lichvannien.data.staticdata.QuoteEntry
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalligraphySheet(
    quote: QuoteEntry,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current
    val author = quote.author?.takeIf { it.isNotBlank() } ?: "Ca dao · Tục ngữ Việt Nam"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = layout.spaceLg, vertical = layout.spaceMd),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Bản Thư Pháp Giấy Dó",
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                fontWeight = FontWeight.Bold,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(layout.cardCornerRadius),
                color = colors.paper,
                border = BorderStroke(layout.dp(2f), colors.gold),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(layout.spaceXl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(layout.spaceLg),
                ) {
                    Text(
                        text = quote.text,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = layout.sp(20f),
                            lineHeight = layout.sp(31f),
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.ink,
                        textAlign = TextAlign.Center,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "— $author",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkFaint,
                        )

                        Surface(
                            shape = RoundedCornerShape(layout.dp(6f)),
                            color = colors.vermilion,
                            modifier = Modifier.size(width = layout.dp(56f), height = layout.dp(28f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "LỊCH VIỆT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.surface,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = layout.spaceLg),
                horizontalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = layout.dp(48f))
                        .clip(RoundedCornerShape(layout.dp(12f)))
                        .clickable(role = Role.Button, onClick = onShare),
                    shape = RoundedCornerShape(layout.dp(12f)),
                    color = colors.vermilion,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Chia sẻ câu nói",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.surface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = layout.dp(48f))
                        .clip(RoundedCornerShape(layout.dp(12f)))
                        .clickable(role = Role.Button, onClick = onDismiss),
                    shape = RoundedCornerShape(layout.dp(12f)),
                    color = colors.paper,
                    border = BorderStroke(layout.dp(1f), colors.divider),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = layout.spaceLg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Đóng",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.ink,
                        )
                    }
                }
            }
        }
    }
}
