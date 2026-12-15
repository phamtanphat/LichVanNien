# Phase 04 — Screen 03: Day Detail 16-Block Almanac (Design + Full Almanac)

## Context Links
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- [Screen 03 Day Detail Design Spec](../../design-system/lich-van-nien/pages/03-day-detail.md)
- [Perpetual Calendar 16-Block Spec](../../openspec/specs/lich-van-nien/spec.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-03-day-detail.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P1 (Third runnable screen — `DayDetailDestination`)
- **Status:** Completed (`detekt` 0 issues, `:shared:testAndroidHostTest` 63/63 pass including `FullAlmanacTest` & `DayDetailViewModelTest`, `:androidApp:assembleDebug` BUILD SUCCESSFUL)
- **Complexity:** L
- **Blocked By:** Phase 03
- **Blocks:** Phase 05
- **Scope:** **1 Screen Only (`DayDetailScreen`)** + complete the remaining `core.lunar` Almanac engines (`NapAm`, `MoonPhase`, 6-palace `LucNham`, `DirectionsAndClash`, 28 Mansions anchor, Good/Bad Stars) wired live from both `TodayScreen` and `MonthScreen`.

## Key Insights
- **16 Logical Almanac Blocks Without Overload (`03-day-detail.md`):** Group all 16 Almanac dimensions (`LunarSolar`, `GoodHours`, `SuitableActivities`, `TabooActivities`, `Moon`, `Holiday`, `Mansion`, `Stars`, `SolarTerm`, `DayOfficer`, `AuspiciousDay`, `FiveElements`, `ClashingAges`, `TabooDay`, `AgeMatch`, `Notes`) into **6 structured cards** with progressive disclosure (`6 vs 12 hours` toggle, expandable 28-Mansion classical poem, `"Xem tất cả (N sao)"` for >5 stars).
- **28 Mansions Weekday Invariant (`openspec/specs/lich-van-nien/spec.md`):** `nhi_thap_bat_tu.json` indices `0..27` start at `0 = Hư Nhật Thử` (Sunday) and satisfy `mansion.index % 7 == (jdn + 1) % 7` (anchored via `(jdn + 15) % 28`).
- **Vector Moon Phase Only:** Render moon illumination (`Sóc`, `Thượng huyền`, `Vọng`, `Hạ huyền`) via custom Compose `Canvas` `MoonPhaseGlyph` using `gold`/`inkFaint` tokens — never Unicode moon emojis.

## Design Deliverable
- **Design Spec:** Verify/refine `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\03-day-detail.md` (sticky `‹ DD/MM/YYYY ›` stepper bar, Dual Hero card, 4-Pillar Nạp Âm + Xung Hợp + Hỷ/Tài Thần, 6 vs 12 Hours + Lục Nhâm grid, Trực & Nhị Thập Bát Tú, Cát/Hung Tinh 2-col card, Holiday pin + local note summary).
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-03-day-detail.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) with live `‹ / ›` date stepping, 6 vs 12 hour toggle, expandable Nhị Thập Bát Tú commentary, expandable Cát/Hung Tinh lists, and 3 theme presets.
- **Design Sign-Off Checklist:**
  - [x] Line height `>= 1.4x` on Vietnamese classical Almanac poetry (`nhi_thap_bat_tu.json`).
  - [x] Custom vector `MoonPhaseGlyph` replaces all Unicode moon emojis.
  - [x] Sticky stepper buttons & `"Xem tất cả"` toggles meet `>= 48dp` height.

## Requirements
### Functional
1. **Remaining `core.lunar` Almanac Slice:**
   - `NapAm`: maps all 60 sexagenary pairs (`0..59`) to 30 Vietnamese names & 5 elements (`Kim/Mộc/Thủy/Hỏa/Thổ`).
   - `MoonPhase`: illumination fraction + 8 Vietnamese phase labels.
   - `LucNham`: 6-palace (`Đại An`, `Lưu Liên`, `Tốc Hỷ`, `Xích Khẩu`, `Tiểu Cát`, `Không Vong`) computed for Day and all 12 Hours.
   - `DirectionsAndClash`: `Hỷ Thần`, `Tài Thần` by `dayCan`; `Lục Hợp`, `Tam Hợp`, and clashing Can-Chi ages.
   - 28 Mansions lookup (`(jdn + 15) % 28` → `StaticContentRepository.getMansion`) & deduplicated Good/Bad Stars (`sao_tot.json` / `sao_xau.json` by `(lunarMonth, dayCan, dayChi)`).
   - Expand `LunarAlmanac` to expose `FullDayAlmanac` with all 16 blocks in `< 0.5ms`.
