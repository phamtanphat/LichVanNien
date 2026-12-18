# Phase 17 — Screen 16: Alarm Create & Edit (`AlarmEditDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 16 Design Spec (created in this phase): `design-system/lich-van-nien/pages/16-alarm-edit.md`
- [Cluster Technical Spec](../../openspec/specs/su-kien-ke-hoach/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-16-alarm-edit.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** S
- **Blocked By:** Phase 16
- **Blocks:** None
- **Scope:** **1 Screen Only (`AlarmEditScreen`)** for creating, editing, or deleting a custom Solar weekday or Lunar day-of-month alarm (hour/minute wheel/stepper, repeat mode, label, snooze duration, vibration toggle).

## Key Insights
- **Dual Repeat Modes:** Let users pick either **Theo thứ Dương lịch** (`T2..CN` chips) or **Theo ngày Âm lịch** (`Mùng 1`, `Hôm Rằm 15`, `Ngày 30/Cuối tháng`, or custom lunar day `1..30`).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\16-alarm-edit.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-16-alarm-edit.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Large `HH : mm` 24-hour stepper/wheel, Solar Weekday vs Lunar Day-of-Month segmented selector, label input (`Thắp hương Rằm`), snooze chips (`5p`, `10p`, `15p`), Save & Delete buttons, and live `Sẽ kêu vào: ...` preview subtitle.
- **Design Sign-Off Checklist:**
  - [ ] Hour/minute selectors and weekday pills meet `>= 48×48dp` with `tabular-nums`.
  - [ ] Live preview subtitle immediately confirms the next resolved Gregorian date & time.

## Requirements
### Functional
1. **Screen 16 UI (`ui.alarm.AlarmEditScreen`):** `AlarmEditViewModel(alarmId: String?)` validating fields, computing live `nextTriggerPreview` via `NextAlarmCalculator`, saving/deleting via `AlarmRepository` + `PlatformAlarmScheduler`, and popping back to `AlarmClockScreen`.

### Non-Functional
- Live `nextTriggerPreview` updates in `< 1ms` on every time/day toggle.

## Architecture & Data Flow
``mermaid
flowchart LR
    UI["AlarmEditScreen (Time + Weekday / Lunar Rule)"] --> VM["AlarmEditViewModel"]
    VM --> NAC["NextAlarmCalculator (Live Preview)"]
    VM --> AR["AlarmRepository -> PlatformAlarmScheduler"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\16-alarm-edit.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-16-alarm-edit.html`
- **Create (Screen 16 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\alarm\{AlarmEditUiState,AlarmEditViewModel,AlarmEditScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\alarm\AlarmEditViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/16-alarm-edit.md` and `preview/screen-16-alarm-edit.html`.
2. **Build `AlarmEditViewModel` & `AlarmEditScreen`:** Connect `+` and row tap from `AlarmClockScreen`.
3. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-16-alarm-edit.html`); refine `pages/16-alarm-edit.md` only if edge cases arise during coding
- [x] Implement `AlarmEditViewModel` and `AlarmEditScreen`
- [x] Wire `AlarmEditDestination` from `AlarmClockScreen`
- [x] Pass `AlarmEditViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `AlarmEditViewModelTest`.
- `:androidApp:assembleDebug` succeeds; creating/editing/deleting alarms updates `AlarmClockScreen` and OS scheduled alarms.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Lunar day 30 alarm skipped in 29-day lunar month | Medium × Medium | Support `Cuối tháng Âm (29 hoặc 30)` option in `NextAlarmCalculator` so monthly ancestral eve alarms always ring on the final lunar day. |

## Security Considerations
- Cap alarm label length to `120` chars.

## Next Steps
- Proceed to **Phase 18** (`phase-18-screen-notes.md`) for Screen 17 (`NotesScreen`).
