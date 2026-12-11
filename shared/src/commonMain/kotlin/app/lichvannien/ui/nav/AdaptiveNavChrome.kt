package app.lichvannien.ui.nav

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun AdaptiveNavChrome(
    selectedTab: TopDestination,
    onSelectTab: (TopDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalLichTheme.current.colors

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper),
    ) {
        val isTablet = maxWidth >= 600.dp
        if (isTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                SideNavRail(
                    selectedTab = selectedTab,
                    onSelectTab = onSelectTab,
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    content()
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content()
                }
                FloatingNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = onSelectTab,
                )
            }
        }
    }
}

@Composable
private fun FloatingNavBar(
    selectedTab: TopDestination,
    onSelectTab: (TopDestination) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.divider.copy(alpha = 0.7f)),
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopDestination.entries.forEach { dest ->
                    val selected = dest == selectedTab
                    NavBarItem(
                        icon = iconFor(dest),
                        label = dest.labelVi,
                        selected = selected,
                        onClick = { onSelectTab(dest) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SideNavRail(
    selectedTab: TopDestination,
    onSelectTab: (TopDestination) -> Unit,
) {
    val colors = LocalLichTheme.current.colors
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(88.dp)
            .background(colors.surface)
            .statusBarsPadding()
            .padding(vertical = 20.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TopDestination.entries.forEach { dest ->
            NavBarItem(
                icon = iconFor(dest),
                label = dest.labelVi,
                selected = dest == selectedTab,
                onClick = { onSelectTab(dest) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun NavBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalLichTheme.current.colors
    val tint = if (selected) colors.vermilion else colors.inkFaint
    val bg = if (selected) colors.vermilion.copy(alpha = 0.10f) else colors.surface.copy(alpha = 0f)

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
        )
    }
}

private fun iconFor(dest: TopDestination): ImageVector = when (dest) {
    TopDestination.Today -> LichIcons.CalendarToday
    TopDestination.Month -> LichIcons.CalendarMonth
    TopDestination.Events -> LichIcons.Events
    TopDestination.Settings -> LichIcons.Settings
}
