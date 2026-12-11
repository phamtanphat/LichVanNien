# Phase 49 — Screen 48: 52-Card Playing Card Divination (`BaiTayDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 48 Design Spec (created in this phase): `design-system/lich-van-nien/pages/48-playing-cards.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-48-playing-cards.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 46
- **Blocks:** Phase 50
- **Scope:** **1 Screen Only (`BaiTayScreen`)** implementing traditional Vietnamese **Bói Bài Tây** (52-card full deck or 32-card `7..A` folk spread; 1-card `kieu_trai = 101` & 3-card `kieu_trai = 103` persisted in `tarot_draw`), vector playing-card renderer (*Cơ, Rô, Chuồn/Tép, Bích*), and original authored Vietnamese meanings (**Decision D7**).

## Key Insights
- **Shared `tarot_draw` Table (`101 / 103` Convention):** `schema-latest.sql` explicitly reserves `kieu_trai = 101` (1-card) and `kieu_trai = 103` (3-card) inside `tarot_draw` with composite key `<julian_day>:<kieu_trai>:<vi_tri>` so Playing Cards and Tarot coexist with zero schema migration.
- **Crisp Vector Playing Cards (`PlayingCardVector.kt`):** Draw *Cơ (Hearts)* & *Rô (Diamonds)* in `vermilion` and *Chuồn (Clubs)* & *Bích (Spades)* in `ink` on `surface` card stock — zero external raster assets needed.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\48-playing-cards.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-48-playing-cards.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 1-card vs 3-card (*Sự việc · Diễn biến · Kết quả*) mode switch, 32-card (`7..A`) vs 52-card deck toggle, vector card draw & flip table, suit harmony note (*Đồng chất Đỏ / Đen*), card reading panel, and `Lịch sử bói Bài Tây` button (Phase 50).
- **Design Sign-Off Checklist:**
  - [ ] Red suits use `vermilion` (`>= 4.5:1` on `surface`) rather than neon `#FF0000`.

## Requirements
### Functional
1. **Authored Content & Domain Slice:** `PlayingCardDeck` (`52` slugs `hearts_01_ace..spades_13_king` + `32`-card filter), original `files/bai_tay_meanings_authored.json` (52 cards + 3-suit combo notes), and `TarotHistoryRepository` extensions for `kieu_trai IN (101, 103)`.
2. **Screen 48 UI (`ui.baitay.BaiTayScreen`):** `BaiTayViewModel` + `PlayingCardVector` + `BaiTayScreen` wired into `BaiTayDestination` and `ToolRegistry`.

### Non-Functional
- Draw + SQLite upsert `< 5ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    DECK["PlayingCardDeck (52 / 32 Cards) + bai_tay_meanings_authored.json"] --> VM["BaiTayViewModel"]
    VM --> DB["tarot_draw (kieu_trai = 101 | 103)"]
    VM --> UI["BaiTayScreen (PlayingCardVector + 3-Card Synthesis)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\divination\TarotHistoryRepository.kt (add `101/103` methods)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `bai-tay`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\48-playing-cards.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-48-playing-cards.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\bai_tay_meanings_authored.json`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\divination\PlayingCardDeck.kt`
- **Create (Screen 48 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\baitay\{PlayingCardVector,BaiTayUiState,BaiTayViewModel,BaiTayScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\domain\divination\PlayingCardDeckTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\baitay\BaiTayViewModelTest.kt`

## Implementation Steps
1. **Design & Content Authoring:** Author `pages/48-playing-cards.md`, `preview/screen-48-playing-cards.html`, and original `files/bai_tay_meanings_authored.json`.
2. **Implement `PlayingCardDeck` & `PlayingCardVector`:** Wire `101 / 103` persistence into `TarotHistoryRepository`.
3. **Build `BaiTayViewModel` & `BaiTayScreen`:** Wire into `BaiTayDestination` and `ToolRegistry`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-48-playing-cards.html`); refine `pages/48-playing-cards.md` only if edge cases arise during coding
- [ ] Author original 52-card `files/bai_tay_meanings_authored.json`
- [ ] Implement `PlayingCardDeck` and `PlayingCardVector`
- [ ] Implement `BaiTayViewModel` and `BaiTayScreen` (`kieu_trai` 101 & 103)
- [ ] Pass `PlayingCardDeckTest`, `BaiTayViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `PlayingCardDeckTest` and `BaiTayViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `BaiTayScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Same-day Tarot draw and Playing Card draw colliding in `tarot_draw` | Low × High | Composite ID `<julian_day>:<kieu_trai>:<vi_tri>` keeps `2461384:3:0` (Tarot) and `2461384:103:0` (Bài Tây) 100% disjoint; assert in unit tests. |

## Security Considerations
- Offline vector & static JSON only.

## Next Steps
- Proceed to **Phase 50** (`phase-50-screen-playing-cards-history.md`) for Screen 49 (`BaiTayHistoryScreen`).
