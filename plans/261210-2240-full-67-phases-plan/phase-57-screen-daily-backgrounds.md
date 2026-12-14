# Phase 57 — Screen 56: Daily & Occasion Background Gallery (`DailyBackgroundGalleryDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 56 Design Spec (created in this phase): `design-system/lich-van-nien/pages/56-daily-backgrounds.md`
- [Cluster Technical Spec](../../openspec/specs/theme-engine/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-56-daily-backgrounds.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P3
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 55
- **Blocks:** None
- **Scope:** **1 Screen Only (`DailyBackgroundGalleryScreen`)** managing procedural/vector heritage daily backgrounds (*Trống Đồng, Hoa Sen, Trúc Lâm, Sơn Thủy, Đèn Lồng Lễ Hội*), user local photo backgrounds (`PickVisualMedia` with automatic OkLab paper-tint scrim ensuring readable `ink`), and optional self-hosted art pack support (**Decision D6**).

## Key Insights
- **Readability Over Photo Backgrounds:** Raw user photos behind calendar numbers often destroy legibility; `BackgroundScrimCalculator` computes average OkLab luminance and applies an adjustable `paper` veil (`35%..85%`) so `day-number` and `lunar-date` maintain `>= 4.5:1` contrast.
- **Offline-First Heritage Art (`Decision D6`):** Use `background_catalog.json` category metadata and ship 12 procedural/vector Vietnamese art scenes offline; never connect to `vanvolabs.com` CDN (`RemoteBackgrounds` accepts an optional self-hosted catalog URL only if configured).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\56-daily-backgrounds.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-56-daily-backgrounds.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Mode chips (`Giấy thuần không ảnh`, `Xoay vòng theo ngày/mùa`, `Ảnh cá nhân từ máy`), 12 vector heritage scene cards, local photo picker + scrim opacity slider with live Today number legibility preview, and `Áp dụng cho tờ lịch Hôm nay` CTA.
- **Design Sign-Off Checklist:**
  - [ ] Default scrim veil guarantees `>= 4.5:1` text contrast even over bright white or busy photos.

## Requirements
### Functional
1. **Domain & Platform Slice:** `DailyBackgroundStore` (12 procedural Compose `DrawScope` heritage scenes + user-picked local image copied safely into app private storage resized `<= 2048px`), `BackgroundScrimCalculator`, and `PlatformPhotoPicker` (`expect/actual`: Android `PickVisualMedia`, iOS `PHPickerViewController`).
2. **Screen 56 UI (`ui.settings.DailyBackgroundGalleryScreen`):** `DailyBackgroundViewModel` + `DailyBackgroundGalleryScreen` wired into `DailyBackgroundGalleryDestination` and `TodayPane` background layer.

### Non-Functional
- Downsample imported user photos to `<= 2048px` max edge so bitmap memory stays `< 16 MB` (`<= 1024px` when `PerfTier == REDUCED`).

## Architecture & Data Flow
``mermaid
flowchart LR
    ART["12 Procedural Heritage Scenes + PlatformPhotoPicker (<= 2048px)"] --> DBS["DailyBackgroundStore + BackgroundScrimCalculator"]
    DBS --> VM["DailyBackgroundViewModel"] --> UI["DailyBackgroundGalleryScreen -> TodayPane Background"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\today\TodayPane.kt (render optional `DailyBackground` + scrim under `LayoutRenderer`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\56-daily-backgrounds.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-56-daily-backgrounds.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\theme\{DailyBackgroundStore,HeritageSceneArt,BackgroundScrimCalculator}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\platform\PlatformPhotoPicker.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\platform\PlatformPhotoPicker.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\platform\PlatformPhotoPicker.ios.kt`
- **Create (Screen 56 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\{DailyBackgroundUiState,DailyBackgroundViewModel,DailyBackgroundGalleryScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\theme\BackgroundScrimCalculatorTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\settings\DailyBackgroundViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/56-daily-backgrounds.md` and `preview/screen-56-daily-backgrounds.html`.
2. **Implement `HeritageSceneArt`, `PlatformPhotoPicker` & `DailyBackgroundStore`:** Downsample photos safely and compute legible scrim.
3. **Build `DailyBackgroundGalleryScreen`:** Wire from `ThemeGalleryScreen` and `SettingsScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-56-daily-backgrounds.html`); refine `pages/56-daily-backgrounds.md` only if edge cases arise during coding
- [ ] Implement `HeritageSceneArt`, `BackgroundScrimCalculator`, `PlatformPhotoPicker`, and `DailyBackgroundStore`
- [ ] Implement `DailyBackgroundViewModel` and `DailyBackgroundGalleryScreen`
- [ ] Pass `BackgroundScrimCalculatorTest`, `DailyBackgroundViewModelTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `BackgroundScrimCalculatorTest` and `DailyBackgroundViewModelTest`.
- `:androidApp:assembleDebug` succeeds; selecting a heritage scene or local photo renders cleanly behind `TodayScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| 48MP camera photo causing `OutOfMemoryError` during decode | High × High | Use `BitmapFactory.Options.inJustDecodeBounds` + power-of-2 `inSampleSize` before full decode on Android (`CGImageSourceCreateThumbnailAtIndex` on iOS). |

## Security Considerations
- Use Android Photo Picker (`PickVisualMedia`) requiring zero broad `READ_MEDIA_IMAGES` storage permission; strip EXIF GPS tags when copying into private app files.

## Next Steps
- Proceed to **Phase 58** (`phase-58-screen-theme-editor.md`) for Screen 57 (`ThemeEditorScreen`).
