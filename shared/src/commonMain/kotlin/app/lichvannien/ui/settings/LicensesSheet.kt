package app.lichvannien.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import app.lichvannien.data.staticdata.LicenseEntry
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensesSheet(
    licenses: List<LicenseEntry>,
    totalCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    val layout = LocalAutoLayout.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.ink,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = layout.spaceLg),
            verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(layout.spaceXs)) {
                Text(
                    text = "Giấy phép mã nguồn mở",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                )
                Text(
                    text = "$totalCount thư viện nguồn mở đang được sử dụng",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkFaint,
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = { Text("Tìm thư viện hoặc giấy phép...", color = colors.inkFaint) },
                shape = RoundedCornerShape(layout.cardCornerRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.vermilion,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.ink,
                    unfocusedTextColor = colors.ink,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(bottom = layout.spaceXl),
                verticalArrangement = Arrangement.spacedBy(layout.spaceSm),
            ) {
                items(
                    items = licenses,
                    key = { "${it.id}:${it.version}:${it.platform}" },
                ) { entry ->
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = entry.license,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.jade,
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = if (entry.version.isNotBlank()) "${entry.id}:${entry.version}" else entry.id,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkFaint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
