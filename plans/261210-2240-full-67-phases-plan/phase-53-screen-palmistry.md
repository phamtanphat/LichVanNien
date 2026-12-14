# Phase 53 — Screen 52: Interactive Palmistry Guide (`TuongTayDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 52 Design Spec (created in this phase): `design-system/lich-van-nien/pages/52-palmistry.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-52-palmistry.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 11
- **Blocks:** None
- **Scope:** **1 Screen Only (`TuongTayScreen`)** featuring an interactive vector palm diagram (`BanTayVe` Canvas) with tappable major/minor palm lines (*Sinh Đạo, Trí Đạo, Tâm Đạo, Định Mệnh, Thái Dương*) and 7 mounts (*Gò Kim Tinh..Thái Âm*), Left/Right hand convention selector, and original authored Vietnamese self-guided trait explorer (**Decision D7**).

## Key Insights
- **Interactive Vector `BanTayVe` + Accessible Feature Chips:** Tapping either directly on a Bezier curve/mount on `BanTayVe` Canvas OR on the synchronized bottom chip strip highlights that line in `vermilion` (`3dp` stroke glow) and reveals its variants (*Đường dài và rõ*, *Đường rẽ nhánh*, *Đường đứt quãng*).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\52-palmistry.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-52-palmistry.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Left vs Right hand mirror toggle, vector `BanTayVe` palm illustration with interactive Bezier lines & 7 mount zones, feature selector chips (`Sinh Đạo`, `Trí Đạo`, `Tâm Đạo`, `Định Mệnh`, `7 Gò bàn tay`), and trait-variant comparison cards.
- **Design Sign-Off Checklist:**
  - [ ] Every Canvas region is also selectable via `>= 48dp` accessible filter chips so users never struggle with thin line hit-testing.

## Requirements
### Functional
1. **Authored Content & Domain Slice:** Original `files/tuong_tay_authored.json` (lines, mounts, hand shapes, variant traits) + `TuongTayRepository`.
2. **Screen 52 UI (`ui.tuongtay.TuongTayScreen`):** `BanTayVeCanvas` (cubic Bezier hit-detection + left/right horizontal mirror) + `TuongTayViewModel` + `TuongTayScreen`.

### Non-Functional
- Zero camera permission required (pure interactive educational guide; privacy-respecting).

## Architecture & Data Flow
``mermaid
flowchart LR
    TT["files/tuong_tay_authored.json"] --> TTR["TuongTayRepository"]
    TTR --> VM["TuongTayViewModel"] --> UI["TuongTayScreen (Interactive BanTayVeCanvas + Variant Cards)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `tuong-tay`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\52-palmistry.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-52-palmistry.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\tuong_tay_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\divination\TuongTayRepository.kt`
- **Create (Screen 52 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tuongtay\{BanTayVeCanvas,TuongTayUiState,TuongTayViewModel,TuongTayScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\divination\TuongTayRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\tuongtay\TuongTayViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/52-palmistry.md`, `preview/screen-52-palmistry.html`, and `files/tuong_tay_authored.json`.
2. **Build `BanTayVeCanvas`, `TuongTayViewModel` & `TuongTayScreen`:** Wire into `TuongTayDestination` and `ToolRegistry`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-52-palmistry.html`); refine `pages/52-palmistry.md` only if edge cases arise during coding
- [ ] Author original `files/tuong_tay_authored.json`
- [ ] Implement `TuongTayRepository`, `BanTayVeCanvas`, `TuongTayViewModel`, and `TuongTayScreen`
- [ ] Pass `TuongTayRepositoryTest`, `TuongTayViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `TuongTayRepositoryTest` and `TuongTayViewModelTest`.
- `:androidApp:assembleDebug` succeeds with interactive `TuongTayScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Thin Bezier stroke hard to tap on small screens | Medium × Low | Use `>= 24dp` radial distance threshold on Canvas taps PLUS synchronized bottom selector chips. |

## Security Considerations
- No biometric palm capture or camera access.

## Next Steps
- Proceed to **Phase 54** (`phase-54-screen-dream-dictionary.md`) for Screen 53 (`DreamDictionaryScreen`).
