# Phase 31 — Screen 30: Ceremonial Oration (Van Te) & TTS (`VanTeDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 30 Design Spec (created in this phase): `design-system/lich-van-nien/pages/30-van-te.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-30-van-te.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 29
- **Blocks:** Phase 32
- **Scope:** **1 Screen Only (`VanTeScreen`)** presenting classical Vietnamese ceremonial orations (`files/van_te.json`) with parallel cadence formatting, vocabulary annotations, Keep-Screen-On reader, and cross-platform Vietnamese Text-To-Speech (`PlatformSpeaker`).

## Key Insights
- **Platform Mapping (iOS `AVSpeechSynthesizer` → Android `android.speech.tts.TextToSpeech`):** `PlatformSpeaker` (`expect/actual`) speaks Vietnamese (`Locale("vi", "VN")`) stanza-by-stanza with adjustable cadence speed (`0.75x`, `0.9x`, `1.0x`), highlighting the active stanza and gracefully handling missing Vietnamese TTS voice packs.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\30-van-te.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-30-van-te.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 3 classical *Văn Tế* tabs, cadence-formatted couplet cards with Sino-Vietnamese term glossary popovers, bottom TTS player bar (`▶ Đọc văn tế`, Pause/Stop, `0.8x` slow liturgical speed chip), and `A-/A+` typography control.
- **Design Sign-Off Checklist:**
  - [x] Active spoken stanza highlights with subtle `gold` `10%` background tint + `2dp` left accent bar.
  - [x] TTS Play/Pause/Stop controls meet `>= 48×48dp`.

## Requirements
### Functional
1. **Data & Platform TTS Slice:** `VanTeRepository` (`files/van_te.json`) + `PlatformSpeaker` (`expect/actual`: Android `TextToSpeech` with `UtteranceProgressListener` stanza callbacks + lifecycle shutdown; iOS `AVSpeechSynthesizer`).
2. **Screen 30 UI (`ui.vante.VanTeScreen`):** `VanTeViewModel` + `VanTeScreen` wired into `VanTeDestination` and `ToolRegistry`.

### Non-Functional
- `PlatformSpeaker.stop()` & `shutdown()` always execute when leaving `VanTeScreen`.

## Architecture & Data Flow
``mermaid
flowchart LR
    VT["files/van_te.json (3 Orations)"] --> VTR["VanTeRepository"]
    VTR --> VM["VanTeViewModel"]
    VM --> TTS["PlatformSpeaker (Android TextToSpeech / iOS AVSpeechSynthesizer)"]
    VM --> UI["VanTeScreen (Stanza Reader + Player Bar)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `van-te`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\30-van-te.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-30-van-te.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\culture\VanTeRepository.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\PlatformSpeaker.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\PlatformSpeaker.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\PlatformSpeaker.ios.kt`
- **Create (Screen 30 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\vante\{VanTeUiState,VanTeViewModel,VanTeScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\culture\VanTeRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\vante\VanTeViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/30-van-te.md` and `preview/screen-30-van-te.html`.
2. **Implement `VanTeRepository` & `PlatformSpeaker`:** Parse `van_te.json` and build lifecycle-safe TTS wrapper.
3. **Build `VanTeViewModel` & `VanTeScreen`:** Wire stanza tracking, speed chips, and `VanTeDestination`.
4. **Verify & Run Review Gate #6:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 27–31 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-30-van-te.html`); refine `pages/30-van-te.md` only if edge cases arise during coding
- [x] Implement `VanTeRepository` and `PlatformSpeaker` (`androidMain` / `iosMain`)
- [x] Implement `VanTeViewModel` and `VanTeScreen`
- [x] Pass `VanTeRepositoryTest`, `VanTeViewModelTest`, `:androidApp:assembleDebug`, and Review Gate #6

## Success Criteria
- `:shared:testDebugUnitTest` passes `VanTeRepositoryTest` and `VanTeViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `VanTeScreen` and TTS controls.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Device lacks `vi-VN` TTS voice (`LANG_MISSING_DATA`) | Medium × Low | Surface `VoiceStatus.MissingVietnamesePack` state in `VanTeScreen` with a helpful inline banner instead of silent failure. |

## Security Considerations
- Offline OS TTS engine only; zero cloud audio upload.

## Next Steps
- After Review Gate #6 sign-off, proceed to **Phase 32** (`phase-32-screen-loi-phat-day.md`) for Screen 31 (`LoiPhatDayScreen`).
