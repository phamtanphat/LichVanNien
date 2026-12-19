# Phase 26 — Screen 25: Quotes Library & Calligraphy Card (`QuotesDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 25 Design Spec (created in this phase): `design-system/lich-van-nien/pages/25-quotes.md`
- [Cluster Technical Spec](../../openspec/specs/van-hoa-thiep/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-25-quotes.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 11
- **Blocks:** Phase 59
- **Scope:** **1 Screen Only (`QuotesScreen`)** browsing 344 public-domain Vietnamese proverbs, *ca dao*, and historical quotes (`quotes.json` excluding `'source' == 'app-cu'` per **Decision D7**), topic filters, favorites, search, and a heritage `CalligraphySheet` preview.

## Key Insights
- **IP Hygiene (`Decision D7`):** Strictly exclude the 6 `'source': 'app-cu'` entries in `StaticContentRepository` and assert `0` occurrences in unit tests.
- **Calligraphy Sheet Preview (`CalligraphySheet.kt`):** Renders any quote on *Giấy Dó* / *Lịch Bloc* / *Mực Đêm* paper with traditional corner frame (`DecorFrame`) and vermilion seal stamp for text/card sharing.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\25-quotes.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-25-quotes.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: `Câu nói hôm nay` hero card, topic filter chips (`Tất cả`, `Ca dao · Tục ngữ`, `Gia đình`, `Đạo lý`, `Yêu thích`), accent-insensitive search, favorite heart/bookmark toggle, and `Xem bản Thư Pháp` modal.
- **Design Sign-Off Checklist:**
  - [ ] Quote text uses `Inter` Italic / SemiBold (or active theme display font) (`18..22.sp`, `1.55x` line-height) with crisp Vietnamese diacritics.

## Requirements
### Functional
1. **Domain Slice (`QuoteSearchIndex` & `QuoteFavorites`):** Diacritic-normalized in-memory index over filtered quotes + DataStore favorite quote IDs.
2. **Screen 25 UI (`ui.quotes`):** `QuotesViewModel` + `QuotesScreen` + `CalligraphySheet`, enabled in `ToolRegistry` and linked from tapping the daily quote on `TodayScreen`.

### Non-Functional
- Search over 344 quotes completes in `< 1ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    QJ["quotes.json (344 clean items, 0 app-cu)"] --> QSI["QuoteSearchIndex + QuoteFavorites (DataStore)"]
    QSI --> VM["QuotesViewModel"] --> UI["QuotesScreen + CalligraphySheet"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `quotes`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\25-quotes.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-25-quotes.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\culture\{QuoteSearchIndex,QuoteFavorites}.kt`
- **Create (Screen 25 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\quotes\{QuotesUiState,QuotesViewModel,CalligraphySheet,QuotesScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\culture\QuoteSearchIndexTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\quotes\QuotesViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/25-quotes.md` and `preview/screen-25-quotes.html`.
2. **Implement `QuoteSearchIndex` & `QuoteFavorites`:** Verify zero `app-cu` entries.
3. **Build `QuotesViewModel`, `CalligraphySheet` & `QuotesScreen`:** Connect from `TodayScreen` quote slot (`OPEN_QUOTES` action) and `ToolsScreen`.
4. **Verify & Run Review Gate #5:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 22–26 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-25-quotes.html`); refine `pages/25-quotes.md` only if edge cases arise during coding
- [x] Implement `QuoteSearchIndex` and `QuoteFavorites`
- [x] Implement `QuotesViewModel`, `CalligraphySheet`, and `QuotesScreen`
- [x] Connect `TodayScreen` `quote` slot tap (`OPEN_QUOTES`) -> `QuotesDestination`
- [x] Pass `QuoteSearchIndexTest`, `QuotesViewModelTest`, `:androidApp:assembleDebug`, and Review Gate #5

## Success Criteria
- `:shared:testDebugUnitTest` passes `QuoteSearchIndexTest` (`0` `app-cu` items) and `QuotesViewModelTest`.
- `:androidApp:assembleDebug` succeeds; tapping `TodayScreen` quote opens `QuotesScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Unfiltered proprietary quote leaking into index | Low × High | Centralize `source != "app-cu"` filter inside `StaticContentRepository` and assert in unit tests. |

## Security Considerations
- Read-only static JSON + DataStore integer IDs.

## Next Steps
- After Review Gate #5 sign-off, proceed to **Phase 27** (`phase-27-screen-greetings.md`) for Screen 26 (`GreetingsScreen`).
