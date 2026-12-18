# Phase 22 — Screen 21: Global Search & Date Jump (`SearchDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 21 Design Spec (created in this phase): `design-system/lich-van-nien/pages/21-global-search.md`
- [Cluster Technical Spec](../../openspec/specs/lich-van-nien/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-21-global-search.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 13, Phase 19
- **Blocks:** Phase 54
- **Scope:** **1 Screen Only (`SearchScreen`)** unifying instant search across Events, Todos, 74 Holidays, Daily Notes, Memories, App Tools, and smart Vietnamese date expressions (`15/8 âm`, `29/01/2025`, `tết 2027`, `rằm tháng 7`) with 1-tap jump.

## Key Insights
- **Smart Date Expression Parser (`DateQueryParser`):** Typing `15/8 âm`, `30/4`, `2026-12-09`, or `mùng 1 tháng 6 nhuận 2025` surfaces an instant top `Nhảy đến ngày` card resolving both Solar & Lunar equivalents.
- **Diacritic-Normalized Multi-Source Aggregator (`GlobalSearch`):** Runs parallel coroutines over `DateQueryParser`, `ToolRegistry`, `YearHolidays`, `EventRepository`, and `DayNoteRepository` with `150ms` debounce.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\21-global-search.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-21-global-search.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Auto-focused search bar with clear button, filter tabs (`Tất cả`, `Ngày & Lễ`, `Sự kiện`, `Ghi chú`, `Tiện ích`), top `Nhảy thẳng tới ngày` match card (`15/08 Âm → 25/09/2026`), highlighted match snippets, and recent search chips.
- **Design Sign-Off Checklist:**
  - [ ] Matched substring highlights use `vermilion` bold text (`>= 4.5:1` contrast), never low-contrast yellow.
  - [ ] Every result row meets `>= 52dp` touch height.

## Requirements
### Functional
1. **Domain Slice (`GlobalSearch` & `DateQueryParser`):** Vietnamese accent-insensitive normalizer, smart Solar/Lunar query parser (`DD/MM`, `DD/MM/YYYY`, `DD/MM âm`, `rằm tháng M`), and unified `GlobalSearchResults`.
2. **Screen 21 UI (`ui.search.SearchScreen`):** `SearchViewModel` + `SearchScreen` accessible from `MonthScreen`, `EventsScreen`, and `TodayToolsSheet`.

### Non-Functional
- Combined search across all local repositories completes in `< 25ms`.

## Architecture & Data Flow
``mermaid
flowchart TD
    Q["User Query (150ms Debounce)"] --> GS["GlobalSearch + DateQueryParser"]
    GS --> S1["Date Jump + YearHolidays"]
    GS --> S2["EventRepository + TodoRepository"]
    GS --> S3["DayNoteRepository + ToolRegistry"]
    S1 & S2 & S3 --> UI["SearchScreen -> Target Destination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\21-global-search.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-21-global-search.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\search\{VietnameseTextNormalizer,DateQueryParser,GlobalSearch}.kt`
- **Create (Screen 21 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\search\{SearchUiState,SearchViewModel,SearchScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\search\{DateQueryParserTest,GlobalSearchTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\search\SearchViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/21-global-search.md` and `preview/screen-21-global-search.html`.
2. **Implement `VietnameseTextNormalizer`, `DateQueryParser` & `GlobalSearch`:** Multi-source parallel search.
3. **Build `SearchViewModel` & `SearchScreen`:** Wire search icon triggers from `TodayToolsSheet`, `MonthScreen`, and `EventsScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-21-global-search.html`); refine `pages/21-global-search.md` only if edge cases arise during coding
- [x] Implement `VietnameseTextNormalizer`, `DateQueryParser`, and `GlobalSearch`
- [x] Pass `DateQueryParserTest` (`15/8 am`, `ram thang 7`, `29/02/2024`) and `GlobalSearchTest`
- [x] Implement `SearchViewModel` and `SearchScreen`
- [x] Pass `SearchViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `DateQueryParserTest`, `GlobalSearchTest`, and `SearchViewModelTest`.
- `:androidApp:assembleDebug` succeeds; searching accented or unaccented Vietnamese finds dates, holidays, events, notes, and tools.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Rapid typing launching stale concurrent SQLite queries | Medium × Low | Use `flatMapLatest` + `debounce(150)` in `SearchViewModel` so superseded queries cancel immediately. |

## Security Considerations
- Escape SQLite wildcard characters and cap query string length to `128` chars.

## Next Steps
- Proceed to **Phase 23** (`phase-23-screen-event-import.md`) for Screen 22 (`EventImportScreen`).
