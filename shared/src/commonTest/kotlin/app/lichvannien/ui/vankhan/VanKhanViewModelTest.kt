package app.lichvannien.ui.vankhan

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.culture.PrayerDataSource
import app.lichvannien.data.culture.PrayerItem
import app.lichvannien.data.culture.PrayerPart
import app.lichvannien.data.culture.PrayerReaderPrefs
import app.lichvannien.data.culture.PrayerRepository
import app.lichvannien.data.culture.VanKhanCategoryDto
import app.lichvannien.platform.PlatformShareSheet
import kotlin.test.Test
import kotlin.test.assertEquals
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
class VanKhanViewModelTest {

    @Test
    fun recommendsTetPrayerFiltersByCategoryAutoFillsCanChiAndShares() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val prefsFlow = MutableStateFlow(PrayerReaderPrefs(householdName = "Nguyễn Văn An", householdAddress = "Huế"))
            val builtins = listOf(
                PrayerItem(
                    id = "mung-1-tet",
                    categoryId = "tet",
                    categoryLabelVi = "Tết & cuối năm",
                    title = "Mùng 1 Tết",
                    occasionVi = "Mùng 1 tháng Giêng",
                    keywords = listOf("năm mới"),
                    parts = listOf(
                        PrayerPart(
                            labelVi = null,
                            body = "Hôm nay là ngày mùng 1, tháng Giêng, năm …\nTín chủ con là: …\nNgụ tại: …",
                        ),
                    ),
                    notes = emptyList(),
                    isCustom = false,
                ),
                PrayerItem(
                    id = "nhap-trach",
                    categoryId = "nha-dat",
                    categoryLabelVi = "Nhà cửa & đất đai",
                    title = "Nhập trạch",
                    occasionVi = "Ngày về nhà mới",
                    keywords = listOf("nhà mới"),
                    parts = listOf(
                        PrayerPart("Thần linh", "Khấn Thần linh"),
                        PrayerPart("Gia tiên", "Khấn Gia tiên"),
                    ),
                    notes = emptyList(),
                    isCustom = false,
                ),
            )
            val customs = mutableListOf(
                PrayerItem(
                    id = "custom-1",
                    categoryId = PrayerRepository.CATEGORY_CUSTOM,
                    categoryLabelVi = "Của tôi",
                    title = "Bài khấn riêng gia đình",
                    occasionVi = "Ngày giỗ",
                    keywords = emptyList(),
                    parts = listOf(PrayerPart(null, "Nội dung riêng")),
                    notes = emptyList(),
                    isCustom = true,
                ),
            )

            val fakeRepo = object : PrayerDataSource {
                override val readerPrefs = prefsFlow
                override suspend fun getBuiltinCategories(): List<VanKhanCategoryDto> = listOf(
                    VanKhanCategoryDto(id = "tet", ten = "Tết & cuối năm"),
                    VanKhanCategoryDto(id = "nha-dat", ten = "Nhà cửa & đất đai"),
                )
                override suspend fun getBuiltinPrayers(): List<PrayerItem> = builtins
                override suspend fun getCustomPrayers(): List<PrayerItem> = customs
                override suspend fun getCustomPrayerById(id: String): PrayerItem? = customs.firstOrNull { it.id == id }
                override suspend fun saveCustomPrayer(
                    id: String?,
                    title: String,
                    occasion: String,
                    body: String,
                    sortOrder: Int,
                ): PrayerItem = customs.first()
                override suspend fun softDeleteCustomPrayer(id: String) = Unit
                override suspend fun updateHouseholdInfo(name: String, address: String) {
                    prefsFlow.value = prefsFlow.value.copy(householdName = name, householdAddress = address)
                }
                override suspend fun setAutoFillEnabled(enabled: Boolean) {
                    prefsFlow.value = prefsFlow.value.copy(autoFillEnabled = enabled)
                }
                override suspend fun setKeepScreenAwake(enabled: Boolean) {
                    prefsFlow.value = prefsFlow.value.copy(keepScreenAwake = enabled)
                }
                override suspend fun setFontSizeSp(sizeSp: Int) {
                    prefsFlow.value = prefsFlow.value.copy(fontSizeSp = sizeSp)
                }
            }

            var sharedText = ""
            val shareSheet = object : PlatformShareSheet {
                override fun shareText(subject: String, text: String) {
                    sharedText = text
                }
            }

            // 2026-02-17 is Mùng 1 Tết Bính Ngọ
            val vm = VanKhanViewModel(
                repository = fakeRepo,
                shareSheet = shareSheet,
                todayProvider = { IsoDate(2026, 2, 17) },
            )
            advanceUntilIdle()

            assertEquals("mung-1-tet", vm.uiState.value.recommendedToday?.id)
            assertEquals(3, vm.uiState.value.prayers.size)

            vm.onSelectCategory(PrayerRepository.CATEGORY_CUSTOM)
            assertEquals(1, vm.uiState.value.prayers.size)
            assertEquals("custom-1", vm.uiState.value.prayers.first().id)

            vm.onSelectCategory(PrayerRepository.CATEGORY_ALL)
            vm.onOpenPrayer("mung-1-tet")
            val open = assertNotNull(vm.uiState.value.selectedPrayer)
            val rendered = vm.renderActiveBody(open, 0)
            assertTrue(rendered.contains("năm Bính Ngọ"))
            assertTrue(rendered.contains("Nguyễn Văn An"))
            assertTrue(rendered.contains("Huế"))

            vm.onIncreaseFont()
            advanceUntilIdle()
            assertEquals(22, vm.uiState.value.prefs.fontSizeSp)

            vm.onSharePrayer(open, 0)
            assertTrue(sharedText.contains("năm Bính Ngọ"))

            vm.onClosePrayer()
            assertNull(vm.uiState.value.selectedPrayer)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
