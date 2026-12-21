package app.lichvannien.ui.loichuc

import app.lichvannien.data.culture.GreetingEntry
import app.lichvannien.data.culture.GreetingOccasion
import app.lichvannien.data.culture.GreetingTone
import app.lichvannien.data.culture.GreetingsDataSource
import app.lichvannien.platform.PlatformShareSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GreetingsViewModelTest {

    @Test
    fun filtersGreetingsByOccasionToneFavoritesAndShares() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val favs = MutableStateFlow<Set<String>>(emptySet())
            val entries = listOf(
                GreetingEntry("tet-1", "tet", "trang-trong", "Ông bà", "Kính chúc Ông Bà bách niên giai lão"),
                GreetingEntry("tet-2", "tet", "cau-doi", "Câu đối Tết", "Tân niên nạp dư khánh\nGia tiết hiệu trường xuân"),
                GreetingEntry("kt-1", "khai-truong", "than-tinh", "Bạn bè", "Chúc khai trương hồng phát"),
            )
            val repo = object : GreetingsDataSource {
                override val favoriteIds = favs
                override suspend fun getAllGreetings(): List<GreetingEntry> = entries
                override suspend fun toggleFavorite(id: String) {
                    favs.value = if (id in favs.value) favs.value - id else favs.value + id
                }
            }
            var sharedBody = ""
            val share = object : PlatformShareSheet {
                override fun shareText(subject: String, text: String) {
                    sharedBody = text
                }
            }

            val vm = GreetingsViewModel(repo, share)
            advanceUntilIdle()
            assertEquals(3, vm.uiState.value.greetings.size)

            vm.onSelectOccasion(GreetingOccasion.TET)
            assertEquals(2, vm.uiState.value.greetings.size)

            vm.onSelectTone(GreetingTone.CAU_DOI)
            assertEquals(1, vm.uiState.value.greetings.size)
            assertTrue(vm.uiState.value.greetings.first().isCouplet)

            vm.onToggleFavorite("kt-1")
            advanceUntilIdle()
            vm.onSelectTone(GreetingTone.ALL)
            vm.onSelectOccasion(GreetingOccasion.FAVORITES)
            assertEquals(1, vm.uiState.value.greetings.size)

            vm.onShareGreeting(vm.uiState.value.greetings.first())
            assertTrue(sharedBody.contains("hồng phát"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
