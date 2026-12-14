# Phase 48 — Screen 47: Tarot Reading History (`TarotHistoryDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 47 Design Spec (created in this phase): `design-system/lich-van-nien/pages/47-tarot-history.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-47-tarot-history.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** S
- **Blocked By:** Phase 47
- **Blocks:** None
- **Scope:** **1 Screen Only (`TarotHistoryScreen`)** displaying chronological Tarot spreads (`tarot_draw WHERE kieu_trai IN (1, 3)`) grouped by Solar & Lunar date (`julian_day`), filterable by spread type, with 1-tap card inspection (`TarotCardDestination`) and delete/clear history.

## Key Insights
- **Strict Query Partition (`kieu_trai < 100`):** Per `schema-latest.sql`, Tarot history queries `kieu_trai IN (1, 3)` so Playing Card draws (`101, 103` in Phases 49–50) never bleed into Tarot history.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\47-tarot-history.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-47-tarot-history.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Filter pills (`Tất cả`, `Trải 1 lá`, `Trải 3 lá`), date-grouped spread cards showing mini 1-card or 3-card row (`Quá khứ · Hiện tại · Tương lai`) with upright/reversed tags, tap-card -> `TarotCardScreen`, and delete entry action.
- **Design Sign-Off Checklist:**
  - [ ] 3-card mini-row fits cleanly on `360dp` screens without truncating Vietnamese card titles below `11.sp`.

## Requirements
### Functional
1. **Screen 47 UI (`ui.tarot.TarotHistoryScreen`):** `TarotHistoryViewModel` + `TarotHistoryScreen` reading `TarotHistoryRepository.observeTarotSpreads()` and deleting single spread or clearing Tarot-only rows (`DELETE FROM tarot_draw WHERE kieu_trai IN (1, 3)`).

### Non-Functional
- Grouping 500 historical draw rows completes in `< 5ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    DB["tarot_draw (WHERE kieu_trai IN (1, 3))"] --> THR["TarotHistoryRepository"]
    THR --> VM["TarotHistoryViewModel"] --> UI["TarotHistoryScreen -> TarotCardDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\47-tarot-history.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-47-tarot-history.html`
- **Create (Screen 47 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tarot\{TarotHistoryUiState,TarotHistoryViewModel,TarotHistoryScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\tarot\TarotHistoryViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/47-tarot-history.md` and `preview/screen-47-tarot-history.html`.
2. **Build `TarotHistoryViewModel` & `TarotHistoryScreen`:** Connect from `TarotScreen` history action.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-47-tarot-history.html`); refine `pages/47-tarot-history.md` only if edge cases arise during coding
- [ ] Implement `TarotHistoryViewModel` and `TarotHistoryScreen`
- [ ] Wire `TarotHistoryDestination` from `TarotScreen`
- [ ] Pass `TarotHistoryViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `TarotHistoryViewModelTest` (verifying `101/103` rows are excluded even on clear-all).
- `:androidApp:assembleDebug` succeeds with working `TarotHistoryScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| `Xóa tất cả lịch sử Tarot` accidentally deleting Playing Card history | Medium × High | Scope `clearTarotHistory()` strictly to `WHERE kieu_trai IN (1, 3)`. |

## Security Considerations
- Local SQLite operations only.

## Next Steps
- Proceed to **Phase 49** (`phase-49-screen-playing-cards.md`) for Screen 48 (`BaiTayScreen`).
