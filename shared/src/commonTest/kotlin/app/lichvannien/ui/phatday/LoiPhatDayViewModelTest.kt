package app.lichvannien.ui.phatday

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.culture.PhapCuDataSource
import app.lichvannien.data.culture.PhapCuRepository
import app.lichvannien.data.culture.PhapCuVerse
import app.lichvannien.platform.PlatformShareSheet
import app.lichvannien.platform.PlatformSpeaker
import app.lichvannien.platform.SpeakerState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LoiPhatDayViewModelTest {

    @Test
    fun loadsDailyVerseFlagsUposathaFiltersChaptersSpeaksAndShares() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val favs = MutableStateFlow<Set<Int>>(emptySet())
            val sample = listOf(
                PhapCuVerse(1, "song-yeu", "Phẩm Song Yếu", "Ý dẫn đầu các pháp", "Giữ niệm tâm thanh tịnh"),
                PhapCuVerse(33, "tam", "Phẩm Tâm", "Tâm vốn rung động", "Rèn tâm mỗi ngày"),
                PhapCuVerse(204, "an-lac", "Phẩm An Lạc", "Không bệnh là lợi lớn nhất", "Biết đủ là giàu có"),
            )
            val repo = object : PhapCuDataSource {
                override val favoriteNumbers = favs
                override suspend fun getAllVerses(): List<PhapCuVerse> = sample
                override suspend fun toggleFavorite(verseNumber: Int) {
                    favs.value = if (verseNumber in favs.value) favs.value - verseNumber else favs.value + verseNumber
                }
            }
            val speakerState = MutableStateFlow(SpeakerState())
            val speaker = object : PlatformSpeaker {
                override val state: StateFlow<SpeakerState> = speakerState
                override fun speakStanzas(stanzas: List<String>, speechRate: Float, startIndex: Int) {
                    speakerState.value = speakerState.value.copy(isSpeaking = true, activeStanzaIndex = 0)
                }
                override fun stop() {
                    speakerState.value = speakerState.value.copy(isSpeaking = false, activeStanzaIndex = null)
                }
                override fun shutdown() = stop()
            }
            var sharedBody = ""
            val shareSheet = object : PlatformShareSheet {
                override fun shareText(subject: String, text: String) {
                    sharedBody = text
                }
            }

            val vm = LoiPhatDayViewModel(
                repository = repo,
                speaker = speaker,
                shareSheet = shareSheet,
                todayProvider = { IsoDate(2026, 2, 17) },
            )
            advanceUntilIdle()

            assertNotNull(vm.uiState.value.verseOfDay)
            assertTrue(vm.uiState.value.uposatha?.isUposatha == true)
            assertEquals(3, vm.uiState.value.verses.size)

            vm.onSelectChapter("tam")
            assertEquals(1, vm.uiState.value.verses.size)
            assertEquals(33, vm.uiState.value.verses.first().number)

            vm.onToggleFavorite(204)
            advanceUntilIdle()
            vm.onSelectChapter(PhapCuRepository.CHAPTER_FAVORITES)
            assertEquals(1, vm.uiState.value.verses.size)
            assertEquals(204, vm.uiState.value.verses.first().number)

            vm.onToggleSpeakVerse(sample.last())
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isSpeaking)

            vm.onShareVerse(sample.last())
            assertTrue(sharedBody.contains("Kệ số 204"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
