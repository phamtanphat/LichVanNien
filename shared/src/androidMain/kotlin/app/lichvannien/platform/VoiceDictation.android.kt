package app.lichvannien.platform

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberVoiceDictationHandle(): VoiceDictation {
    val context = LocalContext.current
    var pendingCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }

    val speechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Đọc nội dung ghi nhanh…")
        }
    }
    val available = remember(context) {
        speechIntent.resolveActivity(context.packageManager) != null
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = matches?.firstOrNull()?.trim()
            if (!text.isNullOrEmpty()) {
                pendingCallback?.invoke(text)
            }
        }
        pendingCallback = null
    }

    return remember(available, launcher) {
        object : VoiceDictation {
            override val isAvailable: Boolean = available

            override fun launch(onResult: (String) -> Unit, onUnavailable: () -> Unit) {
                if (!available) {
                    onUnavailable()
                    return
                }
                pendingCallback = onResult
                runCatching { launcher.launch(speechIntent) }
                    .onFailure {
                        pendingCallback = null
                        onUnavailable()
                    }
            }
        }
    }
}
