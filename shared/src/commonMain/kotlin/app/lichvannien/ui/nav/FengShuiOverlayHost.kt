package app.lichvannien.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.lichvannien.ui.xemtuoi.XemTuoiScreen
import app.lichvannien.ui.xemtuoi.XemTuoiViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun FengShuiOverlayHost(
    nav: NavOverlayState,
    modifier: Modifier,
) {
    when {
        nav.isXemTuoiOpen -> {
            val viewModel: XemTuoiViewModel = koinViewModel()
            XemTuoiScreen(
                viewModel = viewModel,
                onBack = { nav.isXemTuoiOpen = false },
                modifier = modifier,
            )
        }
    }
}
