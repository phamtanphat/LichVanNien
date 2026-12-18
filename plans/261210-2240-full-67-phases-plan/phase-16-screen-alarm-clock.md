# Phase 16 — Screen 15: Alarm Clock List (`AlarmClockDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 15 Design Spec (created in this phase): `design-system/lich-van-nien/pages/15-alarm-clock.md`
- [Cluster Technical Spec](../../openspec/specs/su-kien-ke-hoach/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-15-alarm-clock.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 11, Phase 12
- **Blocks:** Phase 17, Phase 62
- **Scope:** **1 Screen Only (`AlarmClockScreen`)** displaying scheduled Solar & Lunar-date alarms (`Mùng 1 / Rằm` worship alarms, morning alarms), toggle switches, next-ring countdown, and Android `AlarmManager.setAlarmClock` exact-alarm scheduling.

## Key Insights
- **Platform Mapping (iOS AlarmKit → Android `AlarmManager.setAlarmClock`):** On Android 12+ (`API 31+`), `setAlarmClock` is uniquely permitted for user-facing alarm clock apps (`USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` check via `canScheduleExactAlarms()`), showing the system status-bar alarm icon and waking Doze reliably.
- **Lunar Ritual Preset Chips:** Supports `Nhắc Mùng 1 & Rằm lúc 06:00` quick toggle alongside custom alarms edited in Phase 17.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\15-alarm-clock.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-15-alarm-clock.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Next-alarm countdown hero (`Đổ chuông sau 7 giờ 15 phút`), alarm cards with large `Inter` `tabular-nums` time (`05:30`), Solar weekday / Lunar `Mùng 1 · Rằm` badges, on/off switch, exact-alarm permission banner, and `+` button.
- **Design Sign-Off Checklist:**
  - [ ] Time numerals (`HH:mm`) use `tabular-nums` at `32.sp` with clear active (`ink`) vs disabled (`inkFaint`) contrast.
  - [ ] Toggle switches and card tap targets meet `>= 48dp`.

## Requirements
### Functional
1. **Alarm Engine Slice (`domain.alarm`):** `AlarmRepository` (persisted via DataStore JSON / `event_reminder_alarm` bridge), `NextAlarmCalculator` (supports weekday bitmask + Lunar day-of-month `1` / `15` triggers), and `PlatformAlarmScheduler` (`expect/actual`: Android `AlarmManager.setAlarmClock` + full-screen/high-priority alarm notification channel; iOS `UNCalendarNotificationTrigger` / `AlarmKit` stub).
2. **Screen 15 UI (`ui.alarm.AlarmClockScreen`):** `AlarmClockViewModel` + `AlarmClockScreen` with toggle switch, `Mùng 1 & Rằm` 1-tap preset, exact-alarm permission deep-link (`ACTION_REQUEST_SCHEDULE_EXACT_ALARM`), and `+` / tap navigation to `AlarmEditDestination` (stubbed until Phase 17).

### Non-Functional
- `NextAlarmCalculator` computes next trigger across Solar weekdays & Lunar months in `< 2ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    AR["AlarmRepository"] --> NAC["NextAlarmCalculator (Weekday + Lunar Mùng 1/Rằm)"]
    NAC --> PAS["PlatformAlarmScheduler (Android setAlarmClock / iOS)"]
    AR --> VM["AlarmClockViewModel"] --> UI["AlarmClockScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml (add `SCHEDULE_EXACT_ALARM`, `AlarmReceiver`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `alarm-clock` tool)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\15-alarm-clock.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-15-alarm-clock.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\alarm\{AlarmModel,AlarmRepository,NextAlarmCalculator,PlatformAlarmScheduler}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\domain\alarm\{PlatformAlarmScheduler.android,AlarmRingReceiver}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\domain\alarm\PlatformAlarmScheduler.ios.kt`
- **Create (Screen 15 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\alarm\{AlarmClockUiState,AlarmClockViewModel,AlarmClockScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\alarm\NextAlarmCalculatorTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\alarm\AlarmClockViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/15-alarm-clock.md` and `preview/screen-15-alarm-clock.html`.
2. **Implement `NextAlarmCalculator` & `PlatformAlarmScheduler`:** Exact alarm scheduling + boot reschedule integration.
3. **Build `AlarmClockViewModel` & `AlarmClockScreen`:** Wire into `AlarmClockDestination` and `ToolRegistry`.
4. **Verify & Run Review Gate #3:** Execute `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 12–16 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-15-alarm-clock.html`); refine `pages/15-alarm-clock.md` only if edge cases arise during coding
- [x] Implement `AlarmRepository`, `NextAlarmCalculator`, and `PlatformAlarmScheduler`
- [x] Implement `AlarmClockViewModel` and `AlarmClockScreen`
- [x] Pass `NextAlarmCalculatorTest`, `AlarmClockViewModelTest`, and `:androidApp:assembleDebug`
- [x] Complete 5-Phase Scope Review Gate (Phases 12–16)

## Success Criteria
- `:shared:testDebugUnitTest` passes `NextAlarmCalculatorTest` (weekday + Lunar `Mùng 1/Rằm` next trigger) and `AlarmClockViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `AlarmClockScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| `SecurityException` on Android 12+ when `canScheduleExactAlarms()` is false | High × High | Always guard `setAlarmClock` with `alarmManager.canScheduleExactAlarms()`; degrade gracefully to window alarm + prompt user via inline banner. |

## Security Considerations
- Export `AlarmRingReceiver` as `android:exported="false"` so external apps cannot spoof alarm broadcasts.

## Next Steps
- After Review Gate #3 sign-off, proceed to **Phase 17** (`phase-17-screen-alarm-edit.md`) for Screen 16 (`AlarmEditScreen`).
