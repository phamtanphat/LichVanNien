# Phase 39 — Screen 38: Live Feng Shui Sensor Compass (`CompassDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 38 Design Spec (created in this phase): `design-system/lich-van-nien/pages/38-compass.md`
- [Cluster Technical Spec](../../openspec/specs/phong-thuy-chon-ngay/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-38-compass.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Pending
- **Complexity:** L
- **Blocked By:** Phase 11, Phase 33
- **Blocks:** Phase 40
- **Scope:** **1 Screen Only (`CompassScreen`)** featuring a real-time sensor-driven Feng Shui compass (`0°..359.9°`), 8 cardinal directions + **24 Sơn Hướng**, personalized *Bát Trạch* good/bad sector arcs (*Sinh Khí, Thiên Y, Diên Niên, Phục Vị* vs *Tuyệt Mệnh, Ngũ Quỷ, Lục Sát, Họa Hại*), heading Freeze/Lock button, and manual rotary slider fallback for emulators/sensorless devices.

## Key Insights
- **Android `SensorManager` Circular Smoothing:** Linear averaging breaks across `359° -> 0°` wrap-around! Filter `(sin(θ), cos(θ))` vectors with an exponential moving average (`alpha = 0.15f`) and `atan2` so North transitions are butter-smooth without 360° spin glitches.
- **Emulator & Metal-Desk Usability:** Android Studio emulators and some budget tablets lack a magnetometer (`TYPE_ROTATION_VECTOR` / `TYPE_MAGNETIC_FIELD == null`); automatically switch to an interactive touch-rotatable dial + degree stepper when no hardware sensor is present, and show magnetic interference warning when `SENSOR_STATUS_UNRELIABLE`.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\38-compass.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-38-compass.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: High-precision vector compass rose (`24 Sơn` ring + 8 Bát Trạch colored arcs), large `tabular-nums` heading readout (`168.5° Nam — Sơn Bính · Thiên Y (Đại Cát)`), `Khóa hướng` freeze toggle, calibration accuracy indicator, manual angle slider fallback, and `Phân tích La Kinh 8 vòng →` CTA (Phase 40).
- **Design Sign-Off Checklist:**
  - [ ] Compass dial vectors render crisp hairlines using `ink`, `vermilion` North needle, `gold` ring dividers, and `jade` auspicious sector highlights.
  - [ ] `Khóa hướng` button meets `>= 48dp` height for steady one-handed locking while standing in a doorway.

## Requirements
### Functional
1. **Domain & Platform Sensor Slice:** `SonHuong24` (`15°` segments centered on `Tý 352.5°..7.5°` .. `Nhâm 337.5°..352.5°`), `BatTrachDirections` (maps user `CungPhi` × 8 sectors to 8 *Sao Du Niên*), `CircularAngleFilter` (`sin/cos` EMA), and `PlatformHeadingSensor` (`expect/actual`: Android `SensorManager`, iOS `CLLocationManager` heading).
2. **Screen 38 UI (`ui.compass.CompassScreen`):** `CompassViewModel` + `CompassDialCanvas` + `CompassScreen` wired into `CompassDestination` and `ToolRegistry`.

### Non-Functional
- Sensor callback (`SENSOR_DELAY_UI` ~60Hz) draws `CompassDialCanvas` with zero GC allocations per frame; unregisters listener immediately in `DisposableEffect.onDispose`.

## Architecture & Data Flow
``mermaid
flowchart LR
    SEN["PlatformHeadingSensor (SensorManager / CLLocationManager / Manual Fallback)"] --> CAF["CircularAngleFilter (sin/cos EMA)"]
    CAF --> VM["CompassViewModel (SonHuong24 + BatTrachDirections)"]
    PROF["ProfileRepository (User CungPhi)"] --> VM --> UI["CompassScreen (Vector Dial + Freeze Lock)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\tools\ToolRegistry.kt (enable `compass`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\38-compass.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-38-compass.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\fengshui\{SonHuong24,BatTrachDirections,CircularAngleFilter}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\PlatformHeadingSensor.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\PlatformHeadingSensor.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\PlatformHeadingSensor.ios.kt`
- **Create (Screen 38 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\compass\{CompassUiState,CompassViewModel,CompassDialCanvas,CompassScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\fengshui\{SonHuongAndBatTrachTest,CircularAngleFilterTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\compass\CompassViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/38-compass.md` and `preview/screen-38-compass.html`.
2. **Implement `SonHuong24`, `BatTrachDirections`, `CircularAngleFilter` & `PlatformHeadingSensor`:** Test `359° <-> 1°` wrap smoothing and all 24 Sơn boundaries.
3. **Build `CompassDialCanvas`, `CompassViewModel` & `CompassScreen`:** Include Freeze lock and manual touch rotation fallback.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-38-compass.html`); refine `pages/38-compass.md` only if edge cases arise during coding
- [ ] Implement `SonHuong24`, `BatTrachDirections`, and `CircularAngleFilter`
- [ ] Pass `SonHuongAndBatTrachTest` and `CircularAngleFilterTest` (`359° -> 1°` zero wrap jump)
- [ ] Implement `PlatformHeadingSensor` (`androidMain` / `iosMain`) + manual emulator fallback
- [ ] Implement `CompassDialCanvas`, `CompassViewModel`, and `CompassScreen` and pass `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `SonHuongAndBatTrachTest`, `CircularAngleFilterTest`, and `CompassViewModelTest`.
- `:androidApp:assembleDebug` succeeds; `CompassScreen` runs smoothly on both physical devices (live sensor) and Android Studio emulator (manual rotary dial).

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| `359° -> 1°` wrap causing needle to spin backwards 358 degrees | High × High | Smooth unit vectors `(cos rad, sin rad)` in `CircularAngleFilter` and assert shortest-arc interpolation in `CircularAngleFilterTest`. |

## Security Considerations
- Requires zero GPS/location permission (`ACCESS_FINE_LOCATION` NOT requested; pure magnetic heading).

## Next Steps
- Proceed to **Phase 40** (`phase-40-screen-geomancy.md`) for Screen 39 (`GeomancyScreen`).
