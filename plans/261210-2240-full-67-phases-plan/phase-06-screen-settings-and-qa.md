# Phase 06 — Screen 05: Settings & 49-Theme Switcher (Design + P0 QA Gate)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- [Theme Engine Spec](../../openspec/specs/theme-engine/spec.md)
- [Platform Infrastructure Spec](../../openspec/specs/ha-tang-nen-tang/spec.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-05-settings.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1 (Fifth runnable screen — `TopDestination.Settings` + Core Calendar 5-Phase QA Gate)
- **Status:** Completed (`detekt` 0 issues, `:shared:testAndroidHostTest` 76/76 pass including `SettingsViewModelTest`, `P0NavigationAndJourneyTest`, `DesignSystemAuditTest`, `:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Complexity:** M
- **Blocked By:** Phase 05
- **Blocks:** Phase 07, Phase 08, Phase 09, Phase 10, Phase 12, Phase 33, Phase 55, Phase 67
- **Scope:** **1 Screen Only (`SettingsScreen`)** featuring the 49-theme gallery, signature preset cards, Light/Dark/System mode, Vietnamese/English toggle, and final cross-screen P0 QA verification (`DesignSystemAuditTest` + `P0NavigationAndJourneyTest`).

## Key Insights
- **Live Theme & Locale Switching Without Restart:** Selecting any of the 49 builtin themes (`builtin-index.json`) or toggling `Hệ thống / Sáng / Tối` updates `SettingsRepository` (`DataStore`), immediately re-resolving `LocalLichTheme` across `Today`, `Month`, `DayDetail`, and `Convert`.
- **Automated Design-System Hygiene Gate:** A JVM unit test scanning `shared/src/commonMain/kotlin/app/lichvannien/ui/` enforces zero raw `Color(0x...)` literals outside `ui/theme/`, zero structural emojis, WCAG AA contrast `>= 4.5:1` on primary presets (`giay-do`, `lich-bloc`, `muc-dem`), and valid `12×24` theme layouts.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\05-settings.md` (signature preset cards `Giấy Dó` / `Lịch Bloc` / `Mực Đêm` with 4-swatch preview, searchable 49-preset gallery, `DarkModePref` 3-segment selector, `Tiếng Việt / English` toggle, `navIdleDim` switch, OSS Licenses sheet from `licenses.json`).
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-05-settings.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) demonstrating live preset card selection, theme gallery filter, dark-mode toggle, and OSS license preview modal.
- **Design Sign-Off Checklist:**
  - [x] Every preset card shows theme name, description, and color swatches without hardcoded non-token labels.
  - [x] All switches, segmented buttons, and preset rows meet `>= 48dp` height.

## Requirements
### Functional
1. **Screen 05 UI (`ui.settings`):**
   - `SettingsViewModel` exposing `StateFlow<SettingsUiState>` (`activeThemeId`, `darkModePref`, `locale`, `navIdleDim`, `builtinThemes: List<BuiltinThemeSummary>`, `searchQuery`, `licensesCount`).
   - `SettingsScreen`:
     - Signature Preset Strip (`Giấy Dó`, `Lịch Bloc`, `Mực Đêm`) with live color swatch previews.
     - Expandable/searchable **49-Theme Gallery** showing light/dark support and instant preview tap.
     - `DarkModePref` segmented selector (`Hệ thống`, `Sáng`, `Tối`).
     - `Ngôn ngữ` selector (`Tiếng Việt`, `English`) + `Thu mờ thanh điều hướng khi rảnh` (`navIdleDim`) toggle.
     - `Giấy phép mã nguồn mở` sheet reading `files/licenses.json` (366 entries).
   - Wire `SettingsScreen` into `TopDestination.Settings` in `LichVanNienNavHost` and Koin `AppModule`.
2. **Final P0 Integration & Hygiene Tests:**
   - `P0NavigationAndJourneyTest`: verifies Koin graph resolution for all ViewModels (`TodayViewModel`, `MonthViewModel`, `DayDetailViewModel`, `ConvertViewModel`, `SettingsViewModel`), `Convert -> DateJumpState -> Month` state handoff, and `Today -> DayDetail -> nextDay` consistency.
   - `DesignSystemAuditTest`: verifies `giay-do`, `lich-bloc`, `muc-dem` + all 49 builtins satisfy `12×24` layout rules and WCAG AA contrast; scans `ui/` Kotlin sources confirming zero raw `Color(0x` outside `ui/theme/` and zero structural emoji characters.

### Non-Functional
- `:shared:testDebugUnitTest` passes 100% with zero skipped or relaxed assertions.
- `:androidApp:assembleDebug` outputs runnable APK ready for Android Studio emulator/device testing.

## Architecture & Data Flow
``mermaid
flowchart LR
    UI["SettingsScreen (49 Themes, DarkMode, Locale)"] --> VM["SettingsViewModel"]
    VM --> SR["SettingsRepository (DataStore)"]
    SR --> TR["ThemeResolver -> LichVanNienTheme"]
    TR --> ALL["Live Re-Theme Across Today / Month / DayDetail / Convert"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt` (register `SettingsViewModel`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt` (bind `TopDestination.Settings` -> `SettingsScreen`)
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\05-settings.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-05-settings.html`
- **Create (Screen 05 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\settings\{SettingsUiState,SettingsViewModel,SettingsScreen,LicensesSheet}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\settings\SettingsViewModelTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\integration\{P0NavigationAndJourneyTest,DesignSystemAuditTest}.kt`

## Implementation Steps
1. **Design First:** Author `pages/05-settings.md` and create `preview/screen-05-settings.html`.
2. **Implement `SettingsViewModel`, `SettingsScreen` & `LicensesSheet`:** Wire into `TopDestination.Settings` and `AppModule`.
3. **Implement P0 QA Gate Tests:** Write `SettingsViewModelTest`, `P0NavigationAndJourneyTest`, and `DesignSystemAuditTest`.
4. **Full Verification:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` and confirm 100% pass.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-05-settings.html`); refine `pages/05-settings.md` only if edge cases arise during coding
- [x] Implement `SettingsViewModel`, `SettingsScreen`, and `LicensesSheet`
- [x] Wire `TopDestination.Settings` live in `LichVanNienNavHost` and `AppModule`
- [x] Pass `SettingsViewModelTest`, `P0NavigationAndJourneyTest`, `DesignSystemAuditTest`
- [x] Pass full `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`

## Success Criteria
- `.\gradlew.bat :shared:testDebugUnitTest` passes 100% of Phase 01–06 test suites with zero failures.
- `.\gradlew.bat :androidApp:assembleDebug` produces a clean APK with all 5 P0 screens (`Today`, `Month`, `DayDetail`, `Convert`, `Settings`) live and switchable across all 49 themes.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Dynamic locale switch requires Android/Compose string resource refresh | Medium × Medium | Provide `CompositionLocalProvider` / `AppLocale` wrapper around `LichVanNienTheme` so switching `vi`/`en` updates strings cleanly without process kill. |

## Security Considerations
- Load `licenses.json` strictly read-only from bundled `composeResources/files/`.

## Next Steps
- Execute **5-Phase Scope Review Gate #1 (Phases 02–06)** against `docs/roadmap-all-screens.md`, then proceed to **Phase 07** (`phase-07-screen-holidays.md`) for Screen 06 (`HolidaysScreen`).
