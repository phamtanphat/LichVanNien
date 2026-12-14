# Phase 56 — Screen 55: Theme Color, Font & Pattern Customizer (`ThemeCustomizeDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 55 Design Spec (created in this phase): `design-system/lich-van-nien/pages/55-theme-customize.md`
- [Cluster Technical Spec](../../openspec/specs/theme-engine/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-55-theme-customize.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 55
- **Blocks:** Phase 58
- **Scope:** **1 Screen Only (`ThemeCustomizeScreen`)** allowing live customization of any base theme's 11 color tokens (with real-time `OkLab` WCAG contrast badge), 11 SIL OFL display/body fonts (`slots.v2.json`), 5 heritage vector patterns (`hoi-van`, `song-nuoc`, `tram-cham`, `mat-vai`, `hoa-thi`), paper grain, torn-edge toggle, and saving/exporting as a custom theme.

## Key Insights
- **Complete 11-Font Catalog (`slots.v2.json`):** Bundle the remaining SIL OFL `.ttf` fonts referenced in `slots.v2.json` (e.g. `Bitter`, `Charm`, `Noto Serif`, etc.) in `composeResources/font/` so all 11 valid font slugs render natively without fallback warnings.
- **Live `OkLab` Contrast Guardrail:** Whenever the user edits `paper` or `ink`, display a live contrast badge (`Tương phản 9.4:1 · Chuẩn AAA` vs `< 4.5:1 · Khó đọc` + 1-tap `Tự cân chỉnh độ tương phản` via `OkLab` lightness nudging).

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\55-theme-customize.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-55-theme-customize.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Sticky top live mini-Today preview sheet, 3 editor tabs (`Màu sắc & Tương phản`, `Phông chữ 11 kiểu`, `Chất liệu giấy & Hoa văn`), OkLab HSL/Hex swatch picker + `Tự sửa tương phản` chip, `Lưu bản sao` & `Xuất .lunayatheme`, and `Mở Theme Studio 12×24 →` CTA (Phase 58).
- **Design Sign-Off Checklist:**
  - [ ] Live preview updates at 60fps as sliders move without saving prematurely until user taps `Áp dụng` / `Lưu`.

## Requirements
### Functional
1. **Font & Customization Slice:** Bundle remaining SIL OFL fonts for all 11 `slots.v2.json` font slugs in `LichTypography.kt`; implement `ThemeCustomization` (in-memory draft + save to `InstalledThemeStore` + export via `ThemeArchive`) and `OkLab.ensureMinContrast(fg, bg, minRatio = 4.5f)`.
2. **Screen 55 UI (`ui.theme.ThemeCustomizeScreen`):** `ThemeCustomizeViewModel(baseThemeId)` + `ThemeCustomizeScreen` wired from `ThemeGalleryScreen` and `SettingsScreen`.

### Non-Functional
- `ThemeValidator.clampScalar` enforces all 12 `theme-rules.json` bounds on every slider.

## Architecture & Data Flow
``mermaid
flowchart LR
    BASE["Base ResolvedTheme"] --> VM["ThemeCustomizeViewModel (Draft Colors / 11 Fonts / 5 Patterns)"]
    OK["OkLab Contrast Guard + ThemeValidator Clamps"] --> VM
    VM --> ITS["InstalledThemeStore / ThemeArchive (.lunayatheme)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\font\* (ensure all 11 `slots.v2.json` SIL OFL font slugs mapped in `LichTypography.kt`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\theme\OkLab.kt (add `ensureMinContrast`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\55-theme-customize.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-55-theme-customize.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\theme\ThemeCustomization.kt`
- **Create (Screen 55 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\theme\{ThemeCustomizeUiState,ThemeCustomizeViewModel,ThemeCustomizeScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\theme\OkLabContrastAutoFixTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\theme\ThemeCustomizeViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/55-theme-customize.md` and `preview/screen-55-theme-customize.html`.
2. **Complete 11 OFL Fonts & `OkLab.ensureMinContrast`:** Map all `slots.v2.json` font slugs and update `OFL.txt` attributions.
3. **Build `ThemeCustomizeViewModel` & `ThemeCustomizeScreen`:** Wire live preview, contrast auto-fix, save, and `.lunayatheme` export.
4. **Verify & Run Review Gate #11:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and audit Phases 52–56 against `docs/roadmap-all-screens.md`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-55-theme-customize.html`); refine `pages/55-theme-customize.md` only if edge cases arise during coding
- [ ] Bundle remaining SIL OFL fonts for all 11 `slots.v2.json` font slugs & update `licenses.json`/`OFL.txt`
- [ ] Implement `OkLab.ensureMinContrast` and `ThemeCustomization`
- [ ] Implement `ThemeCustomizeViewModel` and `ThemeCustomizeScreen`
- [ ] Pass `OkLabContrastAutoFixTest`, `ThemeCustomizeViewModelTest`, `:androidApp:assembleDebug`, and Review Gate #11

## Success Criteria
- `:shared:testDebugUnitTest` passes `OkLabContrastAutoFixTest` and `ThemeCustomizeViewModelTest`.
- `:androidApp:assembleDebug` succeeds; custom themes save, apply live across the app, and export to `.lunayatheme`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Bundling 11 multi-weight fonts bloating APK above 25 MB | Medium × Medium | Use variable `.ttf` files (one file per family where available) keeping total font payload `< 4 MB`. |

## Security Considerations
- Verify every added font carries SIL Open Font License 1.1 or Apache 2.0.

## Next Steps
- After Review Gate #11 sign-off, proceed to **Phase 57** (`phase-57-screen-daily-backgrounds.md`) for Screen 56 (`DailyBackgroundGalleryScreen`).
