# Phase 36 — Screen 35: House-Building Age Check (`LamNhaDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 35 Design Spec (created in this phase): `design-system/lich-van-nien/pages/35-house-building-age.md`
- [Cluster Technical Spec](../../openspec/specs/phong-thuy-chon-ngay/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-35-house-building-age.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** M
- **Blocked By:** Phase 35
- **Blocks:** None
- **Scope:** **1 Screen Only (`LamNhaScreen`)** checking **Tam Tai**, **Kim Lâu** (*Thân, Thê, Tử, Lục Súc*), and **Hoang Ốc** (6 palaces) for an owner's birth year & target construction year, plus a 10-year auspicious build-year forecast and *Mượn tuổi làm nhà* helper.

## Key Insights
- **Classical *Tuổi Mụ* Formulas:** `tuoiMu = buildLunarYear - birthLunarYear + 1` (respecting **Decision D3** Tết vs Lập Xuân birth-year toggle). *Kim Lâu* checks `tuoiMu % 9 in {1, 3, 6, 8}`; *Hoang Ốc* steps decade tens (`10->Nhất Cát .. 60->Lục Hoang Ốc`) + unit years; *Tam Tai* maps owner Chi triad against build-year Chi triad.
- **Practical *Mượn Tuổi* Recommender:** When the chosen year hits Kim Lâu or Hoang Ốc, lists compatible birth years (`1960..2008`) that pass all 3 checks in that build year.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\35-house-building-age.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-35-house-building-age.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Owner birth-year autofill + target build-year stepper (`2026 — Bính Ngọ`), 3 verdict cards (`Tam Tai: Không phạm`, `Kim Lâu: Không phạm`, `Hoang Ốc: Tứ Tấn Tài — Tốt`), 10-year timeline (`Năm đẹp sắp tới: 2027, 2030`), and `Gợi ý tuổi mượn làm nhà năm 2026` expandable list.
- **Design Sign-Off Checklist:**
  - [ ] Pass (`jade`) vs Warning (`seal`) verdicts use explicit icon + text label (`Không phạm` / `Phạm Kim Lâu Tử`), never color alone.

## Requirements
### Functional
1. **Domain Slice (`LamNhaEngine`):** Exact `checkTamTai`, `checkKimLau`, `checkHoangOc`, `nextGoodBuildYears(birthYear, fromYear, span=10)`, and `recommendBorrowedAges(buildYear)`.
2. **Screen 35 UI (`ui.lamnha.LamNhaScreen`):** `LamNhaViewModel` + `LamNhaScreen` wired into `LamNhaDestination`, `ToolRegistry`, and linking `Chọn ngày động thổ` -> `ChonNgayDestination`.

### Non-Functional
- All 3 checks + 10-year forecast + borrowed-age scan complete in `< 1ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    IN["Birth Year (ProfileRepository) + Target Build Year"] --> ENG["LamNhaEngine (Tam Tai + Kim Lâu + Hoang Ốc)"]
    ENG --> VM["LamNhaViewModel"] --> UI["LamNhaScreen (3 Verdicts + 10-Yr Forecast + Mượn Tuổi)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `lam-nha`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\35-house-building-age.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-35-house-building-age.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\LamNhaEngine.kt`
- **Create (Screen 35 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\lamnha\{LamNhaUiState,LamNhaViewModel,LamNhaScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\fengshui\LamNhaEngineTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\lamnha\LamNhaViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/35-house-building-age.md` and `preview/screen-35-house-building-age.html`.
2. **Implement `LamNhaEngine`:** Unit-test golden *Tuổi Mụ* values across Tam Tai, Kim Lâu, and Hoang Ốc.
3. **Build `LamNhaViewModel` & `LamNhaScreen`:** Wire into `LamNhaDestination` and `ToolRegistry`.
4. **Verify & Run Review Gate #7:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 32–36 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-35-house-building-age.html`); refine `pages/35-house-building-age.md` only if edge cases arise during coding
- [x] Implement `LamNhaEngine` and pass `LamNhaEngineTest` (Hoang Ốc 10..80 table + Kim Lâu + Tam Tai)
- [x] Implement `LamNhaViewModel` and `LamNhaScreen`
- [x] Pass `LamNhaViewModelTest`, `:androidApp:assembleDebug`, and Review Gate #7

## Success Criteria
- `:shared:testDebugUnitTest` passes `LamNhaEngineTest` and `LamNhaViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `LamNhaScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Off-by-one error in Hoang Ốc decade wrap (`tuoiMu >= 70`) | Medium × High | Verify `(tensDigit + unitsDigit - 1) % 6` against full classical 10..99 Hoang Ốc reference table in `LamNhaEngineTest`. |

## Security Considerations
- Clamp birth/build year inputs to `1900..2199`.

## Next Steps
- After Review Gate #7 sign-off, proceed to **Phase 37** (`phase-37-screen-lo-ban-ruler.md`) for Screen 36 (`LoBanScreen`).
