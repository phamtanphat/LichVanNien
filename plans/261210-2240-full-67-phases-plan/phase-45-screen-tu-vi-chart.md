# Phase 45 — Screen 44: 12-Palace Tu Vi Chart (`LaSoDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 44 Design Spec (created in this phase): `design-system/lich-van-nien/pages/44-tu-vi-chart.md`
- [Cluster Technical Spec](../../openspec/specs/tu-vi-huyen-hoc/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-44-tu-vi-chart.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 11, Phase 33
- **Blocks:** None
- **Scope:** **1 Screen Only (`LaSoScreen`)** generating and rendering the full traditional Vietnamese **12-Palace Lá Số Tử Vi** (`BanCo` `4×4` perimeter layout with central *Thiên Bàn*, 14 *Chính Tinh* with *Miếu/Vượng/Đắc/Bình/Hãm* brightness, core *Phụ Tinh*, *Tuần/Triệt*, *Tam Phương Tứ Chính* connector lines, and *Đại Vận / Tiểu Vận* selector per **Decision D4**).

## Key Insights
- **Decision D4 Must Be Locked First:** Lock **Tử Vi Nam Phái** (standard Vietnamese *Tử Vi Đẩu Số Tân Biên* — Vân Đằng Thái Thứ Lang rules, including leap-month rule: `ngày <= 15` uses current month, `ngày > 15` advances to next month, or explicit toggle) in `openspec/specs/tu-vi-huyen-hoc/spec.md`.
- **Phone-Friendly `4×4` `BanCo` + Palace Detail Sheet:** On `360..412dp` phones, a dense 12-palace chart needs both the classic `4×4` overview (`>= 10.sp` star names, *Tam Phương Tứ Chính* Canvas lines connecting the tapped palace) AND a tapped-palace bottom/detail card showing full star meanings & *Đại Vận / Lưu Niên* clearly at `15.sp`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\44-tu-vi-chart.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-44-tu-vi-chart.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Birth form (Name, Solar/Lunar DOB, 12 Birth Hours `Tý..Hợi`, Gender, Leap-month rule chip, Viewing Year `2026`), classic `4×4` perimeter `BanCo` chart + central *Thiên Bàn* (*Âm Dương Thuận/Nghịch Lý, Cục Khắc/Sinh Mệnh*) + *Tam Phương Tứ Chính* triangle lines on palace tap, and detailed Palace Inspector card.
- **Design Sign-Off Checklist:**
  - [ ] Five-Element star colors map cleanly to accessible heritage tokens (`Kim -> inkFaint`, `Mộc -> jade`, `Thủy -> ink`, `Hỏa -> vermilion`, `Thổ -> gold`) plus `[M]/[V]/[Đ]/[H]` brightness tags so color is never the sole cue.

## Requirements
### Functional
1. **Engine Slice (`core.tuvi`):**
  1. `TuViThienBan`: *An Mệnh, An Thân*, 12 Palaces (*Mệnh, Phụ, Phúc, Điền, Quan, Nô, Di, Tật, Tài, Tử, Phu/Thê, Huynh*), *Ngũ Hành Cục* (`Thủy Nhị Cục..Hỏa Lục Cục`).
  2. `TuViChinhTinh`: *An Sao Tử Vi* by `(lunarDay, Cuc)` & *Thiên Phủ* mirror -> all 14 *Chính Tinh* + brightness (*M/V/Đ/B/H*).
  3. `TuViPhuTinh`: *Lộc Tồn / Kình Đà*, *Khôi Việt*, *Tả Hữu*, *Xương Khúc*, *Không Kiếp*, *Hỏa Linh*, *Vòng Trường Sinh*, *Vòng Thái Tuế*, *Vòng Bác Sĩ*, *Tứ Hóa* (*Lộc, Quyền, Khoa, Kỵ*), *Tuần Trung Không Vong* & *Triệt Lộ Không Vong*.
  4. `TuViPeriods`: 10-year *Đại Vận* + annual *Tiểu Vận / Lưu Niên*.
2. **Screen 44 UI (`ui.laso.LaSoScreen`):** `LaSoViewModel` + `BanCoGrid` (+ *Tam Phương Tứ Chính* overlay) + `PalaceDetailCard` + saved chart profiles.

### Non-Functional
- Complete 12-palace star placement (`100+` stars) computes in `< 5ms`.

## Architecture & Data Flow
``mermaid
flowchart TD
    IN["Birth Solar/Lunar + Hour + Gender + View Year"] --> TB["TuViThienBan (12 Palaces + Cục)"]
    TB --> CT["TuViChinhTinh (14 Major Stars) + TuViPhuTinh (Tứ Hóa, Tuần/Triệt, Rings)"]
    CT --> PER["TuViPeriods (Đại Vận + Tiểu Vận)"]
    PER --> VM["LaSoViewModel"] --> UI["LaSoScreen (4x4 BanCo + Tam Phương Tứ Chính + Palace Card)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\openspec\specs\tu-vi-huyen-hoc\spec.md (record locked Decision D4 Nam Phái rules)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `la-so-tu-vi`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\44-tu-vi-chart.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-44-tu-vi-chart.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\tuvi\{TuViModels,TuViThienBan,TuViChinhTinh,TuViPhuTinh,TuViPeriods,TuViChartEngine}.kt`
- **Create (Screen 44 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\laso\{LaSoUiState,LaSoViewModel,BanCoGrid,PalaceDetailCard,LaSoScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\tuvi\TuViChartGoldenTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\laso\LaSoViewModelTest.kt`

## Implementation Steps
1. **Lock Decision D4 & Design First:** Record D4 in `openspec/specs/tu-vi-huyen-hoc/spec.md`, author `pages/44-tu-vi-chart.md` and `preview/screen-44-tu-vi-chart.html`.
2. **Implement `core.tuvi` Engine (`Checkpoints 45.1 & 45.2`):** Build `TuViThienBan`, `TuViChinhTinh`, `TuViPhuTinh`, and `TuViPeriods`; verify against 5 golden classical Nam Phái charts.
3. **Build `BanCoGrid` & `LaSoScreen` (`Checkpoint 45.3`):** Render `4×4` perimeter chart, *Tam Phương Tứ Chính* lines, and Palace Inspector.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [ ] Lock Decision D4 (Nam Phái rules & leap-month split) in `openspec/specs/tu-vi-huyen-hoc/spec.md`
- [x] Approved HTML mockup ready (`preview/screen-44-tu-vi-chart.html`); refine `pages/44-tu-vi-chart.md` only if edge cases arise during coding
- [ ] Implement `TuViThienBan`, `TuViChinhTinh`, `TuViPhuTinh`, `TuViPeriods`, and `TuViChartEngine`
- [ ] Pass `TuViChartGoldenTest` (5 golden birth charts verifying Mệnh, Cục, Tử Vi, Tứ Hóa, Tuần/Triệt)
- [ ] Implement `BanCoGrid`, `PalaceDetailCard`, `LaSoViewModel`, and `LaSoScreen` and pass `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `TuViChartGoldenTest` and `LaSoViewModelTest`.
- `:androidApp:assembleDebug` succeeds; entering birth data renders an accurate 12-palace *Lá Số Tử Vi*.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| *Tứ Hóa* differences for *Can Canh / Can Nhâm* across sub-schools | High × Medium | Codify the exact Vân Đằng Thái Thứ Lang *Tứ Hóa* table in `openspec/specs/tu-vi-huyen-hoc/spec.md` under Decision D4 and lock with unit tests. |

## Security Considerations
- Require explicit birth hour selection (or clearly warn when defaulting to `Giờ Tý`) since Tử Vi chart shifts completely by birth hour.

## Next Steps
- Proceed to **Phase 46** (`phase-46-screen-tarot.md`) for Screen 45 (`TarotScreen`) + **5-Phase Scope Review Gate #9 (Phases 42–46)**.
