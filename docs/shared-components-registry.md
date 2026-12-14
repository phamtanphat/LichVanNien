# Lich Van Nien — Shared Code & Common Components Registry

> **Purpose:** Single lookup table of reusable classes, engines, repositories, and UI primitives already implemented in `:shared`.
> **Rule:** Before writing a new utility, layout helper, icon, theme token, or lunar calculation in any Phase `N`, check this registry and reuse what already exists. When a phase adds a new cross-screen module, append it here in the same PR.

---

## 1. Responsive AutoLayout (`app.lichvannien.ui.layout`)
| Symbol | File | Purpose & Usage |
|---|---|---|
| `AutoLayout` | `ui/layout/AutoLayout.kt` | Viewport-driven responsive metrics (`WindowWidthClass`, `WindowHeightClass`, `isTablet`, `isLandscape`, `useTwoPaneSplit`, `primaryPaneWeight`/`secondaryPaneWeight`, `scaleFactor`, `fontScaleMultiplier`, `contentMaxWidth`, `navRailWidth`, `spaceXs..spaceXl`, `cardCornerRadius`, `surfaceCornerRadius`, `pillCornerRadius`, `minTouchTarget >= 48.dp`, `dp(base)`, `sp(base)` with `>= 10.sp` floor). |
| `ProvideAutoLayout` | `ui/layout/AutoLayout.kt` | Root `BoxWithConstraints` host (already mounted inside `AdaptiveNavChrome`). |
| `LocalAutoLayout` | `ui/layout/AutoLayout.kt` | `CompositionLocal` available in every screen: `val layout = LocalAutoLayout.current`. **Never hardcode screen/widget dp or sp literals** in feature UIs. |

## 2. Theme, Typography & Surface Effects (`app.lichvannien.ui.theme` & `core.theme`)
| Symbol | File | Purpose & Usage |
|---|---|---|
| `LichVanNienTheme` / `LocalLichTheme` | `ui/theme/LichVanNienTheme.kt` | Provides active `ResolvedTheme` and 11 semantic `LichColorTokens` (`paper`, `paperShade`, `ink`, `inkFaint`, `vermilion`, `seal`, `jade`, `gold`, `divider`, `surface`, `onSurface`). **Zero hardcoded `Color(0x...)`** in UI screens. |
| `LichTypography` / `resolveFontFamily` | `ui/theme/LichTypography.kt` | Default `Inter` UI typography + bundled heritage font families (`Playfair Display`, `Be Vietnam Pro`) with tabular numerals (`tnum`). |
| `Modifier.paperTexture` / `Modifier.tornPaperTopEdge` | `ui/theme/PaperTexture.kt`, `TornPaper.kt` | Canvas texture & tear-off edge effects gated by `PerfTier`. |
| `ThemeRepository` / `ThemeResolver` | `core/theme/ThemeRepository.kt`, `ThemeResolver.kt` | Loads all 49 builtin theme JSONs, resolves `basedOn` + `darkVariant`, runs `GridMigration` (v1→v2) and `ThemeValidator` (`OkLab` WCAG contrast + clamps). |

## 3. Common UI & Navigation Shell (`app.lichvannien.ui.common` & `ui.nav`)
| Symbol | File | Purpose & Usage |
|---|---|---|
| `LichIcons` | `ui/common/LichIcons.kt` | Shared vector icon set (`CalendarToday`, `CalendarMonth`, `Events`, `Settings`, `Menu`, `Share`, `ChevronLeft`, `ChevronRight`, `Clock`, `Close`, `Palette`, `SwapHoriz`, `Plus`). Add new icons here; never use emojis as icons. |
| `AdaptiveNavChrome` | `ui/nav/AdaptiveNavChrome.kt` | Root chrome switching `FloatingNavBar` (Compact) ↔ `SideNavRail` (Medium/Expanded) via `LocalAutoLayout`. |
| `LichVanNienNavHost` / `Destinations` | `ui/nav/LichVanNienNavHost.kt`, `Destinations.kt` | App navigation graph and route definitions (`TopDestination`, sub-destinations). |
| `DateJumpState` | `ui/nav/DateJumpState.kt` | Shared state bus for cross-tab date jumps (e.g., Month / Converter → Today). |
| `StartGate` | `ui/nav/StartGate.kt` | Hydrates settings & active theme before rendering `LichVanNienNavHost`. |

