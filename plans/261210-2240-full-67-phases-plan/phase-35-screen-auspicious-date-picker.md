# Phase 35 — Screen 34: Auspicious Date Picker by Task (`ChonNgayDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 34 Design Spec (created in this phase): `design-system/lich-van-nien/pages/34-auspicious-date-picker.md`
- [Cluster Technical Spec](../../openspec/specs/phong-thuy-chon-ngay/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-34-auspicious-date-picker.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed
- **Complexity:** L
- **Blocked By:** Phase 34
- **Blocks:** Phase 36
- **Scope:** **1 Screen Only (`ChonNgayScreen`)** scanning any up-to-90-day window (default 60 days) against the 12 life tasks in `files/chon_ngay.json` (*Cưới hỏi, Khai trương, Động thổ, Nhập trạch, Xuất hành, Mua xe, Ký kết...*) + optional owner birth-year clash filtering (`NgayHopTuoiUseCase`).

## Key Insights
- **Multi-Criterion Almanac Scorer (`ChonNgayEngine`):** Evaluates each candidate day against `chon_ngay.json` rules: Hoàng Đạo day bonus, task-favorable Trực & Nhị Thập Bát Tú, task-specific Cát Tinh (`sao_tot.json`) vs Hung Tinh (`sao_xau.json`), hard/soft Taboo penalties (*Tam Nương, Nguyệt Kỵ, Sát Chủ, Thọ Tử*), and owner *Xung Thái Tuế / Lục Xung* age check.
- **Actionable Bridge to Events:** Every recommended date card offers `Xem chi tiết ngày` (`DayDetailDestination`) and `Tạo sự kiện ngày này` (`EventEditDestination`).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\34-auspicious-date-picker.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-34-auspicious-date-picker.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 12-task selector grid/chips, date-range picker (`60 ngày tới` / custom range), optional `Lọc hợp tuổi gia chủ (1994 — Giáp Tuất)` toggle, ranked candidate cards (`Điểm: 92/100 · Đại Cát`, transparent pros/cons tags, top 3 Giờ Hoàng Đạo), and `Ẩn ngày Bách Kỵ (Tam Nương / Nguyệt Kỵ)` switch.
- **Design Sign-Off Checklist:**
  - [ ] Each ranked card lists explicit reasons (*Hoàng Đạo Thanh Long, Trực Khai, Sao Thiên Đức — Không phạm Tam Nương*) so scoring is never a black box.

## Requirements
### Functional
1. **Domain Slice (`ChonNgayEngine` & `NgayHopTuoiUseCase`):** Parse `files/chon_ngay.json`, score up to 90 days on `Dispatchers.Default`, and explain positive/negative factors per day.
2. **Screen 34 UI (`ui.chonngay.ChonNgayScreen`):** `ChonNgayViewModel` + `ChonNgayScreen` wired into `ChonNgayDestination`, `ToolRegistry`, and `DayDetailScreen` (`Tìm ngày tốt cho việc này`).

### Non-Functional
- 60-day scan across all rules + stars completes in `< 35ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    CN["files/chon_ngay.json + LunarAlmanac"] --> ENG["ChonNgayEngine + NgayHopTuoiUseCase"]
    PROF["Owner Birth Year (ProfileRepository)"] --> ENG
    ENG --> VM["ChonNgayViewModel"] --> UI["ChonNgayScreen -> DayDetail / EventEdit"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `chon-ngay`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\34-auspicious-date-picker.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-34-auspicious-date-picker.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\{ChonNgayDtos,ChonNgayEngine,NgayHopTuoiUseCase}.kt`
- **Create (Screen 34 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\chonngay\{ChonNgayUiState,ChonNgayViewModel,ChonNgayScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\core\fengshui\ChonNgayEngineTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\chonngay\ChonNgayViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/34-auspicious-date-picker.md` and `preview/screen-34-auspicious-date-picker.html`.
2. **Implement `ChonNgayEngine` & `NgayHopTuoiUseCase`:** Parse `chon_ngay.json` and integrate Almanac + owner age clash rules.
3. **Build `ChonNgayViewModel` & `ChonNgayScreen`:** Wire task picker, range filter, taboo exclusion switch, and CTAs.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-34-auspicious-date-picker.html`); refine `pages/34-auspicious-date-picker.md` only if edge cases arise during coding
- [x] Implement `ChonNgayDtos`, `ChonNgayEngine`, and `NgayHopTuoiUseCase`
- [x] Pass `ChonNgayEngineTest` (all 12 tasks in `chon_ngay.json` + taboo filtering + `< 35ms` benchmark)
- [x] Implement `ChonNgayViewModel` and `ChonNgayScreen`
- [x] Pass `ChonNgayViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `ChonNgayEngineTest` and `ChonNgayViewModelTest`.
- `:androidApp:assembleDebug` succeeds; scanning 60 days for any of the 12 tasks returns ranked auspicious dates with transparent reasoning.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Unbounded date range (`10 years`) causing slow scan | Medium × Medium | Clamp custom scan window to `<= 180` days per query with a `Quét tiếp 60 ngày sau` button. |

## Security Considerations
- Clamp start/end dates to `1900..2199`.

## Next Steps
- Proceed to **Phase 36** (`phase-36-screen-house-building-age.md`) for Screen 35 (`LamNhaScreen`) + **5-Phase Scope Review Gate #7 (Phases 32–36)**.
