# Phase 05 — Screen 04: Lunar-Solar Converter & Date Math (Design + Converter)

## Context Links
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- [Screen 04 Converter Design Spec](../../design-system/lich-van-nien/pages/04-convert.md)
- [Perpetual Calendar Converter Spec](../../openspec/specs/lich-van-nien/spec.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-04-convert.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1 (Fourth runnable screen — `ConvertDestination`)
- **Status:** Completed (`detekt` 0 issues, `:shared:testAndroidHostTest` 72/72 pass including `ConvertResultValidationTest`, `DateDistanceAndSexagenaryTest`, `ConvertViewModelTest`, `:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Complexity:** M
- **Blocked By:** Phase 04
- **Blocks:** Phase 06
- **Scope:** **1 Screen Only (`ConvertScreen`)** + strict `ConvertResult` validation, `DateDistance`, `SexagenaryYears`, Android static shortcut `CONVERT`, and `DateJumpState` jump back into `MonthScreen` / `DayDetailScreen`.

## Key Insights
- **Never Silently Roll Over Invalid Dates (`04-convert.md`):** Entering day `30` on a 29-day Lunar month (*tháng thiếu*) or toggling `Tháng nhuận` on a year without that leap month MUST render an inline `seal`-accented validation card with a **1-tap auto-fix button** (`Chọn ngày 29`, `Tắt 'Tháng nhuận'`) rather than silently rolling to the next month.
- **Date-Preserving Swap (`⇅`):** Swapping direction when `ConvertResult.Ok` preserves the exact same physical date (`JDN`) in the opposite calendar's fields.
- **Memorial Date Math (`Khoảng cách`):** Supporting both 2-date delta (with `Tính cả ngày cuối`) and `+49` / `+100` day addition satisfies real Vietnamese memorial (*cúng thất tuần / bách nhật*) usage.

## Design Deliverable
- **Design Spec:** Verify/refine `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\04-convert.md` (3-mode pill switcher, `⇅` swap header, 3-column `Ngày · Tháng · Năm` steppers, conditional `Tháng nhuận` switch + live hint, inline `seal` validation banner with 1-tap fix, live result card with 2 CTAs).
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-04-convert.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) testing all 3 modes (`Âm ↔ Dương`, `Khoảng cách` with `+49/+100`, `Đồng Can Chi`), leap-month hints (`2025` vs `2026`), and error presets (`DayTooLarge`, `NoSuchLeapMonth`, `OutOfRange`).
- **Design Sign-Off Checklist:**
  - [x] All steppers, swap button, segmented tabs, and 1-tap fix buttons meet `>= 48×48dp`.
  - [x] Validation errors appear inline right below inputs with accessible `role="alert"` / live region semantics.

## Requirements
### Functional
1. **Converter & Date Math Domain Slice:**
   - `ConvertResult` sealed hierarchy: `Ok(solar, lunar, jdn, monthLength)`, `Invalid`, `OutOfRange`, `NoSuchLeapMonth(yearLeapMonthNum: Int?)`, `DayTooLarge(actualDays: Int)`.
   - `LunarCalendar.lunarToSolarStrict(...)` & `leapMonthOfYear(lunarYear)`.
   - `DateDistance` (`between(start, end, includeEndDate)` and `addDays(base, deltaDays)`).
   - `SexagenaryYears` (all matching Gregorian years in `1900..2199` + `NapAm`).
2. **Screen 04 UI (`ui.convert`):**
   - `ConvertViewModel` managing 3 modes (`SOLAR_LUNAR`, `DATE_DISTANCE`, `SEXAGENARY_YEARS`), live evaluation on every keystroke/stepper tap (`< 1ms`), `onSwapDirection()`, 1-tap fixes (`onFixDisableLeapMonth`, `onFixClampDay`, `onFixClampYear`), and `onOpenInMonth` via `DateJumpState`.
   - `ConvertScreen`, `SolarLunarConvertPane`, `DateDistancePane`, `SexagenaryLookupPane`.
   - Wire `ConvertDestination` into `LichVanNienNavHost` + Koin `AppModule`, connect triggers from `TodayToolsSheet`, `MonthScreen` (`⇄`), and `DayDetailScreen` (`⇄`), and add Android static app shortcut `app.lichvannien.action.CONVERT` (`androidApp/src/main/res/xml/shortcuts.xml` + `MainActivity` intent handling).

### Non-Functional
- Instant `< 1ms` conversion evaluation without submit buttons.
- Zero hardcoded colors or emoji icons.

## Architecture & Data Flow
``mermaid
flowchart TD
    IN["User Input / Quick Action (CONVERT)"] --> VM["ConvertViewModel"]
    CORE["ConvertResult + DateDistance + SexagenaryYears"] --> VM
    VM -->|Ok| OK["Result Card -> DayDetail or DateJumpState -> MonthScreen"]
    VM -->|Error| ERR["Seal Inline Banner + 1-Tap Auto-Fix"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\LunarCalendar.kt` (add strict `ConvertResult` & `leapMonthOfYear`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt` (register `ConvertViewModel`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt` (bind `ConvertDestination` + `DateJumpState` tab jump)
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml` & `MainActivity.kt` (static shortcut `CONVERT` intent)
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-04-convert.html`
- **Create (Domain Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\{ConvertResult,DateDistance,SexagenaryYears}.kt`
- **Create (Screen 04 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\convert\{ConvertUiState,ConvertViewModel,SolarLunarConvertPane,DateDistancePane,SexagenaryLookupPane,ConvertScreen}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\res\xml\shortcuts.xml`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\core\lunar\{ConvertResultValidationTest,DateDistanceAndSexagenaryTest}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\convert\ConvertViewModelTest.kt`

## Implementation Steps
1. **Design First:** Refine `pages/04-convert.md` and create `preview/screen-04-convert.html`.
2. **Implement Converter & Date Math Domain Slice:** `ConvertResult`, `lunarToSolarStrict`, `leapMonthOfYear`, `DateDistance`, `SexagenaryYears`.
3. **Implement `ConvertViewModel` & 3 Mode Panes:** Build `SolarLunarConvertPane`, `DateDistancePane`, `SexagenaryLookupPane`, `ConvertScreen`.
4. **Wire Routes, `DateJumpState` & Android Shortcut:** Bind `ConvertDestination` and `shortcuts.xml`.
5. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-04-convert.html`); refine `pages/04-convert.md` only if edge cases arise during coding
- [x] Implement `ConvertResult`, `DateDistance`, `SexagenaryYears` and pass domain validation tests
- [x] Implement `ConvertViewModel` and 3 converter UI panes (`ConvertScreen`)
- [x] Wire `ConvertDestination`, `DateJumpState` jump-to-Month, and Android `CONVERT` shortcut
- [x] Pass `ConvertViewModelTest`, `:shared:testDebugUnitTest`, and `:androidApp:assembleDebug`

## Success Criteria
- `.\gradlew.bat :shared:testDebugUnitTest` passes `ConvertResultValidationTest`, `DateDistanceAndSexagenaryTest`, and `ConvertViewModelTest`.
- `.\gradlew.bat :androidApp:assembleDebug` succeeds; launching `ConvertScreen` from Today/Month or Android app shortcut converts dates, flags errors with 1-tap fixes, and jumps back to `MonthScreen` / `DayDetailScreen`.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Typing partial year (e.g. `"20"`) triggers alarming error while typing | Medium × Low | Wait for 4-digit year or debounce validation banner cleanly while keeping stepper buttons instant. |

## Security Considerations
- Validate shortcut/deep-link `initialIsoDate` safely against `1900..2199` before populating `ConvertViewModel`.

## Next Steps
- Unblocks **Phase 06** (`phase-06-screen-settings-and-qa.md`) to deliver Screen 05 (Settings & 49-Theme Switcher) and complete the P0 QA gate.
