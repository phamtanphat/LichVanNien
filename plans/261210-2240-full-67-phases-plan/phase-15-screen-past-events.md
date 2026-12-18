# Phase 15 — Screen 14: Past Events History (`PastEventsDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 14 Design Spec (created in this phase): `design-system/lich-van-nien/pages/14-past-events.md`
- [Cluster Technical Spec](../../openspec/specs/su-kien-ke-hoach/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-14-past-events.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 13
- **Blocks:** None
- **Scope:** **1 Screen Only (`PastEventsScreen`)** listing completed/elapsed Solar & Lunar event occurrences grouped reverse-chronologically by year/month with `Đã qua N ngày / N năm` badges, category filter, and search.

## Key Insights
- **Bounded Backward Window (`PastEventsList`):** Infinite backward expansion of recurring events to 1900 would generate thousands of rows; default to a clean **last 24 months** window with a `Xem thêm năm trước` pagination button.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\14-past-events.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-14-past-events.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Search bar, category filter chips, year/month sticky headers (`Tháng 11/2026`), elapsed duration badge (`24 ngày trước`, `Kỷ niệm 5 năm`), and tap-to-open `EventViewScreen`.
- **Design Sign-Off Checklist:**
  - [ ] Muted `inkFaint` styling distinguishes past occurrences from upcoming events while keeping primary title contrast `>= 4.5:1`.

## Requirements
### Functional
1. **Domain Slice (`PastEventsList`):** Reverse-chronological occurrence generator over `[today - windowMonths, today - 1 day]` including anniversary year count (`anniversary == 1`).
2. **Screen 14 UI (`ui.events.PastEventsScreen`):** `PastEventsViewModel` + `PastEventsScreen` with search, category filter, `Tải thêm 1 năm trước` pagination, and tap-through to `EventViewDestination`.

### Non-Functional
- 24-month past occurrence query + sort `< 12ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    REPO["EventRepository"] --> PEL["PastEventsList (Bounded Reverse Window)"]
    PEL --> VM["PastEventsViewModel"] --> UI["PastEventsScreen -> EventViewDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\14-past-events.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-14-past-events.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\events\PastEventsList.kt`
- **Create (Screen 14 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\events\{PastEventsUiState,PastEventsViewModel,PastEventsScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\events\PastEventsListTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\events\PastEventsViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/14-past-events.md` and `preview/screen-14-past-events.html`.
2. **Implement `PastEventsList`:** Reverse-chronological bounded projection.
3. **Build `PastEventsViewModel` & `PastEventsScreen`:** Wire from `EventsScreen` header history button.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-14-past-events.html`); refine `pages/14-past-events.md` only if edge cases arise during coding
- [x] Implement `PastEventsList` and pass `PastEventsListTest`
- [x] Implement `PastEventsViewModel` and `PastEventsScreen`
- [x] Wire `PastEventsDestination` and pass `PastEventsViewModelTest` + `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `PastEventsListTest` and `PastEventsViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working history view from `EventsScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Daily recurring events flooding past history list | Medium × Medium | Collapse `DAILY` recurring series in `PastEventsList` to show only the most recent past occurrence unless expanded. |

## Security Considerations
- Exclude soft-deleted events (`deleted = 1`).

## Next Steps
- Proceed to **Phase 16** (`phase-16-screen-alarm-clock.md`) for Screen 15 (`AlarmClockScreen`) + **5-Phase Scope Review Gate #3 (Phases 12–16)**.
