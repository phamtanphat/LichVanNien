# Phase 23 — Screen 22: iCalendar .ics Event Import (`EventImportDestination`)

## Context Links
- [Complete 67-Phase Roadmap](../../docs/roadmap-all-screens.md)
- [Master Design System](../../design-system/lich-van-nien/MASTER.md)
- Screen 22 Design Spec (created in this phase): `design-system/lich-van-nien/pages/22-event-import.md`
- [Cluster Technical Spec](../../openspec/specs/dong-bo-lich-ngoai/spec.md)
- [Navigation Flow & Logic](../../docs/screen-navigation-flow.md)

- [Approved HTML Mockup](../../design-system/lich-van-nien/preview/screen-22-event-import.html)
- [Screen Flow Mind Map](../../design-system/lich-van-nien/preview/screen-flow-mindmap.md)

## Overview
- **Priority:** P2
- **Status:** Completed
- **Complexity:** L
- **Blocked By:** Phase 13
- **Blocks:** Phase 24
- **Scope:** **1 Screen Only (`EventImportScreen`)** allowing users to import `.ics` files (local document picker, pasted `.ics` text, or `https://` / `webcal://` one-shot URL) with preview, duplicate UID detection, and strict resource caps (**Decision D5**).

## Key Insights
- **Decision D5 Must Be Locked First:** Evaluate pure Kotlin Multiplatform RFC 5545 parser (+ `files/calendar/timezones.json` IANA rules) first to avoid native QuickJS binary bloat; keep QuickJS/Zipline (`import-calendar.js` + `ical.es5.min.cjs` MPL-2.0) as fallback if complex RRULE parity requires it. Document the chosen engine in `openspec/specs/dong-bo-lich-ngoai/spec.md`.
- **Hard DoS Guardrails (`openspec/specs/dong-bo-lich-ngoai/spec.md`):** Reject `.ics` payloads `> 2 MiB` and cap RRULE expansion at `200,000` steps / `[today - 2y, today + 5y]` window so malicious calendar bombs never freeze the main thread.

## Design Deliverable
- **Design Spec:** Author `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\22-event-import.md`.
- **Standalone HTML Preview (Approved v3):** Ready at `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-22-event-import.html` (Calm Modern Heritage — `Inter` default sans-serif, 1 Hero focus, soft segmented controls, short natural Vietnamese copy without developer jargon) featuring: 3 import tabs (`Chọn file .ics`, `Dán URL`, `Dán nội dung`), parsed VEVENT preview checklist (`Chọn tất cả 24 sự kiện`), duplicate UID badge (`Đã tồn tại`), target destination toggle (`Lưu vào Sự kiện cá nhân` vs `Nguồn lịch ngoài`), and `> 2 MiB` validation error state.
- **Design Sign-Off Checklist:**
  - [ ] Parsed event preview clearly shows timezone-converted UTC+7 time and RRULE summary.
  - [ ] File picker CTA and `Nhập N sự kiện` primary button meet `>= 48dp`.

## Requirements
### Functional
1. **Parser & Data Slice (`domain.ics`):** `IcsParser` enforcing `2 MiB` byte limit & `200_000` iteration cap, `IanaTimezoneTable` (`files/calendar/timezones.json`), `CalendarImportService`, and Android/iOS `.ics` file picker (`ActivityResultContracts.OpenDocument` / `UIDocumentPickerViewController`) + `AndroidManifest.xml` `text/calendar` intent-filter.
2. **Screen 22 UI (`ui.events.EventImportScreen`):** `EventImportViewModel` + `EventImportScreen` with selectable parsed VEVENT preview and batch SQLDelight transaction commit.

### Non-Functional
- Parsing a 500-event `.ics` file completes in `< 80ms` on `Dispatchers.Default`.

