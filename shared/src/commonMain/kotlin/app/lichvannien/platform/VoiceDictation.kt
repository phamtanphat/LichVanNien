package app.lichvannien.platform

import androidx.compose.runtime.Composable

interface VoiceDictation {
    val isAvailable: Boolean
    fun launch(onResult: (String) -> Unit, onUnavailable: () -> Unit)
}

@Composable
expect fun rememberVoiceDictationHandle(): VoiceDictation
