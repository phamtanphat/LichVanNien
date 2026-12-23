package app.lichvannien.ui.vankhan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.culture.PrayerDataSource
import app.lichvannien.data.culture.PrayerFillContext
import app.lichvannien.data.culture.PrayerItem
import app.lichvannien.data.culture.PrayerPlaceholderFiller
import app.lichvannien.data.culture.PrayerRepository
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VanKhanViewModel(
    private val repository: PrayerDataSource,
    private val shareSheet: PlatformShareSheet,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private var builtinPrayers: List<PrayerItem> = emptyList()
    private var customPrayers: List<PrayerItem> = emptyList()

    private val _uiState = MutableStateFlow(VanKhanUiState(today = todayProvider()))
    val uiState: StateFlow<VanKhanUiState> = _uiState.asStateFlow()

    init {
        refresh()
        viewModelScope.launch {
            repository.readerPrefs.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val cats = runCatching { repository.getBuiltinCategories() }.getOrDefault(emptyList())
            builtinPrayers = runCatching { repository.getBuiltinPrayers() }.getOrDefault(emptyList())
            customPrayers = runCatching { repository.getCustomPrayers() }.getOrDefault(emptyList())

            val chips = buildList {
                add(PrayerCategoryChip(PrayerRepository.CATEGORY_ALL, "Tất cả"))
                cats.forEach { c -> add(PrayerCategoryChip(c.id, c.ten)) }
                add(PrayerCategoryChip(PrayerRepository.CATEGORY_CUSTOM, "Của tôi"))
            }
            val today = todayProvider()
            val recommendedId = PrayerPlaceholderFiller.recommendedBuiltinIdForDate(today)
            val recommended = recommendedId?.let { target ->
                builtinPrayers.firstOrNull { it.id == target }
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    today = today,
                    categories = chips,
                    recommendedToday = recommended,
                )
            }
            recompute()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        recompute()
    }

    fun onSelectCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
        recompute()
    }

    fun onOpenPrayer(prayerId: String) {
        val target = (customPrayers + builtinPrayers).firstOrNull { it.id == prayerId } ?: return
        _uiState.update {
            it.copy(
                selectedPrayer = target,
                selectedPartIndex = 0,
            )
        }
    }

    fun onClosePrayer() {
        _uiState.update { it.copy(selectedPrayer = null, selectedPartIndex = 0) }
    }

    fun onSelectPart(index: Int) {
        val prayer = _uiState.value.selectedPrayer ?: return
        if (index in prayer.parts.indices) {
            _uiState.update { it.copy(selectedPartIndex = index) }
        }
    }

    fun onToggleAutoFill(enabled: Boolean) {
        _uiState.update { it.copy(prefs = it.prefs.copy(autoFillEnabled = enabled)) }
        viewModelScope.launch { repository.setAutoFillEnabled(enabled) }
    }

    fun onToggleKeepAwake(enabled: Boolean) {
        _uiState.update { it.copy(prefs = it.prefs.copy(keepScreenAwake = enabled)) }
        viewModelScope.launch { repository.setKeepScreenAwake(enabled) }
    }

    fun onIncreaseFont() {
        val next = (_uiState.value.prefs.fontSizeSp + PrayerRepository.FONT_STEP_SP)
            .coerceAtMost(PrayerRepository.MAX_FONT_SP)
        _uiState.update { it.copy(prefs = it.prefs.copy(fontSizeSp = next)) }
        viewModelScope.launch { repository.setFontSizeSp(next) }
    }

    fun onDecreaseFont() {
        val prev = (_uiState.value.prefs.fontSizeSp - PrayerRepository.FONT_STEP_SP)
            .coerceAtLeast(PrayerRepository.MIN_FONT_SP)
        _uiState.update { it.copy(prefs = it.prefs.copy(fontSizeSp = prev)) }
        viewModelScope.launch { repository.setFontSizeSp(prev) }
    }

    fun onOpenHouseholdDialog() {
        _uiState.update { it.copy(isHouseholdDialogOpen = true) }
    }

    fun onDismissHouseholdDialog() {
        _uiState.update { it.copy(isHouseholdDialogOpen = false) }
    }

    fun onSaveHouseholdInfo(name: String, address: String) {
        _uiState.update {
            it.copy(
                isHouseholdDialogOpen = false,
                prefs = it.prefs.copy(
                    householdName = name.trim(),
                    householdAddress = address.trim(),
                ),
            )
        }
        viewModelScope.launch {
            repository.updateHouseholdInfo(name, address)
        }
    }

    fun renderActiveBody(prayer: PrayerItem, partIndex: Int): String {
        val raw = prayer.parts.getOrNull(partIndex)?.body ?: prayer.parts.firstOrNull()?.body.orEmpty()
        val state = _uiState.value
        if (!state.prefs.autoFillEnabled) return raw
        return PrayerPlaceholderFiller.fill(
            rawBody = raw,
            context = PrayerFillContext(
                date = state.today,
                householdName = state.prefs.householdName,
                householdAddress = state.prefs.householdAddress,
            ),
        )
    }

    fun onSharePrayer(prayer: PrayerItem, partIndex: Int) {
        val body = renderActiveBody(prayer, partIndex)
        val formatted = buildString {
            appendLine(prayer.title)
            appendLine("(${prayer.occasionVi})")
            appendLine()
            append(body)
        }
        shareSheet.shareText(
            subject = "Văn khấn ${prayer.title}",
            text = formatted,
        )
    }

    private fun recompute() {
        val state = _uiState.value
        val filtered = PrayerRepository.filterPrayers(
            builtin = builtinPrayers,
            custom = customPrayers,
            categoryId = state.selectedCategoryId,
            query = state.searchQuery,
        )
        val refreshedSelected = state.selectedPrayer?.let { open ->
            (customPrayers + builtinPrayers).firstOrNull { it.id == open.id }
        }
        _uiState.update {
            it.copy(
                prayers = filtered,
                selectedPrayer = refreshedSelected,
            )
        }
    }
}
