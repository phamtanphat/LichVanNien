package app.lichvannien.ui.nav

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import app.lichvannien.ui.common.LichIcons
import app.lichvannien.ui.layout.LocalAutoLayout
import app.lichvannien.ui.layout.ProvideAutoLayout
import app.lichvannien.ui.theme.LocalLichTheme

@Composable
fun AdaptiveNavChrome(
    selectedTab: TopDestination,
    onSelectTab: (TopDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalLichTheme.current.colors

    ProvideAutoLayout(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper),
    ) { layout ->
        if (layout.useSideNavRail) {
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
    val layout = LocalAutoLayout.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = layout.navBarHorizontalPadding,
                vertical = layout.navBarVerticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(layout.navBarCornerRadius),
            color = colors.surface,
            border = BorderStroke(layout.borderStrokeWidth, colors.divider.copy(alpha = 0.7f)),
            shadowElevation = layout.spaceXs,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = layout.spaceSm, vertical = layout.dp(6f)),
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
    val layout = LocalAutoLayout.current
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(layout.navRailWidth)
            .background(colors.surface)
            .statusBarsPadding()
            .padding(vertical = layout.surfaceCornerRadius, horizontal = layout.spaceSm),
        verticalArrangement = Arrangement.spacedBy(layout.spaceMd),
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
    val layout = LocalAutoLayout.current
    val tint = if (selected) colors.vermilion else colors.inkFaint
    val bg = if (selected) colors.vermilion.copy(alpha = 0.10f) else colors.surface.copy(alpha = 0f)

    Column(
        modifier = modifier
            .defaultMinSize(
                minWidth = layout.minTouchTarget,
                minHeight = layout.minTouchTarget,
            )
            .clip(RoundedCornerShape(layout.navItemCornerRadius))
            .background(bg)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = layout.dp(6f), horizontal = layout.spaceXs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(layout.navItemIconSize),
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
