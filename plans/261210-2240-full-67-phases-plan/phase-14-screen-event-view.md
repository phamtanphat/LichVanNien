# Phase 14 — Screen 13: Event Detail, Checklist & Share (`EventViewDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 13 Design Spec (created in this phase): `design-system/lich-van-nien/pages/13-event-view.md`
- [Cluster Technical Spec](../../openspec/specs/su-kien-ke-hoach/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-13-event-view.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 13
- **Blocks:** Phase 27
- **Scope:** **1 Screen Only (`EventViewScreen`)** displaying a single event occurrence's Solar/Lunar metadata, interactive preparation checklist (`done_for` occurrence tracking), tagged people, `.ics` / URL-fragment event share payload, and Edit/Delete actions.

## Key Insights
- **Occurrence-Scoped Checklist Completion (`done_for`):** `event_checklist_item.done_for` tracks completion per occurrence key (`YYYY-MM-DD`) so an annual *Giỗ* checklist resets cleanly next year without losing item definitions.
- **Privacy-Preserving Share Payload:** Sharing encodes event fields into a compact URL-safe Base64url fragment (`lichvannien://event-share#<payload>`) + human-readable Vietnamese summary via native `ShareSheet` (`expect/actual`), sending zero data to any server.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\13-event-view.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-13-event-view.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Hero event card (category badge, Solar + Lunar dates, countdown badge), interactive preparation checklist with progress bar (`3/7 hoàn thành`) and linked prayer shortcut chip (`prayer_id`), reminder list, Share sheet preview, and Delete confirmation (`Chỉ lần này` vs `Toàn bộ chuỗi`).
- **Design Sign-Off Checklist:**
  - [ ] Checklist rows have `>= 48dp` height with strikethrough + `inkFaint` transition when checked.
  - [ ] Destructive Delete uses `seal` semantic token and confirmation dialog.

## Requirements
### Functional
1. **Share & Platform Slice:** `EventShareCodec` (Base64url JSON fragment encode/decode with size cap `<= 4 KiB`) + `PlatformShareSheet` (`expect/actual`: Android `Intent.ACTION_SEND`, iOS `UIActivityViewController`).
2. **Screen 13 UI (`ui.events.EventViewScreen`):** `EventViewViewModel(eventId, occurrenceDate)` + `EventViewScreen` with live checklist toggling, Edit (`EventEditDestination`), Share, and series-aware Delete.

### Non-Functional
- Checklist toggle persists and updates UI state optimistically in `< 5ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    ARG["EventViewDestination(eventId, occurrenceIso)"] --> VM["EventViewViewModel"]
    REPO["EventRepository + ChecklistRepository"] --> VM
    VM --> UI["EventViewScreen -> ShareSheet / EventEditDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\13-event-view.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-13-event-view.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\share\EventShareCodec.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\PlatformShareSheet.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\PlatformShareSheet.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\PlatformShareSheet.ios.kt`
- **Create (Screen 13 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\events\{EventViewUiState,EventViewViewModel,EventViewScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\share\EventShareCodecTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\events\EventViewViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/13-event-view.md` and `preview/screen-13-event-view.html`.
2. **Implement `EventShareCodec` & `PlatformShareSheet`:** Multiplatform text/link sharing + occurrence-keyed checklist completion.
3. **Build `EventViewViewModel` & `EventViewScreen`:** Wire tap-through from `EventsScreen` and `MonthScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-13-event-view.html`); refine `pages/13-event-view.md` only if edge cases arise during coding
- [x] Implement `EventShareCodec` and `PlatformShareSheet` (`androidMain` / `iosMain`)
- [x] Implement `EventViewViewModel` and `EventViewScreen` with `done_for` occurrence checklist state
- [x] Pass `EventShareCodecTest`, `EventViewViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `EventShareCodecTest` (round-trip + oversized rejection) and `EventViewViewModelTest`.
- `:androidApp:assembleDebug` succeeds; tapping any event opens `EventViewScreen` with interactive checklist and Android share sheet.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Checking an item on 2026 occurrence accidentally marks 2027 occurrence done | Medium × Medium | Store `done_for = occurrenceIsoDate` rather than a global boolean and assert multi-year isolation in `EventViewViewModelTest`. |

## Security Considerations
- Cap decoded share fragment length to `4096` bytes and sanitize control characters before previewing.

## Next Steps
- Proceed to **Phase 15** (`phase-15-screen-past-events.md`) for Screen 14 (`PastEventsScreen`).
