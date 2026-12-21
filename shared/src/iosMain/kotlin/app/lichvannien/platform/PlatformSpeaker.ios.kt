package app.lichvannien.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance

actual fun createPlatformSpeaker(): PlatformSpeaker = IosPlatformSpeaker()

private class IosPlatformSpeaker : PlatformSpeaker {

    private val synthesizer = AVSpeechSynthesizer()
    private val _state = MutableStateFlow(SpeakerState())
    override val state: StateFlow<SpeakerState> = _state.asStateFlow()

    override fun speakStanzas(stanzas: List<String>, speechRate: Float, startIndex: Int) {
        if (stanzas.isEmpty()) return
        val voice = AVSpeechSynthesisVoice.voiceWithLanguage("vi-VN")
        if (voice == null) {
            _state.update {
                it.copy(
                    voiceStatus = SpeakerVoiceStatus.MISSING_VIETNAMESE_PACK,
                    isSpeaking = false,
                    activeStanzaIndex = null,
                )
            }
            return
        }
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        val clampedStart = startIndex.coerceIn(0, stanzas.lastIndex)
        val iosRate = (speechRate * 0.48f).coerceIn(0.25f, 0.65f)
        for (i in clampedStart..stanzas.lastIndex) {
            val utterance = AVSpeechUtterance.speechUtteranceWithString(stanzas[i]).apply {
                this.voice = voice
                this.rate = iosRate
            }
            synthesizer.speakUtterance(utterance)
        }
        _state.update {
            it.copy(
                voiceStatus = SpeakerVoiceStatus.READY,
                isSpeaking = true,
                activeStanzaIndex = clampedStart,
            )
        }
    }

    override fun stop() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        _state.update { it.copy(isSpeaking = false, activeStanzaIndex = null) }
    }

    override fun shutdown() {
        stop()
    }
}
