package app.lichvannien.ui.vankhan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.culture.PrayerDataSource
import app.lichvannien.data.culture.PrayerFillContext
import app.lichvannien.data.culture.PrayerPlaceholderFiller
import app.lichvannien.data.culture.PrayerReaderPrefs
import app.lichvannien.data.culture.PrayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PrayerEditViewModel(
    private val repository: PrayerDataSource,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private var latestPrefs: PrayerReaderPrefs = PrayerReaderPrefs()

    private val _uiState = MutableStateFlow(PrayerEditUiState())
    val uiState: StateFlow<PrayerEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.readerPrefs.collect { prefs ->
                latestPrefs = prefs
                if (_uiState.value.isPreviewMode) {
                    _uiState.update { it.copy(previewBody = buildPreview(it.body)) }
                }
            }
        }
    }

    fun load(prayerId: String?, templateBuiltinId: String?) {
        _uiState.value = PrayerEditUiState(
            isLoading = true,
            editingPrayerId = prayerId,
            templateBuiltinId = templateBuiltinId,
        )
        viewModelScope.launch {
            when {
                !prayerId.isNullOrBlank() -> {
                    val existing = runCatching { repository.getCustomPrayerById(prayerId) }.getOrNull()
                    if (existing != null) {
                        _uiState.value = PrayerEditUiState(
                            isLoading = false,
                            editingPrayerId = existing.id,
                            title = existing.title,
                            occasion = existing.occasionVi,
                            body = existing.combinedRawBody(),
                        )
                    } else {
                        _uiState.value = PrayerEditUiState(isLoading = false)
                    }
                }

                !templateBuiltinId.isNullOrBlank() -> {
                    val builtin = runCatching { repository.getBuiltinPrayers() }
                        .getOrDefault(emptyList())
                        .firstOrNull { it.id == templateBuiltinId }
                    if (builtin != null) {
                        _uiState.value = PrayerEditUiState(
                            isLoading = false,
                            editingPrayerId = null,
                            templateBuiltinId = templateBuiltinId,
                            title = "${builtin.title} (Bản gia đình)",
                            occasion = builtin.occasionVi,
                            body = builtin.combinedRawBody().take(PrayerRepository.MAX_PRAYER_BODY_CHARS),
                        )
                    } else {
                        _uiState.value = PrayerEditUiState(isLoading = false)
                    }
                }

                else -> {
                    _uiState.value = PrayerEditUiState(isLoading = false)
                }
            }
        }
    }

    fun onTitleChanged(title: String) {
        _uiState.update { it.copy(title = title.take(120), errorMessage = null) }
    }

    fun onOccasionChanged(occasion: String) {
        _uiState.update { it.copy(occasion = occasion.take(80), errorMessage = null) }
    }

    fun onBodyChanged(body: String) {
        val clamped = body.take(PrayerRepository.MAX_PRAYER_BODY_CHARS)
        _uiState.update {
            it.copy(
                body = clamped,
                previewBody = if (it.isPreviewMode) buildPreview(clamped) else it.previewBody,
                errorMessage = null,
            )
        }
    }

    fun onInsertPlaceholder(token: String) {
        val current = _uiState.value.body
        val separator = if (current.isEmpty() || current.endsWith(' ') || current.endsWith('\n')) "" else " "
        val updated = (current + separator + token).take(PrayerRepository.MAX_PRAYER_BODY_CHARS)
        onBodyChanged(updated)
    }

    fun onTogglePreview() {
        _uiState.update { state ->
            val nextPreview = !state.isPreviewMode
            state.copy(
                isPreviewMode = nextPreview,
                previewBody = if (nextPreview) buildPreview(state.body) else state.previewBody,
            )
        }
    }

    fun onSave() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập tiêu đề bài văn khấn.") }
            return
        }
        if (state.body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập nội dung bài văn khấn.") }
            return
        }
        viewModelScope.launch {
            repository.saveCustomPrayer(
                id = state.editingPrayerId,
                title = state.title,
                occasion = state.occasion,
                body = state.body,
            )
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    fun onRequestDelete() {
        if (_uiState.value.isExistingCustom) {
            _uiState.update { it.copy(showDeleteDialog = true) }
        }
    }

    fun onDismissDelete() {
        _uiState.update { it.copy(showDeleteDialog = false) }
    }

    fun onConfirmDelete() {
        val id = _uiState.value.editingPrayerId ?: return
        _uiState.update { it.copy(showDeleteDialog = false) }
        viewModelScope.launch {
            repository.softDeleteCustomPrayer(id)
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    private fun buildPreview(rawBody: String): String = PrayerPlaceholderFiller.fill(
        rawBody = rawBody,
        context = PrayerFillContext(
            date = todayProvider(),
            householdName = latestPrefs.householdName,
            householdAddress = latestPrefs.householdAddress,
        ),
    )
}
