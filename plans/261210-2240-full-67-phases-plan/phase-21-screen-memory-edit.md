# Phase 21 — Screen 20: Memory Editor & Word Suggestions (`MemoryEditDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 20 Design Spec (created in this phase): `design-system/lich-van-nien/pages/20-memory-edit.md`
- [Cluster Technical Spec](../../openspec/specs/ghi-chu-memory-ai/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-20-memory-edit.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 20
- **Blocks:** Phase 54
- **Scope:** **1 Screen Only (`MemoryEditScreen`)** for capturing/editing a Quick Memory with Vietnamese contextual word-prompt chips (`QuickNoteSuggester`), mood/category selector, and platform Speech-to-Text voice dictation (`RecognizerIntent` on Android / `SFSpeechRecognizer` stub on iOS).

## Key Insights
- **Contextual Vietnamese Prompt Chips (`QuickNoteSuggester`):** Offers gentle writing prompts (*Hôm nay biết ơn...*, *Mơ thấy...*, *Ngày Rằm thanh tịnh...*) tailored to current Lunar phase / time of day.
- **Graceful Voice Dictation Fallback:** Launch Android system `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` (`vi-VN`) via ActivityResult contract — zero `RECORD_AUDIO` background permission required when delegating to system speech activity, with graceful fallback if unavailable.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\20-memory-edit.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-20-memory-edit.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Category chips (`Ký ức`, `Giấc mơ`, `Biết ơn`, `Ý tưởng`), horizontal prompt suggestion strip above keyboard, microphone dictation button (`48×48dp`), distraction-free paper writing canvas, and `Phân tích / Gắn thẻ nhanh` summary card.
- **Design Sign-Off Checklist:**
  - [ ] Suggestion chips scroll smoothly above IME with `>= 40dp` visual height (`48dp` touch target).
  - [ ] Mic icon uses custom vector `ImageVector` (`LichIcons.Mic`).

## Requirements
### Functional
1. **Domain & Platform Slice:** `QuickNoteSuggester` (time-of-day & lunar-occasion Vietnamese prompt generator) + `VoiceDictationLauncher` (`expect/actual` Compose launcher).
2. **Screen 20 UI (`ui.memory.MemoryEditScreen`):** `MemoryEditViewModel(memoryId: String?)` + `MemoryEditScreen` saving to `MemoryRepository` and running `AiClient.analyze` on demand.

### Non-Functional
- Prompt suggestion refresh `< 0.5ms` per keystroke.

## Architecture & Data Flow
``mermaid
flowchart LR
    QNS["QuickNoteSuggester + VoiceDictationLauncher"] --> UI["MemoryEditScreen"]
    UI --> VM["MemoryEditViewModel"] --> MR["MemoryRepository + AiClient"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\20-memory-edit.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-20-memory-edit.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\note\QuickNoteSuggester.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\VoiceDictation.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\VoiceDictation.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\VoiceDictation.ios.kt`
- **Create (Screen 20 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\memory\{MemoryEditUiState,MemoryEditViewModel,MemoryEditScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\note\QuickNoteSuggesterTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\memory\MemoryEditViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/20-memory-edit.md` and `preview/screen-20-memory-edit.html`.
2. **Implement `QuickNoteSuggester` & `VoiceDictation`:** System speech intent wrapper + Vietnamese prompt chips.
3. **Build `MemoryEditViewModel` & `MemoryEditScreen`:** Connect from `MemoryListScreen`.
4. **Verify & Run Review Gate #4:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 17–21 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-20-memory-edit.html`); refine `pages/20-memory-edit.md` only if edge cases arise during coding
- [x] Implement `QuickNoteSuggester` and `VoiceDictation` (`androidMain` / `iosMain`)
- [x] Implement `MemoryEditViewModel` and `MemoryEditScreen`
- [x] Pass `QuickNoteSuggesterTest`, `MemoryEditViewModelTest`, and `:androidApp:assembleDebug`
- [x] Complete 5-Phase Scope Review Gate (Phases 17–21)

## Success Criteria
- `:shared:testDebugUnitTest` passes `QuickNoteSuggesterTest` and `MemoryEditViewModelTest`.
- `:androidApp:assembleDebug` succeeds; memories can be created, edited, tagged, and saved.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Emulator without Google Speech Services throwing `ActivityNotFoundException` | Medium × Medium | Check `resolveActivity(packageManager) != null` and disable/hide mic chip with friendly snackbar when unavailable. |

## Security Considerations
- Never record raw audio files to disk; receive only transcribed text result from OS speech intent.

## Next Steps
- After Review Gate #4 sign-off, proceed to **Phase 22** (`phase-22-screen-global-search.md`) for Screen 21 (`SearchScreen`).
