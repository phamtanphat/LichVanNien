package app.lichvannien.ui.vante

import app.lichvannien.data.culture.VanTeDataSource
import app.lichvannien.data.culture.VanTeOration
import app.lichvannien.platform.PlatformShareSheet
import app.lichvannien.platform.PlatformSpeaker
import app.lichvannien.platform.SpeakerState
import app.lichvannien.platform.SpeakerVoiceStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
class VanTeViewModelTest {

    @Test
    fun selectsOrationsTracksTtsStanzasAndStopsOnTabSwitch() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val orations = listOf(
                VanTeOration(
                    id = "ngay-gio",
                    title = "Văn tế ngày giỗ",
                    body = "Đoạn 1\n\nĐoạn 2",
                    stanzas = listOf("Đoạn 1", "Đoạn 2"),
                    notes = listOf("Chú thích 1"),
                ),
                VanTeOration(
                    id = "ngay-tiet-le",
                    title = "Văn tế ngày tiết lệ",
                    body = "Tiết lệ 1\n\nTiết lệ 2",
                    stanzas = listOf("Tiết lệ 1", "Tiết lệ 2"),
                    notes = listOf("Chú thích 2"),
                ),
            )
            val repo = object : VanTeDataSource {
                override suspend fun getAllOrations(): List<VanTeOration> = orations
            }
            val speakerState = MutableStateFlow(SpeakerState())
            var lastRate = 0f
            var stopCount = 0
            val speaker = object : PlatformSpeaker {
                override val state: StateFlow<SpeakerState> = speakerState
                override fun speakStanzas(stanzas: List<String>, speechRate: Float, startIndex: Int) {
                    lastRate = speechRate
                    speakerState.value = SpeakerState(
                        voiceStatus = SpeakerVoiceStatus.READY,
                        isSpeaking = true,
                        activeStanzaIndex = startIndex,
                    )
                }
                override fun stop() {
                    stopCount += 1
                    speakerState.value = speakerState.value.copy(isSpeaking = false, activeStanzaIndex = null)
                }
                override fun shutdown() = stop()
            }
            var shared = ""
            val shareSheet = object : PlatformShareSheet {
                override fun shareText(subject: String, text: String) {
                    shared = text
                }
            }

            val vm = VanTeViewModel(repo, speaker, shareSheet)
            advanceUntilIdle()
            assertEquals(2, vm.uiState.value.orations.size)

            vm.onSelectSpeechRate(0.75f)
            vm.onTogglePlay(0)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isSpeaking)
            assertEquals(0, vm.uiState.value.activeStanzaIndex)
            assertEquals(0.75f, lastRate)

            // Switching orations stops active speech
            vm.onSelectOration(1)
            advanceUntilIdle()
            assertFalse(vm.uiState.value.isSpeaking)
            assertEquals(1, vm.uiState.value.selectedIndex)
            assertTrue(stopCount >= 1)

            vm.onShareActive()
            assertTrue(shared.contains("Tiết lệ 1"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}
