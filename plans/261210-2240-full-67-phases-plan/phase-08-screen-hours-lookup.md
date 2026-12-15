# Phase 08 — Screen 07: Auspicious Hours Lookup (`HoursDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 07 Design Spec (created in this phase): `design-system/lich-van-nien/pages/07-hours-lookup.md`
- [Cluster Technical Spec](../../openspec/specs/lich-van-nien/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-07-hours-lookup.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed (`detekt` 0 issues, `:shared:testAndroidHostTest` 81/81 pass including `NextGoodHourTest`, `HoursViewModelTest`, `DesignSystemAuditTest`, `:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Complexity:** S
- **Blocked By:** Phase 06
- **Blocks:** Phase 11
- **Scope:** **1 Screen Only (`HoursScreen`)** dedicated to inspecting all 12 two-hour *Can Chi* slots (*Tý..Hợi*), *Hoàng Đạo / Hắc Đạo* deities, *Tiểu Lục Nhâm* palaces, *Giờ Chập* boundary notes, and next auspicious hour countdown for any date.

## Key Insights
- **Early vs Late Tý Hour (*Tý Đầu / Tý Cuối*):** Vietnamese almanac users frequently ask whether `23:00–00:00` belongs to today or tomorrow's day stem; `GioChap.kt` surfaces an explicit note explaining the `23:00` *Giờ Tý* transition.
- **Live Active Slot Highlight:** When viewing `todayInVietnam`, highlight the active 2-hour slot (`jade` border if Hoàng Đạo, `inkFaint` if Hắc Đạo) and display countdown minutes to `NextGoodHour`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\07-hours-lookup.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-07-hours-lookup.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Date stepper (`‹ DD/MM/YYYY ›`), filter toggle (`Tất cả 12 giờ` vs `Chỉ 6 Giờ Hoàng Đạo`), active current-hour highlight banner (`Giờ hiện tại` + `Giờ tốt kế tiếp`), Lục Nhâm badge per slot, and `23:00` *Giờ Tý* explainer card.
- **Design Sign-Off Checklist:**
  - [x] Time ranges (`23:00–01:00`) use `tabular-nums` and never wrap awkwardly on `360dp` width.
  - [x] Hoàng Đạo vs Hắc Đạo uses text badge + icon shape, never color alone.

## Requirements
### Functional
1. **Domain Slice (`NextGoodHour` & `GioChap`):** Compute active slot and exact minutes until the next Hoàng Đạo window across midnight (`NextMidnight`) in `Asia/Ho_Chi_Minh`.
2. **Screen 07 UI (`ui.hours`):** `HoursViewModel(initialIsoDate)` + `HoursScreen` with date stepper, `Hoàng Đạo only` filter chip, 12-hour timeline cards (Can Chi giờ, Thần sát 12 tên, Lục Nhâm, hướng xuất hành theo giờ), and quick jump to `DayDetailDestination`.
3. **Navigation Wiring:** Register `HoursDestination(val initialIsoDate: String? = null)` in `Destinations.kt`, `LichVanNienNavHost.kt`, and `AppModule.kt`.

### Non-Functional
- 12-slot recalculation on date step `< 0.5ms`.
- All interactive chips and date steppers `>= 48dp`.

## Architecture & Data Flow
``mermaid
flowchart LR
    DT["Selected IsoDate + Vietnam Clock"] --> NGH["HoangDaoHours + NextGoodHour + GioChap"]
    NGH --> VM["HoursViewModel"] --> UI["HoursScreen (12-Slot Timeline)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\Destinations.kt (add `HoursDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\07-hours-lookup.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-07-hours-lookup.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\{NextGoodHour,GioChap}.kt`
- **Create (Screen 07 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\hours\{HoursUiState,HoursViewModel,HoursScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\lunar\NextGoodHourTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\hours\HoursViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/07-hours-lookup.md` and `preview/screen-07-hours-lookup.html`.
2. **Implement `NextGoodHour` & `GioChap`:** Handle cross-midnight `23:00` countdowns in UTC+7.
3. **Build `HoursViewModel` & `HoursScreen`:** Wire into `HoursDestination` and `TodayToolsSheet`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-07-hours-lookup.html`); refine `pages/07-hours-lookup.md` only if edge cases arise during coding
- [x] Implement `NextGoodHour` and `GioChap` with cross-midnight UTC+7 unit tests
- [x] Implement `HoursViewModel` and `HoursScreen`
- [x] Wire `HoursDestination` and pass `:shared:testDebugUnitTest` + `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `NextGoodHourTest` (including `22:30` and `23:15` boundary cases) and `HoursViewModelTest`.
- `:androidApp:assembleDebug` builds cleanly and renders `HoursScreen` on Android.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| 23:00–23:59 clock hour crossing civil midnight | Medium × Medium | Test `22:59`, `23:00`, and `00:01` explicitly in `NextGoodHourTest` with injected `Clock`. |

## Security Considerations
- Validate `initialIsoDate` safely within `1900..2199`.

## Next Steps
- Proceed to **Phase 09** (`phase-09-screen-week.md`) for Screen 08 (`WeekScreen`).
