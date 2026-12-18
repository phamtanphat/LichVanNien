# Phase 12 — Screen 11: Events, Plans & Countdowns Tab (`TopDestination.Events`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 11 Design Spec (created in this phase): `design-system/lich-van-nien/pages/11-events-tab.md`
- [Cluster Technical Spec](../../openspec/specs/su-kien-ke-hoach/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-11-events-tab.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 06
- **Blocks:** Phase 13, Phase 16
- **Scope:** **1 Screen Only (`EventsScreen` on `TopDestination.Events`)** displaying upcoming Solar/Lunar events, quick Plan/Todo tasks (`todo` table), pinned countdown cards (`event_countdown`), and folding in the cross-platform `NotificationScheduler` engine.

## Key Insights
- **First-Use Prerequisite — Notification Engine:** Per `docs/roadmap-all-screens.md`, Phase 12 brings `NotificationScheduler` (`expect/actual`: Android `AlarmManager` / `WorkManager` + notification channels + `POST_NOTIFICATIONS` runtime permission check; iOS `UNUserNotificationCenter` respecting the **64-pending notification cap** via `ReminderPlanner` rolling window).
- **Inline Quick-Todo Creation:** Users can check off or add a quick single-line `Todo` right on `EventsScreen` (`todo` SQLDelight table), while full Event creation/editing navigates to `EventEditDestination` (built in Phase 13).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\11-events-tab.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-11-events-tab.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 3-segment header (`Sắp tới`, `Kế hoạch / Việc cần làm`, `Đếm ngược`), featured countdown cards, upcoming Solar & Lunar event timeline (`Giỗ`, `Rằm`, `Sinh nhật`), inline Todo checkbox list + quick-add bar, and `+` FAB.
- **Design Sign-Off Checklist:**
  - [x] Lunar recurring events clearly display both resolved Gregorian date and `Âm lịch` pill.
  - [x] Todo checkboxes and `+` FAB meet `>= 48×48dp` hit target.

## Requirements
### Functional
1. **Repositories & Notification Slice:** `EventRepository` (read queries + occurrence projection stub ready for Phase 13 writes), `EventCategoryRepository` (seeded default categories), `TodoRepository` (CRUD + completion toggle on `todo` table), and `ReminderPlanner` + `NotificationScheduler` (`64`-item prioritized queue).
2. **Screen 11 UI (`ui.events`):** `EventsViewModel` + `EventsPane` + `EventsScreen` replacing the Phase 02 placeholder on `TopDestination.Events`, with quick-links to `PastEventsDestination`, `AlarmClockDestination`, and `+` FAB targeting `EventEditDestination`.

### Non-Functional
- `ReminderPlanner` rolling 64-notification window computes in `< 10ms`.
- Smooth 60fps `LazyColumn` with stable database UUID keys.

## Architecture & Data Flow
``mermaid
flowchart LR
    DB["SQLDelight (event, event_category, event_countdown, todo)"] --> REPO["EventRepository + TodoRepository"]
    REPO --> RP["ReminderPlanner (Top 64 Queue) -> NotificationScheduler (Android/iOS)"]
    REPO --> VM["EventsViewModel"] --> UI["EventsScreen (TopDestination.Events)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\{Event,DayNoteAndTodo}.sq (add full CRUD & range queries)`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml (add `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, reminder receiver)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt (bind `TopDestination.Events` -> `EventsScreen`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\11-events-tab.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-11-events-tab.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\events\{EventRepository,EventCategoryRepository,TodoRepository}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\reminder\{ReminderPlanner,NotificationScheduler}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\domain\reminder\{NotificationScheduler.android,BootReminderReceiver}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\domain\reminder\NotificationScheduler.ios.kt`
- **Create (Screen 11 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\events\{EventsUiState,EventsViewModel,EventsPane,EventsScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\reminder\ReminderPlannerTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\events\TodoAndEventRepoTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\events\EventsViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/11-events-tab.md` and `preview/screen-11-events-tab.html`.
2. **Implement Repositories & `NotificationScheduler`:** Wire SQLDelight `EventRepository`, `TodoRepository`, `ReminderPlanner` (64-cap), and Android/iOS notification schedulers.
3. **Build `EventsViewModel` & `EventsScreen`:** Wire live into `TopDestination.Events` (all 4 top-level tabs are now live!).
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-11-events-tab.html`); refine `pages/11-events-tab.md` only if edge cases arise during coding
- [x] Implement `EventRepository`, `EventCategoryRepository`, and `TodoRepository`
- [x] Implement `ReminderPlanner` (64-cap) and `NotificationScheduler` (`androidMain` / `iosMain`)
- [x] Implement `EventsViewModel` and `EventsScreen` on `TopDestination.Events`
- [x] Pass `ReminderPlannerTest`, `TodoAndEventRepoTest`, `EventsViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `ReminderPlannerTest` (asserting `<= 64` scheduled items ordered by next trigger UTC), `TodoAndEventRepoTest`, and `EventsViewModelTest`.
- `:androidApp:assembleDebug` succeeds with all 4 bottom-navigation tabs (`Today`, `Month`, `Events`, `Settings`) live.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Android 13+ crashes or silently drops notifications without `POST_NOTIFICATIONS` permission | High × Medium | Check permission before scheduling and show a non-blocking inline banner on `EventsScreen` prompting permission grant when reminders are enabled. |

## Security Considerations
- Use `PendingIntent.FLAG_IMMUTABLE` on all Android notification intents.

## Next Steps
- Proceed to **Phase 13** (`phase-13-screen-event-edit.md`) for Screen 12 (`EventEditScreen`).
