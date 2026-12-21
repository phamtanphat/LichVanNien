# Phase 24 — Screen 23: External Calendar Sources & Feeds (`CalendarSourcesDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 23 Design Spec (created in this phase): `design-system/lich-van-nien/pages/23-calendar-sources.md`
- [Cluster Technical Spec](../../openspec/specs/dong-bo-lich-ngoai/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-23-calendar-sources.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 23
- **Blocks:** Phase 25
- **Scope:** **1 Screen Only (`CalendarSourcesScreen`)** managing subscribed `.ics` feeds (`calendar_source` & `calendar_cache_window`), 7 suggested regional holiday feeds (`VN/US/JP/KR/CN/TW/SG`), and OS device calendars (Android `CalendarContract` / iOS `EventKit`).

## Key Insights
- **Platform Mapping (EventKit → Android `CalendarContract`):** `SystemCalendarBridge` (`expect/actual`) queries `CalendarContract.Calendars` & `CalendarContract.Instances` read-only when `READ_CALENDAR` is granted, and `EKEventStore` on iOS.
- **7 Suggested Public Holiday Feeds:** Pre-packaged HTTPS `.ics` feed catalog with health status (`last_refresh`, HTTP ETag/revision, error badge) and 1-tap enable/disable.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\23-calendar-sources.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-23-calendar-sources.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Device Calendars section (permission grant card + per-calendar visibility switches), Subscribed `.ics` URLs list with `Làm mới` spinner & `Cập nhật 10 phút trước` status, and 7 Suggested Regional Feeds (`Việt Nam`, `Nhật Bản`, `Hàn Quốc`, `Mỹ`, `Singapore`, `Đài Loan`, `Trung Quốc`).
- **Design Sign-Off Checklist:**
  - [ ] Feed health errors (`seal` badge) show actionable retry buttons without blocking local calendar usage.
  - [ ] Every toggle row meets `>= 52dp` height.

## Requirements
### Functional
1. **Sync & Platform Slice:** `CalendarSyncService` (Ktor HTTPS client + `calendar_source` / `imported_occurrence` / `calendar_cache_window` refresh) + `SystemCalendarBridge` (`expect/actual` Android `CalendarContract` / iOS `EventKit`).
2. **Screen 23 UI (`ui.events.CalendarSourcesScreen`):** `CalendarSourcesViewModel` + `CalendarSourcesScreen` with add-URL dialog, suggested feed toggles, OS calendar toggles, and `Làm mới tất cả` action.

### Non-Functional
- HTTP feed refresh uses `15s` connect/read timeout and `2 MiB` response cap.

## Architecture & Data Flow
``mermaid
flowchart LR
    SYS["SystemCalendarBridge (CalendarContract / EventKit)"] --> VM["CalendarSourcesViewModel"]
    HTTPS["Ktor HTTPS Feed (<= 2 MiB)"] --> CSS["CalendarSyncService -> calendar_source & imported_occurrence"]
    CSS --> VM --> UI["CalendarSourcesScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\gradle\libs.versions.toml & shared\build.gradle.kts (add Ktor client core/okhttp/darwin for HTTPS `.ics` subscriptions)`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml (add `INTERNET` and optional `READ_CALENDAR`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\23-calendar-sources.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-23-calendar-sources.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\ics\{CalendarSyncService,SuggestedFeeds}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\SystemCalendarBridge.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\SystemCalendarBridge.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\SystemCalendarBridge.ios.kt`
- **Create (Screen 23 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\events\{CalendarSourcesUiState,CalendarSourcesViewModel,CalendarSourcesScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\ics\CalendarSyncServiceTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\events\CalendarSourcesViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/23-calendar-sources.md` and `preview/screen-23-calendar-sources.html`.
2. **Implement `CalendarSyncService` & `SystemCalendarBridge`:** Wire Ktor `.ics` fetcher and read-only `CalendarContract` / `EventKit` bridge.
3. **Build `CalendarSourcesViewModel` & `CalendarSourcesScreen`:** Connect from `EventsScreen` and `SettingsScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-23-calendar-sources.html`); refine `pages/23-calendar-sources.md` only if edge cases arise during coding
- [x] Add Ktor client (`okhttp` / `darwin`) and implement `CalendarSyncService` + `SuggestedFeeds`
- [x] Implement `SystemCalendarBridge` (`androidMain` `CalendarContract` / `iosMain` `EventKit`)
- [x] Implement `CalendarSourcesViewModel` and `CalendarSourcesScreen`
- [x] Pass `CalendarSyncServiceTest`, `CalendarSourcesViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `CalendarSyncServiceTest` and `CalendarSourcesViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `CalendarSourcesScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Denying `READ_CALENDAR` crashing `CalendarSourcesScreen` | Medium × Medium | Treat `READ_CALENDAR` as strictly optional; `.ics` subscriptions work 100% without OS calendar permission. |

## Security Considerations
- Enforce HTTPS-only subscription URLs, `<= 3` redirects, SSRF host check, and read-only `READ_CALENDAR` access (never mutate user's system calendars without explicit export).

## Next Steps
- Proceed to **Phase 25** (`phase-25-screen-imported-events.md`) for Screen 24 (`ImportedEventsScreen`).
