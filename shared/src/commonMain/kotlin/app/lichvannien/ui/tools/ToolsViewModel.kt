package app.lichvannien.ui.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.settings.AppSettings
import app.lichvannien.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ToolsViewModel(
    private val settingsRepository: SettingsRepository,
    private val todayProvider: () -> IsoDate = { IsoDate.todayInVietnam() },
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val noticeFlow = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow(
        buildUiState(
            query = "",
            settings = AppSettings(),
            todayJdn = todayProvider().jdn,
            notice = null,
        ),
    )
    val uiState: StateFlow<ToolsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                queryFlow,
                settingsRepository.settings,
                noticeFlow,
            ) { query, settings, notice ->
                buildUiState(
                    query = query,
                    settings = settings,
                    todayJdn = todayProvider().jdn,
                    notice = notice,
                )
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        queryFlow.value = query
    }

    fun onClearSearch() {
        queryFlow.value = ""
    }

    fun onTogglePin(toolId: String) {
        viewModelScope.launch {
            settingsRepository.toggleToolPin(toolId)
        }
    }

    fun onToolOpened(tool: ToolEntry) {
        if (!tool.isAvailable) {
            noticeFlow.value = "Tiện ích '${tool.titleVi}' đang được hoàn thiện và sẽ sớm ra mắt."
            return
        }
        viewModelScope.launch {
            settingsRepository.recordToolOpen(
                toolId = tool.id,
                todayJdn = todayProvider().jdn,
            )
        }
    }

    fun onDismissNotice() {
        noticeFlow.value = null
    }

    private fun buildUiState(
        query: String,
        settings: AppSettings,
        todayJdn: Int,
        notice: String?,
    ): ToolsUiState {
        val filtered = ToolRegistry.filter(query)
        val groups = ToolCategory.entries.mapNotNull { category ->
            val items = filtered.filter { it.category == category }
            if (items.isEmpty()) null else ToolCategoryGroup(category = category, tools = items)
        }
        val frequent = FrequentTools.rankTopTools(
            catalog = ToolRegistry.allTools,
            pinnedIds = settings.pinnedToolIds,
            usageMap = settings.toolUsage,
            todayJdn = todayJdn,
        )
        return ToolsUiState(
            searchQuery = query,
            frequentTools = frequent,
            categoryGroups = groups,
            pinnedToolIds = settings.pinnedToolIds,
            totalMatchedCount = filtered.size,
            upcomingNotice = notice,
        )
    }
}
