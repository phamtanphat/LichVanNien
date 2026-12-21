package app.lichvannien.platform

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private var speakerAppContext: Context? = null

fun initPlatformSpeaker(context: Context) {
    speakerAppContext = context.applicationContext
}

actual fun createPlatformSpeaker(): PlatformSpeaker = AndroidPlatformSpeaker()

private class AndroidPlatformSpeaker : PlatformSpeaker {

    private val _state = MutableStateFlow(SpeakerState())
    override val state: StateFlow<SpeakerState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingRequest: PendingSpeech? = null

    private data class PendingSpeech(
        val stanzas: List<String>,
        val speechRate: Float,
        val startIndex: Int,
    )

    override fun speakStanzas(stanzas: List<String>, speechRate: Float, startIndex: Int) {
        if (stanzas.isEmpty()) return
        val ctx = speakerAppContext
        if (ctx == null) {
            _state.update { it.copy(voiceStatus = SpeakerVoiceStatus.UNAVAILABLE, isSpeaking = false) }
            return
        }
        val engine = tts
        if (engine == null) {
            pendingRequest = PendingSpeech(stanzas, speechRate, startIndex)
            tts = TextToSpeech(ctx) { status ->
                onEngineReady(status)
            }
            return
        }
        if (!isInitialized) {
            pendingRequest = PendingSpeech(stanzas, speechRate, startIndex)
            return
        }
        enqueueStanzas(engine, stanzas, speechRate, startIndex)
    }

    private fun onEngineReady(status: Int) {
        val engine = tts ?: return
        if (status != TextToSpeech.SUCCESS) {
            _state.update { it.copy(voiceStatus = SpeakerVoiceStatus.UNAVAILABLE, isSpeaking = false) }
            return
        }
        val langResult = engine.setLanguage(Locale("vi", "VN"))
        val voiceStatus = if (
            langResult == TextToSpeech.LANG_MISSING_DATA ||
            langResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            SpeakerVoiceStatus.MISSING_VIETNAMESE_PACK
        } else {
            SpeakerVoiceStatus.READY
        }
        isInitialized = true
        _state.update { it.copy(voiceStatus = voiceStatus) }
        attachListener(engine)
        val pending = pendingRequest
        pendingRequest = null
        if (pending != null && voiceStatus == SpeakerVoiceStatus.READY) {
            enqueueStanzas(engine, pending.stanzas, pending.speechRate, pending.startIndex)
        }
    }

    private fun attachListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    val idx = utteranceId?.removePrefix(UTTERANCE_PREFIX)?.toIntOrNull()
                    _state.update { it.copy(isSpeaking = true, activeStanzaIndex = idx) }
                }

                override fun onDone(utteranceId: String?) {
                    val idx = utteranceId?.removePrefix(UTTERANCE_PREFIX)?.toIntOrNull()
                    if (idx == lastQueuedIndex) {
                        _state.update { it.copy(isSpeaking = false, activeStanzaIndex = null) }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _state.update { it.copy(isSpeaking = false, activeStanzaIndex = null) }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _state.update { it.copy(isSpeaking = false, activeStanzaIndex = null) }
                }
            },
        )
    }

    private var lastQueuedIndex: Int = -1

    private fun enqueueStanzas(
        engine: TextToSpeech,
        stanzas: List<String>,
        speechRate: Float,
        startIndex: Int,
    ) {
        if (_state.value.voiceStatus != SpeakerVoiceStatus.READY) return
        val clampedStart = startIndex.coerceIn(0, stanzas.lastIndex)
        engine.setSpeechRate(speechRate.coerceIn(0.5f, 1.5f))
        lastQueuedIndex = stanzas.lastIndex
        for (i in clampedStart..stanzas.lastIndex) {
            val mode = if (i == clampedStart) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(stanzas[i], mode, null, "$UTTERANCE_PREFIX$i")
        }
        _state.update { it.copy(isSpeaking = true, activeStanzaIndex = clampedStart) }
    }

    override fun stop() {
        pendingRequest = null
        runCatching { tts?.stop() }
        _state.update { it.copy(isSpeaking = false, activeStanzaIndex = null) }
    }

    override fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        isInitialized = false
    }

    companion object {
        private const val UTTERANCE_PREFIX = "stanza_"
    }
}
