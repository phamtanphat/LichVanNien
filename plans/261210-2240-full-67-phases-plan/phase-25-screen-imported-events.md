# Phase 25 — Screen 24: Imported External Events (`ImportedEventsDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 24 Design Spec (created in this phase): `design-system/lich-van-nien/pages/24-imported-events.md`
- [Cluster Technical Spec](../../openspec/specs/dong-bo-lich-ngoai/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-24-imported-events.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 24
- **Blocks:** None
- **Scope:** **1 Screen Only (`ImportedEventsScreen`)** browsing cached `imported_occurrence` items across active `calendar_source` feeds and OS calendars, with source filter chips, search, and 1-tap clone into personal `EventRepository`.

## Key Insights
- **Read-Only Upstream vs Local Clone:** External feed items (`imported_occurrence`) are overwritten on feed refresh, so users who want custom checklists or reminders tap `Lưu thành sự kiện cá nhân` to clone into `event`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\24-imported-events.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-24-imported-events.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Source filter pills (`Tất cả nguồn`, `Ngày lễ Nhật Bản`, `Google Calendar`), month-grouped occurrence cards with source color dot, detail modal, and `Sao chép vào Sự kiện cá nhân` CTA.
- **Design Sign-Off Checklist:**
  - [ ] Source badge clearly identifies external origin so users distinguish subscribed feeds from personal events.

## Requirements
### Functional
1. **Data Slice:** `CalendarSourceRepository.queryImportedOccurrences(sourceId?, query?, fromUtc, toUtc)` + `cloneOccurrenceToPersonalEvent(occurrence)`.
2. **Screen 24 UI (`ui.events.ImportedEventsScreen`):** `ImportedEventsViewModel` + `ImportedEventsScreen` wired from `CalendarSourcesScreen` and `EventsScreen`.

### Non-Functional
- Filtering 1,000 cached occurrences completes in `< 15ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    DB["imported_occurrence JOIN calendar_source"] --> CSR["CalendarSourceRepository"]
    CSR --> VM["ImportedEventsViewModel"] --> UI["ImportedEventsScreen -> Clone to EventRepository"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\calendar\CalendarSourceRepository.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\24-imported-events.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-24-imported-events.html`
- **Create (Screen 24 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\events\{ImportedEventsUiState,ImportedEventsViewModel,ImportedEventsScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\events\ImportedEventsViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/24-imported-events.md` and `preview/screen-24-imported-events.html`.
2. **Build `ImportedEventsViewModel` & `ImportedEventsScreen`:** Source filter, search, and 1-tap personal event clone.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-24-imported-events.html`); refine `pages/24-imported-events.md` only if edge cases arise during coding
- [x] Add `queryImportedOccurrences` and clone helper to `CalendarSourceRepository`
- [x] Implement `ImportedEventsViewModel` and `ImportedEventsScreen`
- [x] Pass `ImportedEventsViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `ImportedEventsViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `ImportedEventsScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Disabled `calendar_source` (`enabled = 0`) still showing in default view | Low × Medium | Join `calendar_source` and filter `cs.enabled = 1 AND cs.deleted = 0` by default. |

## Security Considerations
- Sanitize imported `DESCRIPTION` / `LOCATION` strings as plain text (strip raw HTML tags).

## Next Steps
- Proceed to **Phase 26** (`phase-26-screen-quotes.md`) for Screen 25 (`QuotesScreen`) + **5-Phase Scope Review Gate #5 (Phases 22–26)**.
