# Phase 03 — Screen 02: Month Dual Grid & Day Panel (Design + SQLDelight v36)

## Context Links
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- [Screen 02 Month Grid Design Spec](../../design-system/lich-van-nien/pages/02-month.md)
- [SQLite v36 Baseline Schema](../../starter-kit/db/schema-latest.sql)
- [SQLDelight Reference Queries](../../starter-kit/db/all-sqldelight-queries.sql)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-02-month.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1 (Second runnable screen — `TopDestination.Month`)
- **Status:** Completed (verified on AGP `9.1.1` + Gradle `9.3.1` + SQLDelight `2.3.2`: `detekt` 2.0 0 issues, `:shared:testAndroidHostTest` 56/56 pass including `SqlDelightSchemaTest`, `BuildMonthGridTest`, `MonthViewModelTest`, `:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Complexity:** M
- **Blocked By:** Phase 02
- **Blocks:** Phase 04
- **Scope:** **1 Screen Only (`MonthScreen`)** + SQLDelight v36 persistence (`27` tables, `event_meta_full` view, `11` indexes) + `BuildMonthGrid` 42-cell dual calendar computation wired live into `TopDestination.Month`.

## Key Insights
- **SQLite Partial Index Dialect:** `schema-latest.sql` uses partial unique/filtered indexes (`WHERE deleted = 0`). Configure `dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.0.2")` in `shared/build.gradle.kts` and execute `PRAGMA foreign_keys = ON` on driver open.
- **Monday-First 7×6 Matrix (`02-month.md`):** Columns run `T2..T7, CN` (`42` cells total, adjacent-month cells at `45%` `inkFaint` opacity). Both `lunarDay == 1` and cell `index == 0` display `D/M` (or `D/MN` for leap months, e.g. `1/6N`) in `vermilion` Bold.
- **Simultaneous Today vs Selected Distinction:** Today (unselected) uses a `1.5.dp` `vermilion` border + `8%` tint; Selected uses solid `vermilion` fill + high-contrast `paper` text (and double ring if Today is Selected).

## Design Deliverable
- **Design Spec:** Verify/refine `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\02-month.md` (56.dp header, `10.sp` floor lunar subscript, `5.dp` `jade` Hoàng Đạo dot, `gold`/`vermilion` holiday/event bar, `DayEventsPanel`, tablet `55%/45%` split).
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-02-month.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) with interactive month stepping, leap-month (`6/2025`) view toggle, cell selection updating `DayEventsPanel`, and 3 theme presets (`giay-do`, `lich-bloc`, `muc-dem`).
- **Design Sign-Off Checklist:**
  - [x] Lunar subscript respects `10.sp` minimum floor; Solar numerals use `tabular-nums`.
  - [x] Color is never the sole auspicious indicator (`contentDescription` + shape/panel label).
  - [x] Tablet (`>= 720.dp`) renders Grid (`55%`) + `DayEventsPanel` (`45%`) side-by-side via `AutoLayout.useTwoPaneSplit`.

## Requirements
### Functional
1. **SQLDelight v36 Data Slice:**
   - Split `starter-kit/db/schema-latest.sql` into 5 clean `.sq` files (`Event.sq`, `DayNoteAndTodo.sq`, `CalendarImport.sq`, `FamilyAndPeople.sq`, `TraditionAndTools.sq`) with exact 27 tables, 1 view (`event_meta_full`), 11 indexes, and P0 queries (`eventsInUtcRange`, `lunarEventsForMonthDay`, `noteForDateKey`, `todosForDate`).
   - Platform `DatabaseDriverFactory` (`AndroidSqliteDriver`, `NativeSqliteDriver`, `JdbcSqliteDriver.IN_MEMORY` for JVM tests) + `DayUserItemsRepository` (counts & items per date/month).
2. **`BuildMonthGrid` (`42`-cell Dual Grid Builder):**
   - Computes Monday-aligned `List<MonthCellModel>` (size `42`) for any `YearMonth` in `1900-01..2199-12` in `< 5ms`, plus Lunar month range header subtitle.
3. **Screen 02 UI (`ui.month`):**
   - `MonthViewModel` tracking `visibleYearMonth`, `selectedDate`, `todayDate`, `DateJumpState` listener, and `SelectedDayPanelModel`.
   - `MonthPane` (56.dp top bar with `‹ / ›`, `"Hôm nay"` chip, `⇄` Converter trigger, Monday-first `7×6` grid, `HorizontalPager` across `3,600` months) + `DayEventsPanel` (`Chi tiết →`, quick 3 *Giờ Hoàng Đạo* + *Tiết Khí* pills, matched holidays & local SQLite items).
   - Wire `MonthScreen` into `TopDestination.Month` and Koin `AppModule`.

