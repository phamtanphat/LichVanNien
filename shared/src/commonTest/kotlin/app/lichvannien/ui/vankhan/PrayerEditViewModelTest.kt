package app.lichvannien.ui.vankhan

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.culture.PrayerDataSource
import app.lichvannien.data.culture.PrayerItem
import app.lichvannien.data.culture.PrayerPart
import app.lichvannien.data.culture.PrayerReaderPrefs
import app.lichvannien.data.culture.PrayerRepository
import app.lichvannien.data.culture.VanKhanCategoryDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerEditViewModelTest {

    @Test
    fun clonesBuiltinTemplateInsertsPlaceholderPreviewsSavesAndSoftDeletes() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val prefsFlow = MutableStateFlow(PrayerReaderPrefs(householdName = "Trần Minh", householdAddress = "Đà Nẵng"))
            val builtins = listOf(
                PrayerItem(
                    id = "gia-tien-hang-ngay",
                    categoryId = "gia-tien",
                    categoryLabelVi = "Gia tiên",
                    title = "Gia tiên hằng ngày",
                    occasionVi = "Hằng ngày",
                    keywords = emptyList(),
                    parts = listOf(PrayerPart(null, "Kính lạy tổ tiên.\nHôm nay là {{NgayAmHomNay}}.")),
                    notes = emptyList(),
                    isCustom = false,
                ),
            )
            val savedCustom = mutableMapOf<String, PrayerItem>()
            var deletedId: String? = null

            val fakeRepo = object : PrayerDataSource {
                override val readerPrefs = prefsFlow
                override suspend fun getBuiltinCategories(): List<VanKhanCategoryDto> = emptyList()
                override suspend fun getBuiltinPrayers(): List<PrayerItem> = builtins
                override suspend fun getCustomPrayers(): List<PrayerItem> = savedCustom.values.toList()
                override suspend fun getCustomPrayerById(id: String): PrayerItem? = savedCustom[id]
                override suspend fun saveCustomPrayer(
                    id: String?,
                    title: String,
                    occasion: String,
                    body: String,
                    sortOrder: Int,
                ): PrayerItem {
                    val assignedId = id ?: "custom-new-1"
                    val item = PrayerItem(
                        id = assignedId,
                        categoryId = PrayerRepository.CATEGORY_CUSTOM,
                        categoryLabelVi = "Của tôi",
                        title = title,
                        occasionVi = occasion,
                        keywords = emptyList(),
                        parts = listOf(PrayerPart(null, body)),
                        notes = emptyList(),
                        isCustom = true,
                    )
                    savedCustom[assignedId] = item
                    return item
                }
                override suspend fun softDeleteCustomPrayer(id: String) {
                    deletedId = id
                    savedCustom.remove(id)
                }
                override suspend fun updateHouseholdInfo(name: String, address: String) = Unit
                override suspend fun setAutoFillEnabled(enabled: Boolean) = Unit
                override suspend fun setKeepScreenAwake(enabled: Boolean) = Unit
                override suspend fun setFontSizeSp(sizeSp: Int) = Unit
            }

            val vm = PrayerEditViewModel(
                repository = fakeRepo,
                todayProvider = { IsoDate(2026, 2, 17) },
            )
            vm.load(prayerId = null, templateBuiltinId = "gia-tien-hang-ngay")
            advanceUntilIdle()

            assertNull(vm.uiState.value.editingPrayerId)
            assertFalse(vm.uiState.value.isExistingCustom)
            assertTrue(vm.uiState.value.title.contains("Gia tiên hằng ngày"))

            vm.onInsertPlaceholder("{{TinChu}}")
            vm.onTogglePreview()
            assertTrue(vm.uiState.value.isPreviewMode)
            assertTrue(vm.uiState.value.previewBody.contains("Trần Minh"))
            assertTrue(vm.uiState.value.previewBody.contains("mùng 1 tháng Giêng"))

            vm.onSave()
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isCompleted)
            assertNotNull(savedCustom["custom-new-1"])

            // Load existing custom prayer and soft-delete it
            vm.load(prayerId = "custom-new-1", templateBuiltinId = null)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isExistingCustom)
            vm.onRequestDelete()
            assertTrue(vm.uiState.value.showDeleteDialog)
            vm.onConfirmDelete()
            advanceUntilIdle()
            assertEquals("custom-new-1", deletedId)
            assertTrue(vm.uiState.value.isCompleted)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