2. **Screen 03 UI (`ui.detail`):**
   - `DayDetailViewModel` initialized with `initialIsoDate: String` (bounded `1900-01-01..2199-12-31`), supporting `onPreviousDay()`, `onNextDay()`, `onJumpToToday()`, `onToggleAllTwelveHours()`, `onToggleMansionExpanded()`, `onToggleAllStarsExpanded()`, and `onToggleHolidayPin(holidayId)`.
   - `MoonPhaseGlyph.kt` (Compose `Canvas` vector glyph).
   - `AlmanacCards.kt` + `DayDetailScreen.kt` rendering all 6 grouped cards inside `LazyColumn` with stable keys.
   - Wire `DayDetailDestination` in `LichVanNienNavHost` + Koin `AppModule`, and connect live navigation from `TodayScreen` (tap day number/Lunar/Can Chi/Hours) and `MonthScreen` (`Chi tiết →`).

### Non-Functional
- `FullDayAlmanac` computation `< 0.5ms` per day; `LazyColumn` scroll at 60fps.
- Zero hardcoded colors or emoji icons.

## Architecture & Data Flow
``mermaid
flowchart LR
    ARG["DayDetailDestination(isoDate)"] --> VM["DayDetailViewModel"]
    ALM["Full LunarAlmanac (NapAm, MoonPhase, LucNham, 28 Mansions, Stars)"] --> VM
    DB["DayUserItemsRepository + SettingsRepository (HolidayPin)"] --> VM
    VM --> UI["DayDetailScreen (Sticky Bar + 6 Grouped AlmanacCards + MoonPhaseGlyph)"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\LunarAlmanac.kt` (extend to full 16-block `FullDayAlmanac`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt` (register `DayDetailViewModel`)
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\LichVanNienNavHost.kt` (bind `DayDetailDestination` -> `DayDetailScreen`)
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-03-day-detail.html`
- **Create (Almanac Domain Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\core\lunar\{NapAm,MoonPhase,DirectionsAndClash}.kt`
- **Create (Screen 03 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\detail\{DayDetailUiState,DayDetailViewModel,MoonPhaseGlyph,AlmanacCards,DayDetailScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\androidUnitTest\kotlin\app\lichvannien\core\lunar\FullAlmanacTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\detail\DayDetailViewModelTest.kt`

## Implementation Steps
1. **Design First:** Refine `pages/03-day-detail.md` and create `preview/screen-03-day-detail.html`.
2. **Complete `core.lunar` Almanac Slice:** Implement `NapAm`, `MoonPhase`, `LucNham`, `DirectionsAndClash`, 28-Mansion anchor, and `sao_tot`/`sao_xau` aggregator inside `LunarAlmanac`.
3. **Implement `DayDetailViewModel` & `DayDetailScreen`:** Build `MoonPhaseGlyph`, sticky stepper bar, and 6 progressive-disclosure `AlmanacCards`.
4. **Wire Live Navigation:** Bind `DayDetailDestination` in `LichVanNienNavHost` and verify tap-through from both `TodayScreen` and `MonthScreen`.
5. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Approved HTML mockup ready (`preview/screen-03-day-detail.html`); refine `pages/03-day-detail.md` only if edge cases arise during coding
- [x] Implement `NapAm`, `MoonPhase`, `LucNham`, `DirectionsAndClash`, and full `LunarAlmanac`
- [x] Pass `FullAlmanacTest` (60 Nạp Âm pairs, 28 Mansion weekday invariant, 6 Lục Nhâm, stars dedup)
- [x] Implement `MoonPhaseGlyph`, `AlmanacCards`, `DayDetailViewModel`, `DayDetailScreen`
- [x] Wire `DayDetailDestination` live and pass `DayDetailViewModelTest` + `:androidApp:assembleDebug`

## Success Criteria
- `.\gradlew.bat :shared:testDebugUnitTest` passes `FullAlmanacTest` and `DayDetailViewModelTest` (stepping bounds `1900-01-01..2199-12-31`, toggles, holiday pin).
- `.\gradlew.bat :androidApp:assembleDebug` succeeds; tapping Today or Month `"Chi tiết →"` opens Screen 03 in Android Studio with all 16 Almanac blocks.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Star lists (`sao_tot`/`sao_xau`) vary by lunar vs solar-term month | Medium × Medium | Use Lunar month lookup matching `sao_tot.json` 12-month schema and verify anchor dates in `FullAlmanacTest`. |

## Security Considerations
- Clamp `initialIsoDate` navigation argument cleanly to `1900-01-01..2199-12-31` so malformed deep links never crash `DayDetailViewModel`.

## Next Steps
- Unblocks **Phase 05** (`phase-05-screen-converter.md`) to deliver Screen 04 (Lunar-Solar Converter & Date Math).
