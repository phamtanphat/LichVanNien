# Phase 40 — Screen 39: 8-Ring Bat Trach & Son Huong Geomancy (`GeomancyDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 39 Design Spec (created in this phase): `design-system/lich-van-nien/pages/39-geomancy.md`
- [Cluster Technical Spec](../../openspec/specs/phong-thuy-chon-ngay/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-39-geomancy.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 39
- **Blocks:** None
- **Scope:** **1 Screen Only (`GeomancyScreen`)** providing an interactive pinch-zoomable **8-Ring La Kinh** (*Bát Quái Hậu Thiên*, *Bát Trạch Du Niên*, *24 Sơn Hướng*, *24 Tiết Khí phương vị*, *60 Thấu Địa Long*, *72 Xuyên Sơn Hổ*, *120 Phân Kim*, *360° Độ số*) plus *Tọa / Hướng* house-sitting vs facing analysis and *Không Vong* boundary line warning.

## Key Insights
- **Tọa vs Hướng (`180°` Pair) & *Đại/Tiểu Không Vong*:** Given a locked facing degree `θ` from `CompassScreen` (e.g. `Hướng 168.5° Bính`), sitting direction is `Tọa (θ + 180°) % 360°` (`348.5° Nhâm`). Angles within `±1.5°` of an inter-cardinal/24-Sơn seam trigger a classic *Tuyến Không Vong* caution badge.
- **LOD (Level of Detail) Ring Rendering:** At `1x` zoom, outer 60/72/120 rings draw clean ticks; pinching to `2x..4x` zoom reveals crisp Vietnamese Sino-labels for *60 Thấu Địa Long* and *120 Phân Kim* without text overlap.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\39-geomancy.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-39-geomancy.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Interactive 8-ring zoomable La Kinh canvas, `Hướng nhà` / `Tọa nhà` readout bar, ring visibility toggles, *60 Thấu Địa* & *120 Phân Kim* line inspector card, *Tuyến Không Vong* seam detector, and room placement audit table (*Cửa chính, Bếp, Bàn thờ, Giường ngủ*).
- **Design Sign-Off Checklist:**
  - [ ] LOD hides sub-10sp ring labels until zoomed `>= 1.8x`, while the bottom inspector card always displays all 8 ring values at `14.sp` readable text.

## Requirements
### Functional
1. **Domain Slice (`LaKinhRings`):** Mathematical ring tables for *Hậu Thiên Bát Quái*, *24 Sơn*, *60 Thấu Địa Long* (`6°` each), *72 Xuyên Sơn* (`5°` each), *120 Phân Kim* (`3°` each), and *Không Vong* seam detector.
2. **Screen 39 UI (`ui.compass.GeomancyScreen`):** `GeomancyViewModel(initialDegree: Float?)` + zoomable `LaKinh8RingCanvas` + `GeomancyScreen` wired from `CompassScreen` and `ToolRegistry`.

### Non-Functional
- 8-ring lookup at any angle `< 0.2ms`; 60fps pinch-zoom & drag.

## Architecture & Data Flow
``mermaid
flowchart LR
    DEG["Locked Facing Degree (from CompassScreen or Slider)"] --> LKR["LaKinhRings (8 Rings + Tọa/Hướng + Không Vong Check)"]
    PROF["ProfileRepository (Owner CungPhi)"] --> LKR
    LKR --> VM["GeomancyViewModel"] --> UI["GeomancyScreen (Zoomable 8-Ring Canvas + Inspector)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `geomancy`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\39-geomancy.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-39-geomancy.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\LaKinhRings.kt`
- **Create (Screen 39 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\compass\{GeomancyUiState,GeomancyViewModel,LaKinh8RingCanvas,GeomancyScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\fengshui\LaKinhRingsTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\compass\GeomancyViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/39-geomancy.md` and `preview/screen-39-geomancy.html`.
2. **Implement `LaKinhRings`:** Verify 60 Thấu Địa (`6°`), 72 Xuyên Sơn (`5°`), 120 Phân Kim (`3°`), and Không Vong seam tolerances.
3. **Build `LaKinh8RingCanvas`, `GeomancyViewModel` & `GeomancyScreen`:** Connect from `CompassScreen` (`Phân tích La Kinh 8 vòng →`).
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-39-geomancy.html`); refine `pages/39-geomancy.md` only if edge cases arise during coding
- [ ] Implement `LaKinhRings` (8 rings + Không Vong detector) and pass `LaKinhRingsTest`
- [ ] Implement zoomable `LaKinh8RingCanvas`, `GeomancyViewModel`, and `GeomancyScreen`
- [ ] Pass `GeomancyViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `LaKinhRingsTest` and `GeomancyViewModelTest`.
- `:androidApp:assembleDebug` succeeds with working 8-ring `GeomancyScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Drawing 250+ rotated text labels every pan frame dropping FPS on low-RAM devices | Medium × Medium | Skip fine ring text labels when `zoom < 1.8f` or `PerfTier == REDUCED`, keeping full details in the bottom inspector card. |

## Security Considerations
- Clamp `initialDegree` via `((deg % 360f) + 360f) % 360f` against `NaN`/`Infinity`.

## Next Steps
- Proceed to **Phase 41** (`phase-41-screen-family-tree.md`) for Screen 40 (`FamilyScreen`) + **5-Phase Scope Review Gate #8 (Phases 37–41)**.
