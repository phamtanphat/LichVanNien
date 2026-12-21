package app.lichvannien.ui.vante

import app.lichvannien.data.culture.VanTeOration
import app.lichvannien.platform.SpeakerVoiceStatus

data class VanTeUiState(
    val isLoading: Boolean = true,
    val orations: List<VanTeOration> = emptyList(),
    val selectedIndex: Int = 0,
    val speechRate: Float = 0.9f,
    val isSpeaking: Boolean = false,
    val activeStanzaIndex: Int? = null,
    val voiceStatus: SpeakerVoiceStatus = SpeakerVoiceStatus.READY,
    val fontSizeSp: Int = DEFAULT_FONT_SP,
    val keepScreenAwake: Boolean = true,
) {
    val activeOration: VanTeOration?
        get() = orations.getOrNull(selectedIndex)

    val canDecreaseFont: Boolean
        get() = fontSizeSp > MIN_FONT_SP

    val canIncreaseFont: Boolean
        get() = fontSizeSp < MAX_FONT_SP

    companion object {
        const val MIN_FONT_SP = 17
        const val DEFAULT_FONT_SP = 20
        const val MAX_FONT_SP = 26
        val CADENCE_RATES: List<Float> = listOf(0.75f, 0.9f, 1.0f)
    }
}
