# Phase 44 — Screen 43: 12 Eastern Zodiac & Cuu Dieu (`HoroscopeDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 43 Design Spec (created in this phase): `design-system/lich-van-nien/pages/43-horoscope-cuu-dieu.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-43-horoscope-cuu-dieu.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 29, Phase 33
- **Blocks:** None
- **Scope:** **1 Screen Only (`HoroscopeScreen`)** computing the traditional Vietnamese **Cửu Diệu Sao Chiếu Mệnh** (*9 Ruling Stars*) and **Bát Hạn** (*8 Annual Limits*) by Lunar *Tuổi Mụ* (`10..99`) & gender for any target year, alongside 12 Eastern Zodiac (*12 Con Giáp*) annual elemental outlook.

## Key Insights
- **Exact Classical *Cửu Diệu* Lookup (`CuuDieuEngine`):**
  - Male `tuoiMu % 9` (`1..8, 0->9`): `1=La Hầu, 2=Thổ Tú, 3=Thủy Diệu, 4=Thái Bạch, 5=Thái Dương, 6=Vân Hớn, 7=Kế Đô, 8=Thái Âm, 9=Mộc Đức`.
  - Female `tuoiMu % 9` (`1..8, 0->9`): `1=Kế Đô, 2=Vân Hớn, 3=Mộc Đức, 4=Thái Âm, 5=Thổ Tú, 6=La Hầu, 7=Thái Dương, 8=Thái Bạch, 9=Thủy Diệu`.
  - *Bát Hạn* (*Huỳnh Tuyền, Tam Kheo, Ngũ Mộ, Thiên Tinh, Toán Tận, Thiên La, Địa Võng, Diêm Vương*) counts clockwise for Male and counter-clockwise for Female around the 8 perimeter decade stations (`10, 20..80`).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\43-horoscope-cuu-dieu.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-43-horoscope-cuu-dieu.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Birth year + Gender + Target Year (`2026 — Bính Ngọ`) selector, autofill from `ProfileRepository` & saved `acquaintance` family list (`Xem cho cả gia đình`), Ruling Star card (*Sao Thủy Diệu — Cát tinh chủ tài lộc, kỵ tháng 4 & 8 Âm*), Annual Limit card (*Hạn Thiên Tinh*), traditional candle-diagram & lunar worship date note, and 12 Con Giáp overview.
- **Design Sign-Off Checklist:**
  - [ ] Family batch table (`Xem nhanh Sao · Hạn cho người thân`) uses clean `tabular-nums` ages and semantic `jade` (Cát tinh) / `gold` (Trung tính) / `seal` (Hung tinh) badges.

## Requirements
### Functional
1. **Domain Slice (`CuuDieuEngine`):** Exact 9-Star (`SaoChieuMenh`) & 8-Limit (`HanNam`) calculators, monthly caution flags, traditional worship lunar day/direction metadata, plus batch family evaluation.
2. **Screen 43 UI (`ui.horoscope.HoroscopeScreen`):** `HoroscopeViewModel` + `HoroscopeScreen` wired into `HoroscopeDestination` and `ToolRegistry`.

### Non-Functional
- Single + 20-member family Cửu Diệu table computes in `< 1ms`.

## Architecture & Data Flow
``mermaid
flowchart LR
    IN["Birth Year + Gender + Target Lunar Year (+ Acquaintances)"] --> CDE["CuuDieuEngine (9 Ruling Stars + 8 Annual Limits)"]
    CDE --> VM["HoroscopeViewModel"] --> UI["HoroscopeScreen (Personal Detail + Family Table)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `horoscope`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\43-horoscope-cuu-dieu.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-43-horoscope-cuu-dieu.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\astrology\CuuDieuEngine.kt`
- **Create (Screen 43 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\horoscope\{HoroscopeUiState,HoroscopeViewModel,HoroscopeScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\astrology\CuuDieuEngineTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\horoscope\HoroscopeViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/43-horoscope-cuu-dieu.md` and `preview/screen-43-horoscope-cuu-dieu.html`.
2. **Implement `CuuDieuEngine`:** Verify all `10..99` *Tuổi Mụ* rows for Male and Female against traditional Vietnamese *Bảng Sao Hạn Cửu Diệu*.
3. **Build `HoroscopeViewModel` & `HoroscopeScreen`:** Wire personal & family batch mode + link to `VanKhanDestination` (*Văn khấn dâng sao*). 
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-43-horoscope-cuu-dieu.html`); refine `pages/43-horoscope-cuu-dieu.md` only if edge cases arise during coding
- [ ] Implement `CuuDieuEngine` (9 Stars + 8 Limits for Male/Female)
- [ ] Pass `CuuDieuEngineTest` across full `10..99` reference matrix
- [ ] Implement `HoroscopeViewModel` and `HoroscopeScreen`
- [ ] Pass `HoroscopeViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `CuuDieuEngineTest` and `HoroscopeViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working `HoroscopeScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| *Bát Hạn* unit counting jumping intermediate decade station (`19 -> 20` transition) | Medium × High | Implement exact traditional 8-station perimeter stepping (decade station first, then remaining unit steps skipping decade origin) and test ages `10, 11, 18, 19, 20, 29, 37, 49`. |

## Security Considerations
- Local computation only.

## Next Steps
- Proceed to **Phase 45** (`phase-45-screen-tu-vi-chart.md`) for Screen 44 (`LaSoScreen`).
