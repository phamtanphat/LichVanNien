package app.lichvannien.ui.memory

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.notes.MemoryDataSource
import app.lichvannien.data.notes.MemoryEntry
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.domain.ai.OfflineHeuristicStoryAnalyzer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class StubMemoryEditSource : MemoryDataSource {
    val saved = mutableListOf<MemoryEntry>()
    override suspend fun listMemories(): List<MemoryEntry> = saved.toList()
    override suspend fun getMemoryById(id: String): MemoryEntry? = saved.firstOrNull { it.id == id }
    override suspend fun saveMemory(id: String?, date: IsoDate, tag: MemoryTag, content: String): MemoryEntry {
        val entry = MemoryEntry(
            id = id ?: "m-${saved.size + 1}",
            dateKey = "memory:${date.formatIso()}:${tag.code}:1",
            date = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            tag = tag,
            content = content,
            updatedAt = 1L,
        )
        saved.removeAll { it.id == entry.id }
        saved += entry
        return entry
    }

    override suspend fun deleteMemory(id: String) {
        saved.removeAll { it.id == id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryEditViewModelTest {

    @Test
    fun appendPromptVoiceResultAndSave_persistsMemoryEntry() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = StubMemoryEditSource()
            val vm = MemoryEditViewModel(
                memoryRepository = repo,
                aiClient = OfflineHeuristicStoryAnalyzer(),
                todayProvider = { IsoDate(2026, 12, 9) },
            )
            vm.load(null)
            advanceUntilIdle()

            // Empty save shows validation error
            vm.onSave()
            assertNotNull(vm.uiState.value.validationError)

            vm.onSelectTag(MemoryTag.GIAC_MO)
            vm.onAppendPrompt("Đêm qua mơ thấy")
            vm.onVoiceDictationResult("cánh đồng sen nở rộ")
            vm.onAnalyzeCurrent()
            advanceUntilIdle()
            assertNotNull(vm.uiState.value.analysis)

            vm.onSave()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isCompleted)
            assertEquals(1, repo.saved.size)
            assertEquals(MemoryTag.GIAC_MO, repo.saved.first().tag)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
