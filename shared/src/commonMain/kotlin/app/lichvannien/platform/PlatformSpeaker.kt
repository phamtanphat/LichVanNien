package app.lichvannien.platform

import kotlinx.coroutines.flow.StateFlow

enum class SpeakerVoiceStatus {
    READY,
    MISSING_VIETNAMESE_PACK,
    UNAVAILABLE,
}

data class SpeakerState(
    val voiceStatus: SpeakerVoiceStatus = SpeakerVoiceStatus.READY,
    val isSpeaking: Boolean = false,
    val activeStanzaIndex: Int? = null,
)

interface PlatformSpeaker {
    val state: StateFlow<SpeakerState>
    fun speakStanzas(stanzas: List<String>, speechRate: Float, startIndex: Int = 0)
    fun stop()
    fun shutdown()
}

expect fun createPlatformSpeaker(): PlatformSpeaker
