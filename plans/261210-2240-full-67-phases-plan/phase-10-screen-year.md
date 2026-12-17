# Phase 10 — Screen 09: 12-Month Year Overview (`YearDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 09 Design Spec (created in this phase): `design-system/lich-van-nien/pages/09-year.md`
- [Cluster Technical Spec](../../openspec/specs/lich-van-nien/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-09-year.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 06
- **Blocks:** Phase 11
- **Scope:** **1 Screen Only (`YearScreen`)** rendering a 12-month Solar overview (`2×6` phone / `3×4` tablet mini-grids) with Lunar year *Can Chi* + *Nạp Âm* header, leap-month indicator, Tết highlight, and 1-tap jump into `MonthScreen`.

## Key Insights
- **Fast Whole-Year Computation (`BuildYearGrid`):** Computing full 16-block almanacs for 365 days on scroll would waste CPU; `BuildYearGrid` computes only JDN, `Mùng 1 / Rằm` dots, Tết span, leap-month badge, and major holiday markers in `< 8ms` per year.
- **Tết & Leap-Month Banner:** Header immediately shows e.g. `2025 — Ất Tỵ (Phú Đăng Hỏa) · Nhuận tháng 6 Âm · Tết: 29/01/2025`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\09-year.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-09-year.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Year stepper (`‹ 2026 — Bính Ngọ ›`), Tết & Leap-Month summary ribbon, `2×6` mini-month cards (`3×4` on tablet preview toggle), vermilion Tết/major holiday dots, and tap-month -> `MonthScreen` action.
- **Design Sign-Off Checklist:**
  - [x] Mini-month day numerals respect `10.sp` floor (`tabular-nums`); no sub-10sp micro-labels inside mini-cells.
  - [x] Each mini-month card is a single accessible button (`>= 48dp`) jumping to `MonthScreen` via `DateJumpState`.

## Requirements
### Functional
1. **Domain Slice (`BuildYearGrid` & `LunarNewYearDays`):** Compute 12 compact mini-month matrices, Tết Nguyên Đán Gregorian date, Lunar Can Chi/Nạp Âm summary, and leap month number for any year `1900..2199`.
2. **Screen 09 UI (`ui.year`):** `YearViewModel` + `YearScreen` with adaptive `2`-column (phone) / `3`-column (`>= 600dp`) / `4`-column (`>= 840dp`) mini-month grid; tapping a month dispatches `DateJumpState` and switches to `TopDestination.Month`.
3. **Navigation Wiring:** Register `YearDestination(val initialYear: Int? = null)` in `Destinations.kt`, `LichVanNienNavHost.kt`, and `AppModule.kt`.

### Non-Functional
- `BuildYearGrid` for 12 months completes in `< 8ms`; zero frame drops while stepping years.

## Architecture & Data Flow
``mermaid
flowchart LR
    YR["Target Year (1900..2199)"] --> BYG["BuildYearGrid + LunarNewYearDays"]
    BYG --> VM["YearViewModel"] --> UI["YearScreen (12 Mini-Months) -> DateJumpState -> MonthScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\Destinations.kt (add `YearDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\09-year.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-09-year.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\LunarNewYearDays.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\year\BuildYearGrid.kt`
- **Create (Screen 09 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\year\{YearUiState,YearViewModel,YearScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\year\{BuildYearGridTest,YearViewModelTest}.kt`

## Implementation Steps
1. **Design First:** Author `pages/09-year.md` and `preview/screen-09-year.html`.
2. **Implement `LunarNewYearDays` & `BuildYearGrid`:** Lightweight 12-month builder + Tết resolver.
3. **Build `YearViewModel` & `YearScreen`:** Adaptive grid + `DateJumpState` jump to `MonthScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-09-year.html`); refine `pages/09-year.md` only if edge cases arise during coding
- [x] Implement `LunarNewYearDays` and `BuildYearGrid` (`< 8ms` per year)
- [x] Implement `YearViewModel` and adaptive `YearScreen`
- [x] Wire `YearDestination` from `MonthScreen` header year tap and `TodayToolsSheet`
- [x] Pass `BuildYearGridTest`, `YearViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `BuildYearGridTest` (verifies Tết `2025-01-29`, `2026-02-17`, leap months) and `YearViewModelTest`.
- `:androidApp:assembleDebug` succeeds; tapping year title in `MonthScreen` opens `YearScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| 12×42 Text composables causing slow initial composition | Medium × Medium | Draw each mini-month's 42 numerals inside a single lightweight `Canvas` / `TextMeasurer` block per month card (12 draw nodes total instead of 504 `Text` nodes). |

## Security Considerations
- Clamp `initialYear` to `1900..2199`.

## Next Steps
- Proceed to **Phase 11** (`phase-11-screen-tools-hub.md`) for Screen 10 (`ToolsScreen`) + **5-Phase Scope Review Gate #2 (Phases 7–11)**.
