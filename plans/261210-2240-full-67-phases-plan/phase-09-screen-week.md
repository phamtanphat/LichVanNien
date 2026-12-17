# Phase 09 — Screen 08: Dual-Calendar Week View (`WeekDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 08 Design Spec (created in this phase): `design-system/lich-van-nien/pages/08-week.md`
- [Cluster Technical Spec](../../openspec/specs/lich-van-nien/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-08-week.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed (`detekt` 0 issues, `:shared:testAndroidHostTest` 83/83 pass including `BuildWeekModelTest` & `WeekViewModelTest`, `:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Complexity:** M
- **Blocked By:** Phase 06
- **Blocks:** Phase 11
- **Scope:** **1 Screen Only (`WeekScreen`)** presenting a Monday-first 7-day Solar–Lunar agenda & auspiciousness overview (`T2..CN`) with horizontal week swiping and daily almanac/event rows.

## Key Insights
- **Monday-First ISO Week Alignment:** Every week starts on Monday (`dayOfWeekMondayOne == 1`) across `1900..2199`, matching `MonthScreen`.
- **Compact Dual-Row Per Day:** Each of the 7 day cards displays Solar + Lunar (`1/6N` leap badge), Day Can Chi + Hoàng/Hắc Đạo dot, top 3 Hoàng Đạo hours, holidays, and local SQLDelight item badges from `DayUserItemsRepository`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\08-week.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-08-week.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Horizontal week header (`Tuần 50 · 07/12 – 13/12/2026`), 7-day selector strip + vertical 7-day agenda cards, `Hôm nay` jump pill, and tap-to-open `DayDetail`.
- **Design Sign-Off Checklist:**
  - [x] All 7 day pills fit cleanly on `360dp` width (`>= 44dp` width × `>= 52dp` height) with `10.sp` floor lunar subscript.
  - [x] Today vs Selected day states match `MonthScreen` visual tokens.

## Requirements
### Functional
1. **Domain Slice (`BuildWeekModel`):** Compute Monday-start 7-day window (`WeekSummaryModel`) for any `IsoDate`, combining `LunarAlmanac` summary + `DayUserItemsRepository` counts.
2. **Screen 08 UI (`ui.week`):** `WeekViewModel` + `WeekPane` + `WeekScreen` with `HorizontalPager` over supported weeks, header jump-to-Month (`DateJumpState`), and tap-to-`DayDetailDestination`.
3. **Navigation Wiring:** Register `WeekDestination(val initialIsoDate: String? = null)` in `Destinations.kt`, `LichVanNienNavHost.kt`, `AppModule.kt`, and `MonthScreen` / `TodayToolsSheet`.

### Non-Functional
- 7-day week model builds in `< 2ms`; smooth 60fps week swipe.

## Architecture & Data Flow
``mermaid
flowchart LR
    DT["Anchor IsoDate"] --> BW["BuildWeekModel (Monday..Sunday)"]
    ALM["LunarAlmanac + DayUserItemsRepository"] --> BW
    BW --> VM["WeekViewModel"] --> UI["WeekScreen (HorizontalPager + 7-Day Agenda)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\Destinations.kt (add `WeekDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\08-week.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-08-week.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\week\BuildWeekModel.kt`
- **Create (Screen 08 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\week\{WeekUiState,WeekViewModel,WeekPane,WeekScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\week\{BuildWeekModelTest,WeekViewModelTest}.kt`

## Implementation Steps
1. **Design First:** Author `pages/08-week.md` and `preview/screen-08-week.html`.
2. **Implement `BuildWeekModel`:** Monday-aligned 7-day builder clamping cleanly at `1900-01-01` and `2199-12-31`.
3. **Build `WeekViewModel` & `WeekScreen`:** Wire pager, `Hôm nay` reset, and `DayDetailDestination` navigation.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-08-week.html`); refine `pages/08-week.md` only if edge cases arise during coding
- [x] Implement `BuildWeekModel` and pass `BuildWeekModelTest`
- [x] Implement `WeekViewModel`, `WeekPane`, and `WeekScreen`
- [x] Wire `WeekDestination` and pass `WeekViewModelTest` + `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `BuildWeekModelTest` and `WeekViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `WeekScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| First week of 1900 or last week of 2199 crossing supported JDN bounds | Low × Medium | Mark out-of-range neighbor days disabled (`isInSupportedRange = false`) rather than throwing. |

## Security Considerations
- Clamp route `initialIsoDate` to `1900..2199`.

## Next Steps
- Proceed to **Phase 10** (`phase-10-screen-year.md`) for Screen 09 (`YearScreen`).
