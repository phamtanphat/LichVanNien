# Phase 50 — Screen 49: Playing Cards Reading History (`BaiTayHistoryDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 49 Design Spec (created in this phase): `design-system/lich-van-nien/pages/49-playing-cards-history.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-49-playing-cards-history.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** S
- **Blocked By:** Phase 49
- **Blocks:** None
- **Scope:** **1 Screen Only (`BaiTayHistoryScreen`)** listing past Playing Card divination spreads (`tarot_draw WHERE kieu_trai IN (101, 103)`), filterable by 1-card vs 3-card spread, with detail modal and isolated delete/clear.

## Key Insights
- **Isolated `1xx` Partition Cleanup:** Clearing history on `BaiTayHistoryScreen` executes `DELETE FROM tarot_draw WHERE kieu_trai IN (101, 103)`, leaving Tarot readings (`1, 3`) untouched.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\49-playing-cards-history.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-49-playing-cards-history.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Filter chips (`Tất cả`, `Rút 1 lá`, `Trải 3 lá`), Solar–Lunar date cards with mini vector playing cards (`A♥ · 10♦ · K♠`), expandable reading sheet, and delete spread button.
- **Design Sign-Off Checklist:**
  - [ ] Mini playing card badges pair suit symbol + rank numeral at `>= 12.sp` (`tabular-nums`).

## Requirements
### Functional
1. **Screen 49 UI (`ui.baitay.BaiTayHistoryScreen`):** `BaiTayHistoryViewModel` + `BaiTayHistoryScreen` wired from `BaiTayScreen`.

### Non-Functional
- Query + date grouping `< 5ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    DB["tarot_draw (WHERE kieu_trai IN (101, 103))"] --> THR["TarotHistoryRepository"]
    THR --> VM["BaiTayHistoryViewModel"] --> UI["BaiTayHistoryScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\49-playing-cards-history.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-49-playing-cards-history.html`
- **Create (Screen 49 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\baitay\{BaiTayHistoryUiState,BaiTayHistoryViewModel,BaiTayHistoryScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\baitay\BaiTayHistoryViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/49-playing-cards-history.md` and `preview/screen-49-playing-cards-history.html`.
2. **Build `BaiTayHistoryViewModel` & `BaiTayHistoryScreen`:** Connect from `BaiTayScreen`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-49-playing-cards-history.html`); refine `pages/49-playing-cards-history.md` only if edge cases arise during coding
- [ ] Implement `BaiTayHistoryViewModel` and `BaiTayHistoryScreen`
- [ ] Wire `BaiTayHistoryDestination` and pass `BaiTayHistoryViewModelTest` + `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `BaiTayHistoryViewModelTest` (confirming Tarot rows remain untouched on delete).
- `:androidApp:assembleDebug` succeeds with working `BaiTayHistoryScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Partition leak between Tarot and Bài Tây | Low × High | Covered by explicit cross-partition assertion in `BaiTayHistoryViewModelTest`. |

## Security Considerations
- Local SQLite operations only.

## Next Steps
- Proceed to **Phase 51** (`phase-51-screen-i-ching.md`) for Screen 50 (`GieoQueScreen`) + **5-Phase Scope Review Gate #10 (Phases 47–51)**.
