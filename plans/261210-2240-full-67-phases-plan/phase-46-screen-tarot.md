# Phase 46 — Screen 45: 78-Card Tarot Spread Table (`TarotDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 45 Design Spec (created in this phase): `design-system/lich-van-nien/pages/45-tarot.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-45-tarot.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 11
- **Blocks:** Phase 47, Phase 49
- **Scope:** **1 Screen Only (`TarotScreen`)** implementing 1-card (*Thông điệp ngày* `kieu_trai = 1`) and 3-card (*Quá khứ · Hiện tại · Tương lai* `kieu_trai = 3`) 78-card Tarot spreads persisted in SQLDelight `tarot_draw` with procedural heritage vector card art (**Decision D6**).

## Key Insights
- **Composite Primary Key Idempotency (`schema-latest.sql`):** `tarot_draw.id` uses `<julian_day>:<kieu_trai>:<vi_tri>` (`kieu_trai = 1 | 3`). Re-drawing on the same Julian Day overwrites that day's slot cleanly via `INSERT OR REPLACE` rather than duplicating rows.
- **Original Procedural Vector Tarot Deck (`Decision D6 & D7`):** Render crisp ornamental vector Tarot cards (`TarotVectorCard.kt`: Roman numerals, suit emblems *Wands/Cups/Swords/Pentacles*, gold foil `DecorFrame`, 180° rotation when `reversed = 1`) — zero proprietary images from `references/`, and optional self-hosted deck pack interface (`DeckStore`) disabled by default offline.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\45-tarot.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-45-tarot.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Spread mode switch (`Trải 1 lá hôm nay` vs `Trải 3 lá Quá khứ · Hiện tại · Tương lai`), interactive 78-card fan shuffle & flip animation, upright vs reversed (`Ngược`) badge, brief card summary + `Xem giải nghĩa chi tiết →` (Phase 47), and `Lịch sử trải bài` button (Phase 48).
- **Design Sign-Off Checklist:**
  - [ ] Card flip animation honors `PerfTier == REDUCED` / OS reduced-motion by falling back to clean crossfade.
  - [ ] Card back & face frames use `gold`, `vermilion`, `ink`, and `paper` theme tokens.

## Requirements
### Functional
1. **Persistence & Domain Slice:** `TarotDeckCatalog` (`files/deck_catalog.json` slugs for all 78 cards `major_00_fool..pentacles_14_king`), `TarotDrawEngine` (CSPRNG Fisher–Yates shuffle + upright/reversed bit), and `TarotHistoryRepository` (`TraditionAndTools.sq` queries isolating `kieu_trai IN (1, 3)`).
2. **Screen 45 UI (`ui.tarot.TarotScreen`):** `TarotViewModel` + `TarotVectorCard` + `TarotSpreadTable` + `TarotScreen` wired into `TarotDestination` and `ToolRegistry`.

### Non-Functional
- 78-card shuffle + SQLite upsert `< 5ms`; 60fps card fan scroll.

## Architecture & Data Flow
``mermaid
flowchart LR
    CAT["78 Card Slugs (Major + Minor Arcana)"] --> ENG["TarotDrawEngine (Shuffle + Reversed)"]
    ENG --> REPO["TarotHistoryRepository (tarot_draw: kieu_trai 1, 3)"]
    REPO --> VM["TarotViewModel"] --> UI["TarotScreen (Fan Picker + Flip Spread)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\TraditionAndTools.sq (add `tarot_draw` queries)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `tarot`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\45-tarot.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-45-tarot.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\divination\{TarotDeckCatalog,TarotDrawEngine}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\divination\TarotHistoryRepository.kt`
- **Create (Screen 45 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tarot\{TarotVectorCard,TarotUiState,TarotViewModel,TarotScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\divination\TarotHistoryRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\tarot\TarotViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/45-tarot.md` and `preview/screen-45-tarot.html`.
2. **Implement `TarotDeckCatalog`, `TarotDrawEngine` & `TarotHistoryRepository`:** Verify `<julian_day>:<kieu_trai>:<vi_tri>` same-day overwrite invariant.
3. **Build `TarotVectorCard`, `TarotViewModel` & `TarotScreen`:** Wire into `TarotDestination` and `ToolRegistry`.
4. **Verify & Run Review Gate #9:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 42–46 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-45-tarot.html`); refine `pages/45-tarot.md` only if edge cases arise during coding
- [ ] Implement `TarotDeckCatalog` (78 slugs), `TarotDrawEngine`, and `TarotHistoryRepository`
- [ ] Pass `TarotHistoryRepositoryTest` (same-JDN overwrite + isolation from `101/103` playing cards)
- [ ] Implement `TarotVectorCard`, `TarotViewModel`, and `TarotScreen`
- [ ] Pass `TarotViewModelTest`, `:androidApp:assembleDebug`, and Review Gate #9

## Success Criteria
- `:shared:testDebugUnitTest` passes `TarotHistoryRepositoryTest` and `TarotViewModelTest`.
- `:androidApp:assembleDebug` succeeds with interactive 1-card & 3-card `TarotScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| 3-card spread drawing duplicate card slugs in one spread | Low × High | Draw without replacement from the 78-card shuffled array and assert distinctness in unit tests. |

## Security Considerations
- Offline vector rendering by default; zero third-party CDN requests.

## Next Steps
- After Review Gate #9 sign-off, proceed to **Phase 47** (`phase-47-screen-tarot-card.md`) for Screen 46 (`TarotCardScreen`).