### Non-Functional
- `BuildMonthGrid` 42 cells computed in `< 5ms`; smooth 60fps month swipe.
- Minimum `48×48dp` touch targets on month arrows, header pills, and `"Chi tiết →"` CTA.

## Architecture & Data Flow
``mermaid
flowchart LR
    YM["YearMonth (1900-01..2199-12) + DateJumpState"] --> VM["MonthViewModel"]
    DB["LichVanNienDb (27 Tables) -> DayUserItemsRepository"] --> BMG["BuildMonthGrid (42 Cells)"]
    ALM["LunarAlmanac + StaticContentRepository"] --> BMG
    BMG --> VM --> MP["MonthPane (7x6 Grid) + DayEventsPanel"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\build.gradle.kts` (add SQLDelight `2.0.2` plugin, `sqlite-3-38-dialect`, driver & coroutines deps)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt` (register `LichVanNienDb`, `DayUserItemsRepository`, `MonthViewModel`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt` (bind `TopDestination.Month` -> `MonthScreen`)
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-02-month.html`
- **Create (SQLDelight & Data):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\{Event,DayNoteAndTodo,CalendarImport,FamilyAndPeople,TraditionAndTools}.sq`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\db\{DatabaseDriverFactory,DayUserItemsRepository}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidMain\kotlin\app\lichvannien\data\db\DatabaseDriverFactory.android.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\iosMain\kotlin\app\lichvannien\data\db\DatabaseDriverFactory.ios.kt`
- **Create (Screen 02 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\month\{BuildMonthGrid,MonthUiState,MonthViewModel,MonthPane,DayEventsPanel,MonthScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\data\db\SqlDelightSchemaTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\month\{BuildMonthGridTest,MonthViewModelTest}.kt`

## Implementation Steps
1. **Design First:** Refine `pages/02-month.md` and create `preview/screen-02-month.html`.
2. **Configure SQLDelight v36:** Add plugin + 5 `.sq` files matching `schema-latest.sql`, `DatabaseDriverFactory` (`PRAGMA foreign_keys = ON`), and `DayUserItemsRepository`.
3. **Implement `BuildMonthGrid` & `MonthViewModel`:** 42-cell builder, leap-month `1/6N` formatting, and `DateJumpState` subscription.
4. **Build & Wire `MonthScreen`:** Implement `MonthPane` + `DayEventsPanel` + tablet responsive split; bind `TopDestination.Month` in `LichVanNienNavHost` and `AppModule`.
5. **Verify:** Run `.\gradlew.bat :shared:generateCommonMainLichVanNienDbInterface :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-02-month.html`); refine `pages/02-month.md` only if edge cases arise during coding
- [x] Author 5 SQLDelight `.sq` files (27 tables, `event_meta_full`, 11 indexes) & platform drivers
- [x] Pass `SqlDelightSchemaTest` (schema parity + FK constraint check)
- [x] Implement `BuildMonthGrid`, `MonthViewModel`, `MonthPane`, `DayEventsPanel`, `MonthScreen`
- [x] Wire `TopDestination.Month` live and pass `BuildMonthGridTest`, `MonthViewModelTest`, `detekt`, `:androidApp:assembleDebug`

## Success Criteria
- `.\gradlew.bat :shared:testDebugUnitTest` passes `SqlDelightSchemaTest` (27 tables, 1 view, 11 indexes), `BuildMonthGridTest` (`< 5ms`), and `MonthViewModelTest`.
- `.\gradlew.bat :androidApp:assembleDebug` succeeds; tapping tab **"Tháng"** on Android Studio renders the interactive Solar–Lunar grid + live `DayEventsPanel`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| SQLDelight dialect rejects `WHERE deleted = 0` partial indexes | Medium × Medium | Use `sqlite-3-38-dialect:2.0.2` and verify with `:shared:generateCommonMainLichVanNienDbInterface`. |
| Adjacent-month tap causes jarring pager jump | Low × Medium | Smoothly update `visibleYearMonth` + `selectedDate` in sync with `HorizontalPager`. |

## Security Considerations
- All SQLDelight queries strictly parameterized (`?` bindings); zero raw SQL concatenation.

## Next Steps
- Unblocks **Phase 04** (`phase-04-screen-day-detail.md`) to implement Screen 03 (Day Detail 16-Block Almanac) linked from Today and Month.
