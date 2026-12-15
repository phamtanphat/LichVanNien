# Phase 07 — Screen 06: Holidays & Countdowns (`HolidaysDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 06 Design Spec (created in this phase): `design-system/lich-van-nien/pages/06-holidays.md`
- [Cluster Technical Spec](../../openspec/specs/lich-van-nien/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-06-holidays.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1
- **Status:** Completed (`detekt` 0 issues, `:shared:testAndroidHostTest` 78/78 pass including `YearHolidaysTest`, `HolidaysViewModelTest`, `DesignSystemAuditTest`, `:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Complexity:** S
- **Blocked By:** Phase 06
- **Blocks:** Phase 11
- **Scope:** **1 Screen Only (`HolidaysScreen`)** listing all 74 Vietnamese Solar & Lunar holidays for any selected year (`1900..2199`), live day countdown badges, category filters, and persistent holiday pinning.

## Key Insights
- **74 Bundled Holidays (`holidays.json`):** Solar holidays map directly to Gregorian `(month, day)`, while Lunar holidays resolve dynamically per year through `LunarCalendar.lunarToSolarStrict(year, lunarMonth, lunarDay, isLeap=false)` (handling 29-day *Giao Thừa* fallback on *tháng Chạp thiếu* where day 30 shifts to 29/12 Âm).
- **Pinned Holidays Reuse DataStore:** `SettingsRepository.toggleHolidayPin(holidayId)` from Phase 02 persists pinned IDs without adding a new SQLite table; pinned items float into a dedicated top section.
- **Clean Editorial Meanings (`D7`):** Holiday descriptions must use public-domain historical facts rather than verbatim reference-app strings from `holiday_quotes.json`; use structural accent metadata from `holiday_styles.json` where applicable.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\06-holidays.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-06-holidays.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: Year switcher (`‹ 2026 ›`), filter chips (`Tất cả`, `Lễ Âm lịch`, `Lễ Dương lịch`, `Đã ghim`), live `Còn N ngày` / `Hôm nay` vermilion countdown pills, pin toggle, and tap-through preview card.
- **Design Sign-Off Checklist:**
  - [x] Countdown numerals use `tabular-nums` (`tnum`) and meet `>= 4.5:1` contrast.
  - [x] Pin star/bookmark vector button meets `48×48dp` hit target with zero emoji icons.
  - [x] Handles *Giao Thừa* (`29/12 Âm` vs `30/12 Âm`) label clearly on short twelfth lunar months.

## Requirements
### Functional
1. **Domain Slice (`core.lunar.YearHolidays`):** Resolve all 74 `HolidayDto` entries for a target Gregorian year into sorted `ResolvedHolidayItem(holiday, solarDate, lunarDate, daysFromToday, isPinned)`, handling lunar holidays that cross Gregorian year boundaries (e.g., Tết falling in Jan/Feb) and 29-day *tháng Chạp*.
2. **Screen 06 UI (`ui.holidays`):** `HolidaysViewModel` (`selectedYear`, `filterMode`, `searchQuery`, `pinnedSection`, `upcomingSection`, `pastSection`) + `HolidaysScreen` with sticky year bar, filter chips, pin button, and tap action jumping to `DayDetailDestination(solarDate.toString())`.
3. **Navigation Wiring:** Register `HolidaysDestination` in `Destinations.kt`, `LichVanNienNavHost.kt`, `AppModule.kt`, and enable its entry from `TodayToolsSheet`.

### Non-Functional
- Resolving all 74 holidays for a year completes in `< 5ms`.
- Zero hardcoded `Color(0x...)` in `ui/holidays/`.

## Architecture & Data Flow
``mermaid
flowchart LR
    HJ["holidays.json (74 items)"] --> YH["YearHolidays (core.lunar)"]
    SR["SettingsRepository (pinnedHolidayIds)"] --> VM["HolidaysViewModel"]
    YH --> VM --> UI["HolidaysScreen -> DayDetailDestination"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\Destinations.kt (add `HolidaysDestination`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt (bind `HolidaysDestination` -> `HolidaysScreen`)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt (register `HolidaysViewModel`)`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\06-holidays.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-06-holidays.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\YearHolidays.kt`
- **Create (Screen 06 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\holidays\{HolidaysUiState,HolidaysViewModel,HolidaysScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\lunar\YearHolidaysTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\holidays\HolidaysViewModelTest.kt`

## Implementation Steps
1. **Design First:** Author `pages/06-holidays.md` and interactive `preview/screen-06-holidays.html`.
2. **Implement `YearHolidays`:** Resolve solar & lunar holiday occurrences per Gregorian year including 29-day *Giao Thừa* adjustment and `daysFromToday` delta.
3. **Build `HolidaysViewModel` & `HolidaysScreen`:** Wire year stepper, filter chips, pin toggles, and `DayDetailDestination` tap navigation.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-06-holidays.html`); refine `pages/06-holidays.md` only if edge cases arise during coding
- [x] Implement `YearHolidays` solver and pass `YearHolidaysTest` (74 holidays + Giao Thừa edge case)
- [x] Implement `HolidaysViewModel` and `HolidaysScreen` with pin persistence
- [x] Wire `HolidaysDestination` into `LichVanNienNavHost` and `TodayToolsSheet`
- [x] Pass `HolidaysViewModelTest` and `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `YearHolidaysTest` and `HolidaysViewModelTest`.
- `:androidApp:assembleDebug` succeeds; opening Holidays from `TodayToolsSheet` renders all 74 holidays with live countdowns and working pin toggles.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Lunar New Year Eve (`30/12 Âm`) missing in 29-day lunar twelfth month | High × Medium | Detect month length via `LunarCalendar` and map `30/12 Âm` holiday onto day `29/12 Âm` when month 12 has 29 days. |

## Security Considerations
- Clamp year input to `1900..2199`; read `holidays.json` strictly read-only.

## Next Steps
- Proceed to **Phase 08** (`phase-08-screen-hours-lookup.md`) for Screen 07 (`HoursScreen`).
