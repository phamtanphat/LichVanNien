# Phase 02 — Screen 01: Today Tear-Off Sheet (Design + Core Lunar & Theme)

## Context Links
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- [Screen 01 Today Design Spec](../../design-system/lich-van-nien/pages/01-today.md)
- [Perpetual Calendar Spec](../../openspec/specs/lich-van-nien/spec.md)
- [Theme Engine Spec](../../openspec/specs/theme-engine/spec.md)
- [Platform Infrastructure Spec](../../openspec/specs/ha-tang-nen-tang/spec.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-01-today.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1 (First runnable user-facing screen — `TopDestination.Today`)
- **Status:** Completed (verified: `:shared:testDebugUnitTest` 48/48 pass including `AutoLayoutTest`, `detekt` clean, `:androidApp:assembleDebug` BUILD SUCCESSFUL, CI green)
- **Complexity:** L
- **Blocked By:** Phase 01
- **Blocks:** Phase 03
- **Scope:** **1 Screen Only (`TodayScreen`)** + the minimal Data, `core.lunar`, `core.theme`, Koin DI, and Navigation shell slice required to render and swipe it live in Android Studio.

## Key Insights
- **Theme v1 → v2 `GridMigration`:** Inspecting `starter-kit/data/spec/builtin/*.json` shows `lich-bloc.json` uses `formatVersion: 2` (`layout.phone` 12×24), while `giay-cu.json`, `giay-do.json` (`basedOn: "giay-cu"`), and `muc-dem.json` (`basedOn: "giay-cu"`) use `formatVersion: 1` (`layout.today.{header, hero, lunar, info, footer}`). `ThemeResolver` must deep-merge `basedOn`, handle partial `darkVariant` (e.g., `giay-do.json` omits `gold`), and run `GridMigration` so all 49 builtins emit valid `12×24` grids avoiding the 2 forbidden top-corner `2×2` zones (`(0..1, 0..1)` & `(10..11, 0..1)`).
- **IP Hygiene (`quotes.json`):** Filter out the 6 entries with `"source": "app-cu"` in `StaticContentRepository` so only public-domain ca dao / proverbs / cited quotes appear.
- **Verified JDN & UTC+7 Anchor:** Use exact Fliegel–Van Flandern / Hồ Ngọc Đức JDN constants (`4800`, `12`, `153`, `365`, `-32045` Gregorian, `-32083` Julian) and Meeus UTC+7 (`Asia/Ho_Chi_Minh`) New Moon & Solar Longitude across `1900..2199` (`2026-12-09` = `JDN 2461384`, `1/11 Bính Ngọ`).
- **Inter Default Typography & `slots.v2.json` Alignment:** `composeResources/font/` currently holds `be_vietnam_pro_*.ttf` and `playfair_display_*.ttf` from Phase 01. Phase 02 adds SIL OFL `inter_{regular,medium,semibold,bold}.ttf` (and registers `"inter"` in `composeResources/files/spec/slots.v2.json`) so `Inter` renders natively as the approved v3 default UI font with zero `WARN_FONT_SLUG_UNKNOWN` warnings while keeping heritage fonts available for theme presets.
- **Row Growth Law (`slots.v2.json`):** Rows expand dynamically from `rowMinHeightDp = 16.dp` so Vietnamese diacritics and `fontScale >= 1.3` never clip.

## Design Deliverable
- **Design Spec:** Verify/refine `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\01-today.md` (12×24 layout anatomy, `☰` & `↑` corner clearance, leap-month `Nhuận` & taboo-day `Nguyệt Kỵ` / `Tam Nương` badges).
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-01-today.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring:
  - Single-screen interactive Today Tear-Off Sheet with `Giấy Dó`, `Lịch Bloc`, and `Mực Đêm` presets.
  - Toggleable `12×24` grid + `2×2` forbidden zone overlay (`☰`, `↑`).
  - Prev/Next day swipe simulation, Leap month badge (`Tháng 6 Nhuận`), Taboo day tag (`Tam Nương`), and `TodayToolsSheet` drawer preview.
- **Design Sign-Off Checklist:**
  - [x] Primary text WCAG AA contrast `>= 4.5:1` across `giay-do`, `lich-bloc`, `muc-dem` (verified by `OkLabAndValidatorTest`).
  - [x] Zero emojis as icons; vector icons only; `>= 48dp` hit targets on `☰`, `↑`, `"Hôm nay"`, and day steppers (enforced via `AutoLayout.minTouchTarget` & `AutoLayoutTest`).
  - [x] No text clipping at `fontScale = 1.3x` or `10.sp` floor violations (enforced via `GridRowSolver` Row Growth Law & `AutoLayout.sp()`).

## Requirements
### Functional
1. **Minimal Data Slice:**
   - `ResourceByteReader` (`Res.readBytes("files/...")` in runtime, direct filesystem reader in JVM tests).
   - `StaticContentRepository` (`holidays.json` [74], `quotes.json` excluding `"source" == "app-cu"`, `nhi_thap_bat_tu.json` [28], `sao_tot.json`, `sao_xau.json`; `< 100ms` cached load).
   - `SettingsRepository` + `DataStoreFactory` (`androidMain`/`iosMain` `NoBackup` path): `themeId` (default `"giay-do"`), `darkModePref`, `locale` (default `"vi"`), `pinnedHolidayIds`.
2. **Core `core.lunar` Slice Needed by Today:**
   - `IsoDate`, `LunarDate`, `LunarMath` (JDN + Meeus `Sóc` & `SunLongitude` UTC+7 `1900..2199`), `LunarCalendar` (`solarToLunar`, `lunarToSolar` basic), `CanChi` (4 pillars), `SolarTermMoment` (24 *Tiết Khí*), `HoangDaoHours` (12-Deity Thanh Long rule + `NextGoodHour` active slot), `TrucAndTaboo` (12 Trực + Nguyệt Kỵ/Tam Nương/Sát Chủ/Thọ Tử), and `LunarAlmanac` daily summary.
3. **Core `core.theme` + Navigation Shell Slice:**
   - `PerfTier` (`3.5 GiB` RAM threshold), `slots.v2.json` & `theme-rules.json` parsers, `ThemeResolver` (`basedOn` + `GridMigration` + `darkVariant`), `ThemeValidator` (12 clamps + `OkLab` WCAG `4.5:1`/`3.0:1`), `ThemeRepository`.
   - `LichVanNienTheme` (`LocalLichTheme` 11 tokens), `LichTypography` (`Inter` default modern sans-serif + bundled heritage theme fonts, `tnum`), `PaperTexture` & `TornPaper` Canvas modifiers, `LichIcons` vector set.
   - Koin `AppModule`, `Destinations` (`Today`, `Month`, `Events`, `Settings`, `DayDetail`, `Convert`), `DateJumpState`, `StartGate`, `AdaptiveNavChrome` (`FloatingNavBar` / tablet `SideRail`), and `LichVanNienNavHost` with `TodayScreen` live on `TopDestination.Today` (other tabs render clean themed `"Sắp ra mắt ở Phase tiếp theo"` stubs).
4. **Screen 01 UI (`ui.today`):**
   - `GridRowSolver` (pure `12×24` row expansion & rotation clamping), `LayoutRenderer`, `DayComponents` (all 15 `slots.v2.json` components), `HorizontalPager` (`109_573` days `1900..2199`), floating `☰` & `↑` corner buttons (`48×48dp` hit targets), `TodayToolsSheet` modal, text Share preview dialog, and `TodayViewModel`.

### Non-Functional
- `StaticContentRepository` cold parse `< 100ms`; `ThemeResolver` `< 5ms`; `HorizontalPager` day composition `< 16ms`.
- Zero hardcoded `Color(0x...)` inside `ui/today/`.

## Architecture & Data Flow
``mermaid
flowchart LR
    DS["DataStore SettingsRepository"] --> TR["ThemeResolver + GridMigration + ThemeValidator"]
    RES["composeResources/files/**"] --> SCR["StaticContentRepository"]
    RES --> TR
    SCR --> ALM["LunarAlmanac (core.lunar)"]
    TR --> LT["LichVanNienTheme (LocalLichTheme)"]
    ALM --> VM["TodayViewModel"]
    LT --> LR["LayoutRenderer (12x24 GridRowSolver)"]
    VM --> PGR["HorizontalPager -> TodayPane"]
    PGR --> LR --> DC["DayComponents (15 Slots)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\build.gradle.kts` (add Koin, DataStore, Okio, Navigation Compose, Lifecycle ViewModel)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\LichVanNienApp.kt`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\kotlin\app\lichvannien\android\LichVanNienApplication.kt` (start Koin with Android context)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\MainViewController.kt` (init Koin on iOS)
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-01-today.html`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\files\spec\slots.v2.json` (add `"inter"` to `fonts` allowlist)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\composeResources\font\inter_{regular,medium,semibold,bold}.ttf` (bundle SIL OFL `Inter` default font)
- **Create (Data & Domain Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\staticdata\{ResourceByteReader,StaticDtos,StaticContentRepository}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\settings\{AppSettings,DataStoreFactory,SettingsRepository}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\data\settings\DataStoreFactory.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\data\settings\DataStoreFactory.ios.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\{IsoDate,LunarDate,LunarMath,LunarCalendar,CanChi,SolarTermMoment,HoangDaoHours,TrucAndTaboo,LunarAlmanac}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\perf\PerfTier.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\theme\{ThemeSpecDtos,OkLab,GridMigration,ThemeValidator,ThemeResolver,ThemeRepository}.kt`
- **Create (Theme, Shell & Screen 01 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\theme\{LichVanNienTheme,LichTypography,PaperTexture,TornPaper}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\common\LichIcons.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\layout\AutoLayout.kt` (viewport-driven responsive spacing, sizing, typography scale, tablet `SideNavRail` & `tabletBlocks`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,DateJumpState,StartGate,AdaptiveNavChrome,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\today\{TodayUiState,TodayViewModel,GridRowSolver,LayoutRenderer,DayComponents,TodayToolsSheet,TodayPane,TodayScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\staticdata\StaticContentRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\data\settings\SettingsRepositoryTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\lunar\LunarMathGoldenTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\core\theme\ThemeResolverAndMigrationTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\layout\AutoLayoutTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\today\{GridRowSolverTest,TodayViewModelTest}.kt`
- **Create (Quality & CI):**
  - `c:\Users\PC\Desktop\LichVanNien\config\detekt\detekt.yml`
  - `c:\Users\PC\Desktop\LichVanNien\.github\workflows\{ci-verify.yml,release-build.yml}`

## Implementation Steps
1. **Design First:** Refine `pages/01-today.md` and build `preview/screen-01-today.html`; verify layout, `12×24` forbidden corners, and 3 presets visually.
2. **Add Phase 02 Dependencies:** Wire Koin, DataStore, Okio, Navigation Compose, and Lifecycle ViewModel in `shared/build.gradle.kts`.
3. **Implement Data & Settings Slice:** Build `StaticContentRepository` (`"app-cu"` filtered out) and `SettingsRepository` (`DataStore` `NoBackup`).
4. **Implement Core Lunar Slice:** Write `LunarMath` (`4800, 12, 153, 365, -32045, -32083` JDN + Meeus UTC+7), `LunarCalendar`, `CanChi`, `SolarTermMoment`, `HoangDaoHours`, `TrucAndTaboo`, and `LunarAlmanac`.
5. **Implement Theme Engine v2 & App Shell:** Write `ThemeResolver` (with `GridMigration` v1→v2 and `darkVariant` fallback), `ThemeValidator` (`OkLab` WCAG), `PaperTexture`, `TornPaper`, `LichIcons`, Koin `AppModule`, `StartGate`, and `LichVanNienNavHost`.
6. **Build & Wire Screen 01 (`TodayScreen`):** Implement `GridRowSolver`, `LayoutRenderer`, 15 `DayComponents`, `HorizontalPager`, `TodayToolsSheet`, and `TodayViewModel`; bind to `TopDestination.Today`.
7. **Run Tests & Build:** Execute `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug` until 100% pass.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-01-today.html`); refine `pages/01-today.md` only if edge cases arise during coding
- [x] Bundle SIL OFL `inter_{regular,medium,semibold,bold}.ttf` into `composeResources/font/` and register `"inter"` in `slots.v2.json`
- [x] Implement `StaticContentRepository` + `SettingsRepository` and pass their tests
- [x] Implement core `core.lunar` (`1900..2199` UTC+7) and pass 109,573-day `LunarMathGoldenTest`
- [x] Implement `core.theme` (`GridMigration`, `OkLab`, 49 builtins) + Compose Theme + Koin + NavShell
- [x] Implement `TodayScreen` (`12×24` `LayoutRenderer`, `HorizontalPager`, 15 slots, `TodayViewModel`)
- [x] Extract shared viewport-driven `AutoLayout` (`ProvideAutoLayout`, `LocalAutoLayout`) for Android & iOS phone/tablet with zero hardcoded UI dimensions
- [x] Pass `AutoLayoutTest`, `GridRowSolverTest`, `TodayViewModelTest`, `:shared:testDebugUnitTest` (48/48), `detekt`, and `:androidApp:assembleDebug`

## Success Criteria
- `.\gradlew.bat :shared:testDebugUnitTest` passes `StaticContentRepositoryTest` (`< 100ms`, 74 holidays, zero `app-cu`), `SettingsRepositoryTest`, `LunarMathGoldenTest` (all 109,573 days `1900..2199`, Tết `1968-01-30` & `2026-02-17`, Leap 6/2025, 2033), `ThemeResolverAndMigrationTest` (49/49 themes), `GridRowSolverTest`, and `TodayViewModelTest`.
- `.\gradlew.bat :androidApp:assembleDebug` succeeds and running on Android Studio displays **Screen 01 (Today Tear-Off Sheet)** in `Giấy Dó` with live Lunar date, Can Chi, Giờ Hoàng Đạo, Vietnamese quote, and day swiping.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| `giay-do` (v1) missing `12×24` coords or `gold` in `darkVariant` | High × High | `GridMigration` deterministically maps v1 5-slots into valid `12×24` avoiding `2×2` corners; `ThemeResolver` falls back to base theme / perceptual default for missing tokens. |
| `Compose` `Res.readBytes` unavailable in plain JVM tests | High × Medium | Inject `ResourceByteReader` so `androidUnitTest` reads directly from `src/commonMain/composeResources/files/`. |

## Security Considerations
- Exclude `NoBackup` DataStore file from iCloud auto-backup on iOS (`NSURLIsExcludedFromBackupKey = true`).
- Never bundle `app-cu` editorial strings or hardcoded secrets.

## Next Steps
- Unblocks **Phase 03** (`phase-03-screen-month-grid.md`) to add SQLDelight v36 persistence and Screen 02 (Month Dual Grid).
