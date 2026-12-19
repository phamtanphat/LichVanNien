package app.lichvannien.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberVoiceDictationHandle(): VoiceDictation = remember {
    object : VoiceDictation {
        override val isAvailable: Boolean = false
        override fun launch(onResult: (String) -> Unit, onUnavailable: () -> Unit) {
            onUnavailable()
        }
    }
}