## 4. Lunar & Almanac Engine (`app.lichvannien.core.lunar`)
| Symbol | File | Purpose & Usage |
|---|---|---|
| `IsoDate` | `core/lunar/IsoDate.kt` | Immutable Gregorian date (`1900..2199`, `109,573` days), `jdn`, `weekdayVi()`, `todayInVietnam()` (UTC+7 `Asia/Ho_Chi_Minh`), `toPagerIndex()`. |
| `LunarMath` / `LunarCalendar` / `LunarDate` | `core/lunar/LunarMath.kt`, `LunarCalendar.kt`, `LunarDate.kt` | Verified Meeus / Hồ Ngọc Đức UTC+7 `solarToLunar` & `lunarToSolar` conversion with leap-month support. |
| `CanChi` | `core/lunar/CanChi.kt` | Four pillars (`fourPillars(jdn, lunar)` — Year, Month, Day, Hour Can Chi). |
| `SolarTermMoment` | `core/lunar/SolarTermMoment.kt` | 24 *Tiết Khí* calculation (`forJdn(jdn)`). |
| `HoangDaoHours` | `core/lunar/HoangDaoHours.kt` | 12-Deity Thanh Long auspicious hours (`goodHoursForDay(dayChiIndex)`). |
| `TrucAndTaboo` | `core/lunar/TrucAndTaboo.kt` | 12 Trực, Hoàng/Hắc Đạo, Nguyệt Kỵ, Tam Nương, Sát Chủ, Thọ Tử (`evaluate(jdn, lunar)`). |
| `LunarAlmanac` / `DayAlmanac` | `core/lunar/LunarAlmanac.kt` | High-level facade combining astronomical computation with bundled holidays, quotes, and 28 mansions (`forDate(solar)`). |

## 5. Data, Settings, DI & Platform Bridges (`data.*`, `di`, `perf`, `platform`)
| Symbol | File | Purpose & Usage |
|---|---|---|
| `LichVanNienDb` / `DatabaseDriverFactory` | `data/db/DatabaseDriverFactory.kt` + `sqldelight/app/lichvannien/db/*.sq` | SQLDelight v36 persistence (27 tables, `event_meta_full` view, 11 indexes, `PRAGMA foreign_keys = ON` on Android/iOS). |
| `DayUserItemsSource` / `DayUserItemsRepository` | `data/db/DayUserItemsRepository.kt` | Aggregates user events (solar + lunar), todos, and day notes per date/month for calendar badges and day panels. |
| `YearMonthKey` / `BuildMonthGrid` | `ui/month/BuildMonthGrid.kt` | Monday-first 42-cell dual Solar–Lunar month grid builder (`1900-01..2199-12`) with leap-month (`1/6N`) labels and lunar subtitle. |
| `StaticContentRepository` | `data/staticdata/StaticContentRepository.kt` | Cached JSON loader for `holidays.json`, `quotes.json` (auto-filters `"source": "app-cu"`), `nhi_thap_bat_tu.json`, `sao_tot.json`, `sao_xau.json`. |
| `ResourceByteReader` | `data/staticdata/ResourceByteReader.kt` | Multiplatform `composeResources/files/` reader (runtime `Res.readBytes`, JVM filesystem override in unit tests). |
| `SettingsRepository` / `AppSettings` | `data/settings/SettingsRepository.kt`, `AppSettings.kt` | DataStore Preferences stored in `NoBackup` path (`themeId`, `darkModePref`, `locale`, `pinnedHolidayIds`). |
| `AppModule` | `di/AppModule.kt` | Koin DI module — register new repositories and ViewModels here. |
| `PerfTierDetector` / `PlatformInfo` | `perf/PerfTier.kt`, `platform/PlatformInfo.kt` | Device RAM detection (`3.5 GiB` threshold) and `expect/actual` platform metadata. |
