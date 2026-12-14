# Phase 55 — Screen 54: Full Theme Gallery & .lunayatheme Import (`ThemeGalleryDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 54 Design Spec (created in this phase): `design-system/lich-van-nien/pages/54-theme-gallery.md`
- [Cluster Technical Spec](../../openspec/specs/theme-engine/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-54-theme-gallery.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Pending
- **Complexity:** M
- **Blocked By:** Phase 06
- **Blocks:** Phase 56, Phase 57
- **Scope:** **1 Screen Only (`ThemeGalleryScreen`)** presenting a dedicated visual showcase of all **49 builtin themes** + user-installed `.lunayatheme` archives (`InstalledThemeStore`), mini tear-off sheet previews, automatic Holiday/Occasion theme switching (`OccasionTheme`), and zip-safe `.lunayatheme` import/delete.

## Key Insights
- **Zip-Safe `.lunayatheme` Archive (`ThemeArchive`):** A `.lunayatheme` package is a ZIP containing `theme.json` (+ optional background image). Enforce **zip-slip path traversal check** (`!entryName.contains("..") && !entryName.startsWith("/")`), max `32` entries, max `10 MiB` total uncompressed bytes, and run `ThemeValidator` before registering in `InstalledThemeStore`.
- **`OccasionTheme` Auto-Switch:** Optional toggle that automatically activates festive themes (e.g. `lich-bloc` / `tet-do` during Tết `28/12..05/01 Âm`, `trung-thu` on `15/08 Âm`) while restoring the user's base theme afterward.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\54-theme-gallery.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-54-theme-gallery.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Category tabs (`Tất cả 49+`, `Giấy truyền thống`, `Lễ Tết`, `Tối · Mực đêm`, `Đã cài đặt`), `2`-column mini tear-off sheet preview cards (showing real font, paper color, torn edge, and 4 color swatches), `Tự đổi giao diện ngày Lễ Tết` switch, `Nhập file .lunayatheme` button, and `Tùy biến giao diện này →` CTA (Phase 56).
- **Design Sign-Off Checklist:**
  - [ ] Each gallery card previews the actual resolved `ResolvedTheme` tokens and mini day-number layout rather than static screenshots.

## Requirements
### Functional
1. **Theme Store & Archive Slice:** `InstalledThemeStore` (Okio local app-files directory for imported/custom themes), `ThemeArchive` (zip-safe `.lunayatheme` reader/writer), and `OccasionTheme` (date-driven holiday override resolver).
2. **Screen 54 UI (`ui.theme.ThemeGalleryScreen`):** `ThemeGalleryViewModel` + `MiniThemePreviewCard` + `ThemeGalleryScreen` wired from `SettingsScreen` (`Xem toàn bộ kho giao diện`), `TodayToolsSheet`, and Android `.lunayatheme` document open intent.

### Non-Functional
- 49 mini-card previews scroll smoothly at 60fps (`ResolvedTheme` cached in `ThemeRepository`).

## Architecture & Data Flow
``mermaid
flowchart LR
    ZIP[".lunayatheme File (<= 10 MiB)"] --> TA["ThemeArchive (Zip-Safe) + ThemeValidator"]
    TA --> ITS["InstalledThemeStore + ThemeRepository (49 Builtins)"]
    ITS --> VM["ThemeGalleryViewModel + OccasionTheme"] --> UI["ThemeGalleryScreen"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\theme\ThemeRepository.kt (merge `InstalledThemeStore` + `OccasionTheme`)`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml (register `.lunayatheme` import intent)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\54-theme-gallery.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-54-theme-gallery.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\theme\{InstalledThemeStore,ThemeArchive,OccasionTheme}.kt`
- **Create (Screen 54 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\theme\{MiniThemePreviewCard,ThemeGalleryUiState,ThemeGalleryViewModel,ThemeGalleryScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\theme\{ThemeArchiveSecurityTest,OccasionThemeTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\theme\ThemeGalleryViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/54-theme-gallery.md` and `preview/screen-54-theme-gallery.html`.
2. **Implement `ThemeArchive`, `InstalledThemeStore` & `OccasionTheme`:** Test zip-slip & zip-bomb rejection.
3. **Build `MiniThemePreviewCard`, `ThemeGalleryViewModel` & `ThemeGalleryScreen`:** Connect from `SettingsScreen`.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-54-theme-gallery.html`); refine `pages/54-theme-gallery.md` only if edge cases arise during coding
- [ ] Implement `ThemeArchive` (zip-slip + `10 MiB` cap), `InstalledThemeStore`, and `OccasionTheme`
- [ ] Pass `ThemeArchiveSecurityTest` (`../` traversal & oversized entry rejected) and `OccasionThemeTest`
- [ ] Implement `MiniThemePreviewCard`, `ThemeGalleryViewModel`, and `ThemeGalleryScreen`
- [ ] Pass `ThemeGalleryViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `ThemeArchiveSecurityTest`, `OccasionThemeTest`, and `ThemeGalleryViewModelTest`.
- `:androidApp:assembleDebug` succeeds with full 49+ `ThemeGalleryScreen` and `.lunayatheme` import.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Malicious `.lunayatheme` zip-slip writing outside sandbox or zip-bomb exhausting RAM | Medium × Critical | Stream entries counting actual decompressed bytes (`<= 10 MiB`), reject `..` / absolute paths / symlinks, and test adversarial archives in `ThemeArchiveSecurityTest`. |

## Security Considerations
- Strict zip-slip, decompression byte cap, and `ThemeValidator` schema sanitization.

## Next Steps
- Proceed to **Phase 56** (`phase-56-screen-theme-customize.md`) for Screen 55 (`ThemeCustomizeScreen`) + **5-Phase Scope Review Gate #11 (Phases 52–56)**.
