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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private class FakeMemorySource : MemoryDataSource {
    private val list = mutableListOf<MemoryEntry>()

    override suspend fun listMemories(): List<MemoryEntry> = list.toList()
    override suspend fun getMemoryById(id: String): MemoryEntry? = list.firstOrNull { it.id == id }
    override suspend fun saveMemory(id: String?, date: IsoDate, tag: MemoryTag, content: String): MemoryEntry {
        val entry = MemoryEntry(
            id = id ?: "m-${list.size + 1}",
            dateKey = "memory:${date.formatIso()}:${tag.code}:1",
            date = date,
            lunarDate = LunarCalendar.solarToLunar(date),
            tag = tag,
            content = content,
            updatedAt = 1L,
        )
        list.removeAll { it.id == entry.id }
        list += entry
        return entry
    }

    override suspend fun deleteMemory(id: String) {
        list.removeAll { it.id == id }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryListViewModelTest {

    @Test
    fun tagFilterSearchAndOfflineAnalysis_workSeamlessly() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val source = FakeMemorySource().apply {
                saveMemory("m1", IsoDate(2026, 12, 9), MemoryTag.GIAC_MO, "Mơ thấy dòng sông êm đềm")
                saveMemory("m2", IsoDate(2026, 12, 8), MemoryTag.BIET_ON, "Biết ơn gia đình luôn bình an")
            }
            val vm = MemoryListViewModel(source, OfflineHeuristicStoryAnalyzer())
            vm.refresh()
            advanceUntilIdle()

            assertEquals(2, vm.uiState.value.memories.size)

            vm.onSelectTag(MemoryTag.GIAC_MO)
            assertEquals(1, vm.uiState.value.memories.size)

            vm.onSelectTag(null)
            vm.onAnalyzeMemories()
            advanceUntilIdle()
            assertNotNull(vm.uiState.value.analysis)

            vm.onDeleteMemory("m1")
            advanceUntilIdle()
            assertEquals(1, vm.uiState.value.memories.size)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
