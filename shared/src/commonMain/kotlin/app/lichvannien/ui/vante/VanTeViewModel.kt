package app.lichvannien.ui.vante

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.data.culture.VanTeDataSource
import app.lichvannien.platform.PlatformShareSheet
import app.lichvannien.platform.PlatformSpeaker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VanTeViewModel(
    private val repository: VanTeDataSource,
    private val speaker: PlatformSpeaker,
    private val shareSheet: PlatformShareSheet,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VanTeUiState())
    val uiState: StateFlow<VanTeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = runCatching { repository.getAllOrations() }.getOrDefault(emptyList())
            _uiState.update { it.copy(isLoading = false, orations = loaded) }
        }
        viewModelScope.launch {
            speaker.state.collect { spState ->
                _uiState.update {
                    it.copy(
                        isSpeaking = spState.isSpeaking,
                        activeStanzaIndex = spState.activeStanzaIndex,
                        voiceStatus = spState.voiceStatus,
                    )
                }
            }
        }
    }

    fun onSelectOration(index: Int) {
        if (index !in _uiState.value.orations.indices) return
        if (index != _uiState.value.selectedIndex) {
            speaker.stop()
            _uiState.update { it.copy(selectedIndex = index) }
        }
    }

    fun onSelectSpeechRate(rate: Float) {
        _uiState.update { it.copy(speechRate = rate) }
        val active = _uiState.value.activeOration ?: return
        if (_uiState.value.isSpeaking) {
            val start = _uiState.value.activeStanzaIndex ?: 0
            speaker.speakStanzas(active.stanzas, rate, start)
        }
    }

    fun onTogglePlay(startIndex: Int = 0) {
        val state = _uiState.value
        val active = state.activeOration ?: return
        if (state.isSpeaking && startIndex == 0) {
            speaker.stop()
        } else {
            speaker.speakStanzas(active.stanzas, state.speechRate, startIndex)
        }
    }

    fun onStopSpeech() {
        speaker.stop()
    }

    fun onIncreaseFont() {
        _uiState.update {
            it.copy(fontSizeSp = (it.fontSizeSp + 2).coerceAtMost(VanTeUiState.MAX_FONT_SP))
        }
    }

    fun onDecreaseFont() {
        _uiState.update {
            it.copy(fontSizeSp = (it.fontSizeSp - 2).coerceAtLeast(VanTeUiState.MIN_FONT_SP))
        }
    }

    fun onToggleKeepAwake(enabled: Boolean) {
        _uiState.update { it.copy(keepScreenAwake = enabled) }
    }

    fun onShareActive() {
        val active = _uiState.value.activeOration ?: return
        shareSheet.shareText(
            subject = active.title,
            text = "${active.title}\n\n${active.body}",
        )
    }

    override fun onCleared() {
        speaker.shutdown()
        super.onCleared()
    }
}
