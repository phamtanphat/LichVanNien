# Phase 37 — Screen 36: Interactive Lo Ban Ruler (`LoBanDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 36 Design Spec (created in this phase): `design-system/lich-van-nien/pages/36-lo-ban-ruler.md`
- [Cluster Technical Spec](../../openspec/specs/phong-thuy-chon-ngay/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-36-lo-ban-ruler.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 11
- **Blocks:** None
- **Scope:** **1 Screen Only (`LoBanScreen`)** rendering a smooth 60fps horizontal `Canvas` **Thước Lỗ Ban** showing all 3 traditional rulers stacked simultaneously (**52.2 cm** *Thông thủy*, **42.9 cm** *Dương trạch*, **38.8 cm** *Âm phần*), with direct `mm / cm` numeric input, inertial fling scrolling, and `Tìm số đẹp cả 3 thước` nearest-match chips.

## Key Insights
- **Exact Cycle Math (`LoBanEngine`):**
  - `522 mm` cycle = 8 major *Cung* (`65.25 mm` each × 5 minor *Cung* `13.05 mm`): *Quý Nhân (Tốt), Hiểm Họa (Xấu), Thiên Tai (Xấu), Thiên Tài (Tốt), Nhân Lộc (Tốt), Cô Độc (Xấu), Thiên Tặc (Xấu), Tể Tướng (Tốt)*.
  - `429 mm` cycle = 8 major *Cung* (`53.625 mm` each × 4 minor *Cung*): *Tài (Tốt), Bệnh (Xấu), Ly (Xấu), Nghĩa (Tốt), Quan (Tốt), Kiếp (Xấu), Hại (Xấu), Bản (Tốt)*.
  - `388 mm` cycle = 10 major *Cung* (`38.8 mm` each × 4 minor *Cung*): *Đinh (Tốt), Hại (Xấu), Vượng (Tốt), Khổ (Xấu), Nghĩa (Tốt), Quan (Tốt), Tử (Xấu), Hưng (Tốt), Thất (Xấu), Tài (Tốt)*.
- **Single-Canvas Virtualized Rendering:** Only draw tick marks and *Cung* bands intersecting the visible viewport `[centerMm - halfSpanMm, centerMm + halfSpanMm]` so dragging from `0 mm` to `10,000 mm` (`10 m`) runs at 60fps with zero allocations.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\36-lo-ban-ruler.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-36-lo-ban-ruler.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Direct `mm` / `cm` input (`810 mm = 81.0 cm`) + `±1 mm` / `±10 mm` fine steppers, center vermilion hairline cursor, 3 synchronized horizontal scrollable ruler tracks (`52.2 cm`, `42.9 cm`, `38.8 cm`), live 3-ruler verdict summary card, and `Kích thước Đỏ cả 3 thước gần nhất` 1-tap jump chips (e.g. `810 mm`, `1070 mm`, `1260 mm`).
- **Design Sign-Off Checklist:**
  - [ ] Auspicious *Cung* bands use `vermilion` fill + crisp `paper` text; inauspicious bands use `ink` / `paperShade` with `>= 4.5:1` contrast.
  - [ ] Ruler numerals use `tabular-nums` (`10.sp` floor on minor ticks).

## Requirements
### Functional
1. **Domain Slice (`LoBanEngine`):** Exact `evaluateMm(mm: Double)` across all 3 cycles (`522.0`, `429.0`, `388.0`) + `findNearestAllGoodMm(anchorMm, count = 6)`.
2. **Screen 36 UI (`ui.loban.LoBanScreen`):** `LoBanViewModel` + virtualized `LoBanCanvas` (`scrollable` with `SplineBasedDecay` fling) + `LoBanScreen` wired into `LoBanDestination` and `ToolRegistry`.

### Non-Functional
- 60fps Canvas pan/fling across `0..20,000 mm` with zero per-frame object allocations.

## Architecture & Data Flow
``mermaid
flowchart LR
    MM["Position in mm (Drag / Fling / Numeric Input)"] --> ENG["LoBanEngine (522mm / 429mm / 388mm Cycles)"]
    ENG --> VM["LoBanViewModel"] --> UI["LoBanScreen (3-Track Virtualized Canvas + Nearest All-Red Chips)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `lo-ban`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\36-lo-ban-ruler.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-36-lo-ban-ruler.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\LoBanEngine.kt`
- **Create (Screen 36 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\loban\{LoBanUiState,LoBanViewModel,LoBanCanvas,LoBanScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\fengshui\LoBanEngineTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\loban\LoBanViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/36-lo-ban-ruler.md` and `preview/screen-36-lo-ban-ruler.html`.
2. **Implement `LoBanEngine`:** Verify standard Vietnamese carpentry golden sizes (`810 mm` single door, `1070 mm`, `2120 mm`) across all 3 scales.
3. **Build `LoBanCanvas`, `LoBanViewModel` & `LoBanScreen`:** Wire fling gesture + numeric input + nearest good chips.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-36-lo-ban-ruler.html`); refine `pages/36-lo-ban-ruler.md` only if edge cases arise during coding
- [ ] Implement `LoBanEngine` (52.2 / 42.9 / 38.8 cm major & minor *Cung* tables)
- [ ] Pass `LoBanEngineTest` (`810 mm`, cycle wrap boundaries, `findNearestAllGoodMm`)
- [ ] Implement virtualized `LoBanCanvas`, `LoBanViewModel`, and `LoBanScreen`
- [ ] Pass `LoBanViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `LoBanEngineTest` and `LoBanViewModelTest`.
- `:androidApp:assembleDebug` succeeds with smooth interactive 3-scale `LoBanScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Floating-point drift at exact boundary (e.g. `522.0 mm` wrapping) | Low × Medium | Use positive modulo `((mm % cycle) + cycle) % cycle` in `Double` precision and test exact cycle multiples. |

## Security Considerations
- Clamp numeric input cleanly to `0..50_000 mm` (`50 m`).

## Next Steps
- Proceed to **Phase 38** (`phase-38-screen-feng-shui-plants.md`) for Screen 37 (`FengShuiPlantScreen`).
