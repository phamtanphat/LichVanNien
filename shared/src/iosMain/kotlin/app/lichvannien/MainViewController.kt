package app.lichvannien

import androidx.compose.ui.window.ComposeUIViewController
import app.lichvannien.di.initKoin

@Suppress("FunctionName")
fun MainViewController() = ComposeUIViewController {
    initKoin()
    LichVanNienApp()
}
