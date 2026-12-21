package app.lichvannien.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.lichvannien.ui.chonngay.ChonNgayScreen
import app.lichvannien.ui.chonngay.ChonNgayViewModel
import app.lichvannien.ui.lamnha.LamNhaScreen
import app.lichvannien.ui.lamnha.LamNhaViewModel
import app.lichvannien.ui.xemtuoi.XemTuoiScreen
import app.lichvannien.ui.xemtuoi.XemTuoiViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun FengShuiOverlayHost(
    nav: NavOverlayState,
    modifier: Modifier,
) {
    when {
        nav.isLamNhaOpen -> {
            val viewModel: LamNhaViewModel = koinViewModel()
            LamNhaScreen(
                viewModel = viewModel,
                onBack = { nav.isLamNhaOpen = false },
                onOpenChonNgay = {
                    nav.isLamNhaOpen = false
                    nav.isChonNgayOpen = true
                },
                modifier = modifier,
            )
        }

        nav.isChonNgayOpen -> {
            val viewModel: ChonNgayViewModel = koinViewModel()
            ChonNgayScreen(
                viewModel = viewModel,
                onBack = { nav.isChonNgayOpen = false },
                onOpenDayDetail = { target ->
                    nav.isChonNgayOpen = false
                    nav.dayDetailIso = target.formatIso()
                },
                onCreateEvent = { target ->
                    nav.isChonNgayOpen = false
                    nav.editingEventId = null
                    nav.editingOccurrenceIso = target.formatIso()
                    nav.isEventEditOpen = true
                },
                modifier = modifier,
            )
        }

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