## Architecture & Data Flow
``mermaid
flowchart LR
    SRC[".ics File / HTTPS URL / Text"] --> PAR["IcsParser (<= 2 MiB, <= 200k RRULE steps)"]
    TZ["files/calendar/timezones.json"] --> PAR
    PAR --> VM["EventImportViewModel (Preview & Dedup)"] --> DB["EventRepository / CalendarSourceRepository"]
``

## Related Code Files
- **Modify:**
  - `c:\Users\PC\Desktop\LichVanNien\openspec\specs\dong-bo-lich-ngoai\spec.md (record locked Decision D5)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\sqldelight\app\lichvannien\db\CalendarImport.sq`
  - `c:\Users\PC\Desktop\LichVanNien\androidApp\src\main\AndroidManifest.xml (register `text/calendar` `.ics` view/import intent)`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\nav\{Destinations,LichVanNienNavHost}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\di\AppModule.kt`
- **Create (Design):**
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\pages\22-event-import.md`
  - `c:\Users\PC\Desktop\LichVanNien\design-system\lich-van-nien\preview\screen-22-event-import.html`
- **Create (Domain / Data / Platform Slice):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\domain\ics\{IcsParser,IanaTimezoneTable,CalendarImportService}.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\data\calendar\CalendarSourceRepository.kt`
- **Create (Screen 22 UI):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonMain\kotlin\app\lichvannien\ui\events\{EventImportUiState,EventImportViewModel,EventImportScreen}.kt`
- **Create (Tests):**
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\domain\ics\IcsParserCapsAndRruleTest.kt`
  - `c:\Users\PC\Desktop\LichVanNien\shared\src\commonTest\kotlin\app\lichvannien\ui\events\EventImportViewModelTest.kt`

## Implementation Steps
1. **Lock Decision D5 & Design First:** Record D5 in `openspec/specs/dong-bo-lich-ngoai/spec.md`, author `pages/22-event-import.md` and `preview/screen-22-event-import.html`.
2. **Implement `IcsParser` & `CalendarImportService`:** Enforce `2 MiB` & `200k`-step limits + `timezones.json` resolution.
3. **Build `EventImportViewModel` & `EventImportScreen`:** Wire file picker, preview selection, and Android `.ics` document intent.
4. **Verify:** Run `.\gradlew.bat :shared:testDebugUnitTest :androidApp:assembleDebug`.

## Todo List
- [x] Lock Decision D5 in `openspec/specs/dong-bo-lich-ngoai/spec.md`
- [x] Approved HTML mockup ready (`preview/screen-22-event-import.html`); refine `pages/22-event-import.md` only if edge cases arise during coding
- [x] Implement `IcsParser` (`2 MiB` / `200k` step caps) and `CalendarImportService`
- [x] Pass `IcsParserCapsAndRruleTest` (folded lines, VTIMEZONE, bomb rejection)
- [x] Implement `EventImportViewModel` and `EventImportScreen` and pass `:androidApp:assembleDebug`

## Success Criteria
- `:shared:testDebugUnitTest` passes `IcsParserCapsAndRruleTest` and `EventImportViewModelTest`.
- `:androidApp:assembleDebug` succeeds; importing a `.ics` file previews and saves selected events cleanly.

## Risk Assessment
| Risk | Likelihood × Impact | Mitigation |
|---|---|---|
| Unbounded RRULE (`FREQ=SECONDLY`) freezing parser | Medium × High | Increment step counter on every RRULE candidate and abort cleanly at `200,000` iterations with `ImportError.StepLimitExceeded`. |

## Security Considerations
- Allow only `https://` (rewriting `webcal://` -> `https://`), block private/loopback SSRF IPs (`127.0.0.0/8`, `10.0.0.0/8`, `192.168.0.0/16`, `169.254.0.0/16`), and cap stream read at `2,097,152` bytes.

## Next Steps
- Proceed to **Phase 24** (`phase-24-screen-calendar-sources.md`) for Screen 23 (`CalendarSourcesScreen`).
