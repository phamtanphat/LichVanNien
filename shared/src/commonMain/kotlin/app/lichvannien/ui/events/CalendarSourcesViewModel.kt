package app.lichvannien.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.data.calendar.CalendarSourceDataSource
import app.lichvannien.domain.ics.CalendarSyncService
import app.lichvannien.domain.ics.SuggestedFeed
import app.lichvannien.platform.SystemCalendarBridge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalendarSourcesViewModel(
    private val sourceRepository: CalendarSourceDataSource,
    private val syncService: CalendarSyncService,
    private val systemCalendarBridge: SystemCalendarBridge,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarSourcesUiState())
    val uiState: StateFlow<CalendarSourcesUiState> = _uiState.asStateFlow()

    init {
        refreshLocalState()
    }

    fun refreshLocalState() {
        viewModelScope.launch {
            val hasPerm = systemCalendarBridge.hasReadPermission()
            val deviceCals = if (hasPerm) systemCalendarBridge.listDeviceCalendars() else emptyList()
            val sources = runCatching { sourceRepository.listSources() }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    hasCalendarPermission = hasPerm,
                    deviceCalendars = deviceCals,
                    subscribedSources = sources,
                )
            }
        }
    }

    fun onNewFeedUrlChanged(value: String) {
        _uiState.update { it.copy(newFeedUrl = value, errorNotice = null) }
    }

    fun onNewFeedNameChanged(value: String) {
        _uiState.update { it.copy(newFeedName = value) }
    }

    fun onSubscribeCustomFeed() {
        val state = _uiState.value
        if (state.newFeedUrl.isBlank() || state.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true, errorNotice = null, statusNotice = null) }
        viewModelScope.launch {
            val outcome = syncService.subscribeAndSync(
                rawUrl = state.newFeedUrl,
                displayName = state.newFeedName.takeIf { it.isNotBlank() },
            )
            val updated = runCatching { sourceRepository.listSources() }.getOrDefault(state.subscribedSources)
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    subscribedSources = updated,
                    newFeedUrl = if (outcome.isSuccess) "" else it.newFeedUrl,
                    newFeedName = if (outcome.isSuccess) "" else it.newFeedName,
                    errorNotice = outcome.errorMessage,
                    statusNotice = if (outcome.isSuccess) {
                        "Đã đăng ký nguồn lịch (${outcome.eventCount} sự kiện)."
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun onToggleSuggestedFeed(feed: SuggestedFeed) {
        val existing = _uiState.value.subscribedSources.firstOrNull { it.url == feed.url }
        if (existing != null) {
            onDeleteSource(existing.id)
            return
        }
        _uiState.update { it.copy(isRefreshing = true, errorNotice = null, statusNotice = null) }
        viewModelScope.launch {
            val outcome = syncService.subscribeAndSync(rawUrl = feed.url, displayName = feed.nameVi)
            val updated = runCatching { sourceRepository.listSources() }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    subscribedSources = updated,
                    errorNotice = outcome.errorMessage,
                    statusNotice = if (outcome.isSuccess) {
                        "Đã bật ${feed.nameVi} (${outcome.eventCount} ngày lễ)."
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun onToggleSourceEnabled(sourceId: String, enabled: Boolean) {
        viewModelScope.launch {
            sourceRepository.setSourceEnabled(sourceId, enabled)
            refreshLocalState()
        }
    }

    fun onDeleteSource(sourceId: String) {
        viewModelScope.launch {
            sourceRepository.deleteSource(sourceId)
            refreshLocalState()
        }
    }

    fun onRefreshAll() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true, errorNotice = null, statusNotice = null) }
        viewModelScope.launch {
            val outcomes = syncService.refreshAll()
            val updated = runCatching { sourceRepository.listSources() }.getOrDefault(emptyList())
            val failed = outcomes.count { !it.isSuccess }
            val succeeded = outcomes.count { it.isSuccess }
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    subscribedSources = updated,
                    statusNotice = if (failed == 0) {
                        "Đã làm mới $succeeded nguồn lịch."
                    } else {
                        null
                    },
                    errorNotice = if (failed > 0) {
                        "Có $failed nguồn không thể cập nhật; dữ liệu cũ được giữ nguyên."
                    } else {
                        null
                    },
                )
            }
        }
    }
}
